package com.supplerhino.uppercask.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.Base64
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Label photos are copied into private app storage and downscaled, so backups stay a
 * sensible size and the originals never leave the user's gallery. Only the generated
 * file name is stored in the log itself.
 */
class PhotoStore(private val context: Context) {

    private val directory: File get() = File(context.filesDir, PHOTO_DIR)

    fun listFiles(): Set<String> =
        directory.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".jpg") }
            ?.map { it.name }
            ?.toSet()
            ?: emptySet()

    fun readBase64(fileName: String): String? {
        if (!SAFE_NAME.matches(fileName)) return null
        return runCatching {
            val file = File(directory, fileName)
            if (!file.exists()) return@runCatching null
            Base64.getEncoder().encodeToString(file.readBytes())
        }.getOrNull()
    }

    suspend fun writeBase64(fileName: String, base64: String): Boolean = withContext(Dispatchers.IO) {
        if (!SAFE_NAME.matches(fileName)) return@withContext false
        runCatching {
            val bytes = Base64.getDecoder().decode(base64)
            if (bytes.isEmpty() || bytes.size > BackupCodec.MAX_PHOTO_BYTES) return@runCatching false
            if (!directory.exists() && !directory.mkdirs()) return@runCatching false
            val target = File(directory, fileName)
            val temp = File(directory, "$fileName.tmp")
            temp.writeBytes(bytes)
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            evict(fileName)
            true
        }.getOrDefault(false)
    }

    fun delete(fileName: String?) {
        if (fileName.isNullOrBlank() || !SAFE_NAME.matches(fileName)) return
        evict(fileName)
        runCatching { File(directory, fileName).delete() }
    }

    fun deleteAll() {
        photoCache.evictAll()
        runCatching {
            directory.listFiles()?.forEach { file ->
                if (file.isFile) file.delete()
            }
        }
    }

    /** Removes photos (and any leftover temp files) that no surviving log points at. */
    fun cleanupExcept(keep: Set<String>) {
        runCatching {
            directory.listFiles()?.forEach { file ->
                if (!file.isFile) return@forEach
                when {
                    file.name.endsWith(".tmp") -> file.delete()
                    file.name.endsWith(".jpg") && file.name !in keep -> delete(file.name)
                }
            }
        }
    }

    /**
     * Copies an image chosen by the user into private storage, downscaling it and
     * applying EXIF rotation first. Returns the new file name, or null on failure.
     */
    suspend fun importFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val original = context.contentResolver.openInputStream(uri)?.use { stream ->
                readBounded(stream, MAX_INPUT_BYTES)
            } ?: return@runCatching null
            if (original.isEmpty()) return@runCatching null

            val bitmap = decodeDownscaled(original, MAX_DIMENSION) ?: return@runCatching null
            val output = ByteArrayOutputStream()
            val compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, PHOTO_QUALITY, output)
            bitmap.recycle()
            if (!compressed) return@runCatching null

            val bytes = output.toByteArray()
            if (bytes.isEmpty() || bytes.size > BackupCodec.MAX_PHOTO_BYTES) return@runCatching null
            if (!directory.exists() && !directory.mkdirs()) return@runCatching null

            val fileName = "photo-${UUID.randomUUID()}.jpg"
            val temp = File(directory, "$fileName.tmp")
            temp.writeBytes(bytes)
            val target = File(directory, fileName)
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            fileName
        }.getOrNull()
    }

    suspend fun loadImageBitmap(fileName: String?, maxSizePx: Int = 1000): ImageBitmap? {
        if (fileName.isNullOrBlank() || !SAFE_NAME.matches(fileName)) return null
        val cacheKey = "$fileName@$maxSizePx"
        photoCache.get(cacheKey)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val file = File(directory, fileName)
                if (!file.exists()) return@runCatching null
                val bitmap = decodeFromFile(file, maxSizePx) ?: return@runCatching null
                val image = bitmap.asImageBitmap()
                photoCache.put(cacheKey, image)
                image
            }.getOrNull()
        }
    }

    private fun decodeFromFile(file: File, maxDim: Int): Bitmap? = runCatching {
        val bytes = file.readBytes()
        if (bytes.isEmpty()) return@runCatching null
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return@runCatching null

        var sample = 1
        while (max(options.outWidth, options.outHeight) / (sample * 2) >= maxDim) sample *= 2
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
    }.getOrNull()

    private fun decodeDownscaled(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDim) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null

        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        bitmap = applyOrientation(bitmap, orientation)

        val longest = max(bitmap.width, bitmap.height)
        if (longest > maxDim) {
            val scale = maxDim.toFloat() / longest
            val scaled = bitmap.scale(
                (bitmap.width * scale).roundToInt().coerceAtLeast(1),
                (bitmap.height * scale).roundToInt().coerceAtLeast(1),
            )
            if (scaled !== bitmap) bitmap.recycle()
            bitmap = scaled
        }
        return bitmap
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return runCatching {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        }.getOrDefault(bitmap)
    }

    /** Reads at most [maxBytes] so an enormous source photo cannot exhaust memory. */
    private fun readBounded(stream: InputStream, maxBytes: Int): ByteArray? {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    /** Cache entries are keyed "file@size"; remove every size variant of one file. */
    private fun evict(fileName: String) {
        val prefix = "$fileName@"
        photoCache.snapshot().keys.filter { it.startsWith(prefix) }.forEach { photoCache.remove(it) }
    }

    companion object {
        const val PHOTO_DIR = "label-photos"
        private const val MAX_DIMENSION = 1280
        private const val PHOTO_QUALITY = 82
        private const val MAX_INPUT_BYTES = 32 * 1024 * 1024
        private val SAFE_NAME = Regex("^[A-Za-z0-9_-]{1,80}\\.jpg$")

        private val photoCache = LruCache<String, ImageBitmap>(48)
    }
}
