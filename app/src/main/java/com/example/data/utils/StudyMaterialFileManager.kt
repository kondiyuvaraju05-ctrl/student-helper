package com.example.data.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class CopiedStudyFile(
    val fileName: String,
    val localFilePath: String,
    val mimeType: String,
    val fileSizeBytes: Long
)

object StudyMaterialFileManager {
    private const val MATERIALS_DIR = "study_materials"
    private const val MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L // 50 MB safety cap

    val MATERIAL_CATEGORIES: List<String> = listOf(
        "Lecture Notes",
        "PDF Book",
        "Lab Manual",
        "Slides",
        "Past Papers",
        "Handwritten Notes"
    )

    val SUPPORTED_DOCUMENT_MIMES: Array<String> = arrayOf(
        "application/pdf",
        "text/plain",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "image/*"
    )

    fun queryDisplayName(context: Context, uri: Uri): String {
        var displayName: String? = null
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        displayName = cursor.getString(idx)
                    }
                }
            }
        } catch (_: Exception) {
            // Fall back to URI segment
        }
        return displayName?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "study_material.pdf"
    }

    fun inferMimeType(context: Context, uri: Uri, fileName: String): String {
        val resolved = context.contentResolver.getType(uri)
        if (!resolved.isNullOrBlank() && resolved != "application/octet-stream") {
            return resolved
        }
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return when (ext) {
            "pdf" -> "application/pdf"
            "txt", "md" -> "text/plain"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            else -> "application/pdf"
        }
    }

    suspend fun copyUriToPrivateStorage(
        context: Context,
        sourceUri: Uri
    ): Result<CopiedStudyFile> = withContext(Dispatchers.IO) {
        try {
            val originalName = queryDisplayName(context, sourceUri)
            val mimeType = inferMimeType(context, sourceUri, originalName)
            val safeName = originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetDir = File(context.filesDir, MATERIALS_DIR).apply { mkdirs() }
            val uniqueFile = File(targetDir, "${System.currentTimeMillis()}_$safeName")

            var totalBytes = 0L
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(IllegalStateException("Unable to read the selected file."))

            inputStream.use { input ->
                FileOutputStream(uniqueFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_FILE_SIZE_BYTES) {
                            output.close()
                            uniqueFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("File exceeds the 50 MB size limit.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }

            if (totalBytes == 0L) {
                uniqueFile.delete()
                return@withContext Result.failure(IllegalArgumentException("The selected file is empty."))
            }

            Result.success(
                CopiedStudyFile(
                    fileName = originalName,
                    localFilePath = uniqueFile.absolutePath,
                    mimeType = mimeType,
                    fileSizeBytes = totalBytes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteLocalFile(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // Best-effort cleanup
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.2f MB", mb)
    }

    fun fileTypeBadge(mimeType: String, fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").uppercase(Locale.US)
        return when {
            mimeType == "application/pdf" || ext == "PDF" -> "PDF"
            mimeType.startsWith("image/") -> "IMG"
            mimeType.startsWith("text/") || ext == "TXT" || ext == "MD" -> "NOTE"
            mimeType.contains("presentation") || ext == "PPT" || ext == "PPTX" -> "SLIDES"
            mimeType.contains("word") || ext == "DOC" || ext == "DOCX" -> "DOC"
            ext.isNotBlank() && ext.length <= 4 -> ext
            else -> "FILE"
        }
    }

    fun openWithExternalApp(context: Context, filePath: String, mimeType: String): Boolean {
        return try {
            val file = File(filePath)
            if (!file.exists()) return false
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open study material"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareMaterialFile(context: Context, filePath: String, mimeType: String, title: String): Boolean {
        return try {
            val file = File(filePath)
            if (!file.exists()) return false
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share study material"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
