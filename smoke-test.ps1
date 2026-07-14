param(
    [string]$BaseUrl = "http://localhost:8080/api",
    [string]$Username = "demo",
    [string]$Password = "Demo@123456"
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
    param([string]$Method, [string]$Path, [object]$Body, [string]$Token)
    $headers = @{}
    if ($Token) { $headers.Authorization = "Bearer $Token" }
    $params = @{
        Method = $Method
        Uri = "$BaseUrl$Path"
        Headers = $headers
        ContentType = "application/json"
    }
    if ($null -ne $Body) { $params.Body = ($Body | ConvertTo-Json -Depth 8) }
    Invoke-RestMethod @params
}

Write-Host "[1/5] Login with the demo account"
$login = Invoke-Api -Method Post -Path "/auth/login" -Body @{ username = $Username; password = $Password }
if ($login.code -ne 0 -or -not $login.data.token) { throw "Login did not return a token" }
$token = $login.data.token

Write-Host "[2/5] Read current user"
$me = Invoke-Api -Method Get -Path "/auth/me" -Token $token
if ($me.data.username -ne $Username) { throw "Current user does not match login user" }

Write-Host "[3/5] Read dashboard aggregation"
$dashboard = Invoke-Api -Method Get -Path "/analytics/dashboard" -Token $token
if ($null -eq $dashboard.data.todayStudyMinutes) { throw "Dashboard response is incomplete" }

Write-Host "[4/5] Read today's tasks and recommendations"
$null = Invoke-Api -Method Get -Path "/tasks/today" -Token $token
$null = Invoke-Api -Method Get -Path "/recommendations" -Token $token

Write-Host "[5/5] Verify that a normal user cannot access admin APIs"
try {
    Invoke-Api -Method Get -Path "/admin/dashboard" -Token $token | Out-Null
    throw "Authorization failed: normal user reached an admin API"
} catch {
    if ($_.Exception.Response.StatusCode.value__ -ne 403) { throw }
}

Write-Host "Smoke test passed: login, JWT, dashboard, tasks, recommendations and RBAC are healthy." -ForegroundColor Green

