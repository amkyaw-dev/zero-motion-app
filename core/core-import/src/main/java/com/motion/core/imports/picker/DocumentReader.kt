package com.motion.core.imports.picker

import android.content.Context
import android.net.Uri
import java.io.IOException

/**
 * Safely copies a content [Uri] into memory.
 */
class DocumentReader(private val context: Context) {

    /**
     * Reads the whole document into a [ByteArray]. Throws [IOException] when the
     * stream cannot be opened or read.
     */
    @Throws(IOException::class)
    fun readBytes(uri: Uri): ByteArray =
        context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = java.io.ByteArrayOutputStream()
            val chunk = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(chunk)
                if (read == -1) break
                buffer.write(chunk, 0, read)
            }
            buffer.toByteArray()
        } ?: throw IOException("Could not open $uri")

    private companion object {
        const val DEFAULT_BUFFER_SIZE = 8192
    }
}