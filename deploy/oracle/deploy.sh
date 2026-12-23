#!/usr/bin/env bash
# Run as the designated deploy account with Docker access. Never touch other projects.
set -Eeuo pipefail
umask 077
sha="${1:?expected full commit SHA}"
[[ "$sha" =~ ^[a-f0-9]{40}$ ]] || { echo "Invalid commit SHA"; exit 1; }
asset_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
root="${HOME}/foodsystem-deploy"
mkdir -p "$root/releases" "$root/backups"
release="$root/releases/$sha"
if [[ "$asset_dir" != "$release" ]]; then
  mkdir -p "$release"
  cp -- "$asset_dir/foodsystem.jar" "$asset_dir/SHA256SUMS" "$asset_dir/Dockerfile" "$asset_dir/compose.yml" "$release/"
fi
cd "$release"
sha256sum -c SHA256SUMS
command -v flock >/dev/null
exec 9>"$root/deploy.lock"
flock -n 9 || { echo "Another FoodSystem deployment is active."; exit 1; }
docker info >/dev/null
docker compose version
echo "Architecture: $(uname -m)"
# Persist only configuration and database; release builds are disposable.
env_file="$root/.env"
[[ -f "$env_file" ]] || env_file=/dev/null
export FOODSYSTEM_IMAGE="foodsystem-oracle:sha-$sha"
compose=(docker compose --project-name foodsystem-oracle --env-file "$env_file" -f "$release/compose.yml")
# Build the native JRE image before taking the existing app offline.
docker build --tag "$FOODSYSTEM_IMAGE" "$release"
old_container="$("${compose[@]}" ps -a -q app)"
if [[ -n "$old_container" ]]; then
  old_image="$(docker inspect -f '{{.Config.Image}}' "$old_container")"
  if [[ "$old_image" != "$FOODSYSTEM_IMAGE" ]]; then
    echo "Backing up database before replacing this FoodSystem instance."
    backup="$root/backups/$(date -u +%Y%m%dT%H%M%SZ)-${sha:0:12}"
    mkdir -p "$backup/data"
    printf '%s\n' "$old_image" > "$backup/previous-image.txt"
    was_running="$(docker inspect -f '{{.State.Running}}' "$old_container")"
    "${compose[@]}" stop app
    if ! docker cp "$old_container:/data/." "$backup/data/"; then
      [[ "$was_running" != true ]] || docker start "$old_container"
      echo "Backup failed. Deployment aborted."
      exit 1
    fi
    echo "Backup saved: $backup"
  fi
fi
"${compose[@]}" up -d --no-build
container="$("${compose[@]}" ps -q app)"
for attempt in $(seq 1 40); do
  health="$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}' "$container")"
  if [[ "$health" == healthy ]]; then
    # These checks are local to the running container; they do not create sales.
    docker exec "$container" curl -fsS http://127.0.0.1:8080/ >/dev/null
    docker exec "$container" curl -fsS http://127.0.0.1:8080/actuator/health
    printf '%s\n' "$sha" > "$root/current-commit"
    printf '\nFoodSystem deployed: %s\n' "$sha"
    exit 0
  fi
  if [[ "$health" == unhealthy ]]; then break; fi
  sleep 4
done
"${compose[@]}" logs --tail=150 app
echo "Deployment did not become healthy. Prior backup/image were preserved. Review migrations before rollback."
exit 1
