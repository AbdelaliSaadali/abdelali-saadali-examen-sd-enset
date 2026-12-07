#!/usr/bin/env bash
# End-to-end demo of transfer-service (CQRS + Event Sourcing over Axon Server).
# Usage: ./scripts/test-transfer.sh [beneficiary_url] [transfer_url]
B=${1:-http://localhost:8081}
T=${2:-http://localhost:8082}
H='Content-Type: application/json'
RICH=007780000123456789012396   # simulated balance 50 000 DH
POOR=181000000098765432100097   # simulated balance 500 DH

echo "== 0. Create a beneficiary in beneficiary-service"
BEN=$(curl -s -H "$H" -X POST "$B/commands/beneficiaries" \
  -d '{"firstName":"Sara","lastName":"Bennani","rib":"011010000011112222333323","personType":"PHYSIQUE"}')
echo "beneficiary = $BEN"; sleep 1   # let transfer-service receive BeneficiaryCreatedEvent

echo; echo "== 1. NORMAL transfer of 1500 DH -> PENDING"
T1=$(curl -s -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"$RICH\",\"amount\":1500,\"description\":\"Loyer decembre\",\"type\":\"NORMAL\"}")
echo "transfer = $T1"

echo; echo "== 2. INSTANT transfer of 250 DH -> EXECUTED immediately"
T2=$(curl -s -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"$RICH\",\"amount\":250,\"description\":\"Cadeau\",\"type\":\"INSTANT\"}")
echo "transfer = $T2"

echo; echo "== 3. NORMAL transfer to be canceled"
T3=$(curl -s -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"$RICH\",\"amount\":300,\"description\":\"Erreur\",\"type\":\"NORMAL\"}")
echo "transfer = $T3"

echo; echo "== 4. Rule: amount must be > 100 DH (100 sent)"
curl -s -w '  [HTTP %{http_code}]' -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"$RICH\",\"amount\":100,\"description\":\"x\",\"type\":\"NORMAL\"}"; echo

echo; echo "== 5. Rule: balance must cover the amount (account with 500 DH, 1000 sent)"
curl -s -w '  [HTTP %{http_code}]' -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"$BEN\",\"sourceRib\":\"$POOR\",\"amount\":1000,\"description\":\"x\",\"type\":\"NORMAL\"}"; echo

echo; echo "== 6. Rule: beneficiary must exist"
curl -s -w '  [HTTP %{http_code}]' -H "$H" -X POST "$T/commands/transfers" \
  -d "{\"beneficiaryId\":\"unknown\",\"sourceRib\":\"$RICH\",\"amount\":500,\"description\":\"x\",\"type\":\"NORMAL\"}"; echo

echo; echo "== 7. Transition PENDING -> EXECUTED (transfer 1)"
curl -s -w '[HTTP %{http_code}]' -X PUT "$T/commands/transfers/$T1/execute"; echo

echo; echo "== 8. Transition PENDING -> CANCELED (transfer 3)"
curl -s -w '[HTTP %{http_code}]' -X PUT "$T/commands/transfers/$T3/cancel"; echo

echo; echo "== 9. Forbidden transition EXECUTED -> CANCELED (transfer 1)"
curl -s -w '  [HTTP %{http_code}]' -X PUT "$T/commands/transfers/$T1/cancel"; echo

echo; echo "== 10. Forbidden transition CANCELED -> EXECUTED (transfer 3)"
curl -s -w '  [HTTP %{http_code}]' -X PUT "$T/commands/transfers/$T3/execute"; echo
sleep 1

echo; echo "== 11. Event store of transfer 1"
curl -s "$T/commands/transfers/$T1/events"; echo

echo; echo "== 12. Read side: transfers of the beneficiary"
curl -s "$T/query/transfers/beneficiary/$BEN"; echo

echo; echo "== 13. Read side: EXECUTED transfers"
curl -s "$T/query/transfers/status/EXECUTED"; echo
