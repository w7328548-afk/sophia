package com.sophia.ia.data.model

/**
 * Representa um comando Termux API disponível
 */
enum class TermuxCommand(
    val command: String,
    val description: String,
    val requiresPermission: Boolean = false
) {
    // Localização
    LOCATION("termux-location", "Obter localização GPS atual", true),

    // Bateria
    BATTERY("termux-battery-status", "Status da bateria"),

    // Clipboard
    CLIPBOARD_GET("termux-clipboard-get", "Ler clipboard"),
    CLIPBOARD_SET("termux-clipboard-set", "Escrever no clipboard"),

    // Contatos
    CONTACT_LIST("termux-contact-list", "Listar contatos", true),

    // Notificações
    NOTIFICATION("termux-notification", "Criar notificação"),
    NOTIFICATION_REMOVE("termux-notification-remove", "Remover notificação"),

    // SMS
    SMS_LIST("termux-sms-list", "Listar SMS", true),
    SMS_SEND("termux-sms-send", "Enviar SMS", true),

    // Chamadas
    CALL_LOG("termux-call-log", "Histórico de chamadas", true),

    // Câmera
    CAMERA_INFO("termux-camera-info", "Informações da câmera", true),
    CAMERA_PHOTO("termux-camera-photo", "Tirar foto", true),

    // Sensores
    SENSOR_LIST("termux-sensor", "Listar sensores"),

    // TTS (Text-to-Speech)
    TTS_SPEAK("termux-tts-speak", "Falar texto"),
    TTS_ENGINES("termux-tts-engines", "Listar engines TTS"),

    // Vibração
    VIBRATE("termux-vibrate", "Vibrar dispositivo"),

    // Torch (Lanterna)
    TORCH("termux-torch", "Controlar lanterna"),

    // WiFi
    WIFI_CONNECTION_INFO("termux-wifi-connectioninfo", "Info WiFi conectado"),
    WIFI_SCAN("termux-wifi-scaninfo", "Escanear redes WiFi"),

    // Telefone
    TELEPHONY_DEVICE_INFO("termux-telephony-deviceinfo", "Info do dispositivo"),
    TELEPHONY_CELL_INFO("termux-telephony-cellinfo", "Info da célula"),

    // Volume
    VOLUME("termux-volume", "Controlar volume"),

    // Brightness
    BRIGHTNESS("termux-brightness", "Controlar brilho"),

    // Microfone
    MICROPHONE_RECORD("termux-microphone-record", "Gravar áudio", true),

    // Mídia
    MEDIA_SCAN("termux-media-scan", "Escanear mídia"),

    // Infrared (IR)
    INFRARED_FREQUENCIES("termux-infrared-frequencies", "Frequências IR"),
    INFRARED_TRANSMIT("termux-infrared-transmit", "Transmitir IR"),

    // Fingerprint
    FINGERPRINT("termux-fingerprint", "Autenticação biométrica", true),

    // Dialog
    DIALOG("termux-dialog", "Mostrar diálogo"),

    // Toast
    TOAST("termux-toast", "Mostrar toast"),

    // Share
    SHARE("termux-share", "Compartilhar conteúdo"),

    // Download
    DOWNLOAD("termux-download", "Baixar arquivo"),

    // Storage
    STORAGE_GET("termux-storage-get", "Acessar storage", true);

    companion object {
        /**
         * Detecta qual comando Termux usar baseado na mensagem do usuário
         */
        fun detectFromMessage(message: String): TermuxCommand? {
            val lowerMessage = message.lowercase()

            return when {
                // Localização
                lowerMessage.contains("onde estou") ||
                lowerMessage.contains("minha localização") ||
                lowerMessage.contains("gps") ||
                lowerMessage.contains("coordenadas") -> LOCATION

                // Bateria
                lowerMessage.contains("bateria") ||
                lowerMessage.contains("carga") -> BATTERY

                // Clipboard
                lowerMessage.contains("clipboard") ||
                lowerMessage.contains("área de transferência") -> CLIPBOARD_GET

                // Contatos
                lowerMessage.contains("contatos") ||
                lowerMessage.contains("agenda") -> CONTACT_LIST

                // SMS
                lowerMessage.contains("enviar sms") ||
                lowerMessage.contains("mandar mensagem") -> SMS_SEND
                lowerMessage.contains("listar sms") ||
                lowerMessage.contains("ver mensagens") -> SMS_LIST

                // Chamadas
                lowerMessage.contains("histórico de chamadas") ||
                lowerMessage.contains("chamadas recentes") -> CALL_LOG

                // Câmera
                lowerMessage.contains("tirar foto") ||
                lowerMessage.contains("câmera") ||
                lowerMessage.contains("selfie") -> CAMERA_PHOTO

                // TTS
                lowerMessage.contains("falar") ||
                lowerMessage.contains("dizer em voz alta") ||
                lowerMessage.contains("ler para mim") -> TTS_SPEAK

                // Vibração
                lowerMessage.contains("vibrar") -> VIBRATE

                // Lanterna
                lowerMessage.contains("lanterna") ||
                lowerMessage.contains("flash") -> TORCH

                // WiFi
                lowerMessage.contains("wifi") ||
                lowerMessage.contains("rede") -> WIFI_CONNECTION_INFO

                // Sensores
                lowerMessage.contains("sensores") -> SENSOR_LIST

                // Volume
                lowerMessage.contains("volume") -> VOLUME

                // Brilho
                lowerMessage.contains("brilho") ||
                lowerMessage.contains("brightness") -> BRIGHTNESS

                // Notificação
                lowerMessage.contains("notificação") ||
                lowerMessage.contains("notificar") -> NOTIFICATION

                // Toast
                lowerMessage.contains("toast") ||
                lowerMessage.contains("mensagem rápida") -> TOAST

                // Compartilhar
                lowerMessage.contains("compartilhar") -> SHARE

                // Biometria
                lowerMessage.contains("digital") ||
                lowerMessage.contains("biometria") ||
                lowerMessage.contains("fingerprint") -> FINGERPRINT

                else -> null
            }
        }
    }
}

/**
 * Resultado de um comando Termux
 */
data class TermuxResult(
    val command: TermuxCommand,
    val success: Boolean,
    val output: String,
    val error: String? = null,
    val data: Map<String, Any>? = null
)

/**
 * Informações de localização GPS
 */
data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double?,
    val accuracy: Float?,
    val bearing: Float?,
    val speed: Float?,
    val provider: String?
)

/**
 * Informações de bateria
 */
data class BatteryInfo(
    val percentage: Int,
    val health: String,
    val status: String,
    val plugged: String,
    val temperature: Float,
    val current: Int,
    val voltage: Int
)

/**
 * Informação de contato
 */
data class ContactInfo(
    val name: String,
    val number: String
)

/**
 * Informação de WiFi
 */
data class WiFiInfo(
    val ssid: String,
    val bssid: String,
    val frequency: Int,
    val ip: String,
    val linkSpeed: Int,
    val rssi: Int,
    val networkId: Int
)
