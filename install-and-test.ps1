#!/usr/bin/env pwsh
# ⚡ Script ultra-rápido para instalar e testar

Write-Host "`n🚀 SOPHIA - INSTALL & TEST`n" -ForegroundColor Cyan

# 1. Instalar
Write-Host "📦 Instalando app..." -ForegroundColor Yellow
cd "C:\Users\will\AndroidStudioProjects\sophia"
./gradlew installDebug

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✅ Instalação bem-sucedida!`n" -ForegroundColor Green

    # 2. Limpar logs
    Write-Host "🧹 Limpando logs antigos..." -ForegroundColor Yellow
    adb logcat -c
    Start-Sleep -Seconds 1

    # 3. Instruções
    Write-Host "`n✨ PRONTO! Agora faça isso:`n" -ForegroundColor Cyan
    Write-Host "1️⃣  Abra SOPHIA no celular" -ForegroundColor White
    Write-Host "2️⃣  Digite: 'Onde estou?'" -ForegroundColor White
    Write-Host "3️⃣  Veja os logs (execute em outro terminal):" -ForegroundColor White
    Write-Host "    adb logcat -s 'TermuxApiManager:D' '*:S'" -ForegroundColor Gray
    Write-Host "`n4️⃣  Procure por: '✅ Sucesso via'" -ForegroundColor White
    Write-Host "`n" -ForegroundColor Cyan
} else {
    Write-Host "`n❌ Erro na instalação!`n" -ForegroundColor Red
}

