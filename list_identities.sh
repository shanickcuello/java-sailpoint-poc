#!/bin/bash

TOKEN="eyJhbGciOiJIUzM4NCJ9.eyJmaXJzdE5hbWUiOiJBZG1pbiIsImxhc3ROYW1lIjoiVXNlciIsInJvbGUiOiJBRE1JTiIsInVzZXJJZCI6Ijc2ODYxMGVlLTQzODAtNDJiNi1hNjg4LTU4ZDJhZjA5ZTM1YyIsImVtYWlsIjoiYWRtaW5Ac2FpbHBvaW50LWRlbW8uY29tIiwidXNlcm5hbWUiOiJhZG1pbiIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzYwMzY1MDkwLCJleHAiOjE3NjAzNjg2OTB9.L2ixO7SmaHYhqvHToRLWpc1SUaWAJ-sINUGGXYKFNSfUU5BaQB2_5h18dWdl9eef"

echo "Listando todas las identidades"
echo "================================="

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost/api/v1/identities \
  -w "\n\n📊 Status: %{http_code}\n" | python3 -m json.tool 2>/dev/null || cat

echo