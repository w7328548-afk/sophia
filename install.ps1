#!/usr/bin/env pwsh
# Script rápido para compilar, instalar e preparar debug

param(
    [string]$action = "full"
)

Write-Host "`n🚀 Sophia - Compiler e Instalador`n" -ForegroundColor Cyan

switch ($action.ToLower()) {
    "compile" {
        Write-Host "🔨 Compilando..." -ForegroundColor Yellow
        cd "C:\Users\will\AndroidStudioProjects\sophia"
        ./gradlew clean assembleDebug
    }

    "install" {
        Write-Host "📦 Instalando..." -ForegroundColor Yellow
        cd "C:\Users\will\AndroidStudioProjects\sophia"
        ./gradlew installDebug
    }

    "logs" {
        Write-Host "🔍 Vendo logs de TermuxApiManager..." -ForegroundColor Cyan
        adb logcat -s "TermuxApiManager:D" "*:S"
    }

    "full" {
        Write-Host "🔨 Compilando..." -ForegroundColor Yellow
        cd "C:\Users\will\AndroidStudioProjects\sophia"
        ./gradlew clean assembleDebug

        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ Compilação bem-sucedida!" -ForegroundColor Green
            Write-Host "`n📦 Instalando..." -ForegroundColor Yellow
            ./gradlew installDebug

            if ($LASTEXITCODE -eq 0) {
                Write-Host "✅ Instalação bem-sucedida!" -ForegroundColor Green
                Write-Host "`n🔍 Próximo: abra o Logcat!" -ForegroundColor Cyan
                Write-Host "   Alt + 6 no Android Studio" -ForegroundColor Gray
                Write-Host "   ou execute: ./install.ps1 logs`n" -ForegroundColor Gray
            }
        }
    }

    "quick" {
        Write-Host "⚡ Quick Install (sem clean)..." -ForegroundColor Yellow
        cd "C:\Users\will\AndroidStudioProjects\sophia"
        ./gradlew assembleDebug && ./gradlew installDebug
        Write-Host "`n✅ Instalado! Teste no app agora!" -ForegroundColor Green
    }

    "test" {
        Write-Host "🧪 Setup para teste:" -ForegroundColor Cyan
        Write-Host "1. Compilando..." -ForegroundColor Yellow
        cd "C:\Users\will\AndroidStudioProjects\sophia"
        ./gradlew assembleDebug

        Write-Host "`n2. Instalando..." -ForegroundColor Yellow
        ./gradlew installDebug

        Write-Host "`n3. Limpando logs antigos..." -ForegroundColor Yellow
        adb logcat -c

        Write-Host "`n✅ Pronto! Agora:`n" -ForegroundColor Green
        Write-Host "   1. Abra Sophia no celular" -ForegroundColor White
        Write-Host "   2. Digite: 'Onde estou?'" -ForegroundColor White
        Write-Host "   3. Execute em outro terminal: ./install.ps1 logs" -ForegroundColor White
        Write-Host "   4. Veja os logs em tempo real!`n" -ForegroundColor White
    }

    default {
        Write-Host "❌ Ação desconhecida: $action`n" -ForegroundColor Red
        Write-Host "Opções:" -ForegroundColor Yellow
        Write-Host "  compile  - Apenas compilar" -ForegroundColor White
        Write-Host "  install  - Apenas instalar" -ForegroundColor White
        Write-Host "  logs     - Ver logs do TermuxApiManager" -ForegroundColor White
        Write-Host "  full     - Compilar + Instalar (padrão)" -ForegroundColor White
        Write-Host "  quick    - Instalar rápido (sem clean)" -ForegroundColor White
        Write-Host "  test     - Setup completo para teste`n" -ForegroundColor White
        Write-Host "Exemplos:" -ForegroundColor Cyan
        Write-Host "  ./install.ps1" -ForegroundColor Gray
        Write-Host "  ./install.ps1 compile" -ForegroundColor Gray
        Write-Host "  ./install.ps1 logs" -ForegroundColor Gray
        Write-Host "  ./install.ps1 test`n" -ForegroundColor Gray
    }
}

