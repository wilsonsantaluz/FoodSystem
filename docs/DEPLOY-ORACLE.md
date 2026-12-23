# Deploy Oracle VPS — foodsystem.wrluz.com

O FoodSystem usa uma instância existente sem modificar o site principal wrluz.com.
A entrega envia o **JAR que passou pelo CI** via SSH; a VPS monta a imagem de runtime
usando o Java 25 nativo (AMD64 ou ARM64). A publicação no GHCR é opcional.

## 1. Inspecionar a VPS antes de qualquer alteração

Com o SSH que já utiliza:
```bash
whoami
uname -m
cat /etc/os-release
free -h
df -h /
docker version
docker compose version
sudo ss -ltnp
```
Verificar se a porta local 18081 está livre, qual proxy atende o domínio atual, e se
Docker/Compose estão instalados. Não abrir 18081 na Oracle: é somente loopback.
A VPS precisa de acesso HTTPS aos registries de imagens de runtime.

## 2. Conta e credencial de deploy

Usar uma chave SSH exclusiva, de preferência associada a conta de deploy separada
e com acesso ao Docker Compose. **Acesso ao daemon Docker equivale, na prática,
a acesso privilegiado à máquina; não entregar esse acesso a usuários não confiáveis.**
Em máquina Windows, gerar a chave com:
```powershell
ssh-keygen -t ed25519 -f "$env:USERPROFILE\.ssh\foodsystem-deploy" -C "foodsystem-github-actions"
```
A chave da automação deve ser sem passphrase para o workflow não interativo.
Instalar APENAS o conteúdo do arquivo `.pub` em `~/.ssh/authorized_keys` da conta dedicada,
usando uma sessão SSH confiável existente. Nunca substituir o arquivo atual de chaves.
A chave privada nunca deve ir para o repositório, log ou chat.

Verificar a chave pública do HOST Oracle pela sessão autenticada:
```bash
sudo ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub
sudo cat /etc/ssh/ssh_host_ed25519_key.pub
```
Montar o registro known_hosts com o host exato usado pelo workflow, tipo e chave pública.
Para porta não padrão usar `[host]:porta`. Conferir o fingerprint da chave instalada.
Não desabilitar StrictHostKeyChecking.

## 3. GitHub Actions

Na página Settings → Environments, criar ambiente `oracle`; de preferência restringir
deploy à branch main e proteger a branch contra alterações não revisadas.
Criar secrets no ambiente ou nos secrets do repositório:
- `ORACLE_SSH_PRIVATE_KEY`: chave privada exclusiva da automação.
- `ORACLE_KNOWN_HOSTS`: linha verificada de known_hosts.

Criar Repository variables em Settings → Secrets and variables → Actions → Variables:
- `ORACLE_HOST`: IP público ou hostname real da instância.
- `ORACLE_USER`: conta de deploy.
- `ORACLE_SSH_PORT`: porta SSH (opcional, padrão 22).
- `ORACLE_DEPLOY_ENABLED`: só definir true **depois** de preparar o servidor e os secrets.
- `PUBLISH_GHCR`: opcional, true apenas se desejar publicação adicional e o pacote aceitar o token.

A execução automática usa uma runner hospedada pelo GitHub. Se a rede da VPS permitir
SSH somente do IP pessoal, **não abrir o SSH para a Internet inteira para fazer funcionar**.
Utilizar rota privada controlada, runner com egress fixo/autorizado ou realizar o deploy
manual do artefato conforme abaixo. Nunca usar runner do servidor exposto a PRs não confiáveis.

## 4. Deploy manual sem credenciais adicionais no GitHub

Um artefato `foodsystem-release` fica disponível na execução de CI após os testes.
Baixar o ZIP do Actions, extrair `foodsystem-release.tar.gz` e enviar pelo SCP já utilizado.
Na VPS:
```bash
sha=COLOQUE_O_SHA_COMPLETO_DO_COMMIT_VALIDADO
mkdir -p "$HOME/foodsystem-deploy/releases/$sha"
tar -xzf "$HOME/foodsystem-release.tar.gz" -C "$HOME/foodsystem-deploy/releases/$sha"
bash "$HOME/foodsystem-deploy/releases/$sha/deploy.sh" "$sha"
curl -fsS http://127.0.0.1:18081/actuator/health
```
O script usa somente o projeto Docker `foodsystem-oracle`, volume
`foodsystem-oracle-data`, imagens `foodsystem-oracle:sha-...`.
O banco é preservado em volume e, antes de troca de versão, copiado offline para
`~/foodsystem-deploy/backups/`. Não executa down -v, prune ou limpeza de outros serviços.
As versões e backups acumulam e devem ser revisados manualmente de acordo com o espaço livre.

## 5. HTTPS e acesso protegido

Criar (ou conferir, se existir wildcard) um registro DNS A `foodsystem` apontando para
o IP público da VPS. Não alterar o A da raiz wrluz.com nem os registros www.
Se usar Cloudflare ou outro proxy, preservar a configuração já existente e validar HTTPS.

Os exemplos em `deploy/oracle/nginx-http.conf` e `nginx-https.conf` são para Nginx.
Não executar se a VPS usar Caddy ou outro proxy. Inspecionar a configuração atual e
não sobrescrever vhosts, certificados ou arquivos existentes.

1. Criar `/var/www/foodsystem-acme`, habilitar **novo** vhost HTTP (sem proxy para o app)
   e executar `sudo nginx -t` antes de recarregar.
2. Obter certificado específico para foodsystem.wrluz.com com Certbot (webroot apontado
   para `/var/www/foodsystem-acme`) ou utilizar método de emissão vigente no servidor.
3. Criar arquivo de senha específico com `sudo htpasswd -cB /etc/nginx/foodsystem.htpasswd demo`
   somente se ainda não existir; se existir usar `sudo htpasswd -B ... demo` sem -c.
   Restringir permissão de leitura ao Nginx e administrador. Não colocar senha em argumento.
4. Habilitar o vhost HTTPS separado; fazer `nginx -t` e recarregar. O proxy aponta para
   127.0.0.1:18081; se mudar a porta no `~/foodsystem-deploy/.env`, atualizar também o vhost.
5. Verificar redirecionamento HTTP→HTTPS e resposta 401 sem credenciais:
```bash
curl -I http://foodsystem.wrluz.com
curl -I https://foodsystem.wrluz.com
curl -u demo -I https://foodsystem.wrluz.com
```
O último comando solicita senha interativamente.
Basic Auth protege TODAS as rotas do exemplo, inclusive GraphQL; HTTPS é obrigatório.
É uma proteção temporária de demonstração, não autenticação/identidade por operador do sistema.

## 6. Rollback

Cada release tem o SHA completo e a imagem permanece no Docker local. A versão anterior
está no arquivo previous-image.txt dentro do backup. Não restaurar automaticamente banco
em versão anterior: verificar antes a compatibilidade de migration/schema e a eventual perda
de operações feitas após o backup. Se necessário, parar somente o container FoodSystem,
preservar cópia do estado atual, restaurar conscientemente o backup offline e voltar a
imagem compatível. Nenhuma etapa deste processo modifica o site principal.
