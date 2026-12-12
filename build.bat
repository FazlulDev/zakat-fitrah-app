@echo off
setlocal
cd /d "%~dp0"
call mvn clean package -DskipTests
if errorlevel 1 (
    echo Build gagal.
    pause
    exit /b 1
)
echo Build selesai: target\zakat-fitrah-app.jar
pause
endlocal