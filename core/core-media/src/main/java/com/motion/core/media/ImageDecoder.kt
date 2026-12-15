package com.motion.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Decodes image assets with downsampling so huge photos are never held in
 * memory at full resolution.
 */
class ImageDecoder(private val context: Context) {

    fun decode(uri: Uri, maxWidth: Int = 1920, maxHeight: Int = 1080): Bitmap? = withContextSync(uri, maxWidth, maxHeight)

    private fun withContextSync(uri: Uri, maxWidth: Int, maxHeight: Int): Bitmap? {
        val bytes = readBytes(uri) ?: return null
        // First pass: bounds only.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxWidth * 2 && bounds.outHeight / sample > maxHeight * 2) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return debuggableDecode(bytes, options)
    }

    private fun readBytes(uri: Uri): ByteArray? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
    }.getOrNull()

    private fun debuggableDecode(bytes: ByteArray, options: BitmapFactory.Options): Bitmap? =
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

    /**
     * Convenience for assets already imported into app storage as a path.
     */
    suspend fun decode(path: String, maxWidth: Int = 1920, maxHeight: Int = 1080): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxWidth * 2 && bounds.outHeight / sample > maxHeight * 2) {
                sample *= 2
            }
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
        }.getOrNull()
    }
}