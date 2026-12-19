package com.example.studypilot.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

data class SelectedFileMeta(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
) {
    val fileName: String
        get() = displayName

    val nama: String
        get() = displayName

    val ukuranByte: Long
        get() = sizeBytes
}

typealias FileTerpilih = SelectedFileMeta

object FileUploadHelper {

    val documentMimeTypes: Array<String> = arrayOf(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain"
    )

    val imageMimeTypes: Array<String> = arrayOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    private val ALLOWED_DOCUMENT_MIME = documentMimeTypes.toSet()

    private val ALLOWED_IMAGE_MIME = imageMimeTypes.toSet()

    fun readFileMeta(context: Context, uri: Uri): SelectedFileMeta {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
        var displayName = "berkas_${System.currentTimeMillis()}"
        var sizeBytes = 0L

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) {
                    cursor.getString(nameIndex)?.let { displayName = it }
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    sizeBytes = cursor.getLong(sizeIndex)
                }
            }
        }

        return SelectedFileMeta(
            uri = uri,
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = sizeBytes
        )
    }

    fun validateSingleDocument(file: SelectedFileMeta): String? {
        if (file.mimeType.isNotBlank() &&
            file.mimeType != "application/octet-stream" &&
            file.mimeType !in ALLOWED_DOCUMENT_MIME
        ) {
            return "Format dokumen harus PDF, DOC/DOCX, PPT/PPTX, atau TXT."
        }

        if (file.sizeBytes > ValidasiInput.MAX_DOCUMENT_BYTES) {
            return "Ukuran dokumen maksimal 20 MB."
        }

        return null
    }

    fun validasiDokumen(file: SelectedFileMeta): String? =
        validateSingleDocument(file)

    fun validateImages(files: List<SelectedFileMeta>): String? {
        if (files.isEmpty()) {
            return "Pilih minimal 1 gambar."
        }

        if (files.size > ValidasiInput.MAX_IMAGE_COUNT) {
            return "Maksimal ${ValidasiInput.MAX_IMAGE_COUNT} gambar dalam satu unggahan."
        }

        for (file in files) {
            if (file.mimeType.isNotBlank() &&
                !file.mimeType.startsWith("image/") &&
                file.mimeType !in ALLOWED_IMAGE_MIME
            ) {
                return "Berkas ${file.displayName} bukan format gambar yang didukung."
            }

            if (file.sizeBytes > ValidasiInput.MAX_IMAGE_BYTES) {
                return "Ukuran gambar ${file.displayName} melebihi batas 5 MB."
            }
        }

        return null
    }

    fun validasiGambar(files: List<SelectedFileMeta>): String? =
        validateImages(files)

    fun createTextPart(value: String): RequestBody =
        value.toRequestBody("text/plain".toMediaTypeOrNull())

    fun uriToMultipartPart(
        context: Context,
        file: SelectedFileMeta,
        partName: String = "files[]"
    ): MultipartBody.Part? {
        return try {
            val bytes = context.contentResolver
                .openInputStream(file.uri)
                ?.use { it.readBytes() }
                ?: return null

            val mediaType = file.mimeType.toMediaTypeOrNull()
            val requestBody = bytes.toRequestBody(mediaType)

            MultipartBody.Part.createFormData(
                name = partName,
                filename = file.displayName,
                body = requestBody
            )
        } catch (_: Exception) {
            null
        }
    }

    fun urisToMultipartParts(
        context: Context,
        files: List<SelectedFileMeta>,
        partName: String = "files[]"
    ): List<MultipartBody.Part> =
        files.mapNotNull { uriToMultipartPart(context, it, partName) }
}