$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$backendRoot = Join-Path $projectRoot "backend"
$frontendRoot = Join-Path $projectRoot "frontend"
$nodeExe = "C:\Users\23615\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe"
$mysqlScript = Join-Path $PSScriptRoot "start-local-mysql.ps1"

function Test-Port([int]$Port) {
    $line = netstat -ano 2>$null | Select-String -Pattern "^\s*TCP\s+\S+:$Port\s+\S+\s+LISTENING"
    return [bool]($null -ne $line)
}

function Wait-Port([int]$Port, [int]$Seconds = 60) {
    for ($i = 0; $i -lt $Seconds; $i++) {
        if (Test-Port $Port) { return $true }
        Start-Sleep -Seconds 1
    }
    return $false
}

Write-Host "=== Smart Study System: start all ===" -ForegroundColor Cyan

if (Test-Port 3306) {
    Write-Host "[RUNNING] MySQL: 3306" -ForegroundColor Green
} else {
    Write-Host "[STARTING] MySQL: 3306..." -ForegroundColor Yellow
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File $mysqlScript
    if (-not (Wait-Port 3306 15)) { throw "MySQL start failed. See C:\ProgramData\SmartStudyMySQL\mysql-error.log" }
    Write-Host "[READY] MySQL: 3306" -ForegroundColor Green
}

if (Test-Port 8080) {
    Write-Host "[RUNNING] Backend: 8080" -ForegroundColor Green
} else {
    Write-Host "[STARTING] Backend: 8080..." -ForegroundColor Yellow
    $env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.4\jbr"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c", ".\mvnw.cmd spring-boot:run > backend-run.log 2>&1" -WorkingDirectory $backendRoot -WindowStyle Hidden
    if (-not (Wait-Port 8080 90)) { throw "Backend start failed. See $backendRoot\backend-run.log" }
    Write-Host "[READY] Backend: 8080" -ForegroundColor Green
}

if (-not (Test-Path $nodeExe)) { throw "Node runtime not found: $nodeExe" }
if (Test-Port 5173) {
    Write-Host "[RUNNING] Frontend: 5173" -ForegroundColor Green
} else {
    Write-Host "[STARTING] Frontend: 5173..." -ForegroundColor Yellow
    Start-Process -FilePath $nodeExe -ArgumentList "node_modules\vite\bin\vite.js", "--host", "0.0.0.0" -WorkingDirectory $frontendRoot -WindowStyle Hidden
    if (-not (Wait-Port 5173 30)) { throw "Frontend start failed. Check frontend\node_modules." }
    Write-Host "[READY] Frontend: 5173" -ForegroundColor Green
}

Write-Host "`n=== Start complete ===" -ForegroundColor Cyan
Write-Host "Frontend: http://localhost:5173"
Write-Host "Login:    http://localhost:5173/login"
Write-Host "Swagger:  http://localhost:8080/swagger-ui/index.html"
Write-Host "Demo:     demo / Demo@123456"
