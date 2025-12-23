# 🦸 Super Poderes Termux API - Sophia

## 📋 Visão Geral

O Sophia agora possui **super poderes** através da integração com Termux API! Isso permite que o assistente acesse recursos avançados do sistema Android, tornando-o muito mais poderoso e útil.

## 🚀 Como Ativar os Super Poderes

### Pré-requisitos

1. **Instalar Termux**
   - Baixe do [F-Droid](https://f-droid.org/packages/com.termux/) ou [GitHub](https://github.com/termux/termux-app/releases)
   - ⚠️ **NÃO** use a versão da Google Play Store (está desatualizada)

2. **Instalar Termux:API**
   - Baixe do [F-Droid](https://f-droid.org/packages/com.termux.api/) ou [GitHub](https://github.com/termux/termux-api/releases)
   - Instale o pacote API dentro do Termux:
     ```bash
     pkg install termux-api
     ```

3. **Conceder Permissões**
   - Abra as configurações do Android
   - Vá em Apps → Sophia
   - Conceda todas as permissões solicitadas

4. **Verificar Instalação**
   - Abra o Sophia
   - Vá em Configurações
   - Procure a seção "🦸 Super Poderes Termux"
   - Clique em "Verificar"
   - Se aparecer "✅ Termux API disponível", está tudo pronto!

## 💬 Comandos Disponíveis

### 📍 Localização GPS

**Comandos:**
- "Onde estou?"
- "Qual minha localização?"
- "Me dê minhas coordenadas GPS"

**O que faz:**
- Obtém sua localização GPS atual
- Mostra latitude, longitude, altitude
- Fornece link direto para Google Maps

**Exemplo de resposta:**
```
📍 Localização GPS

• Latitude: -23.5505
• Longitude: -46.6333
• Altitude: 760m
• Precisão: 10m
• Provedor: GPS

[Ver no Google Maps](https://maps.google.com/?q=-23.5505,-46.6333)
```

---

### 🔋 Status da Bateria

**Comandos:**
- "Como está a bateria?"
- "Quanto de carga tenho?"
- "Status da bateria"

**O que faz:**
- Mostra nível de carga
- Status de carregamento
- Temperatura e saúde da bateria

**Exemplo de resposta:**
```
🔋 Status da Bateria

• Carga: 85%
• Status: Carregando
• Saúde: Boa
• Conectado: USB
• Temperatura: 32.5°C
• Voltagem: 4200mV
```

---

### 📱 SMS

**Comandos:**
- "Enviar SMS para João dizendo que estou atrasado"
- "Mandar mensagem para Maria"
- "Listar SMS"

**O que faz:**
- Envia SMS para contatos
- Lista mensagens recebidas

**Permissões necessárias:**
- READ_SMS
- SEND_SMS

---

### 📞 Contatos

**Comandos:**
- "Listar contatos"
- "Mostrar minha agenda"

**O que faz:**
- Lista todos os contatos salvos
- Mostra nome e número

**Exemplo de resposta:**
```
📇 Contatos

• João Silva: (11) 98765-4321
• Maria Santos: (11) 91234-5678
• Pedro Costa: (21) 99876-5432
```

---

### 📶 WiFi

**Comandos:**
- "Info do WiFi"
- "Qual rede estou conectado?"

**O que faz:**
- Mostra informações da rede WiFi atual
- SSID, IP, velocidade, sinal

**Exemplo de resposta:**
```
📶 Informações WiFi

• SSID: MinhaRede
• IP: 192.168.1.100
• Velocidade: 72 Mbps
• Sinal: -45 dBm
• Frequência: 5180 MHz
```

---

### 🎤 Text-to-Speech (Falar)

**Comandos:**
- "Falar olá mundo"
- "Dizer em voz alta bom dia"
- "Ler para mim esta mensagem"

**O que faz:**
- Converte texto em fala
- Usa o engine TTS do sistema

---

### 📸 Câmera

**Comandos:**
- "Tirar foto"
- "Selfie"
- "Câmera frontal"

**O que faz:**
- Tira foto com câmera traseira ou frontal
- Salva no armazenamento

**Permissões necessárias:**
- CAMERA

---

### 🔦 Lanterna

**Comandos:**
- "Ligar lanterna"
- "Desligar flash"

**O que faz:**
- Liga/desliga o flash da câmera como lanterna

---

### 📋 Clipboard

**Comandos:**
- "O que tem no clipboard?"
- "Ler área de transferência"

**O que faz:**
- Lê o conteúdo atual do clipboard
- Pode copiar texto para o clipboard

---

### 📳 Vibração

**Comandos:**
- "Vibrar"
- "Vibrar o celular"

**O que faz:**
- Faz o dispositivo vibrar por 1 segundo

---

### 🔔 Notificações

**Comandos:**
- "Criar notificação"
- "Notificar que a tarefa está pronta"

**O que faz:**
- Cria notificações personalizadas
- Aparece na barra de notificações

---

### 🎨 Toast

**Comandos:**
- "Mostrar toast Olá!"
- "Toast de teste"

**O que faz:**
- Mostra mensagem rápida na tela (toast)

---

### 📞 Histórico de Chamadas

**Comandos:**
- "Histórico de chamadas"
- "Chamadas recentes"

**O que faz:**
- Lista chamadas recentes
- Mostra número, tipo e duração

**Permissões necessárias:**
- READ_CALL_LOG

---

## 🔐 Permissões Necessárias

O Sophia solicita as seguintes permissões para os super poderes:

### Essenciais
- ✅ **INTERNET** - Comunicação com APIs
- ✅ **ACCESS_NETWORK_STATE** - Verificar conectividade
- ✅ **VIBRATE** - Vibração

### Localização
- 📍 **ACCESS_FINE_LOCATION** - GPS preciso
- 📍 **ACCESS_COARSE_LOCATION** - Localização aproximada
- 📍 **ACCESS_BACKGROUND_LOCATION** - Localização em background

### Comunicação
- 📱 **READ_SMS** - Ler mensagens
- 📱 **SEND_SMS** - Enviar mensagens
- 📞 **READ_CALL_LOG** - Histórico de chamadas
- 📞 **CALL_PHONE** - Fazer chamadas
- 📇 **READ_CONTACTS** - Ler contatos
- 📇 **WRITE_CONTACTS** - Editar contatos

### Mídia
- 📸 **CAMERA** - Tirar fotos
- 🎤 **RECORD_AUDIO** - Gravar áudio
- 🔦 **FLASHLIGHT** - Controlar lanterna

### Sistema
- 📶 **ACCESS_WIFI_STATE** - Info WiFi
- 📶 **CHANGE_WIFI_STATE** - Controlar WiFi
- 🔵 **BLUETOOTH** - Bluetooth básico
- 🔵 **BLUETOOTH_ADMIN** - Controle Bluetooth
- 🔵 **BLUETOOTH_CONNECT** - Conectar dispositivos
- 🔵 **BLUETOOTH_SCAN** - Escanear dispositivos
- 📞 **READ_PHONE_STATE** - Info do telefone
- 🔔 **POST_NOTIFICATIONS** - Criar notificações
- 💾 **READ_EXTERNAL_STORAGE** - Ler arquivos
- 💾 **WRITE_EXTERNAL_STORAGE** - Salvar arquivos
- 🔐 **USE_BIOMETRIC** - Biometria
- ⚙️ **WRITE_SETTINGS** - Modificar configurações
- 🔊 **MODIFY_AUDIO_SETTINGS** - Controlar volume

## 🎯 Exemplos de Uso

### Cenário 1: Encontrar Restaurantes Próximos
```
Você: Onde estou?
Sophia: [Mostra localização GPS]

Você: Restaurantes perto de mim
Sophia: [Usa localização + pesquisa web para encontrar restaurantes]
```

### Cenário 2: Lembrete por SMS
```
Você: Enviar SMS para João dizendo "Reunião às 15h"
Sophia: ✅ SMS enviado com sucesso!
```

### Cenário 3: Verificar Bateria Antes de Sair
```
Você: Como está a bateria?
Sophia: 🔋 Status da Bateria
         • Carga: 45%
         • Status: Descarregando

Você: Preciso carregar antes de sair!
```

### Cenário 4: Ler Mensagem em Voz Alta
```
Você: Falar "Sua reunião começa em 10 minutos"
Sophia: [Fala a mensagem usando TTS]
```

## 🛠️ Troubleshooting

### ❌ "Termux API não disponível"

**Soluções:**
1. Verifique se Termux e Termux:API estão instalados
2. Instale o pacote dentro do Termux: `pkg install termux-api`
3. Reinicie o Sophia
4. Clique em "Verificar" novamente

### ❌ "Permissão negada"

**Soluções:**
1. Vá em Configurações do Android → Apps → Sophia
2. Conceda todas as permissões necessárias
3. Tente o comando novamente

### ❌ "Comando não funciona"

**Soluções:**
1. Verifique se a permissão específica foi concedida
2. Teste o comando diretamente no Termux:
   ```bash
   termux-battery-status
   termux-location
   ```
3. Se funcionar no Termux mas não no Sophia, reporte o bug

## 🔒 Privacidade e Segurança

### Como o Sophia usa seus dados:

- ✅ **Localização**: Apenas quando você pede explicitamente
- ✅ **Contatos**: Lidos localmente, nunca enviados para APIs externas
- ✅ **SMS**: Apenas envia quando você solicita
- ✅ **Câmera**: Fotos ficam no seu dispositivo
- ✅ **Nenhum dado é coletado ou enviado sem seu consentimento**

### Boas Práticas:

1. Revise as permissões concedidas regularmente
2. Revogue permissões que não usa
3. Não compartilhe informações sensíveis em comandos
4. Use com responsabilidade

## 📚 Comandos Avançados (Em Desenvolvimento)

### 🎵 Áudio
- Gravar áudio
- Controlar volume
- Listar engines TTS

### 📹 Vídeo
- Gravar vídeo
- Processar vídeos

### 🌡️ Sensores
- Acelerômetro
- Giroscópio
- Luz ambiente
- Proximidade

### 🔐 Segurança
- Autenticação biométrica
- Criptografia de dados

## 🤝 Contribuindo

Quer adicionar mais super poderes? Contribua no GitHub!

1. Fork o projeto
2. Adicione novos comandos em `TermuxCommand.kt`
3. Implemente em `TermuxApiManager.kt`
4. Teste e envie PR

## 📞 Suporte

- **Issues**: [GitHub Issues](https://github.com/seu-usuario/sophia/issues)
- **Documentação Termux**: [Termux Wiki](https://wiki.termux.com/wiki/Termux:API)
- **Comunidade**: [Reddit r/termux](https://reddit.com/r/termux)

---

**Desenvolvido com ❤️ para a comunidade Android**

🦸 **Sophia - Seu assistente com super poderes!**
