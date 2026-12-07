package com.example.data.media

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class NoteMediaBlock(
    val id: String = UUID.randomUUID().toString(),
    val imagePath: String,
    val text: String = ""
)

data class NoteDocumentData(
    val leadingText: String = "",
    val blocks: List<NoteMediaBlock> = emptyList()
)

object NoteMediaHelper {

    private const val IMAGES_DIR = "note_images"
    const val MAX_NOTE_IMAGES = 10

    fun encodeImagePaths(paths: List<String>): String {
        if (paths.isEmpty()) return ""
        val array = JSONArray()
        paths.forEach { array.put(it) }
        return array.toString()
    }

    fun decodeImagePaths(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val path = array.optString(i)
                    if (path.isNotBlank()) add(path)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeMediaDocument(leadingText: String, blocks: List<NoteMediaBlock>): String {
        if (leadingText.isBlank() && blocks.isEmpty()) return ""
        val blocksArray = JSONArray()
        blocks.take(MAX_NOTE_IMAGES).forEach { block ->
            val obj = JSONObject().apply {
                put("id", block.id)
                put("imagePath", block.imagePath)
                put("text", block.text)
            }
            blocksArray.put(obj)
        }
        return JSONObject().apply {
            put("leadingText", leadingText)
            put("blocks", blocksArray)
        }.toString()
    }

    fun encodeMediaBlocks(blocks: List<NoteMediaBlock>): String {
        if (blocks.isEmpty()) return ""
        val array = JSONArray()
        blocks.take(MAX_NOTE_IMAGES).forEach { block ->
            val obj = JSONObject().apply {
                put("id", block.id)
                put("imagePath", block.imagePath)
                put("text", block.text)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeMediaDocument(
        contentBlocksRaw: String,
        legacyContent: String,
        legacyImagePathsRaw: String
    ): NoteDocumentData {
        val trimmed = contentBlocksRaw.trim()
        if (trimmed.startsWith("{")) {
            try {
                val root = JSONObject(trimmed)
                val leading = root.optString("leadingText", "")
                val array = root.optJSONArray("blocks") ?: JSONArray()
                val parsed = buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val imagePath = obj.optString("imagePath")
                        if (imagePath.isNotBlank()) {
                            add(
                                NoteMediaBlock(
                                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                    imagePath = imagePath,
                                    text = obj.optString("text", "")
                                )
                            )
                        }
                    }
                }.take(MAX_NOTE_IMAGES)
                return NoteDocumentData(leadingText = leading, blocks = parsed)
            } catch (_: Exception) {
                // Fallback below
            }
        }

        val legacyBlocks = decodeMediaBlocks(contentBlocksRaw, legacyContent, legacyImagePathsRaw)
        return if (legacyBlocks.isNotEmpty()) {
            NoteDocumentData(leadingText = "", blocks = legacyBlocks)
        } else {
            NoteDocumentData(leadingText = legacyContent, blocks = emptyList())
        }
    }

    fun decodeMediaBlocks(
        contentBlocksRaw: String,
        legacyContent: String,
        legacyImagePathsRaw: String
    ): List<NoteMediaBlock> {
        val trimmed = contentBlocksRaw.trim()
        if (trimmed.startsWith("{")) {
            return decodeMediaDocument(contentBlocksRaw, legacyContent, legacyImagePathsRaw).blocks
        }
        if (trimmed.isNotBlank()) {
            try {
                val array = JSONArray(trimmed)
                val parsed = buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val imagePath = obj.optString("imagePath")
                        if (imagePath.isNotBlank()) {
                            add(
                                NoteMediaBlock(
                                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                    imagePath = imagePath,
                                    text = obj.optString("text", "")
                                )
                            )
                        }
                    }
                }.take(MAX_NOTE_IMAGES)
                if (parsed.isNotEmpty()) return parsed
            } catch (_: Exception) {
                // Fallback to legacy fields
            }
        }

        val legacyPaths = decodeImagePaths(legacyImagePathsRaw).take(MAX_NOTE_IMAGES)
        if (legacyPaths.isEmpty()) return emptyList()

        return legacyPaths.mapIndexed { index, path ->
            NoteMediaBlock(
                imagePath = path,
                text = if (index == 0) legacyContent else ""
            )
        }
    }

    fun combineDocumentText(leadingText: String, blocks: List<NoteMediaBlock>): String {
        return buildList {
            if (leadingText.isNotBlank()) add(leadingText.trim())
            blocks.forEach { block ->
                if (block.text.isNotBlank()) add(block.text.trim())
            }
        }.joinToString("\n\n")
    }

    fun combineBlocksText(blocks: List<NoteMediaBlock>): String {
        return blocks
            .mapNotNull { block -> block.text.trim().takeIf { it.isNotEmpty() } }
            .joinToString("\n\n")
    }

