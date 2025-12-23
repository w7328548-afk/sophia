#!/usr/bin/env pwsh
# Script de Debug para Termux API
# Uso: ./debug-logs.ps1 [tipo]

param(
    [string]$tipo = "all"
)

Write-Host "`n🔍 Filtro de Log - Termux API Debug`n" -ForegroundColor Cyan

# Limpar logs antigos
Write-Host "📋 Limpando logs antigos..." -ForegroundColor Yellow
adb logcat -c
Start-Sleep -Seconds 1

Write-Host "✅ Pronto! Vendo logs de tipo: $tipo`n" -ForegroundColor Green

switch ($tipo.ToLower()) {
    "all" {
        Write-Host "📊 Mostrando: TODOS os logs do TermuxApiManager" -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:*" "*:S"
    }

    "debug" {
        Write-Host "🐛 Mostrando: Apenas DEBUG (D/)" -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:D" "*:S"
    }

    "error" {
        Write-Host "❌ Mostrando: Apenas ERROS (E/)" -ForegroundColor Red
        adb logcat -s "TermuxApiManager:E" "*:S"
    }

    "warn" {
        Write-Host "⚠️  Mostrando: Apenas WARNINGS (W/)" -ForegroundColor Yellow
        adb logcat -s "TermuxApiManager:W" "*:S"
    }

    "location" {
        Write-Host "📍 Mostrando: Apenas logs de LOCALIZAÇÃO" -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:D" "*:S" | Select-String "getLocation|latitude|longitude"
    }

    "battery" {
        Write-Host "🔋 Mostrando: Apenas logs de BATERIA" -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:D" "*:S" | Select-String "getBatteryStatus|percentage"
    }

    "wifi" {
        Write-Host "📶 Mostrando: Apenas logs de WiFi" -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:D" "*:S" | Select-String "getWiFiInfo|ssid"
    }

    "timestamp" {
        Write-Host "⏰ Mostrando: Com TIMESTAMP" -ForegroundColor Cyan
        adb logcat -v threadtime | Select-String "TermuxApiManager"
    }

    "save" {
        Write-Host "💾 Salvando logs em debug_logs.txt..." -ForegroundColor Cyan
        $filename = "debug_logs_$(Get-Date -Format 'yyyyMMdd_HHmmss').txt"
        Write-Host "📄 Arquivo: $filename`n" -ForegroundColor Green
        Write-Host "Capturando logs por 30 segundos... Teste o app agora!" -ForegroundColor Yellow
        adb logcat -s "TermuxApiManager:*" "*:S" | Tee-Object -FilePath $filename &
        Start-Sleep -Seconds 30
        Write-Host "`n✅ Logs salvos em: $filename`n" -ForegroundColor Green
        Write-Host "Mostrando conteúdo:`n" -ForegroundColor Cyan
        Get-Content $filename
    }

    default {
        Write-Host "❌ Tipo de filtro desconhecido: $tipo`n" -ForegroundColor Red
        Write-Host "Opções disponíveis:" -ForegroundColor Yellow
        Write-Host "  all         - Todos os logs do TermuxApiManager" -ForegroundColor White
        Write-Host "  debug       - Apenas DEBUG" -ForegroundColor White
        Write-Host "  error       - Apenas ERROS" -ForegroundColor White
        Write-Host "  warn        - Apenas WARNINGS" -ForegroundColor White
        Write-Host "  location    - Apenas LOCALIZAÇÃO" -ForegroundColor White
        Write-Host "  battery     - Apenas BATERIA" -ForegroundColor White
        Write-Host "  wifi        - Apenas WiFi" -ForegroundColor White
        Write-Host "  timestamp   - Com TIMESTAMP" -ForegroundColor White
        Write-Host "  save        - SALVAR em arquivo" -ForegroundColor White
        Write-Host "`nExemplos de uso:`n" -ForegroundColor Cyan
        Write-Host "  ./debug-logs.ps1" -ForegroundColor Gray
        Write-Host "  ./debug-logs.ps1 debug" -ForegroundColor Gray
        Write-Host "  ./debug-logs.ps1 location" -ForegroundColor Gray
        Write-Host "  ./debug-logs.ps1 save`n" -ForegroundColor Gray
    }
}

