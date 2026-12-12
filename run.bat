@echo off
setlocal
cd /d "%~dp0"

if not exist "target\zakat-fitrah-app.jar" (
    echo Jar belum ada, membangun project...
    call mvn -q clean package -DskipTests
    if errorlevel 1 (
        echo Build gagal.
        pause
        exit /b 1
    )
)

java -jar "target\zakat-fitrah-app.jar"
if errorlevel 1 pause
endlocal