package com.sophia.ia.domain

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.sophia.ia.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Gerenciador de comandos Termux API
 *
 * Esta classe permite que o Sophia execute comandos Termux API
 * para acessar recursos do sistema Android de forma poderosa.
 *
 * REQUISITOS:
 * 1. Termux app instalado
 * 2. Termux:API app instalado
 * 3. Permissões concedidas
 */
class TermuxApiManager(private val context: Context) {

    private val TAG = "TermuxApiManager"
    private val gson = Gson()
    // Timeout padrão para o fallback nativo de localização (ms)
    private val LOCATION_TIMEOUT_MS = 20_000L

    /**
     * Verifica se Termux API está disponível
     * Verifica se os pacotes Termux e Termux:API estão instalados
     */
    suspend fun isTermuxApiAvailable(): Boolean = withContext(Dispatchers.IO) {
        try {
            val packageManager = context.packageManager

            // Verifica se Termux está instalado
            val termuxInstalled = isPackageInstalled(packageManager, "com.termux")

            // Verifica se Termux:API está instalado
            val termuxApiInstalled = isPackageInstalled(packageManager, "com.termux.api")

            Log.d(TAG, "Termux instalado: $termuxInstalled, Termux:API instalado: $termuxApiInstalled")

            termuxInstalled && termuxApiInstalled
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao verificar Termux API", e)
            false
        }
    }

