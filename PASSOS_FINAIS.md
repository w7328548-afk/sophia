# 🚀 Passos Finais - Compilar e Testar

## 1️⃣ Compilar o APK

```powershell
cd C:\Users\will\AndroidStudioProjects\sophia
./gradlew clean assembleDebug
```

**Tempo estimado**: 2-5 minutos

**Esperado ao final**:
```
BUILD SUCCESSFUL in Xs
:app:assembleDebug
```

---

## 2️⃣ Instalar no Celular

```powershell
./gradlew installDebug
```

Ou manualmente:
```powershell
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
```

---

## 3️⃣ Verificar no Celular

### Passo 1: Ter Termux Instalado
```bash
# No Termux do celular
pkg install termux-api
termux-setup-storage
```

### Passo 2: Abrir Sophia

### Passo 3: Ir em Configurações ⚙️

### Passo 4: Buscar "🦸 Super Poderes Termux"

### Passo 5: Clicar em "Verificar"

**Esperado:**
```
✅ Termux API disponível e funcionando!
```

---

## 4️⃣ Testar Comandos

### Teste 1: Localização
```
Digite: "Onde estou?"
Esperado: Latitude, Longitude e Link Google Maps
```

### Teste 2: Bateria  
```
Digite: "Como está a bateria?"
Esperado: % de carga, status, temperatura
```

### Teste 3: WiFi
```
Digite: "Qual WiFi estou conectado?"
Esperado: SSID, IP, Sinal
```

### Teste 4: Clipboard
```
Digite: "Qual é meu clipboard?"
Esperado: Conteúdo da área de transferência
```

---

## 5️⃣ Se der Erro - Debug

### Ver Logs em Tempo Real
```bash
adb logcat | findstr "TermuxApiManager"
```

### Reiniciar Tudo
```bash
adb shell am force-stop com.sophia.ia
./gradlew installDebug
```

### Limpar Cache
```bash
adb shell pm clear com.sophia.ia
./gradlew installDebug
```

---

## ✅ Checklist Final

- [ ] Termux instalado via F-Droid/GitHub
- [ ] `pkg install termux-api` executado
- [ ] Sophia compilado com `./gradlew clean assembleDebug`
- [ ] APK instalado com `./gradlew installDebug`
- [ ] App aberto
- [ ] Permissões concedidas
- [ ] Verificação de Termux API mostrou ✅
- [ ] Pelo menos 1 comando testado com sucesso

---

## 🎉 Pronto!

Quando tudo funcionar, você terá acesso a:
- 📍 GPS e Localização
- 🔋 Status da Bateria
- 📶 Informações WiFi
- 📋 Clipboard
- 🎤 Text-to-Speech
- 📱 SMS e Contatos
- 💡 Lanterna
- 📸 Câmera
- ...e muito mais!

---

**Sucesso! 🚀**

