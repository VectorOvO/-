$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
docker compose up -d
Write-Host "MySQL startup requested. Run these commands in two terminals:"
Write-Host "  cd backend; .\mvnw.cmd spring-boot:run"
Write-Host "  cd frontend; npm install; npm run dev"
