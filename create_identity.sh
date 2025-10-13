#!/bin/bash

TOKEN="eyJhbGciOiJIUzM4NCJ9.eyJmaXJzdE5hbWUiOiJBZG1pbiIsImxhc3ROYW1lIjoiVXNlciIsInJvbGUiOiJBRE1JTiIsInVzZXJJZCI6Ijc2ODYxMGVlLTQzODAtNDJiNi1hNjg4LTU4ZDJhZjA5ZTM1YyIsImVtYWlsIjoiYWRtaW5Ac2FpbHBvaW50LWRlbW8uY29tIiwidXNlcm5hbWUiOiJhZG1pbiIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzYwMzY1MDkwLCJleHAiOjE3NjAzNjg2OTB9.L2ixO7SmaHYhqvHToRLWpc1SUaWAJ-sINUGGXYKFNSfUU5BaQB2_5h18dWdl9eef"

echo "🔐 Crear nueva identidad en SailPoint Demo"
echo "=========================================="

read -p "Employee ID: " EMPLOYEE_ID
read -p "Nombre: " FIRST_NAME  
read -p "Apellido: " LAST_NAME
read -p "Email: " EMAIL
read -p "Departamento: " DEPARTMENT

echo
echo "📋 Creando identidad..."

curl -X POST http://localhost/api/v1/identities \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"employeeId\":\"$EMPLOYEE_ID\",\"firstName\":\"$FIRST_NAME\",\"lastName\":\"$LAST_NAME\",\"email\":\"$EMAIL\",\"department\":\"$DEPARTMENT\"}" \
  -w "\n\n📊 Status: %{http_code}\n" | python3 -m json.tool 2>/dev/null || cat

echo