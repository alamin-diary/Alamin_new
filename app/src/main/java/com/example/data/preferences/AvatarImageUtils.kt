package com.example.data.preferences

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AvatarImageUtils {
  private const val MAX_STUDENT_BASE64_LENGTH = 32_000

  fun decodeUriToSoftwareBitmap(context: Context, uri: Uri, maxInputDimen: Int = 720): Bitmap? {
    val appContext = context.applicationContext
    val tempFile = File.createTempFile("pick_avatar_", ".img", appContext.cacheDir)
    return try {
      val copied = copyUriToTempFile(appContext, uri, tempFile)

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val primary =
          runCatching {
            val source =
              if (copied && tempFile.length() > 0L) ImageDecoder.createSource(tempFile)
              else ImageDecoder.createSource(appContext.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
              decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
              val longest = max(info.size.width, info.size.height)
              if (longest > maxInputDimen) {
                val scale = maxInputDimen.toFloat() / longest.toFloat()
                decoder.setTargetSize(
                  (info.size.width * scale).toInt().coerceAtLeast(1),
                  (info.size.height * scale).toInt().coerceAtLeast(1),
                )
              }
            }
          }.getOrNull()
        if (primary != null) return primary
      }

      if (!copied || tempFile.length() == 0L) return null
      decodeFileWithExif(tempFile, maxInputDimen)
    } finally {
      tempFile.delete()
    }
  }

  fun decodeBytesToSquareBitmap(bytes: ByteArray, targetSize: Int): Bitmap? {
    if (bytes.isEmpty()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while ((bounds.outWidth / sampleSize) > targetSize * 2 && (bounds.outHeight / sampleSize) > targetSize * 2) {
      sampleSize *= 2
    }
    val opts =
      BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
    return cropAndScaleSquare(raw, targetSize)
  }

  fun cropAndScaleSquare(decoded: Bitmap, maxSquareSize: Int): Bitmap {
    val squareCrop = centerCropSquare(decoded)
    if (squareCrop != decoded) decoded.recycle()

    val finalSize = min(squareCrop.width, maxSquareSize).coerceAtLeast(1)
    return if (squareCrop.width != finalSize || squareCrop.height != finalSize) {
      Bitmap.createScaledBitmap(squareCrop, finalSize, finalSize, true).also {
        if (it != squareCrop) squareCrop.recycle()
      }
    } else {
      squareCrop
    }
  }

  suspend fun encodeStudentPhotoBase64(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val decoded =
          decodeUriToSoftwareBitmap(context, uri, maxInputDimen = 512)
            ?: error("Unable to decode selected image")
        val target144 = cropAndScaleSquare(decoded, 144)
        try {
          var encoded = compressBitmapToBase64(target144, quality = 74)
          if (encoded.length > MAX_STUDENT_BASE64_LENGTH) {
            encoded = compressBitmapToBase64(target144, quality = 56)
          }
          if (encoded.length > MAX_STUDENT_BASE64_LENGTH) {
            val target108 = Bitmap.createScaledBitmap(target144, 108, 108, true)
            try {
              encoded = compressBitmapToBase64(target108, quality = 55)
            } finally {
              if (target108 != target144) target108.recycle()
            }
          }
          require(encoded.isNotBlank() && encoded.length <= MAX_STUDENT_BASE64_LENGTH) {
            "Image size exceeds cloud thumbnail limit"
          }
          encoded
        } finally {
          target144.recycle()
        }
      }
    }

  private fun compressBitmapToBase64(bitmap: Bitmap, quality: Int): String {
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
  }

  private fun decodeFileWithExif(file: File, maxDimen: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while ((bounds.outWidth / sampleSize) > maxDimen || (bounds.outHeight / sampleSize) > maxDimen) {
      sampleSize *= 2
    }

    val decodeOpts =
      BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
    val raw = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null
    val degrees = readExifRotationDegrees(file)
    return if (degrees != 0f) {
      val matrix = Matrix().apply { postRotate(degrees) }
      Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
        if (it != raw) raw.recycle()
      }
    } else {
      raw
    }
  }

  private fun copyUriToTempFile(appContext: Context, uri: Uri, target: File): Boolean {
    return runCatching {
      val resolver = appContext.contentResolver
      val input =
        runCatching { resolver.openInputStream(uri) }.getOrNull()
          ?: runCatching {
            resolver.openTypedAssetFileDescriptor(uri, "image/*", null)?.createInputStream()
          }.getOrNull()
          ?: runCatching { resolver.openAssetFileDescriptor(uri, "r")?.createInputStream() }
            .getOrNull()
          ?: runCatching {
            resolver.openFileDescriptor(uri, "r")?.let { pfd ->
              android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd)
            }
          }.getOrNull()
      if (input == null) return false
      input.use { src ->
        FileOutputStream(target).use { dst ->
          src.copyTo(dst)
        }
      }
      target.length() > 0L
    }.getOrDefault(false)
  }

  private fun readExifRotationDegrees(file: File): Float {
    return runCatching {
      val exif = ExifInterface(file.absolutePath)
      when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
      }
    }.getOrDefault(0f)
  }

  private fun centerCropSquare(source: Bitmap): Bitmap {
    val size = min(source.width, source.height)
    if (size <= 0 || source.width == source.height) return source
    val x = (source.width - size) / 2
    val y = (source.height - size) / 2
    return Bitmap.createBitmap(source, x, y, size, size)
  }
}