    /**
     * Verifica se um pacote específico está instalado
     */
    private fun isPackageInstalled(packageManager: PackageManager, packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Executa um comando Termux API
     */
    suspend fun executeTermuxCommand(
        command: TermuxCommand,
        args: List<String> = emptyList()
    ): TermuxResult = withContext(Dispatchers.IO) {
        try {
            val fullCommand = buildCommand(command, args)
            Log.d(TAG, "Executando: $fullCommand")

            val output = executeCommand(fullCommand)

            TermuxResult(
                command = command,
                success = true,
                output = output,
                data = parseOutput(command, output)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao executar ${command.command}", e)
            TermuxResult(
                command = command,
                success = false,
                output = "",
                error = e.message
            )
        }
    }

    /**
     * Obtém localização GPS atual
     */
    suspend fun getLocation(): LocationInfo? = withContext(Dispatchers.IO) {
        try {
            // Primeiro tenta via Termux API
            val result = executeTermuxCommand(
                TermuxCommand.LOCATION,
                listOf("-p", "network")  // network é mais rápido que gps
            )

            Log.d(TAG, "Resultado getLocation - Success: ${result.success}, Output: ${result.output}")

            if (result.success && result.output.isNotEmpty()) {
                return@withContext try {
                    val json = gson.fromJson(result.output, JsonObject::class.java)
                    LocationInfo(
                        latitude = json.get("latitude")?.asJsonPrimitive?.asDouble ?: 0.0,
                        longitude = json.get("longitude")?.asJsonPrimitive?.asDouble ?: 0.0,
                        altitude = json.get("altitude")?.asJsonPrimitive?.asDouble,
                        accuracy = json.get("accuracy")?.asJsonPrimitive?.asFloat,
                        bearing = json.get("bearing")?.asJsonPrimitive?.asFloat,
                        speed = json.get("speed")?.asJsonPrimitive?.asFloat,
                        provider = json.get("provider")?.asJsonPrimitive?.asString
                    )
                } catch (parseError: Exception) {
                    Log.e(TAG, "Erro ao fazer parse da localização: ${result.output}", parseError)
                    null
                }
            }

            // Se Termux não retornou dados, usar fallback nativo Android
            Log.d(TAG, "Termux não retornou localização — usando fallback nativo")
            return@withContext nativeGetLocation()
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao obter localização", e)
            null
        }
    }

    /**
     * Fallback nativo usando LocationManager. Retorna última localização conhecida
     * ou aguarda um update por até 10 segundos.
     */
    private suspend fun nativeGetLocation(timeoutMs: Long = LOCATION_TIMEOUT_MS): LocationInfo? = withContext(Dispatchers.IO) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: run {
                    Log.w(TAG, "LocationManager não disponível")
                    return@withContext null
                }

            // Verifica permissões
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!fine && !coarse) {
                Log.w(TAG, "Permissão de localização não concedida")
                return@withContext null
            }

            // Tenta last known locations
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            for (p in providers) {
                try {
                    val last = lm.getLastKnownLocation(p)
                    if (last != null) {
                        Log.d(TAG, "Found lastKnownLocation from $p: lat=${last.latitude}, lon=${last.longitude}, provider=${last.provider}")
                        return@withContext LocationInfo(
                            latitude = last.latitude,
                            longitude = last.longitude,
                            altitude = if (!last.hasAltitude()) null else last.altitude,
                            accuracy = if (!last.hasAccuracy()) null else last.accuracy,
                            bearing = if (!last.hasBearing()) null else last.bearing,
                            speed = if (!last.hasSpeed()) null else last.speed,
                            provider = last.provider
                        )
                    }
                } catch (_: SecurityException) {
                    // já checado
                } catch (e: Exception) {
                    Log.d(TAG, "Erro ao obter lastKnownLocation de $p: ${e.message}")
                }
            }

            // Se não houver last known, registra listener e aguarda um update
            return@withContext suspendCancellableCoroutine<LocationInfo?> { cont ->
                val mainLooper = Looper.getMainLooper()
                val handler = Handler(mainLooper)

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        Log.d(TAG, "Listener received location: lat=${location.latitude}, lon=${location.longitude}, provider=${location.provider}")
                        if (!cont.isCancelled) {
                            cont.resume(LocationInfo(
                                latitude = location.latitude,
                                longitude = location.longitude,
                                altitude = if (!location.hasAltitude()) null else location.altitude,
                                accuracy = if (!location.hasAccuracy()) null else location.accuracy,
                                bearing = if (!location.hasBearing()) null else location.bearing,
                                speed = if (!location.hasSpeed()) null else location.speed,
                                provider = location.provider
                            ))
                        }
                        try { lm.removeUpdates(this) } catch (_: Exception) {}
                    }

                    @Deprecated("Deprecated")
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                try {
                    // Pedido de updates pelo provider de rede primeiro
                    Log.d(TAG, "Registering location updates for native fallback")
                    try {
                        lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener, mainLooper)
                    } catch (_: Exception) {
                        try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener, mainLooper) } catch (_: Exception) {}
                    }
                } catch (e: SecurityException) {
                    Log.w(TAG, "Permissão de localização ausente ao registrar listener")
                    cont.resume(null)
                    return@suspendCancellableCoroutine
                }

                // Timeout para cancelar
                val timeoutRunnable = Runnable {
                    try { lm.removeUpdates(listener) } catch (_: Exception) {}
                    Log.d(TAG, "nativeGetLocation timeout reached, returning null")
                    if (!cont.isCancelled) cont.resume(null)
                }
                handler.postDelayed(timeoutRunnable, timeoutMs)

                cont.invokeOnCancellation {
                    try { lm.removeUpdates(listener) } catch (_: Exception) {}
                    handler.removeCallbacks(timeoutRunnable)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro no fallback nativo de localização", e)
            null
        }
    }

    /**
     * Obtém status da bateria
     */
    suspend fun getBatteryStatus(): BatteryInfo? = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(TermuxCommand.BATTERY)
            if (result.success && result.output.isNotEmpty()) {
                val json = gson.fromJson(result.output, JsonObject::class.java)
                BatteryInfo(
                    percentage = json.get("percentage").asJsonPrimitive.asInt,
                    health = json.get("health").asJsonPrimitive.asString,
                    status = json.get("status").asJsonPrimitive.asString,
                    plugged = json.get("plugged").asJsonPrimitive.asString,
                    temperature = json.get("temperature").asJsonPrimitive.asFloat,
                    current = json.get("current").asJsonPrimitive.asInt,
                    voltage = json.get("voltage").asJsonPrimitive.asInt
                )
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao obter status da bateria", e)
            null
        }
    }

    /**
     * Lê conteúdo do clipboard
     */
    suspend fun getClipboard(): String? = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(TermuxCommand.CLIPBOARD_GET)
            if (result.success) result.output else null
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao ler clipboard", e)
            null
        }
    }

    /**
     * Escreve no clipboard
     */
    suspend fun setClipboard(text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeCommand("echo '$text' | ${TermuxCommand.CLIPBOARD_SET.command}")
            result.isNotEmpty() || true // Clipboard set não retorna output
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao escrever no clipboard", e)
            false
        }
    }

    /**
     * Fala um texto usando TTS
     */
    suspend fun speak(text: String, language: String = "pt-BR"): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.TTS_SPEAK,
                listOf("-l", language, text)
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao falar texto", e)
            false
        }
    }

    /**
     * Vibra o dispositivo
     */
    suspend fun vibrate(durationMs: Int = 1000): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.VIBRATE,
                listOf("-d", durationMs.toString())
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao vibrar", e)
            false
        }
    }

    /**
     * Controla a lanterna
     */
    suspend fun toggleTorch(enable: Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.TORCH,
                listOf(if (enable) "on" else "off")
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao controlar lanterna", e)
            false
        }
    }

    /**
     * Mostra um toast
     */
    suspend fun showToast(
        message: String,
        position: String = "middle",
        backgroundColor: String = "gray",
        textColor: String = "white"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.TOAST,
                listOf(
                    "-g", position,
                    "-b", backgroundColor,
                    "-c", textColor,
                    message
                )
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao mostrar toast", e)
            false
        }
    }

    /**
     * Cria uma notificação
     */
    suspend fun createNotification(
        title: String,
        content: String,
        id: String = "sophia_notification"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.NOTIFICATION,
                listOf(
                    "-i", id,
                    "-t", title,
                    "-c", content
                )
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao criar notificação", e)
            false
        }
    }

    /**
     * Tira uma foto
     */
    suspend fun takePhoto(
        cameraId: String = "0",
        outputPath: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.CAMERA_PHOTO,
                listOf("-c", cameraId, outputPath)
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao tirar foto", e)
            false
        }
    }

    /**
     * Obtém informações de WiFi
     */
    suspend fun getWiFiInfo(): WiFiInfo? = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(TermuxCommand.WIFI_CONNECTION_INFO)
            if (result.success && result.output.isNotEmpty()) {
                val json = gson.fromJson(result.output, JsonObject::class.java)
                WiFiInfo(
                    ssid = json.get("ssid").asJsonPrimitive.asString,
                    bssid = json.get("bssid").asJsonPrimitive.asString,
                    frequency = json.get("frequency").asJsonPrimitive.asInt,
                    ip = json.get("ip").asJsonPrimitive.asString,
                    linkSpeed = json.get("link_speed").asJsonPrimitive.asInt,
                    rssi = json.get("rssi").asJsonPrimitive.asInt,
                    networkId = json.get("network_id").asJsonPrimitive.asInt
                )
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao obter info WiFi", e)
            null
        }
    }

    /**
     * Envia SMS
     */
    suspend fun sendSMS(number: String, message: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(
                TermuxCommand.SMS_SEND,
                listOf("-n", number, message)
            )
            result.success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao enviar SMS", e)
            false
        }
    }

    /**
     * Lista contatos
     */
    suspend fun getContacts(): List<ContactInfo> = withContext(Dispatchers.IO) {
        try {
            val result = executeTermuxCommand(TermuxCommand.CONTACT_LIST)
            if (result.success && result.output.isNotEmpty()) {
                val jsonArray = gson.fromJson(result.output, JsonArray::class.java)
                jsonArray.map { contactElement: JsonElement ->
                    val obj = contactElement.asJsonObject
                    ContactInfo(
                        name = obj.get("name").asJsonPrimitive.asString,
                        number = obj.get("number").asJsonPrimitive.asString
                    )
                }
            } else emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao listar contatos", e)
            emptyList()
        }
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Constrói o comando completo com argumentos
     */
    private fun buildCommand(command: TermuxCommand, args: List<String>): String {
        return if (args.isEmpty()) {
            command.command
        } else {
            "${command.command} ${args.joinToString(" ")}"
        }
    }

    /**
     * Executa um comando via Termux executáveis locais
     */
    private fun executeCommand(command: String): String {
        return try {
            Log.d(TAG, "Executando comando Termux: $command")
            executeViaTermuxExecutables(command)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao executar comando: $command", e)
            ""
        }
    }

    /**
     * Executa via Termux executáveis locais
     * Tenta múltiplos caminhos e métodos
     */
    private fun executeViaTermuxExecutables(command: String): String {
        // Método 1: Shell do sistema (sh) com comando direto
        val systemShResult = tryExecuteViaSystemSh(command)
        if (systemShResult.isNotEmpty()) {
            Log.d(TAG, "✅ Sucesso via System Sh")
            return systemShResult
        }

        // Método 2: Tentar caminhos alternativos do Termux
        val termuxPathResult = tryExecuteViaTermuxPaths(command)
        if (termuxPathResult.isNotEmpty()) {
            Log.d(TAG, "✅ Sucesso via Termux Paths")
            return termuxPathResult
        }

        // Método 3: Usar bash se disponível
        val bashResult = tryExecuteViaBash(command)
        if (bashResult.isNotEmpty()) {
            Log.d(TAG, "✅ Sucesso via Bash")
            return bashResult
        }

        Log.w(TAG, "⚠️ Nenhum método funcionou para: $command")
        return ""
    }

    /**
     * Método 1: Tentar via shell do sistema
     */
    private fun tryExecuteViaSystemSh(command: String): String {
        return try {
            Log.d(TAG, "Tentando com: sh -c \"$command\"")
            val commands = arrayOf("sh", "-c", command)
            executeProcessCommand(commands)
        } catch (e: Exception) {
            Log.d(TAG, "System Sh falhou: ${e.message}")
            ""
        }
    }

    /**
     * Método 2: Tentar caminhos alternativos do Termux
     */
    private fun tryExecuteViaTermuxPaths(command: String): String {
        // Lista de caminhos possíveis do Termux
        val termuxPaths = listOf(
            "/system/bin",  // Android system bin
            "/system/xbin", // Android system xbin
            "/data/data/com.termux/files/usr/bin",
            "/data/data/com.termux/files/bin",
            "/data/data/com.termux/bin"
        )

        for (path in termuxPaths) {
            try {
                val shPath = "$path/sh"
                Log.d(TAG, "Tentando com: $shPath -c \"$command\"")

                val commands = arrayOf(shPath, "-c", command)
                val result = executeProcessCommand(commands)
                if (result.isNotEmpty()) {
                    Log.d(TAG, "Sucesso com path: $shPath")
                    return result
                }
            } catch (e: Exception) {
                Log.d(TAG, "Path $path falhou: ${e.message}")
            }
        }
        return ""
    }

    /**
     * Método 3: Tentar via bash
     */
    private fun tryExecuteViaBash(command: String): String {
        return try {
            Log.d(TAG, "Tentando com: bash -c \"$command\"")
            val commands = arrayOf("bash", "-c", command)
            executeProcessCommand(commands)
        } catch (e: Exception) {
            Log.d(TAG, "Bash falhou: ${e.message}")
            ""
        }
    }

    /**
     * Executa um comando de processo e retorna o output
     */
    private fun executeProcessCommand(commands: Array<String>): String {
        return try {
            val process = Runtime.getRuntime().exec(commands)

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            reader.close()

            val errorReader = BufferedReader(InputStreamReader(process.errorStream))
            val errorOutput = StringBuilder()
            while (errorReader.readLine().also { line = it } != null) {
                errorOutput.append(line).append("\n")
            }
            errorReader.close()

            val exitCode = process.waitFor()
            val result = output.toString().trim()
            val error = errorOutput.toString().trim()

            Log.d(TAG, "Comando executado - Exit Code: $exitCode, Output length: ${result.length}")
            if (error.isNotEmpty()) {
                Log.w(TAG, "Stderr: $error")
            }

            result
        } catch (e: Exception) {
            Log.d(TAG, "Erro ao executar processo: ${e.message}")
            ""
        }
    }

    /**
     * Obtém o UID do Termux
     */
    private fun getTermuxUid(): Int {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo("com.termux", 0)
            appInfo.uid
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao obter Termux UID", e)
            -1
        }
    }

    /**
     * Faz parse do output baseado no tipo de comando
     */
    private fun parseOutput(command: TermuxCommand, output: String): Map<String, Any>? {
        if (output.isEmpty()) return null

        return try {
            when (command) {
                TermuxCommand.LOCATION,
                TermuxCommand.BATTERY,
                TermuxCommand.WIFI_CONNECTION_INFO -> {
                    val json = gson.fromJson(output, JsonObject::class.java)
                    json.entrySet().associate { entry -> entry.key to entry.value.toString() }
                }
                else -> mapOf("output" to output)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao fazer parse do output", e)
            null
        }
    }

    /**
     * Formata resultado para exibição amigável
     */
    fun formatResultForDisplay(result: TermuxResult): String {
        return when (result.command) {
            TermuxCommand.LOCATION -> {
                result.data?.let { data ->
                    """
                    📍 **Localização GPS**

                    • Latitude: ${data["latitude"]}
                    • Longitude: ${data["longitude"]}
                    • Altitude: ${data["altitude"] ?: "N/A"}
                    • Precisão: ${data["accuracy"] ?: "N/A"}m
                    • Provedor: ${data["provider"] ?: "N/A"}

                    [Ver no Google Maps](https://maps.google.com/?q=${data["latitude"]},${data["longitude"]})
                    """.trimIndent()
                } ?: "Não foi possível obter localização"
            }

            TermuxCommand.BATTERY -> {
                result.data?.let { data ->
                    val percentage = data["percentage"]
                    val emoji = when {
                        percentage.toString().toIntOrNull() ?: 0 >= 80 -> "🔋"
                        percentage.toString().toIntOrNull() ?: 0 >= 50 -> "🔋"
                        percentage.toString().toIntOrNull() ?: 0 >= 20 -> "🪫"
                        else -> "🪫"
                    }
                    """
                    $emoji **Status da Bateria**

                    • Carga: ${percentage}%
                    • Status: ${data["status"]}
                    • Saúde: ${data["health"]}
                    • Conectado: ${data["plugged"]}
                    • Temperatura: ${data["temperature"]}°C
                    • Voltagem: ${data["voltage"]}mV
                    """.trimIndent()
                } ?: "Não foi possível obter status da bateria"
            }

            TermuxCommand.WIFI_CONNECTION_INFO -> {
                result.data?.let { data ->
                    """
                    📶 **Informações WiFi**

                    • SSID: ${data["ssid"]}
                    • IP: ${data["ip"]}
                    • Velocidade: ${data["link_speed"]} Mbps
                    • Sinal: ${data["rssi"]} dBm
                    • Frequência: ${data["frequency"]} MHz
                    """.trimIndent()
                } ?: "Não conectado ao WiFi"
            }

            TermuxCommand.CLIPBOARD_GET -> {
                if (result.output.isNotEmpty()) {
                    "📋 **Clipboard:**\n\n${result.output}"
                } else {
                    "Clipboard vazio"
                }
            }

            else -> result.output.ifEmpty { "Comando executado com sucesso!" }
        }
    }
}
