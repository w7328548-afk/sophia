# 🦸 Guia Rápido - Termux API no Sophia

## ❌ Problema
O app não reconhecia Termux API no celular.

## ✅ Solução Implementada

### 1. **Correção da Detecção** 
Mudei o método de detecção de `Runtime.exec()` para `PackageManager`:
```kotlin
// ❌ ANTES (não funcionava)
val result = executeCommand("which termux-battery-status")

// ✅ AGORA (funciona!)
val termuxInstalled = packageManager.getPackageInfo("com.termux", 0)
val termuxApiInstalled = packageManager.getPackageInfo("com.termux.api", 0)
```

### 2. **Correção da Execução de Comandos**
Implementei Termux API Intent + UID switching:
```kotlin
// ✅ Executa via Termux UID
executeViaTermuxExecutables(command)
```

### 3. **Permissão Adicionada**
```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
```

---

## 📱 INSTALAÇÃO NO SEU CELULAR

### Passo 1: Instalar Termux
- **Não** use Play Store (versão desatualizada)
- Instale via **F-Droid** ou **GitHub**:
  - F-Droid: https://f-droid.org/en/packages/com.termux/
  - GitHub: https://github.com/termux/termux-app/releases

### Passo 2: Instalar Termux:API
No Termux, execute:
```bash
pkg install termux-api
```

### Passo 3: Conceder Permissões de Armazenamento
```bash
termux-setup-storage
```

### Passo 4: Compilar e Instalar Sophia
```bash
cd C:\Users\will\AndroidStudioProjects\sophia
./gradlew installDebug
```

### Passo 5: Testar no App
1. Abra **Sophia**
2. Vá em **Configurações** ⚙️
3. Procure por **"🦸 Super Poderes Termux"**
4. Clique em **"Verificar"**
5. Deve mostrar ✅ **"Termux API disponível!"**

---

## 🧪 Testando Comandos

### Teste 1: Localização
```
Escreva: "Onde estou?"
Esperado: Mostra latitude, longitude e link Google Maps
```

### Teste 2: Bateria
```
Escreva: "Como está a bateria?"
Esperado: Mostra % de carga, status, temperatura
```

### Teste 3: Clipboard
```
Escreva: "Qual é meu clipboard?"
Esperado: Mostra conteúdo da área de transferência
```

### Teste 4: WiFi
```
Escreva: "Qual WiFi estou conectado?"
Esperado: Mostra SSID, IP, sinal
```

---

## 🐛 Se Ainda Não Funcionar

### Checklist:
- [ ] Termux instalado via F-Droid ou GitHub (não Play Store)
- [ ] `pkg install termux-api` executado
- [ ] `termux-setup-storage` executado
- [ ] Permissões do Sophia concedidas (Configurações → Apps → Sophia)
- [ ] Sophia reinstalado após mudanças
- [ ] Reiniciar o celular

### Debug - Ver Logs
```bash
adb logcat | grep "TermuxApiManager"
```

Procure por mensagens como:
```
D/TermuxApiManager: Termux instalado: true, Termux:API instalado: true
D/TermuxApiManager: Executando comando Termux: termux-battery-status
```

---

## 📁 Arquivos Modificados

1. **TermuxApiManager.kt**
   - ✅ Método `isTermuxApiAvailable()` - Usa PackageManager
   - ✅ Método `executeCommand()` - Usa Termux API Intent + UID
   - ✅ Método `executeViaTermuxExecutables()` - Novo, executa com UID correto
   - ✅ Método `getTermuxUid()` - Novo, obtém UID do Termux

2. **AndroidManifest.xml**
   - ✅ Adicionada `QUERY_ALL_PACKAGES`

3. **ChatViewModel.kt**
   - Sem mudanças (já estava correto)

---

## 🚀 Próximas Melhorias

- [ ] Cache de resultado de comandos
- [ ] Histórico de comandos Termux
- [ ] Atalhos rápidos
- [ ] Automação com múltiplos comandos

---

**Status**: ✅ Pronto para testar!

Se ainda tiver problemas, compartilhe o output de:
```bash
adb logcat | grep -i termux
```

