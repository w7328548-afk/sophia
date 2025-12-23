# Guia de Início Rápido - Sophia

## 🚀 Configuração em 5 Minutos

### Passo 1: Obter Chaves de API (Gratuitas)

#### Groq (Recomendado - Mais Rápido)
1. Acesse: https://console.groq.com/
2. Clique em "Sign Up" (pode usar conta Google/GitHub)
3. Vá em "API Keys" no menu lateral
4. Clique em "Create API Key"
5. Copie a chave (começa com `gsk_...`)

**Por que Groq?**
- ✅ Completamente gratuito
- ✅ Velocidade insana (respostas em < 1 segundo)
- ✅ Llama 3.3 70B (muito inteligente)
- ✅ Suporte a busca web integrada

#### Gemini (Alternativa - Multimodal)
1. Acesse: https://makersuite.google.com/app/apikey
2. Faça login com sua conta Google
3. Clique em "Create API Key"
4. Copie a chave (começa com `AIza...`)

**Por que Gemini?**
- ✅ Gratuito (60 requests/minuto)
- ✅ Excelente com imagens e PDFs
- ✅ Google Search integrado
- ✅ Contexto de até 128k tokens

#### Claude (Opcional - Pago)
1. Acesse: https://console.anthropic.com/
2. Crie uma conta
3. Adicione créditos ($5 mínimo)
4. Gere uma API key
5. Copie a chave (começa com `sk-ant-...`)

**Quando usar Claude?**
- 📝 Análise profunda de documentos
- 💻 Geração de código complexo
- 🧠 Raciocínio avançado
- ⚠️ Apenas 5-10% das suas interações

### Passo 2: Instalar o App

#### Opção A: Android Studio
```bash
# Clone o repositório
git clone https://github.com/seu-usuario/sophia.git
cd sophia

# Abra no Android Studio
# File > Open > Selecione a pasta sophia

# Aguarde o Gradle sync
# Clique em Run (▶️)
```

#### Opção B: APK Direto (em breve)
```bash
# Download do APK
# Instale no seu dispositivo Android
# Permita instalação de fontes desconhecidas
```

### Passo 3: Primeira Execução

1. **Tela de Boas-Vindas**
   - Deslize pelos 3 slides informativos
   - Entenda o que o Sophia pode fazer

2. **Configurar APIs**
   - Cole sua chave do Groq (obrigatório)
   - Cole sua chave do Gemini (opcional)
   - Cole sua chave do Claude (opcional)
   - Clique em "Começar"

3. **Pronto!** 🎉
   - Você está na tela de chat
   - Digite sua primeira pergunta
   - Veja a mágica acontecer

## 💬 Primeiras Perguntas para Testar

### Teste 1: Pergunta Simples (Groq)
```
Explique o que é inteligência artificial em 3 parágrafos
```
**Esperado**: Resposta rápida (< 2s) usando Groq

### Teste 2: Busca Web (Groq + Web Search)
```
Quais são as últimas notícias sobre IA hoje?
```
**Esperado**: Resposta com fontes citadas

### Teste 3: Análise de Imagem (Gemini)
```
[Anexe uma foto]
O que você vê nesta imagem?
```
**Esperado**: Descrição detalhada da imagem

### Teste 4: PDF (Gemini)
```
[Anexe um PDF]
Resuma este documento em tópicos
```
**Esperado**: Resumo estruturado do PDF

### Teste 5: Tarefa Complexa (Claude - se configurado)
```
Crie uma estratégia completa de marketing digital para um e-commerce de roupas sustentáveis, incluindo canais, orçamento e KPIs
```
**Esperado**: Resposta detalhada usando Claude

## ⚙️ Configurações Recomendadas

### Para Máxima Economia
```
✅ Modo Econômico: ATIVADO
✅ Modelo Padrão: Groq Llama 70B
✅ Pesquisa Web: ATIVADA
❌ Forçar Claude: DESATIVADO
```

### Para Máxima Qualidade (com custo)
```
❌ Modo Econômico: DESATIVADO
✅ Modelo Padrão: Claude Sonnet
✅ Pesquisa Web: ATIVADA
✅ Forçar Claude: ATIVADO (por conversa)
```

