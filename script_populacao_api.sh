#!/bin/bash

# Script para Popular Dados de Exemplo via API
# Requisito: Backend rodando em http://localhost:8081
# Requisito: Frontend rodando em http://localhost:3000

API_URL="http://localhost:8081/api"

# Cores para output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  População de Dados - Sistema Turismo${NC}"
echo -e "${BLUE}========================================${NC}\n"

# 1. REGISTRAR USUÁRIOS
echo -e "${BLUE}1. Registrando usuários...${NC}"

curl -X POST "$API_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "login": "usuario_teste",
    "email": "teste@example.com",
    "password": "123456"
  }' 2>/dev/null

echo -e "${GREEN}✓ Usuário 1 criado${NC}\n"

# 2. FAZER LOGIN
echo -e "${BLUE}2. Fazendo login...${NC}"

LOGIN_RESPONSE=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "login": "usuario_teste",
    "senha": "123456"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
USER_ID=$(echo $LOGIN_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

echo -e "${GREEN}✓ Login realizado${NC}"
echo -e "Token: ${TOKEN:0:20}...\n"

# 3. CRIAR PONTOS TURÍSTICOS
echo -e "${BLUE}3. Criando pontos turísticos...${NC}"

# Cristo Redentor
curl -s -X POST "$API_URL/pontos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nome": "Cristo Redentor",
    "descricao": "Monumento icônico do Rio de Janeiro com vista panorâmica",
    "cidade": "Rio de Janeiro",
    "estado": "Rio de Janeiro",
    "pais": "Brasil",
    "latitude": -22.951945,
    "longitude": -43.210487,
    "endereco": "Alto da Boa Vista - Rio de Janeiro - RJ"
  }' > /dev/null

echo -e "${GREEN}✓ Cristo Redentor criado${NC}"

# Cataratas do Iguaçu
curl -s -X POST "$API_URL/pontos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nome": "Cataratas do Iguaçu",
    "descricao": "Um dos maiores conjuntos de cachoeiras do mundo",
    "cidade": "Foz do Iguaçu",
    "estado": "Paraná",
    "pais": "Brasil",
    "latitude": -25.594834,
    "longitude": -54.557222,
    "endereco": "Rodovia BR-469 - Foz do Iguaçu - PR"
  }' > /dev/null

echo -e "${GREEN}✓ Cataratas do Iguaçu criada${NC}"

# Praia de Copacabana
curl -s -X POST "$API_URL/pontos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nome": "Praia de Copacabana",
    "descricao": "Uma das praias mais famosas do Brasil com 4km de extensão",
    "cidade": "Rio de Janeiro",
    "estado": "Rio de Janeiro",
    "pais": "Brasil",
    "latitude": -22.974722,
    "longitude": -43.186389,
    "endereco": "Copacabana - Rio de Janeiro - RJ"
  }' > /dev/null

echo -e "${GREEN}✓ Copacabana criada${NC}"

# Lençóis Maranhenses
curl -s -X POST "$API_URL/pontos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nome": "Lençóis Maranhenses",
    "descricao": "Parque nacional com paisagem única de dunas brancas e lagoas",
    "cidade": "Barreirinhas",
    "estado": "Maranhão",
    "pais": "Brasil",
    "latitude": -2.749444,
    "longitude": -42.827222,
    "endereco": "Barreirinhas - MA"
  }' > /dev/null

echo -e "${GREEN}✓ Lençóis Maranhenses criado${NC}"

# Ouro Preto
curl -s -X POST "$API_URL/pontos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nome": "Ouro Preto",
    "descricao": "Cidade histórica do ciclo do ouro com igrejas barrocas",
    "cidade": "Ouro Preto",
    "estado": "Minas Gerais",
    "pais": "Brasil",
    "latitude": -20.383611,
    "longitude": -43.509444,
    "endereco": "Ouro Preto - MG"
  }' > /dev/null

echo -e "${GREEN}✓ Ouro Preto criado${NC}"

echo -e "\n${BLUE}========================================${NC}"
echo -e "${GREEN}✓ Dados inseridos com sucesso!${NC}"
echo -e "${BLUE}========================================${NC}\n"

echo -e "${BLUE}Próximas etapas:${NC}"
echo "1. Acesse http://localhost:3000"
echo "2. Faça login com: usuario_teste / 123456"
echo "3. Visualize os pontos em 'Pontos Turísticos'"
echo "4. Adicione fotos, comentários e favoritos"
echo ""