    fun saveImageFromUri(context: Context, sourceUri: Uri): String? {
        return try {
            val dir = File(context.filesDir, IMAGES_DIR)
            if (!dir.exists()) dir.mkdirs()

            val mimeType = context.contentResolver.getType(sourceUri) ?: "image/jpeg"
            val ext = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                mimeType.contains("gif", ignoreCase = true) -> "gif"
                else -> "jpg"
            }

            val destFile = File(dir, "note_img_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun createCameraImageTarget(context: Context): Pair<File, Uri>? {
        return try {
            val dir = File(context.filesDir, IMAGES_DIR)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "note_cam_${UUID.randomUUID()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            file to uri
        } catch (_: Exception) {
            null
        }
    }

    fun deleteImageFile(path: String) {
        try {
            val file = File(path)
            if (file.exists() && file.parentFile?.name == IMAGES_DIR) {
                file.delete()
            }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun copySelectedTextToClipboard(context: Context, selectedText: String): Boolean {
        val clean = selectedText.trim()
        if (clean.isEmpty()) {
            Toast.makeText(context, "Belum ada teks yang diblok", Toast.LENGTH_SHORT).show()
            return false
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Teks Catatan", clean))
        Toast.makeText(context, "Teks berhasil disalin", Toast.LENGTH_SHORT).show()
        return true
    }

    fun copyNoteTextToClipboard(context: Context, title: String, content: String): Boolean {
        val parts = buildList {
            if (title.isNotBlank()) add(title.trim())
            if (content.isNotBlank()) add(content.trim())
        }
        val textToCopy = parts.joinToString("\n\n")
        if (textToCopy.isBlank()) {
            Toast.makeText(context, "Catatan masih kosong untuk disalin", Toast.LENGTH_SHORT).show()
            return false
        }

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Catatan", textToCopy))
        Toast.makeText(context, "Catatan berhasil disalin ke papan klip", Toast.LENGTH_SHORT).show()
        return true
    }

    fun copyImageToClipboard(context: Context, imagePath: String): Boolean {
        val file = File(imagePath)
        if (!file.exists()) {
            Toast.makeText(context, "Gambar tidak ditemukan", Toast.LENGTH_SHORT).show()
            return false
        }
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newUri(context.contentResolver, "Gambar Catatan", uri)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Gambar disalin ke papan klip", Toast.LENGTH_SHORT).show()
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Gagal menyalin gambar", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun copyBlocksToClipboard(
        context: Context,
        blocks: List<NoteMediaBlock>
    ): Boolean {
        if (blocks.isEmpty()) {
            Toast.makeText(context, "Pilih gambar atau tulisan terlebih dahulu", Toast.LENGTH_SHORT).show()
            return false
        }
        val combinedText = combineBlocksText(blocks)
        val imagePaths = blocks.map { it.imagePath }
        return copyNoteAndImagesToClipboard(
            context = context,
            title = "",
            content = combinedText,
            imagePaths = imagePaths
        )
    }

    fun copyNoteAndImagesToClipboard(
        context: Context,
        title: String,
        content: String,
        imagePaths: List<String>
    ): Boolean {
        val parts = buildList {
            if (title.isNotBlank()) add(title.trim())
            if (content.isNotBlank()) add(content.trim())
        }
        val textToCopy = parts.joinToString("\n\n")
        val existingFiles = imagePaths.map { File(it) }.filter { it.exists() }

        if (textToCopy.isBlank() && existingFiles.isEmpty()) {
            Toast.makeText(context, "Catatan masih kosong untuk disalin", Toast.LENGTH_SHORT).show()
            return false
        }

        if (existingFiles.isEmpty()) {
            return copyNoteTextToClipboard(context, title, content)
        }

        if (textToCopy.isBlank() && existingFiles.size == 1) {
            return copyImageToClipboard(context, existingFiles.first().absolutePath)
        }

        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val mimeTypes = buildList {
                if (textToCopy.isNotBlank()) add("text/plain")
                add("image/*")
            }.toTypedArray()

            val firstUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                existingFiles.first()
            )

            val clipData = if (textToCopy.isNotBlank()) {
                ClipData("Catatan & Gambar", mimeTypes, ClipData.Item(textToCopy)).apply {
                    existingFiles.forEach { file ->
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        addItem(ClipData.Item(uri))
                    }
                }
            } else {
                ClipData("Gambar Catatan", arrayOf("image/*"), ClipData.Item(firstUri)).apply {
                    existingFiles.drop(1).forEach { file ->
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        addItem(ClipData.Item(uri))
                    }
                }
            }

            clipboard.setPrimaryClip(clipData)
            val toastMsg = if (textToCopy.isBlank()) {
                "${existingFiles.size} gambar disalin ke papan klip"
            } else {
                "Gambar & tulisan berhasil disalin"
            }
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            true
        } catch (_: Exception) {
            if (textToCopy.isNotBlank()) {
                copyNoteTextToClipboard(context, title, content)
            } else {
                false
            }
        }
    }
}
