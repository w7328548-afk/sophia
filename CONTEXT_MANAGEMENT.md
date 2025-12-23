# Gerenciamento de Contexto no Sophia

## 🧠 Como Funciona o Contexto

O Sophia mantém **todo o histórico da conversa**, independente do modelo usado em cada mensagem. Isso permite:

- ✅ **Trocar de modelo** no meio da conversa sem perder contexto
- ✅ **Conversas longas** com milhares de tokens
- ✅ **Continuidade perfeita** entre diferentes IAs

## 📊 Limites de Contexto por Modelo

| Modelo | Janela de Contexto | Tokens Disponíveis para Input |
|--------|-------------------|-------------------------------|
| **Groq Llama 70B** | 8,000 tokens | ~6,400 tokens (80%) |
| **Gemini 2.5 Flash** | 1,048,576 tokens (1M) | ~838,860 tokens (80%) |
| **Claude Sonnet 4.5** | 200,000 tokens | ~160,000 tokens (80%) |
| **Claude Opus 4.5** | 200,000 tokens | ~160,000 tokens (80%) |

**Nota:** Reservamos 20% da janela para a resposta do modelo.

## 🔄 Sistema Inteligente de Truncamento

Quando o histórico ultrapassa o limite do modelo:

### 1. Tentativa de Enviar Tudo
```
Total: 150,000 tokens
Modelo: Claude Sonnet (limite 160,000)
✅ Envia todo o histórico!
```

### 2. Truncamento Inteligente
```
Total: 250,000 tokens  
Modelo: Claude Sonnet (limite 160,000)
⚠️ Não cabe tudo!

Ação: Mantém as mensagens mais RECENTES
- Remove mensagens antigas primeiro
- Garante pelo menos 10 mensagens recentes
- Preserva contexto relevante
```

### 3. Estimativa de Tokens
```
1 token ≈ 4 caracteres

Exemplo:
"Olá, como vai?" = 16 caracteres ≈ 4 tokens
```

## 💡 Exemplos Práticos

### Conversa Curta (Cabe em Qualquer Modelo)
```
[Usuário] Olá!
[Groq] Oi! Como posso ajudar?
[Usuário] Explique IA
[Groq] IA é inteligência artificial...
```
**Total:** ~100 tokens → ✅ Cabe em todos os modelos

### Conversa Média (Troca de Modelo)
```
[Usuário] Me ajude com Python
[Groq] Claro! Python é uma linguagem...
[Usuário] Agora crie um código complexo
[Claude] 🔄 Modelo mudou, MAS mantém contexto anterior!
         Aqui está o código baseado na discussão sobre Python...
```
**Total:** ~2,000 tokens → ✅ Contexto preservado!

### Conversa Longa (Gemini é Ideal)
```
[10 páginas de discussão técnica]
[Usuário] Resuma tudo que discutimos
[Gemini] ✅ Janela de 1M tokens! 
         Vou revisar toda a conversa...
```
**Total:** ~50,000 tokens → ✅ Gemini processa tudo!

### Conversa MUITO Longa (Truncamento)
```
[100 páginas de código e discussões]
Total: 300,000 tokens

[Usuário] Continue com Groq
[Groq] ⚠️ Limite: 6,400 tokens
       Sistema mantém:
       - Últimas 10 mensagens (~2,000 tokens)
       - Contexto mais relevante
       - Ainda funciona, mas sem histórico completo
```

## 🎯 Recomendações

### Para Conversas Longas
1. **Use Gemini 2.5 Flash** - 1M tokens, gratuito, perfeito para contexto gigante
2. **Evite Groq** - Apenas 8K tokens, melhor para conversas curtas

### Para Máxima Qualidade + Contexto
1. **Claude Sonnet 4.5** - 200K tokens é suficiente para a maioria das conversas

### Para Velocidade + Contexto Curto
1. **Groq Llama 70B** - Respostas instantâneas, ideal para perguntas rápidas

## 🔧 Configuração Manual

Nas **Configurações → Modo de Teste**, você pode forçar um modelo específico:

```
Cenário: Conversa de 50K tokens sobre programação

Opção A: Gemini 2.5 Flash
✅ Processa toda a conversa
✅ Mantém todo o contexto
✅ Gratuito

Opção B: Claude Sonnet 4.5  
✅ Processa toda a conversa
✅ Melhor qualidade de código
💰 Pago (~$1.50 para 50K tokens)

Opção C: Groq Llama 70B
⚠️ Trunca para últimas ~6K tokens
✅ Resposta instantânea
✅ Gratuito
```

## 📈 Métricas de Contexto

O sistema automaticamente:
- 📊 Conta tokens do histórico
- 🔄 Adapta ao limite do modelo
- 💾 Mantém tudo no banco de dados
- 🎯 Prioriza mensagens recentes

## 🚀 Resultado Final

**Sophia mantém TUDO armazenado localmente**, mas envia apenas o que cabe no modelo atual. Você pode:

1. ✅ Conversar por horas com Gemini (1M tokens)
2. ✅ Trocar para Claude no meio da conversa
3. ✅ Voltar para Groq depois
4. ✅ Todo o histórico está preservado!

**O contexto nunca é perdido, apenas adaptado ao modelo atual!** 🎉
