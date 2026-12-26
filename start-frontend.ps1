$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location "$rootDir\frontend"

Write-Host "Starting FoodShare React + Vite Frontend on port 5173..." -ForegroundColor Green
npm run dev -- --host 127.0.0.1 --port 5173
