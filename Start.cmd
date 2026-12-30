@echo off
cd /d "%~dp0"
docker compose version >nul 2>&1
if errorlevel 1 (
 echo Install and start Docker Desktop with Compose first.
 pause
 exit /b 1
)

echo After startup open http://localhost:8080
docker compose up --build
pause