### Balanceado (Recomendado)
```
✅ Modo Econômico: ATIVADO
✅ Modelo Padrão: Groq Llama 70B
✅ Pesquisa Web: ATIVADA
✅ Claude: Apenas quando necessário (automático)
```

## 🎯 Casos de Uso Práticos

### 1. Estudante
```
Perguntas:
- "Explique a teoria da relatividade de Einstein"
- "Resuma este PDF de biologia" [anexar PDF]
- "Crie um mapa mental sobre a Segunda Guerra Mundial"

Configuração:
- Groq para perguntas rápidas
- Gemini para PDFs e imagens
- Claude para trabalhos complexos
```

### 2. Desenvolvedor
```
Perguntas:
- "Como implementar autenticação JWT em Node.js?"
- "Revise este código Python" [colar código]
- "Crie testes unitários para esta função"

Configuração:
- Groq para dúvidas rápidas
- Claude para code review e arquitetura
```

### 3. Profissional de Marketing
```
Perguntas:
- "Quais são as tendências de marketing digital em 2024?"
- "Analise este relatório de métricas" [anexar PDF]
- "Crie 10 ideias de posts para Instagram sobre sustentabilidade"

Configuração:
- Groq + Web Search para tendências
- Gemini para análise de documentos
- Claude para estratégias complexas
```

### 4. Uso Pessoal
```
Perguntas:
- "Receitas saudáveis com frango"
- "Planeje uma viagem de 7 dias para Portugal"
- "Como consertar uma torneira que pinga?"

Configuração:
- Groq para tudo (rápido e gratuito)
- Web Search ativada para informações atualizadas
```

## 🔧 Solução de Problemas

### Erro: "API Key inválida"
**Solução:**
1. Verifique se copiou a chave completa
2. Confirme que não há espaços extras
3. Teste a chave no console do provedor
4. Gere uma nova chave se necessário

### Erro: "Sem resposta"
**Solução:**
1. Verifique sua conexão com internet
2. Confirme que tem pelo menos uma API key configurada
3. Tente com outro modelo (Settings > Modelos)

### App muito lento
**Solução:**
1. Use Groq (é o mais rápido)
2. Desative Claude se não estiver usando
3. Limpe o histórico antigo (Settings > Dados)

### Respostas de baixa qualidade
**Solução:**
1. Seja mais específico na pergunta
2. Forneça contexto adicional
3. Use Claude para tarefas complexas
4. Ative "Forçar Claude" para a conversa

## 📊 Monitorando Custos

### Groq (Gratuito)
- Limite: 30 requests/minuto
- Custo: $0.00
- Monitoramento: console.groq.com

### Gemini (Gratuito)
- Limite: 60 requests/minuto
- Custo: $0.00
- Monitoramento: makersuite.google.com

### Claude (Pago)
- Custo: ~$0.003 por mensagem média
- 100 mensagens = ~$0.30
- 1000 mensagens = ~$3.00
- Monitoramento: console.anthropic.com

**Dica**: Com modo econômico, você pode ter milhares de conversas por mês gastando menos de $5!

## 🎓 Dicas Avançadas

### 1. Otimize suas Perguntas
```
❌ Ruim: "me fala sobre isso"
✅ Bom: "Explique os benefícios da meditação para a saúde mental, com base em estudos científicos"
```

### 2. Use Contexto
```
❌ Ruim: "E depois?"
✅ Bom: "Continuando o tópico sobre marketing digital, quais métricas devo acompanhar?"
```

### 3. Aproveite Anexos
```
✅ PDFs: Resumos, análises, extração de dados
✅ Imagens: Descrição, OCR, análise visual
✅ Documentos: Revisão, formatação, tradução
```

### 4. Organize Conversas
```
✅ Crie conversas separadas por tópico
✅ Use nomes descritivos
✅ Fixe conversas importantes
```

## 🆘 Suporte

- **Issues**: https://github.com/seu-usuario/sophia/issues
- **Discussões**: https://github.com/seu-usuario/sophia/discussions
- **Email**: seu-email@exemplo.com

## 🎉 Próximos Passos

1. ✅ Configure suas APIs
2. ✅ Faça suas primeiras perguntas
3. ✅ Explore os recursos de anexos
4. ✅ Ajuste as configurações ao seu gosto
5. ✅ Compartilhe feedback!

**Bem-vindo ao Sophia! 🚀**
