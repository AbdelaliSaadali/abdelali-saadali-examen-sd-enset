#!/usr/bin/env bash
# End-to-end demo of beneficiary-service (CQRS + Event Sourcing over Axon Server).
# Usage: ./scripts/test-beneficiary.sh [base_url]   (default http://localhost:8081)
U=${1:-http://localhost:8081}
H='Content-Type: application/json'

echo "== 1. Create a natural person (valid RIB)"
ID=$(curl -s -H "$H" -X POST "$U/commands/beneficiaries" \
  -d '{"firstName":"Abdelali","lastName":"Saadali","rib":"007780000123456789012396","personType":"PHYSIQUE"}')
echo "id = $ID"

echo; echo "== 2. Create a legal entity (MORALE)"
curl -s -H "$H" -X POST "$U/commands/beneficiaries" \
  -d '{"lastName":"ENSET SARL","rib":"181000000098765432100097","personType":"MORALE"}'; echo

echo; echo "== 3. Business rule: invalid RIB control key -> rejected"
curl -s -w '  [HTTP %{http_code}]' -H "$H" -X POST "$U/commands/beneficiaries" \
  -d '{"firstName":"Test","lastName":"Bad","rib":"007780000123456789012300","personType":"PHYSIQUE"}'; echo

echo; echo "== 4. Business rule: natural person without first name -> rejected"
curl -s -w '  [HTTP %{http_code}]' -H "$H" -X POST "$U/commands/beneficiaries" \
  -d '{"lastName":"NoFirstName","rib":"007780000123456789012396","personType":"PHYSIQUE"}'; echo

echo; echo "== 5. Update the beneficiary RIB"
curl -s -w '[HTTP %{http_code}]' -H "$H" -X PUT "$U/commands/beneficiaries/$ID" \
  -d '{"firstName":"Abdelali","lastName":"Saadali","rib":"230780001234560000009994","personType":"PHYSIQUE"}'; echo
sleep 1

echo; echo "== 6. Event store content for $ID"
curl -s "$U/commands/beneficiaries/$ID/events"; echo

echo; echo "== 7. Read side: all beneficiaries"
curl -s "$U/query/beneficiaries"; echo

echo; echo "== 8. Read side: search 'enset'"
curl -s "$U/query/beneficiaries/search?keyword=enset"; echo

echo; echo "== 9. Read side: unknown id"
curl -s -w '  [HTTP %{http_code}]' "$U/query/beneficiaries/unknown"; echo
