# 🚀 Começando com Sophia

## O Que é Sophia?

**Sophia** é um assistente de IA inteligente para Android que combina múltiplos modelos de IA (Groq, Gemini, Claude) de forma econômica e eficiente. Ele seleciona automaticamente o melhor modelo para cada tarefa, priorizando velocidade e economia.

## ⚡ Início Rápido (5 minutos)

### 1️⃣ Obter API Keys (Gratuitas)

#### Groq (Obrigatório - Gratuito)
```
1. Acesse: https://console.groq.com/
2. Crie conta (pode usar Google/GitHub)
3. Vá em "API Keys" → "Create API Key"
4. Copie a chave (começa com gsk_...)
```

#### Gemini (Recomendado - Gratuito)
```
1. Acesse: https://makersuite.google.com/app/apikey
2. Login com conta Google
3. "Create API Key"
4. Copie a chave (começa com AIza...)
```

### 2️⃣ Configurar o Projeto

```bash
# 1. Abrir no Android Studio
cd C:/Users/will/AndroidStudioProjects/sophia
# Abrir no Android Studio

# 2. Editar build.gradle.kts (raiz do projeto)
# Adicionar os plugins KSP e Serialization:
```

**Edite `build.gradle.kts` na raiz**:
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
```

```bash
# 3. Sync Gradle
# File > Sync Project with Gradle Files

# 4. Build
# Build > Make Project

# 5. Run
# Conectar dispositivo Android ou iniciar emulador
# Clicar em Run (▶️)
```

### 3️⃣ Primeira Execução

1. **Onboarding**: Deslize pelos slides informativos
2. **Configure APIs**: Cole suas chaves de API
3. **Começar**: Clique em "Começar"
4. **Primeira pergunta**: Digite algo como "Explique o que é IA"

## 🎯 Principais Recursos

### ✅ Já Implementado

- ✅ **Sistema híbrido de modelos** (Groq, Gemini, Claude)
- ✅ **Seleção inteligente automática** baseada em complexidade
- ✅ **Pesquisa web em tempo real**
- ✅ **Suporte a PDFs e imagens**
- ✅ **Material You theming**
- ✅ **Modo econômico** (90-95% gratuito)
- ✅ **Histórico de conversas** com Room Database
- ✅ **Onboarding completo**
- ✅ **Configurações avançadas**

### 🔄 Em Desenvolvimento

- [ ] Seletor de arquivos completo
- [ ] Integração com câmera
- [ ] Gravação de áudio
- [ ] Lista de conversas
- [ ] Exportação de dados
- [ ] Modo voz

## 📁 Estrutura do Projeto

```
sophia/
├── app/src/main/java/com/sophia/ia/
│   ├── data/           # Room DB, DataStore, APIs
│   ├── domain/         # Lógica de negócio
│   ├── presentation/   # UI com Compose
│   └── ui/theme/       # Material You
├── README.md           # Visão geral
├── ARCHITECTURE.md     # Detalhes técnicos
├── QUICKSTART.md       # Guia rápido
├── TROUBLESHOOTING.md  # Solução de problemas
└── PROJECT_SUMMARY.md  # Resumo completo
```

## 🎨 Como Funciona

### Fluxo de uma Mensagem

```
1. Usuário digita mensagem
   ↓
2. ChatViewModel processa
   ↓
3. ModelSelector analisa complexidade
   ↓
4. Seleciona modelo ideal:
   - Simples → Groq (gratuito, rápido)
   - Com imagem → Gemini (gratuito, multimodal)
   - Complexa → Claude (pago, inteligente)
   ↓
5. AIRepository envia para API
   ↓
6. Resposta salva no Room
   ↓
