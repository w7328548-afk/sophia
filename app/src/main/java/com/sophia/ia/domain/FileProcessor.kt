package com.sophia.ia.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.sophia.ia.data.model.Attachment
import com.sophia.ia.data.model.AttachmentType
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.ByteArrayOutputStream
import java.io.InputStream

class FileProcessor(private val context: Context) {

    // Cache de arquivos processados para evitar reprocessamento
    private val processedCache = mutableMapOf<String, ProcessedFile>()

    // Limites de tamanho
    companion object {
        const val MAX_FILE_SIZE_MB = 20
        const val MAX_IMAGE_DIMENSION = 2048
        const val IMAGE_COMPRESSION_QUALITY = 85
        const val MAX_PDF_PAGES = 100
        const val MAX_DOCUMENT_CHARS = 100000 // ~25k tokens
    }

    init {
        // Inicializa PDFBox para Android
        PDFBoxResourceLoader.init(context)
    }

    /**
     * Processa um arquivo e retorna seu conteúdo como texto ou base64
     */
    suspend fun processFile(
        uri: Uri,
        mimeType: String,
        useCache: Boolean = true
    ): Result<ProcessedFile> = withContext(Dispatchers.IO) {
        try {
            // Verifica cache
            val cacheKey = "${uri}_${mimeType}"
            if (useCache && processedCache.containsKey(cacheKey)) {
                return@withContext Result.success(processedCache[cacheKey]!!)
            }

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Não foi possível abrir o arquivo"))

            val result = when {
                mimeType.startsWith("image/") -> processImage(inputStream, mimeType)
                mimeType == "application/pdf" -> processPDF(inputStream)
                mimeType.contains("word") || mimeType.contains("document") -> processWord(inputStream)
                mimeType.contains("sheet") || mimeType.contains("excel") -> processExcel(inputStream)
                mimeType.startsWith("text/") -> processText(inputStream)
                mimeType.startsWith("audio/") -> processAudio(uri, mimeType)
                mimeType.startsWith("video/") -> processVideo(uri, mimeType)
                else -> ProcessedFile(
                    type = ProcessedFileType.UNSUPPORTED,
                    content = "Tipo de arquivo não suportado: $mimeType"
                )
            }

            inputStream.close()

            // Armazena no cache
            if (useCache && result.type != ProcessedFileType.UNSUPPORTED) {
                processedCache[cacheKey] = result
            }

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun processImage(inputStream: InputStream, mimeType: String): ProcessedFile {
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        val originalWidth = originalBitmap.width
        val originalHeight = originalBitmap.height

        // Redimensiona se necessário
        val resizedBitmap = resizeIfNeeded(originalBitmap, MAX_IMAGE_DIMENSION)

        // Comprime com qualidade inteligente
        val base64 = bitmapToBase64(resizedBitmap, IMAGE_COMPRESSION_QUALITY)

        // Libera memória se criou novo bitmap
        if (resizedBitmap != originalBitmap) {
            originalBitmap.recycle()
        }

        return ProcessedFile(
            type = ProcessedFileType.IMAGE,
            content = base64,
            mimeType = mimeType,
            metadata = mapOf(
                "originalWidth" to originalWidth.toString(),
                "originalHeight" to originalHeight.toString(),
                "processedWidth" to resizedBitmap.width.toString(),
                "processedHeight" to resizedBitmap.height.toString(),
                "wasResized" to (resizedBitmap != originalBitmap).toString()
            )
        )
    }

    private fun processPDF(inputStream: InputStream): ProcessedFile {
        val document = PDDocument.load(inputStream)
        val stripper = PDFTextStripper()
        val totalPages = document.numberOfPages

        // Limita páginas para evitar exceder limites de tokens
        val pagesToProcess = minOf(totalPages, MAX_PDF_PAGES)
        stripper.startPage = 1
        stripper.endPage = pagesToProcess

        var text = stripper.getText(document)
        val originalLength = text.length

        // Trunca se muito longo
        val wasTruncated = text.length > MAX_DOCUMENT_CHARS
        if (wasTruncated) {
            text = text.take(MAX_DOCUMENT_CHARS) + "\n\n[Documento truncado - muito longo]"
        }

        // Extrai metadados
        val metadata = mutableMapOf(
            "totalPages" to totalPages.toString(),
            "processedPages" to pagesToProcess.toString(),
            "originalLength" to originalLength.toString(),
            "processedLength" to text.length.toString(),
            "wasTruncated" to wasTruncated.toString()
        )

        // Adiciona metadados do documento se disponíveis
        document.documentInformation?.let { info ->
            info.title?.let { metadata["title"] = it }
            info.author?.let { metadata["author"] = it }
            info.subject?.let { metadata["subject"] = it }
        }

        document.close()

        return ProcessedFile(
            type = ProcessedFileType.PDF,
            content = text,
            metadata = metadata
        )
    }

    private fun processWord(inputStream: InputStream): ProcessedFile {
        val document = XWPFDocument(inputStream)
        val text = StringBuilder()

        document.paragraphs.forEach { paragraph ->
            text.append(paragraph.text).append("\n")
        }

        var content = text.toString()
        val originalLength = content.length
        val wasTruncated = content.length > MAX_DOCUMENT_CHARS

        if (wasTruncated) {
            content = content.take(MAX_DOCUMENT_CHARS) + "\n\n[Documento truncado - muito longo]"
        }

        document.close()

        return ProcessedFile(
            type = ProcessedFileType.DOCUMENT,
            content = content,
            metadata = mapOf(
                "paragraphs" to document.paragraphs.size.toString(),
                "originalLength" to originalLength.toString(),
                "processedLength" to content.length.toString(),
                "wasTruncated" to wasTruncated.toString()
            )
        )
    }

    private fun processExcel(inputStream: InputStream): ProcessedFile {
        val workbook = XSSFWorkbook(inputStream)
        val text = StringBuilder()
        var rowCount = 0

        workbook.forEach { sheet ->
            text.append("Sheet: ${sheet.sheetName}\n")
            sheet.forEach { row ->
                row.forEach { cell ->
                    text.append(cell.toString()).append("\t")
                }
                text.append("\n")
                rowCount++

                // Limita para evitar documentos muito grandes
                if (text.length > MAX_DOCUMENT_CHARS) {
                    return@forEach
                }
            }
            text.append("\n")
        }

        var content = text.toString()
        val originalLength = content.length
        val wasTruncated = content.length > MAX_DOCUMENT_CHARS

        if (wasTruncated) {
            content = content.take(MAX_DOCUMENT_CHARS) + "\n\n[Planilha truncada - muito longa]"
        }

        workbook.close()

        return ProcessedFile(
            type = ProcessedFileType.DOCUMENT,
            content = content,
            metadata = mapOf(
                "sheets" to workbook.numberOfSheets.toString(),
                "rows" to rowCount.toString(),
                "originalLength" to originalLength.toString(),
                "processedLength" to content.length.toString(),
                "wasTruncated" to wasTruncated.toString()
            )
        )
    }

    private fun processText(inputStream: InputStream): ProcessedFile {
        var text = inputStream.bufferedReader().use { it.readText() }
        val originalLength = text.length
        val wasTruncated = text.length > MAX_DOCUMENT_CHARS

        if (wasTruncated) {
            text = text.take(MAX_DOCUMENT_CHARS) + "\n\n[Arquivo de texto truncado - muito longo]"
        }

        return ProcessedFile(
            type = ProcessedFileType.TEXT,
            content = text,
            metadata = mapOf(
                "originalLength" to originalLength.toString(),
                "processedLength" to text.length.toString(),
                "wasTruncated" to wasTruncated.toString()
            )
        )
    }

    /**
     * Redimensiona bitmap se exceder dimensão máxima
     */
    private fun resizeIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        if (bitmap.width <= maxDimension && bitmap.height <= maxDimension) {
            return bitmap
        }

        val ratio = minOf(
            maxDimension.toFloat() / bitmap.width,
            maxDimension.toFloat() / bitmap.height
        )

        val newWidth = (bitmap.width * ratio).toInt()
        val newHeight = (bitmap.height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Converte bitmap para base64 com compressão inteligente
     */
    private fun bitmapToBase64(bitmap: Bitmap, quality: Int = 85): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    /**
     * Processa arquivo de áudio (retorna metadados)
     */
    private fun processAudio(uri: Uri, mimeType: String): ProcessedFile {
        val size = getFileSize(uri)
        val fileName = getFileName(uri)

        return ProcessedFile(
            type = ProcessedFileType.AUDIO,
            content = "[Arquivo de áudio: $fileName]",
            mimeType = mimeType,
            metadata = mapOf(
                "fileName" to fileName,
                "size" to size.toString(),
                "sizeFormatted" to formatFileSize(size)
            )
        )
    }

    /**
     * Processa arquivo de vídeo (retorna metadados)
     */
    private fun processVideo(uri: Uri, mimeType: String): ProcessedFile {
        val size = getFileSize(uri)
        val fileName = getFileName(uri)

        return ProcessedFile(
            type = ProcessedFileType.VIDEO,
            content = "[Arquivo de vídeo: $fileName]",
            mimeType = mimeType,
            metadata = mapOf(
                "fileName" to fileName,
                "size" to size.toString(),
                "sizeFormatted" to formatFileSize(size)
            )
        )
    }

    /**
     * Formata tamanho de arquivo para exibição
     */
    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "${bytes / (1024 * 1024)} MB"
        }
    }

    /**
     * Cria um objeto Attachment a partir de um URI com validação
     */
    suspend fun createAttachment(uri: Uri): Result<Attachment> = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val fileName = getFileName(uri)
            val size = getFileSize(uri)
            val type = determineAttachmentType(mimeType)

            // Validações
            val maxSizeBytes = MAX_FILE_SIZE_MB * 1024 * 1024L
            when {
                size > maxSizeBytes -> {
                    return@withContext Result.failure(
                        Exception("Arquivo muito grande. Tamanho máximo: ${MAX_FILE_SIZE_MB}MB")
                    )
                }
                size == 0L -> {
                    return@withContext Result.failure(
                        Exception("Arquivo vazio ou inacessível")
                    )
                }
                !isSupportedMimeType(mimeType) -> {
                    return@withContext Result.failure(
                        Exception("Tipo de arquivo não suportado: $mimeType")
                    )
                }
            }

            Result.success(
                Attachment(
                    uri = uri.toString(),
                    type = type,
                    fileName = fileName,
                    mimeType = mimeType,
                    size = size
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Verifica se o tipo MIME é suportado
     */
    private fun isSupportedMimeType(mimeType: String): Boolean {
        return mimeType.startsWith("image/") ||
               mimeType.startsWith("text/") ||
               mimeType.startsWith("audio/") ||
               mimeType.startsWith("video/") ||
               mimeType == "application/pdf" ||
               mimeType.contains("word") ||
               mimeType.contains("document") ||
               mimeType.contains("sheet") ||
               mimeType.contains("excel") ||
               mimeType.contains("officedocument")
    }

    private fun getFileName(uri: Uri): String {
        var fileName = "arquivo"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex)
                }
            }
        }
        return fileName
    }

    private fun getFileSize(uri: Uri): Long {
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                if (sizeIndex >= 0) {
                    size = cursor.getLong(sizeIndex)
                }
            }
        }
        return size
    }

    private fun determineAttachmentType(mimeType: String): AttachmentType {
        return when {
            mimeType.startsWith("image/") -> AttachmentType.IMAGE
            mimeType == "application/pdf" -> AttachmentType.PDF
            mimeType.contains("word") || mimeType.contains("document") ||
                    mimeType.contains("sheet") || mimeType.contains("excel") ||
                    mimeType.startsWith("text/") -> AttachmentType.DOCUMENT
            mimeType.startsWith("audio/") -> AttachmentType.AUDIO
            mimeType.startsWith("video/") -> AttachmentType.VIDEO
            else -> AttachmentType.DOCUMENT
        }
    }
}

data class ProcessedFile(
    val type: ProcessedFileType,
    val content: String,
    val mimeType: String? = null,
    val metadata: Map<String, String> = emptyMap()
)

enum class ProcessedFileType {
    IMAGE,
    PDF,
    DOCUMENT,
    TEXT,
    AUDIO,
    VIDEO,
    UNSUPPORTED
}
