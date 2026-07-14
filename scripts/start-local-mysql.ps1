$ErrorActionPreference = "Stop"

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe"
$configFile = Join-Path (Split-Path -Parent $PSScriptRoot) "mysql-local.ini"

if (Test-NetConnection -ComputerName 127.0.0.1 -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue) {
    Write-Host "MySQL is already listening on port 3306."
    exit 0
}

if (-not (Test-Path $mysqlExe)) {
    throw "MySQL Server 8.4 was not found at: $mysqlExe"
}

if (-not (Test-Path $configFile)) {
    throw "MySQL config file was not found at: $configFile"
}

$process = Start-Process -FilePath $mysqlExe -ArgumentList "--defaults-file=$configFile" -WindowStyle Hidden -PassThru
Start-Sleep -Seconds 5

if (-not (Test-NetConnection -ComputerName 127.0.0.1 -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue)) {
    throw "MySQL process $($process.Id) did not start on port 3306. Check C:\ProgramData\SmartStudyMySQL\mysql-error.log"
}

Write-Host "MySQL started successfully on port 3306."
