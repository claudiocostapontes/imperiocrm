# Império CRM - Setup Script
# Execute this script to initialize the development environment

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Império CRM - Setup Inicial" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Check prerequisites
Write-Host "[1/5] Verificando pré-requisitos..." -ForegroundColor Yellow
$hasDocker = Get-Command docker -ErrorAction SilentlyContinue
$hasJava = Get-Command java -ErrorAction SilentlyContinue
$hasNode = Get-Command node -ErrorAction SilentlyContinue

if (-not $hasDocker) { Write-Host "  ERRO: Docker não encontrado. Instale Docker Desktop." -ForegroundColor Red; exit 1 }
if (-not $hasJava) { Write-Host "  AVISO: Java 21 não encontrado (opcional, usa Docker)." -ForegroundColor Yellow }
if (-not $hasNode) { Write-Host "  AVISO: Node.js não encontrado (necessário para frontend)." -ForegroundColor Yellow }

Write-Host "  OK" -ForegroundColor Green

# 2. Create .env if not exists
Write-Host "[2/5] Configurando variáveis de ambiente..." -ForegroundColor Yellow
if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
    Write-Host "  .env criado a partir de .env.example" -ForegroundColor Green
} else {
    Write-Host "  .env já existe" -ForegroundColor Green
}

# 3. Start infrastructure
Write-Host "[3/5] Iniciando infraestrutura (PostgreSQL, Redis, RabbitMQ, Kafka)..." -ForegroundColor Yellow
docker compose up -d postgres redis rabbitmq kafka
Write-Host "  Aguardando serviços ficarem saudáveis..." -ForegroundColor Gray
Start-Sleep -Seconds 10
Write-Host "  OK" -ForegroundColor Green

# 4. Build backend
Write-Host "[4/5] Compilando backend..." -ForegroundColor Yellow
Push-Location backend/imperio-crm
if ($hasJava) {
    ./mvnw clean compile -DskipTests -q
    Write-Host "  Backend compilado" -ForegroundColor Green
} else {
    Write-Host "  Use 'docker compose up -d backend' para rodar via Docker" -ForegroundColor Yellow
}
Pop-Location

# 5. Install frontend dependencies
Write-Host "[5/5] Instalando dependências do frontend..." -ForegroundColor Yellow
if ($hasNode) {
    Push-Location frontend
    npm install --silent
    Pop-Location
    Write-Host "  Frontend pronto" -ForegroundColor Green
} else {
    Write-Host "  Node.js não encontrado. Execute 'cd frontend && npm install' manualmente." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Setup concluído!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Para iniciar o backend:" -ForegroundColor White
Write-Host "  cd backend/imperio-crm && .\mvnw spring-boot:run"
Write-Host ""
Write-Host "Para iniciar o frontend:" -ForegroundColor White
Write-Host "  cd frontend && ng serve"
Write-Host ""
Write-Host "Login padrão:" -ForegroundColor White
Write-Host "  Email:    admin@imperiosites.com.br"
Write-Host "  Senha:    Admin@2025"
Write-Host ""
