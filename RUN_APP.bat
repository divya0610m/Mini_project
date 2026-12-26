@echo off
title FoodShare - Starting System...
set "ROOT=%~dp0"
cd /d "%ROOT%"

echo ============================================================
echo   Starting Intelligent Food Redistribution Framework
echo ============================================================
echo.

:: 1. Launch Backend in separate window
echo [1/2] Starting Spring Boot Backend (Java 17) on port 8080...
start "FoodShare Backend (Port 8080)" cmd /k ""%ROOT%tools\jdk-17.0.12+7\bin\java.exe" -jar "%ROOT%backend\target\food-redistribution-backend-1.0.0.jar" --spring.profiles.active=dev"

:: 2. Launch Frontend in separate window
echo [2/2] Starting React + Vite Frontend on port 5173...
cd /d "%ROOT%frontend"
start "FoodShare Frontend (Port 5173)" cmd /k "npm run dev -- --host 0.0.0.0"

echo.
echo Waiting 5 seconds for servers to initialize...
timeout /t 5 /nobreak >nul

echo Opening browser at http://localhost:5173 ...
start http://localhost:5173

echo.
echo ============================================================
echo   FoodShare is now running!
echo   - Frontend:  http://localhost:5173
echo   - Swagger:   http://localhost:8080/swagger-ui.html
echo   - H2 DB:     http://localhost:8080/h2-console
echo ============================================================
echo Keep the two opened command prompt windows open while using the app.
echo To stop the app, simply close the two command prompt windows.
echo.
pause
