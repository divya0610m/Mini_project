$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "   Starting Intelligent Food Redistribution Framework       " -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Cyan

Start-Process powershell -ArgumentList "-NoExit", "-File `"$rootDir\start-backend.ps1`""
Start-Process powershell -ArgumentList "-NoExit", "-File `"$rootDir\start-frontend.ps1`""

Write-Host "`nBackend starting at:  http://localhost:8080" -ForegroundColor Yellow
Write-Host "Swagger OpenAPI Docs: http://localhost:8080/swagger-ui.html" -ForegroundColor Yellow
Write-Host "H2 Web Console:       http://localhost:8080/h2-console" -ForegroundColor Yellow
Write-Host "Frontend App:         http://localhost:5173`n" -ForegroundColor Green
