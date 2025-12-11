# Script para Popular Dados de Exemplo via API (Windows PowerShell)
# Requisito: Backend rodando em http://localhost:8081

$API_URL = "http://localhost:8081/api"
$HEADERS = @{ "Content-Type" = "application/json" }

Clear-Host
Write-Host "========================================" -ForegroundColor Blue
Write-Host "  Populacao de Dados - Sistema Turismo" -ForegroundColor Blue
Write-Host "========================================" -ForegroundColor Blue
Write-Host ""

# 1. REGISTRAR USUARIO
Write-Host "1. Registrando usuarios..." -ForegroundColor Blue

try {
    $registerBody = @{
        login = "usuario_teste"
        email = "teste@example.com"
        password = "123456"
    } | ConvertTo-Json

    $registerResponse = Invoke-WebRequest -Uri "$API_URL/auth/register" -Method POST -Headers $HEADERS -Body $registerBody -ErrorAction SilentlyContinue

    Write-Host "OK: Usuario registrado" -ForegroundColor Green
} catch {
    Write-Host "ERRO: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 2. FAZER LOGIN
Write-Host "2. Fazendo login..." -ForegroundColor Blue

try {
    $loginBody = @{
        login = "usuario_teste"
        senha = "123456"
    } | ConvertTo-Json

    $loginResponse = Invoke-WebRequest -Uri "$API_URL/auth/login" -Method POST -Headers $HEADERS -Body $loginBody -ErrorAction SilentlyContinue

    if ($loginResponse.StatusCode -eq 200) {
        $loginData = $loginResponse.Content | ConvertFrom-Json
        $TOKEN = $loginData.token
        Write-Host "OK: Login realizado" -ForegroundColor Green
        Write-Host "Token: $($TOKEN.Substring(0, 20))..." -ForegroundColor Gray
    } else {
        Write-Host "ERRO: Status $($loginResponse.StatusCode)" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "ERRO: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 3. CRIAR PONTOS TURISTICOS
Write-Host "3. Criando pontos turisticos..." -ForegroundColor Blue

$authHeaders = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $TOKEN"
}

$pontos = @(
    @{ nome = "Cristo Redentor"; descricao = "Monumento iconico do Rio de Janeiro"; cidade = "Rio de Janeiro"; estado = "Rio de Janeiro"; pais = "Brasil"; latitude = -22.951945; longitude = -43.210487; endereco = "Alto da Boa Vista" },
    @{ nome = "Cataratas do Iguacu"; descricao = "Um dos maiores conjuntos de cachoeiras do mundo"; cidade = "Foz do Iguacu"; estado = "Parana"; pais = "Brasil"; latitude = -25.594834; longitude = -54.557222; endereco = "Rodovia BR-469" },
    @{ nome = "Lencois Maranhenses"; descricao = "Parque nacional com paisagem unica de dunas brancas"; cidade = "Barreirinhas"; estado = "Maranhao"; pais = "Brasil"; latitude = -2.749444; longitude = -42.827222; endereco = "Barreirinhas" },
    @{ nome = "Praia de Copacabana"; descricao = "Uma das praias mais famosas do Brasil"; cidade = "Rio de Janeiro"; estado = "Rio de Janeiro"; pais = "Brasil"; latitude = -22.974722; longitude = -43.186389; endereco = "Copacabana" },
    @{ nome = "Ouro Preto"; descricao = "Cidade historica do ciclo do ouro"; cidade = "Ouro Preto"; estado = "Minas Gerais"; pais = "Brasil"; latitude = -20.383611; longitude = -43.509444; endereco = "Ouro Preto" },
    @{ nome = "Florianopolis"; descricao = "Ilha com 42 praias diferentes"; cidade = "Florianopolis"; estado = "Santa Catarina"; pais = "Brasil"; latitude = -27.596389; longitude = -48.548333; endereco = "Florianopolis" }
)

$count = 0
foreach ($ponto in $pontos) {
    try {
        $body = $ponto | ConvertTo-Json
        $response = Invoke-WebRequest -Uri "$API_URL/pontos" -Method POST -Headers $authHeaders -Body $body -ErrorAction SilentlyContinue

        if ($response.StatusCode -eq 200 -or $response.StatusCode -eq 201) {
            Write-Host "OK: $($ponto.nome) criado" -ForegroundColor Green
            $count++
        } else {
            Write-Host "ERRO: $($ponto.nome) - Status $($response.StatusCode)" -ForegroundColor Red
        }
    } catch {
        Write-Host "ERRO: $($ponto.nome) - $_" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Blue
Write-Host "SUCESSO: $count pontos criados!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Blue
Write-Host ""
Write-Host "Acessar: http://localhost:3000" -ForegroundColor Cyan
Write-Host "Login: usuario_teste / 123456" -ForegroundColor Cyan
Write-Host ""
