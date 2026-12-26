$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaExe = "$rootDir\tools\jdk-17.0.12+7\bin\java.exe"
$jarPath = "$rootDir\backend\target\food-redistribution-backend-1.0.0.jar"

Write-Host "Starting FoodShare Spring Boot Backend on port 8080 (Profile: dev)..." -ForegroundColor Green
& $javaExe -jar $jarPath --spring.profiles.active=dev
