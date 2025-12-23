# 🚀 Filtros de Log no Android Studio

## ✅ Jeito Fácil - Logcat Nativo do Android Studio

### Passo 1: Abrir Logcat
```
View → Tool Windows → Logcat
```
Ou: `Alt + 6`

### Passo 2: Usar o Filtro Integrado

No topo do Logcat, tem uma caixa de texto onde diz "Search Logcat"

**Digite:**
```
TermuxApiManager
```

✅ Pronto! Vê apenas logs do TermuxApiManager!

---

## 🎯 Filtros Mais Específicos

### Apenas DEBUG
```
D TermuxApiManager
```

### Apenas ERROS
```
E TermuxApiManager
```

### Apenas WARNINGS
```
W TermuxApiManager
```

### Localização
```
TermuxApiManager.*location
```

### Bateria
```
TermuxApiManager.*battery
```

### WiFi
```
TermuxApiManager.*wifi
```

---

## 🔧 Configurações do Logcat

### 1. **Log Level**
Na barra do Logcat, tem um dropdown que diz "Show only selected applications"

Mude para filtrar:
- **Verbose** - Ver TUDO
- **Debug** - Ver Debug e acima
- **Info** - Ver Info e acima (menos ruído)
- **Warning** - Apenas warnings e erros
- **Error** - Apenas erros

### 2. **Parar Scroll Automático**
Clique no botão de pause ⏸️ para congelar os logs

### 3. **Limpar Logs**
Clique no botão de lixeira 🗑️

---

## 🎬 Passo a Passo Completo

### 1. Abra o Logcat
```
Alt + 6
```

### 2. Clique em "Edit Filter Configuration"
(Ícone de funil ao lado da caixa de busca)

### 3. Crie um filtro:
- **Name:** TermuxApiManager
- **by Application Name:** (deixe vazio)
- **by Log Tag:** TermuxApiManager
- **by Log Message:** (deixe vazio)

### 4. Clique Save

### 5. Selecione o filtro
Agora tem um dropdown com "TermuxApiManager"

---

## 💡 Dicas de Uso

### Teste com Localização:
1. Abra Logcat com filtro "TermuxApiManager"
2. Teste no app: "Onde estou?"
3. Veja os logs aparecerem em tempo real!

### Procurar por Palavra-chave:
Na caixa de busca do Logcat:
```
TermuxApiManager latitude
```

### Ver Stack Trace Completo:
Clique duplo na linha de erro para expandir

### Salvar Logs:
Clique no ícone de disco 💾 para exportar

---

## 🚀 Filter Rápido (Recomendado)

Na caixa "Search Logcat" digite:

```
TermuxApiManager
```

E depois escolha no dropdown à esquerda:
- **Verbose** (ver tudo)
- **Debug** (menos ruído)
- **Error** (apenas erros)

---

## 📊 O que Procurar

### ✅ Sucesso
```
D/TermuxApiManager: Comando 'termux-location -p network' - Exit Code: 0
```

### ❌ Erro
```
E/TermuxApiManager: Erro ao obter localização
W/TermuxApiManager: Stderr: command not found
```

---

## 🎨 Colorização

Android Studio colore automaticamente:
- 🔴 **Vermelho** = Erros (E/)
- 🟠 **Laranja** = Warnings (W/)
- ⚪ **Branco** = Info (I/)
- ⚪ **Cinza** = Debug (D/)
- ⚪ **Cinza claro** = Verbose (V/)

---

## ⌨️ Atalhos Úteis

| Atalho | Função |
|--------|--------|
| `Ctrl + F` | Buscar no Logcat |
| `Ctrl + Shift + F` | Busca avançada |
| `Ctrl + L` | Limpar logs |
| ⏸️ | Pausar/Resumir scroll |
| 🗑️ | Limpar |
| 💾 | Exportar logs |

---

**Pronto! Agora você tem logs filtrados direto no Android Studio! 🎉**

