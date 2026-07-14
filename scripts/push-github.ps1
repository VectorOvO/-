$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$bundledGit = Join-Path (Split-Path -Parent $projectRoot) ".tools\git-full\cmd\git.exe"
$git = if (Test-Path $bundledGit) { $bundledGit } else { "git" }
$safeDirectory = $projectRoot.Replace("\\", "/")

& $git config --global --add safe.directory $safeDirectory

if (-not (& $git remote get-url origin 2>$null)) {
    & $git remote add origin "https://github.com/VectorOvO/-.git"
}

& $git fetch origin main
& $git merge origin/main --allow-unrelated-histories -X ours -m "chore: merge remote initial commit"
& $git push -u origin main

Write-Host "Push completed: https://github.com/VectorOvO/-" -ForegroundColor Green