7. UI atualiza automaticamente
```

### Seleção Inteligente de Modelos

O `ModelSelector` analisa:
- **Tamanho da mensagem**: Mensagens longas podem precisar de mais poder
- **Palavras-chave**: "analise profundamente", "crie um plano", etc.
- **Anexos**: PDFs grandes → Gemini Pro, Imagens → Groq
- **Busca web**: Detecta perguntas sobre notícias, preços, etc.
- **Configurações**: Respeita modo econômico e preferências

**Resultado**: 90-95% das mensagens usam modelos gratuitos!

## 💡 Exemplos de Uso

### Pergunta Simples (Groq - Gratuito)
```
"Qual a capital da França?"
→ Resposta em < 1 segundo
→ Custo: $0.00
```

### Busca Web (Groq + Web Search - Gratuito)
```
"Últimas notícias sobre IA hoje"
→ Resposta com fontes citadas
→ Custo: $0.00
```

### Análise de PDF (Gemini - Gratuito)
```
[Anexar PDF de 20 páginas]
"Resuma este documento"
→ Resumo estruturado
→ Custo: $0.00
```

### Tarefa Complexa (Claude - Pago)
```
"Crie uma estratégia completa de marketing digital"
→ Resposta detalhada e estruturada
→ Custo: ~$0.03
```

## ⚙️ Configurações Recomendadas

### Para Estudantes (Máxima Economia)
```
✅ Modo Econômico: ATIVADO
✅ Modelo Padrão: Groq Llama 70B
✅ Pesquisa Web: ATIVADA
❌ Claude: Apenas automático
```
**Custo mensal**: ~$0-2 (apenas Claude quando necessário)

### Para Profissionais (Balanceado)
```
✅ Modo Econômico: ATIVADO
✅ Modelo Padrão: Groq Llama 70B
✅ Pesquisa Web: ATIVADA
✅ Claude: Automático + manual quando necessário
```
**Custo mensal**: ~$3-10

### Para Máxima Qualidade
```
❌ Modo Econômico: DESATIVADO
✅ Modelo Padrão: Claude Sonnet
✅ Forçar Claude: ATIVADO
```
**Custo mensal**: ~$30-100

## 🐛 Problemas Comuns

### "Gradle sync failed"
```bash
# Solução:
1. File > Invalidate Caches / Restart
2. Sync novamente
```

### "API Key inválida"
```bash
# Solução:
1. Verifique se copiou a chave completa
2. Teste no console do provedor
3. Gere nova chave se necessário
```

### "App não compila"
```bash
# Solução:
1. Adicione plugins no build.gradle.kts (raiz)
2. Sync Gradle
3. Clean + Rebuild Project
```

Veja **TROUBLESHOOTING.md** para mais detalhes.

## 📚 Documentação Completa

- **README.md**: Visão geral e features
- **ARCHITECTURE.md**: Arquitetura detalhada
- **QUICKSTART.md**: Tutorial passo a passo
- **TROUBLESHOOTING.md**: Solução de problemas
- **PROJECT_SUMMARY.md**: Resumo do que foi implementado

## 🎓 Próximos Passos

1. ✅ **Configure o projeto** (adicione plugins)
2. ✅ **Sync e Build**
3. ✅ **Execute no dispositivo**
4. ✅ **Configure suas API keys**
5. ✅ **Faça sua primeira pergunta**
6. 🚀 **Explore os recursos**
7. 🎨 **Personalize as configurações**
8. 💬 **Compartilhe feedback**

## 🤝 Contribuindo

Quer contribuir? Ótimo!

1. Fork o projeto
2. Crie uma branch (`git checkout -b feature/MinhaFeature`)
3. Commit suas mudanças (`git commit -m 'Add MinhaFeature'`)
4. Push para a branch (`git push origin feature/MinhaFeature`)
5. Abra um Pull Request

## 📞 Suporte

- **Issues**: https://github.com/seu-usuario/sophia/issues
- **Discussões**: https://github.com/seu-usuario/sophia/discussions
- **Email**: seu-email@exemplo.com

## 🎉 Bem-vindo!

Você está pronto para começar a usar o **Sophia**!

**Dica**: Comece com perguntas simples para testar, depois explore recursos avançados como anexos e busca web.

---

**Desenvolvido com ❤️ para a comunidade Android**

*Última atualização: 2024*
