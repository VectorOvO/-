$ErrorActionPreference = "SilentlyContinue"

foreach ($port in @(5173, 8080)) {
    $connections = Get-NetTCPConnection -State Listen -LocalPort $port
    foreach ($connection in $connections) {
        Stop-Process -Id $connection.OwningProcess -Force
        Write-Host "Stopped process $($connection.OwningProcess) on port $port."
    }
}

Write-Host "Frontend and backend are stopped. MySQL remains running on port 3306."
