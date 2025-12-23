# Gerenciamento de Conversas no Sophia

## 🔄 Sistema Reorganizado

O sistema de conversas foi completamente reorganizado para um comportamento mais intuitivo e previsível.

## ✅ Comportamento Atual

### 1. **Inicialização do App**
```
Cenário: Abrir o app pela primeira vez
✅ Não cria conversa automaticamente
✅ Tela limpa, pronta para nova conversa
✅ Primeira mensagem cria a conversa
```

### 2. **Criar Nova Conversa**
```
Trigger: Enviar primeira mensagem

Ação:
1. Cria conversa com título da mensagem
2. Título = primeiros 30 caracteres da mensagem
3. Se mensagem < 30 chars, usa texto completo
4. Atualiza automaticamente
```

**Exemplo:**
```
Mensagem: "Como fazer deploy no Kubernetes?"
Título: "Como fazer deploy no Kuberne..."
```

### 3. **Apagar Conversa**
```
Cenário: Usuário apaga uma conversa

Ação:
1. ✅ Limpa mensagens da conversa
2. ✅ Remove conversa do banco
3. ✅ Limpa estado atual se era a conversa ativa
4. ✅ Seleciona conversa mais recente (se houver)
5. ✅ Deixa tela limpa (se não houver mais conversas)
```

**Fluxo Detalhado:**
```
Estado Antes:
- Conversas: [A, B, C]
- Conversa Atual: B

Usuário apaga: B

Sistema:
1. Detecta que B é a conversa atual
2. Limpa estado (currentConversationId = null)
3. Apaga mensagens de B
4. Apaga conversa B
5. Lista conversas restantes: [A, C]
6. Seleciona conversa mais recente (por timestamp)
7. Carrega mensagens da conversa selecionada

Estado Depois:
- Conversas: [A, C]
- Conversa Atual: C (ou A, dependendo de qual é mais recente)
```

### 4. **Apagar Última Conversa**
```
Cenário: Usuário apaga a única conversa restante

Estado Antes:
- Conversas: [A]
- Conversa Atual: A

Usuário apaga: A

Sistema:
1. Limpa estado
2. Apaga conversa A
3. Lista vazia: []
4. Deixa tela limpa
5. Aguarda nova mensagem

Estado Depois:
- Conversas: []
- Conversa Atual: null
- Mensagens: []
- ✅ Tela limpa, pronta para começar
```

### 5. **Seleção Automática de Conversa**
```
Quando o sistema precisa selecionar uma conversa automaticamente:

Prioridade:
1. 🏆 Conversa mais RECENTE (maior timestamp)
2. 📌 Conversas fixadas aparecem no topo
3. 🆕 Última conversa modificada

Nunca:
❌ Não volta para conversa apagada
❌ Não recria conversa automaticamente
❌ Não seleciona conversa aleatória
```

## 🎯 Casos de Uso

### Caso 1: Novo Usuário
```
1. Abre app → Tela limpa ✅
2. Envia "Olá" → Cria conversa "Olá" ✅
3. Conversa → Resposta do assistente ✅
```

### Caso 2: Limpar Histórico
```
1. Tem 5 conversas antigas
2. Apaga todas uma por uma
3. Após apagar a última → Tela limpa ✅
4. Envia nova mensagem → Nova conversa ✅
```

### Caso 3: Trocar de Conversa
```
1. Tem conversas: [A, B, C]
2. Está em B
3. Apaga B
4. Sistema automaticamente vai para C (mais recente) ✅
5. Carrega mensagens de C ✅
```

### Caso 4: Gerenciar Múltiplas Conversas
```
1. Conversa A (há 2 dias)
2. Conversa B (há 1 dia)
3. Conversa C (hoje)

Ordem no histórico:
1. C (mais recente) ← Selecionada por padrão
2. B
3. A

Se apagar C:
→ Sistema seleciona B automaticamente
```

## 🔧 Funções Principais

### `loadConversations()`
```kotlin
Propósito: Carrega lista de conversas e mantém estado sincronizado

Comportamento:
- Observa mudanças no banco (Flow)
- Verifica se conversa atual ainda existe
- Seleciona conversa mais recente se atual foi apagada
- Não cria conversa automaticamente
```

### `sendMessage(content)`
```kotlin
Propósito: Envia mensagem e cria conversa se necessário

Comportamento:
- Se não há conversa atual → cria nova com título da mensagem
- Adiciona mensagem à conversa
- Atualiza timestamp da conversa
- Processa resposta da IA
```

### `deleteConversation(id)`
```kotlin
Propósito: Apaga conversa e gerencia estado

Comportamento:
1. Se é conversa atual → limpa estado
2. Apaga mensagens da conversa
3. Apaga conversa
4. Se ainda há conversas → seleciona mais recente
5. Se não há mais conversas → deixa estado limpo
```

### `selectConversation(id)`
```kotlin
Propósito: Seleciona uma conversa específica

Comportamento:
- Define currentConversationId
- Carrega mensagens da conversa
- Atualiza UI
```

## 🎨 UI/UX Melhorias

### Estados da Tela

**Estado 1: Sem Conversas**
```
┌─────────────────────────────┐
│  Sophia                  ⚙️  │
├─────────────────────────────┤
│                             │
│                             │
│    Tela limpa               │
│    Pronta para começar      │
│                             │
│                             │
├─────────────────────────────┤
│ [Digite sua mensagem...]    │
└─────────────────────────────┘
```

**Estado 2: Com Conversas**
```
┌─────────────────────────────┐
│  Sophia                  ⚙️  │
├─────────────────────────────┤
│ [User] Olá!                 │
│ [Sophia] Oi! Como posso...  │
│ [User] Explique IA          │
│ [Sophia] IA é...            │
│                             │
├─────────────────────────────┤
│ [Digite sua mensagem...]    │
└─────────────────────────────┘
```

## 📊 Fluxo Completo

```
Abrir App
   ↓
[Tem conversas?]
   ↓           ↓
  Sim         Não
   ↓           ↓
Seleciona   Tela limpa
mais recente    ↓
   ↓         Aguarda
Carrega      mensagem
mensagens       ↓
   ↓         Cria nova
Exibe chat  conversa
   ↓           ↓
[Usuário age]
   ↓
[Envia mensagem] → Adiciona à conversa atual
   ↓
[Apaga conversa] → Vai para mais recente ou tela limpa
   ↓
[Seleciona conversa] → Carrega mensagens
```

## ✅ Garantias

1. ✅ **Nunca volta para conversa apagada**
2. ✅ **Estado sempre sincronizado** com banco de dados
3. ✅ **Seleção automática inteligente** (mais recente)
4. ✅ **Criação de conversa sob demanda** (não automática)
5. ✅ **Títulos automáticos** baseados na primeira mensagem
6. ✅ **Limpeza correta** ao apagar conversas
7. ✅ **Flow reativo** para atualizações em tempo real

## 🚀 Resultado

O sistema agora é:
- **Previsível**: Sempre seleciona a conversa mais recente
- **Limpo**: Não cria conversas desnecessárias
- **Intuitivo**: Comportamento natural e esperado
- **Robusto**: Gerencia corretamente todos os casos extremos
