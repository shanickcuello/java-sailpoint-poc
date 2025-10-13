#!/bin/bash

TOKEN="eyJhbGciOiJIUzM4NCJ9.eyJmaXJzdE5hbWUiOiJBZG1pbiIsImxhc3ROYW1lIjoiVXNlciIsInJvbGUiOiJBRE1JTiIsInVzZXJJZCI6Ijc2ODYxMGVlLTQzODAtNDJiNi1hNjg4LTU4ZDJhZjA5ZTM1YyIsImVtYWlsIjoiYWRtaW5Ac2FpbHBvaW50LWRlbW8uY29tIiwidXNlcm5hbWUiOiJhZG1pbiIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzYwMzY1MDkwLCJleHAiOjE3NjAzNjg2OTB9.L2ixO7SmaHYhqvHToRLWpc1SUaWAJ-sINUGGXYKFNSfUU5BaQB2_5h18dWdl9eef"

if [ -z "$1" ]; then
    echo "Uso: $0 <identity_id>"
    echo "Ejemplo: $0 abc123-def456-789"
    exit 1
fi

IDENTITY_ID=$1

echo "🔍 Obteniendo identity ID: $IDENTITY_ID"
echo "======================================"
echo

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost/api/v1/identities/$IDENTITY_ID

echo
echo "✅ Consulta completada"
