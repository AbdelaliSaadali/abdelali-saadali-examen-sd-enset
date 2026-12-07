#!/usr/bin/env bash
# Asks the AI assistant a few questions through the gateway. Tool calls are logged in logs/chat-bot-service.log
G=${1:-http://localhost:8888}
ask() { echo; echo ">>> $1"; curl -s -G "$G/chat" --data-urlencode "query=$1" --data-urlencode "conversationId=demo"; echo; }

echo "== MCP tools discovered by the agent"
curl -s "$G/chat/tools"; echo
ask "Bonjour, quels sont mes bénéficiaires ?"
ask "Quels virements ai-je envoyés à Sara Bennani ? Donne le total par statut."
ask "Y a-t-il des virements annulés ou rejetés ? Pourquoi ?"
ask "Supprime le bénéficiaire ENSET SARL"
echo; echo "== Tool calls made by the agent (ReAct loop)"
grep 'MCP tool call' "$(dirname "$0")/../logs/chat-bot-service.log" | tail -10 | sed 's/.*\[MCP/[MCP/'
