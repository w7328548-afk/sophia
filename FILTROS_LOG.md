# 🔍 Filtros de Log - Termux API Debug

## 📱 Opção 1: Apenas Logs do TermuxApiManager

```bash
adb logcat | findstr "TermuxApiManager"
```

**Mostra:**
- Detecção de Termux
- Execução de comandos
- Erros de execução
- Exit codes
- Output dos comandos

---

## 📱 Opção 2: Apenas Erros

```bash
adb logcat | findstr /R "E/TermuxApiManager"
```

**Mostra:** Apenas mensagens de ERRO (E/)

---

## 📱 Opção 3: Apenas Warnings

```bash
adb logcat | findstr /R "W/TermuxApiManager"
```

**Mostra:** Apenas avisos (W/)

---

## 📱 Opção 4: Apenas Debug

```bash
adb logcat | findstr /R "D/TermuxApiManager"
```

**Mostra:** Apenas mensagens de debug (D/)

---

## 📱 Opção 5: Detalhado com Timestamp

```bash
adb logcat -v threadtime | findstr "TermuxApiManager"
```

**Mostra:** Com timestamp e thread ID

---

## 📱 Opção 6: Salvar em Arquivo

```bash
adb logcat | findstr "TermuxApiManager" > logs.txt
# Aguarde alguns segundos, depois Ctrl+C

# Para ler o arquivo
type logs.txt
```

---

## 📱 Opção 7: Combinado - Locação + Bateria

```bash
adb logcat | findstr /R "getLocation|getBatteryStatus|TermuxApiManager"
```

---

## 📱 Opção 8: Exluir Ruído (Apenas Relevante)

```bash
adb logcat | findstr /V "Choreographer" | findstr "TermuxApiManager"
```

---

## 🎯 Filtro Recomendado para Debug

```bash
# Limpar log anterior
adb logcat -c

# Ver apenas TermuxApiManager em tempo real
adb logcat -s "TermuxApiManager:D" "*:S"
```

**Explicação:**
- `-s "TermuxApiManager:D"` = Mostrar TermuxApiManager em nível Debug
- `"*:S"` = Silenciar todos os outros

---

## 🎯 Para Localização Específica

```bash
# Limpar
adb logcat -c

# Testar no app: "Onde estou?"

# Ver logs
adb logcat -s "TermuxApiManager:D" "*:S" | findstr "getLocation"
```

---

## 📊 Formato de Log Esperado

Quando tudo funciona:

```
D/TermuxApiManager: Termux instalado: true, Termux:API instalado: true
D/TermuxApiManager: Executando: termux-location -p network
D/TermuxApiManager: Executando com UID: u10090, Comando: termux-location -p network
D/TermuxApiManager: Comando 'termux-location -p network' - Exit Code: 0, Output: {"latitude":-23.5505,"longitude":-46.6333}
D/TermuxApiManager: Resultado getLocation - Success: true, Output: {"latitude":-23.5505,"longitude":-46.6333}
```

---

## 🐛 Formato de Erro Esperado

Se der erro:

```
W/TermuxApiManager: Stderr: command not found
E/TermuxApiManager: Erro ao executar via Termux executáveis: termux-location -p network
D/TermuxApiManager: Comando 'termux-location -p network' - Exit Code: 127, Output: 
```

---

## 💡 Dicas

### Ver logs em tempo real enquanto testa:
1. Abra 2 terminais
2. Terminal 1: `adb logcat -s "TermuxApiManager:D" "*:S"`
3. Terminal 2: `adb shell` (para controlar o celular se necessário)

### Congelar log em um momento específico:
```bash
adb logcat > snapshot.txt &
# [teste o app]
# Ctrl+C no terminal
type snapshot.txt
```

### Procurar por erro específico:
```bash
adb logcat | findstr "Exit Code: 1"
```

---

## 🎯 Qual Usar?

| Situação | Comando |
|----------|---------|
| Ver tudo do TermuxApiManager | `adb logcat \| findstr "TermuxApiManager"` |
| Apenas erros | `adb logcat -s "TermuxApiManager:E" "*:S"` |
| Apenas debug | `adb logcat -s "TermuxApiManager:D" "*:S"` |
| Localização específica | `adb logcat -s "TermuxApiManager:D" "*:S" \| findstr "getLocation"` |
| Com timestamp | `adb logcat -v threadtime \| findstr "TermuxApiManager"` |
| Salvar tudo | `adb logcat > all_logs.txt` |

---

## 🚀 Quick Start

```bash
# 1. Limpar logs antigos
adb logcat -c

# 2. Ver apenas TermuxApiManager
adb logcat -s "TermuxApiManager:D" "*:S"

# 3. Em outro terminal, abra o app e teste:
# "Onde estou?"

# 4. Veja os logs aparecendo em tempo real!
```

---

**Dica:** Use `adb logcat -s "TermuxApiManager:D" "*:S"` para melhor visibilidade durante debug!

