@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "JAR=target\document-worker-1.0.0-SNAPSHOT.jar"
if not exist "%JAR%" (
    echo [ERROR] Khong tim thay "%JAR%".
    echo Hay chay build.cmd truoc.
    pause
    exit /b 1
)

set "COUNT=0"
for /f "delims=" %%F in ('dir /b /on "config\*.properties" 2^>nul') do (
    set /a COUNT+=1
    set "CFG_!COUNT!=%%F"
)

if !COUNT! EQU 0 (
    echo [ERROR] Khong tim thay file .properties nao trong thu muc config\.
    pause
    exit /b 1
)

:MENU
echo ========================================
echo   Chon file cau hinh Document Worker
echo ========================================
for /L %%I in (1,1,!COUNT!) do (
    echo   [%%I] !CFG_%%I!
)
echo   [0] exit
echo ========================================
set "CHOICE="
set /p "CHOICE=Nhap so thu tu (1-!COUNT!): "
if errorlevel 1 exit /b 0
set "CHOICE=!CHOICE: =!"

if "!CHOICE!"=="0" exit /b 0

set "SELECTED="
if defined CHOICE (
    for %%C in (!CHOICE!) do set "SELECTED=!CFG_%%C!"
)

if not defined SELECTED (
    echo.
    echo [ERROR] Lua chon khong hop le: "!CHOICE!". Vui long nhap lai.
    echo.
    goto MENU
)

echo.
echo Dang khoi chay Document Worker voi config\%SELECTED% ...
echo.
java -jar "%JAR%" --config "config\%SELECTED%"
if errorlevel 1 (
    echo.
    echo [ERROR] Document Worker dung voi ma loi %ERRORLEVEL%.
    pause
)
exit /b %ERRORLEVEL%
