#!/usr/bin/env bash
set -euo pipefail
url="${1:-http://127.0.0.1:8080}"
for attempt in $(seq 1 60); do
  if curl -fsS "$url/actuator/health" >/tmp/foodsystem-health.json; then break; fi
  if [ "$attempt" = 60 ]; then echo "Health check timed out"; exit 1; fi
  sleep 3
done
python3 -c 'import json; assert json.load(open("/tmp/foodsystem-health.json"))["status"]=="UP"'
curl -fsS "$url/" | grep -q 'app-root'
python3 - "$url" <<'PY'
import json, sys, uuid
from urllib.request import Request, urlopen
url = sys.argv[1] + '/graphql'
def gql(query, variables=None):
    data = json.dumps({'query': query, 'variables': variables or {}}).encode()
    with urlopen(Request(url, data=data, headers={'Content-Type':'application/json'}), timeout=15) as response:
        result=json.load(response)
    assert not result.get('errors'), result
    return result['data']
items=gql('{menu(size:10){items{id name priceCents} totalPages}}')['menu']['items']
assert items
product=items[0]
payload={'requestId':str(uuid.uuid4()),'method':'PIX','receivedCents':product['priceCents'],'expectedTotalCents':product['priceCents'],'items':[{'productId':product['id'],'quantity':1}]}
query='mutation($input:CheckoutInput!){checkout(input:$input){id totalCents changeCents method}}'
receipt=gql(query,{'input':payload})['checkout']
assert receipt['totalCents']==product['priceCents']
assert receipt['changeCents']=='0'
assert gql(query,{'input':payload})['checkout']==receipt
print('Health, Angular shell, GraphQL menu, checkout and idempotency passed.')
PY
