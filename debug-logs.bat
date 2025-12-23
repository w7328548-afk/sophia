@echo off
REM Script de Debug para Termux API
REM Uso: debug-logs.bat [tipo]

setlocal enabledelayedexpansion

if "%~1"=="" (
    set TIPO=all
) else (
    set TIPO=%~1
)

cls
echo.
echo 🔍 Filtro de Log - Termux API Debug
echo.

echo 📋 Limpando logs antigos...
adb logcat -c
timeout /t 1 /nobreak > nul

echo ✅ Pronto! Vendo logs de tipo: %TIPO%
echo.

if /i "%TIPO%"=="all" (
    echo 📊 Mostrando: TODOS os logs do TermuxApiManager
    adb logcat -s "TermuxApiManager:*" "*:S"

) else if /i "%TIPO%"=="debug" (
    echo 🐛 Mostrando: Apenas DEBUG ^(D/^)
    adb logcat -s "TermuxApiManager:D" "*:S"

) else if /i "%TIPO%"=="error" (
    echo ❌ Mostrando: Apenas ERROS ^(E/^)
    adb logcat -s "TermuxApiManager:E" "*:S"

) else if /i "%TIPO%"=="warn" (
    echo ⚠️  Mostrando: Apenas WARNINGS ^(W/^)
    adb logcat -s "TermuxApiManager:W" "*:S"

) else if /i "%TIPO%"=="location" (
    echo 📍 Mostrando: Apenas logs de LOCALIZAÇÃO
    adb logcat -s "TermuxApiManager:D" "*:S" ^| findstr "getLocation latitude longitude"

) else if /i "%TIPO%"=="battery" (
    echo 🔋 Mostrando: Apenas logs de BATERIA
    adb logcat -s "TermuxApiManager:D" "*:S" ^| findstr "getBatteryStatus percentage"

) else if /i "%TIPO%"=="wifi" (
    echo 📶 Mostrando: Apenas logs de WiFi
    adb logcat -s "TermuxApiManager:D" "*:S" ^| findstr "getWiFiInfo ssid"

) else if /i "%TIPO%"=="timestamp" (
    echo ⏰ Mostrando: Com TIMESTAMP
    adb logcat -v threadtime ^| findstr "TermuxApiManager"

) else if /i "%TIPO%"=="save" (
    echo 💾 Salvando logs...
    for /f "tokens=2-4 delims=/ " %%a in ('date /t') do (set mydate=%%c%%a%%b)
    for /f "tokens=1-2 delims=/:" %%a in ('time /t') do (set mytime=%%a%%b)
    set FILENAME=debug_logs_!mydate!_!mytime!.txt
    echo 📄 Arquivo: !FILENAME!
    echo.
    echo Capturando logs por 30 segundos... Teste o app agora!
    timeout /t 1 /nobreak > nul
    adb logcat -s "TermuxApiManager:*" "*:S" > !FILENAME!
    timeout /t 30 /nobreak > nul
    echo.
    echo ✅ Logs salvos em: !FILENAME!
    echo.
    echo Mostrando conteúdo:
    echo.
    type !FILENAME!

) else (
    echo ❌ Tipo de filtro desconhecido: %TIPO%
    echo.
    echo Opções disponíveis:
    echo   all         - Todos os logs do TermuxApiManager
    echo   debug       - Apenas DEBUG
    echo   error       - Apenas ERROS
    echo   warn        - Apenas WARNINGS
    echo   location    - Apenas LOCALIZAÇÃO
    echo   battery     - Apenas BATERIA
    echo   wifi        - Apenas WiFi
    echo   timestamp   - Com TIMESTAMP
    echo   save        - SALVAR em arquivo
    echo.
    echo Exemplos de uso:
    echo   debug-logs.bat
    echo   debug-logs.bat debug
    echo   debug-logs.bat location
    echo   debug-logs.bat save
    echo.
)

endlocal

