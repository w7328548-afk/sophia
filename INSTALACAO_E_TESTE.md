# 🚀 Instalação e Teste - Versão Corrigida

## 📋 Pré-requisitos

- ✅ Android Studio aberto
- ✅ Celular conectado via USB
- ✅ ADB funcionando
- ✅ Termux instalado no celular
- ✅ `pkg install termux-api` executado
- ✅ `termux-setup-storage` executado

---

## 🚀 Passo 1: Compile

### No Terminal
```powershell
cd C:\Users\will\AndroidStudioProjects\sophia
./gradlew clean assembleDebug
```

### Ou no Android Studio
```
Build → Build Bundles(s)/APK(s) → Build APK(s)
```

**Tempo**: ~2-5 minutos

---

## 📦 Passo 2: Instale

### Opção 1: Via Gradle (Recomendado)
```powershell
./gradlew installDebug
```

### Opção 2: Via ADB
```bash
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
```

### Opção 3: Via Android Studio
```
Run → Run 'app' (Shift + F10)
```

---

## 🧪 Passo 3: Prepare para Debug

### Abra 2 terminais ou abas

#### Terminal 1: Ver Logs
```bash
Alt + 6  (no Android Studio para abrir Logcat)
```

Ou no PowerShell:
```bash
adb logcat -s "TermuxApiManager:D" "*:S"
```

#### Terminal 2: Controle do app
```bash
adb shell
```

---

## 🎬 Passo 4: Teste

### No App (Sophia):

1. **Abra o app**
2. **Digite: "Onde estou?"**

### Esperado nos Logs:
```
D/TermuxApiManager: Termux instalado: true
D/TermuxApiManager: Termux:API instalado: true
D/TermuxApiManager: Executando: termux-location -p network
D/TermuxApiManager: Sucesso via [Intent/Su/Shell direto]
D/TermuxApiManager: Comando executado - Exit Code: 0
D/TermuxApiManager: Resultado getLocation - Success: true
```

### Esperado no App:
```
📍 Localização GPS

• Latitude: -23.5505
• Longitude: -46.6333
• [Link Google Maps]
```

---

## 📊 Teste Cada Comando

### 1. Localização
```
"Onde estou?"
```
Esperado: Coordenadas + link Google Maps

### 2. Bateria
```
"Como está a bateria?"
```
Esperado: % carga, status, temperatura

### 3. WiFi
```
"Qual WiFi estou conectado?"
```
Esperado: SSID, IP, sinal

### 4. Clipboard
```
"Meu clipboard?"
```
Esperado: Conteúdo da área de transferência

---

## 🔍 Debug - Ver Qual Método Funciona

### No Logcat, procure por:

```
✅ "Sucesso via Intent" 
   → Método 1 funcionou (mais rápido!)

✅ "Sucesso via Su"
   → Método 2 funcionou (com permissões root)

✅ "Sucesso via Shell direto"
   → Método 3 funcionou (fallback, sem root)
```

---

## ❌ Se Não Funcionar

### Verifique nos Logs:

```
E/TermuxApiManager: Intent não funcionou
E/TermuxApiManager: Su não disponível
E/TermuxApiManager: Shell direto não funcionou
W/TermuxApiManager: Nenhum método funcionou
```

### Próximas Ações:

1. **Verifique se Termux está instalado:**
   ```bash
   adb shell pm dump com.termux | grep versionName
   ```

2. **Verifique se termux-location funciona:**
   ```bash
   # No Termux do celular
   termux-location -p network
   ```

3. **Verifique permissões:**
   ```bash
   # No Termux
   termux-setup-storage
   ```

---

## ✅ Checklist Completo

- [ ] `./gradlew clean assembleDebug` executado com sucesso
- [ ] `./gradlew installDebug` instalou o app
- [ ] Abri o Logcat (Alt + 6)
- [ ] Testei "Onde estou?" no app
- [ ] Vi logs mostrando qual método funcionou
- [ ] Recebi resposta com localização (ou erro claro)
- [ ] Testei outro comando (bateria, WiFi)

---

## 🎯 Resultado Esperado

### ✅ Sucesso
```
Terminal: Sucesso via [método]
App: Mostra localização com link Google Maps
```

### ⚠️ Parcial Sucesso
```
Terminal: Exit Code: 0, Output vazio
App: "Não foi possível obter localização"
→ Termux instalado mas comando não retorna dados
```

### ❌ Erro
```
Terminal: Nenhum método funcionou
App: "Não foi possível obter localização"
→ Verifique instalação do Termux e permissões
```

---

## 💡 Dicas Finais

- **Use o Logcat do Android Studio** (Alt + 6) para debug em tempo real
- **Teste manualmente no Termux** antes de testar no app
- **Se houver erro**, compartilhe o output do Logcat

---

**Pronto! Agora compile e teste! 🚀**

