@echo off
setlocal
cd /d "%~dp0"

echo ========================================
echo   Building server-node with Maven...
echo ========================================
echo.

call mvn clean package %*
if errorlevel 1 (
    echo.
    echo [ERROR] Build failed.
    pause
    exit /b 1
)

echo.
echo [OK] Build succeeded: target\server-node-1.0.0-SNAPSHOT.jar
pause
exit /b 0
