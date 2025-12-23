# 🔍 DEBUG - Qual funcionalidade não está funcionando?

## Por favor, teste cada item e me diga qual NÃO funciona:

### 1️⃣ ANEXOS NO HISTÓRICO
- [ ] Anexei uma imagem
- [ ] Enviei a mensagem
- [ ] A mensagem apareceu no histórico
- [ ] **PROBLEMA:** A seção "Anexos:" NÃO aparece abaixo do texto

**Se este é o problema:** A mensagem está sendo salva com os anexos no banco de dados?

---

### 2️⃣ LONG PRESS (SEGURAR MENSAGEM)
- [ ] Segurei uma mensagem por 2 segundos
- [ ] **PROBLEMA:** O menu dropdown NÃO aparece

**Se este é o problema:** Você está segurando por tempo suficiente? Tente segurar por 3 segundos.

---

### 3️⃣ COPIAR MENSAGEM
- [ ] Long press funcionou e menu abriu
- [ ] Cliquei em "Copiar"
- [ ] **PROBLEMA:** Não aparece toast "✓ Copiado!" OU texto não foi copiado

**Se este é o problema:** Verifique se pode colar em outro app.

---

### 4️⃣ COMPARTILHAR MENSAGEM
- [ ] Long press funcionou e menu abriu
- [ ] Cliquei em "Compartilhar"
- [ ] **PROBLEMA:** Dialog de compartilhamento NÃO abre

---

### 5️⃣ IMAGEM EM TELA CHEIA
- [ ] Anexos aparecem no histórico
- [ ] Vejo a mini imagem (60x60)
- [ ] Cliquei na imagem
- [ ] **PROBLEMA:** Imagem em tela cheia NÃO abre

**Se este é o problema:** A imagem tem um ícone de lupa no canto?

---

### 6️⃣ REGENERAR RESPOSTA
- [ ] Long press em mensagem da IA
- [ ] Menu abriu
- [ ] **PROBLEMA:** Opção "Regenerar" NÃO aparece no menu

**Nota:** Regenerar só aparece em:
- Mensagens da IA (não do usuário)
- Mensagens completas (não em "Processando...")

---

### 7️⃣ MARKDOWN (NEGRITO/ITÁLICO)
- [ ] Enviei mensagem com `**teste**`
- [ ] IA respondeu
- [ ] **PROBLEMA:** Texto NÃO aparece em negrito

**Teste:** Envie exatamente: `Teste **negrito** e *itálico* e código`

---

## 📋 RESPONDA AQUI:

**Qual(is) funcionalidade(s) NÃO está(ão) funcionando?**

Exemplo de resposta:
- ❌ Item 1: Anexos não aparecem no histórico
- ✅ Item 2: Long press funciona
- ✅ Item 3: Copiar funciona
- etc...

---

## 🔧 TESTE RÁPIDO DE COMPILAÇÃO

Execute este comando para garantir que está tudo compilado:

```bash
cd C:/Users/will/AndroidStudioProjects/sophia
./gradlew clean assembleDebug --stacktrace
```

Se houver erro, copie e cole aqui.

---

## 📱 INFORMAÇÕES DO DISPOSITIVO

- Está testando em: [ ] Emulador [ ] Dispositivo físico
- Versão do Android: _______
- Já reinstalou o app após as mudanças? [ ] Sim [ ] Não

---

## 🎯 TESTE ESPECÍFICO: ANEXOS

Execute este teste específico:

1. Abra o app
2. Anexe UMA imagem
3. Digite: "Teste de anexo"
4. Envie
5. Olhe a mensagem no histórico

**O que você vê?**
- [ ] Só o texto "Teste de anexo"
- [ ] Texto + linha divisória + "Anexos:"
- [ ] Texto + "Anexos:" + mini imagem

Se vê só o texto, o problema é que os anexos não estão sendo salvos com a mensagem.

---

## 🎯 TESTE ESPECÍFICO: LONG PRESS

1. Abra o app
2. Vá para qualquer mensagem antiga
3. Pressione e SEGURE por 3 segundos
4. Conte: "1 mississippi, 2 mississippi, 3 mississippi"

**O que acontece?**
- [ ] Nada
- [ ] Menu aparece
- [ ] App trava

---

## 🎯 TESTE ESPECÍFICO: MARKDOWN

1. Envie esta mensagem exata: `**negrito**`
2. Espere resposta da IA
3. Na resposta da IA, procure por texto em negrito

**Você vê texto em negrito na resposta da IA?**
- [ ] Sim
- [ ] Não, tudo normal
- [ ] Não testei ainda

---

Me diga os resultados e posso adicionar logs de debug específicos! 🔍
