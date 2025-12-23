# Sophia (Android)

Android project "Sophia" — app que integra funcionalidades via Termux API e fornece assistente multimodal.

Este repositório contém o aplicativo Android (Kotlin + Jetpack Compose) com integrações opcionais com Termux para acessar recursos do sistema.

Quick start

1. Abra no Android Studio
2. Configure SDK/NDK conforme necessário
3. Build: `./gradlew assembleDebug`
4. Install: `./gradlew installDebug`

Termux integration notes

- Recomendado instalar Termux via F-Droid
- Instalar `termux-api`
- O app tenta usar Termux quando disponível; caso contrário usa fallback nativo

Contributing

Sinta-se à vontade para abrir issues/pull-requests.

