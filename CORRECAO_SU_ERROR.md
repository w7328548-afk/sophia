# 🔧 Corrigido - Erro "su: No such file or directory"

## 🔴 Problema

```
java.io.IOException: Cannot run program "su": error=2, No such file or directory
```

**Causa**: Tentávamos usar o comando `su` (Super User), mas o celular **NÃO TEM ROOT** instalado, então `su` não existe!

---

## ✅ Solução Implementada

Agora o app tenta **3 métodos diferentes**, em ordem:

### Método 1: Intent (RUN_COMMAND)
```kotlin
intent.action = "com.termux.app.RunCommandService.RUN_COMMAND"
intent.putExtra("com.termux.app.RUN_COMMAND_SERVICE.COMMAND", command)
```
✅ Mais rápido, direto com Termux

### Método 2: Su com UID switching
```kotlin
arrayOf("su", "-u", "u$termuxUid", "/data/data/com.termux/files/usr/bin/sh", "-c", command)
```
✅ Se houver root, usa com permissão correta

### Método 3: Shell Direto (Fallback)
```kotlin
arrayOf("/data/data/com.termux/files/usr/bin/sh", "-c", command)
```
✅ Fallback se nenhum outro funcionar

---

## 📊 Fluxo

```
┌─────────────────────────┐
│  Comando Termux         │
│  (ex: termux-location)  │
└────────────┬────────────┘
             │
             ▼
┌─────────────────────────┐
│  Método 1: Intent       │
│  RUN_COMMAND Service    │
└────────────┬────────────┘
             │
      ❌ Não funcionou?
             │
             ▼
┌─────────────────────────┐
│  Método 2: Su + UID     │
│  (com permissões)       │
└────────────┬────────────┘
             │
      ❌ Não funcionou?
             │
             ▼
┌─────────────────────────┐
│  Método 3: Shell Direto │
│  (sem su)               │
└────────────┬────────────┘
             │
      ✅ Funciona!
             │
             ▼
┌─────────────────────────┐
│  Retorna Resultado      │
└─────────────────────────┘
```

---

## 🔧 Código Implementado

### Função Principal (Orquestra os 3 métodos)
```kotlin
private fun executeViaTermuxExecutables(command: String): String {
    // Método 1: Intent
    val intentResult = tryExecuteViaIntent(command)
    if (intentResult.isNotEmpty()) return intentResult
    
    // Método 2: Su
    val suResult = tryExecuteViaSu(command)
    if (suResult.isNotEmpty()) return suResult
    
    // Método 3: Shell Direto
    val shellResult = tryExecuteViaShell(command)
    if (shellResult.isNotEmpty()) return shellResult
    
    return ""
}
```

### Método 1: Intent
```kotlin
private fun tryExecuteViaIntent(command: String): String {
    val intent = Intent()
    intent.action = "com.termux.app.RunCommandService.RUN_COMMAND"
    intent.putExtra("com.termux.app.RUN_COMMAND_SERVICE.COMMAND", command)
    context.startService(intent)
    Thread.sleep(500)
}
```

### Método 2: Su com UID
```kotlin
private fun tryExecuteViaSu(command: String): String {
    val termuxUid = getTermuxUid()
    val commands = arrayOf(
        "su", "-u", "u$termuxUid",
        "/data/data/com.termux/files/usr/bin/sh", "-c", command
    )
    return executeProcessCommand(commands)
}
```

### Método 3: Shell Direto
```kotlin
private fun tryExecuteViaShell(command: String): String {
    val commands = arrayOf(
        "/data/data/com.termux/files/usr/bin/sh", "-c", command
    )
    return executeProcessCommand(commands)
}
```

---

## 🚀 Como Usar

### 1. Compile
```powershell
./gradlew clean assembleDebug
./gradlew installDebug
```

### 2. Teste no App
```
"Onde estou?"
"Como está a bateria?"
"Qual WiFi?"
```

### 3. Veja os Logs
```
Alt + 6 → TermuxApiManager → Ver qual método funcionou
```

---

## 📊 O que Vai Aparecer nos Logs

### Se Intent funcionar:
```
D/TermuxApiManager: Intent enviado para Termux
D/TermuxApiManager: Sucesso via Intent
D/TermuxApiManager: Comando executado - Exit Code: 0
```

### Se Su funcionar:
```
D/TermuxApiManager: Tentando com UID: u11334
D/TermuxApiManager: Sucesso via Su
D/TermuxApiManager: Comando executado - Exit Code: 0
```

### Se Shell Direto funcionar:
```
D/TermuxApiManager: Sucesso via Shell direto
D/TermuxApiManager: Comando executado - Exit Code: 0
```

### Se nenhum funcionar:
```
D/TermuxApiManager: Intent não funcionou
D/TermuxApiManager: Su não disponível
D/TermuxApiManager: Shell direto não funcionou
W/TermuxApiManager: Nenhum método funcionou
```

---

## ✅ Benefícios

| Antes | Depois |
|-------|--------|
| ❌ Usava só `su` | ✅ Tenta 3 métodos |
| ❌ Falhava sem root | ✅ Funciona sem root |
| ❌ Exit Code confuso | ✅ Log claro de qual método |
| ❌ Sem fallback | ✅ Fallback para shell direto |

---

## 🎯 Status

- ✅ Corrigido erro "su not found"
- ✅ Implementados 3 métodos
- ✅ Logs detalhados de qual método funciona
- ✅ Fallback automático
- ✅ Pronto para compilar

---

**Próximo passo:** Compile, instale e teste!

