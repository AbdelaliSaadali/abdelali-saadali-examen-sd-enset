#!/usr/bin/env bash
# Security demo: secured gateway (:8889) + Keycloak (:8080), started with
#   docker compose --profile security up -d
# Test users come from docker/keycloak/ebank-realm.json (demo values only).
KC=${KC:-http://localhost:8080}
G=${G:-http://localhost:8889}
H='Content-Type: application/json'

token() { # user password
  curl -s -X POST "$KC/realms/ebank/protocol/openid-connect/token" \
    -d grant_type=password -d client_id=ebank-frontend -d "username=$1" -d "password=$2" |
    python3 -c "import json,sys; print(json.load(sys.stdin)['access_token'])"
}
code() { curl -s -o /dev/null -w '%{http_code}' "$@"; }

echo "== 1. No token -> 401 Unauthorized"
echo "GET /query/transfers                      -> $(code "$G/query/transfers")"

CLIENT=$(token client1 client1-demo)
ADMIN=$(token admin1 admin1-demo)
echo; echo "== 2. Tokens issued by Keycloak (OIDC password grant, demo only)"
roles() { python3 -c "import sys,json,base64; p=sys.argv[1].split('.')[1]; c=json.loads(base64.urlsafe_b64decode(p+'='*(-len(p)%4))); print(c['preferred_username'], c['realm_access']['roles'])" "$1"; }
echo "client1 -> $(roles "$CLIENT")"
echo "admin1  -> $(roles "$ADMIN")"

echo; echo "== 3. CLIENT role"
echo "GET  /query/beneficiaries                 -> $(code -H "Authorization: Bearer $CLIENT" "$G/query/beneficiaries")"
BEN=$(curl -s -H "Authorization: Bearer $CLIENT" "$G/query/beneficiaries" | python3 -c "import json,sys; print(json.load(sys.stdin)[0]['id'])")
TID=$(curl -s -H "Authorization: Bearer $CLIENT" -H "$H" -X POST "$G/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"007780000123456789012396\",\"amount\":700,\"description\":\"Test securite\",\"type\":\"NORMAL\"}")
echo "POST /commands/transfers                  -> created $TID"
echo "PUT  /commands/transfers/{id}/execute     -> $(code -X PUT -H "Authorization: Bearer $CLIENT" "$G/commands/transfers/$TID/execute")  (ADMIN only)"
echo "GET  /actuator/gateway/routes             -> $(code -H "Authorization: Bearer $CLIENT" "$G/actuator/gateway/routes")  (technical endpoint)"

echo; echo "== 4. ADMIN role"
echo "PUT  /commands/transfers/{id}/execute     -> $(code -X PUT -H "Authorization: Bearer $ADMIN" "$G/commands/transfers/$TID/execute")"

echo; echo "== 5. Forged / tampered token -> 401"
echo "GET /query/transfers (bad signature)      -> $(code -H "Authorization: Bearer ${CLIENT%?????}AAAAA" "$G/query/transfers")"
