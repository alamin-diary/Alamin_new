package com.example.data.preferences

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext

private val Context.tutorDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "tutor_khata_prefs")

class AppPreferencesRepository(private val context: Context) {
  private val appContext = context.applicationContext
  private val fastPrefs by lazy {
    appContext.getSharedPreferences("tutor_khata_fast_prefs", Context.MODE_PRIVATE)
  }

  fun currentThemeModeSync(): AppThemeMode {
    val raw = fastPrefs.getString(KEY_THEME_MODE.name, null)
    return enumValues<AppThemeMode>().firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
  }

  fun currentLanguageSync(): AppLanguage {
    val raw = fastPrefs.getString(KEY_LANGUAGE.name, null)
    return enumValues<AppLanguage>().firstOrNull { it.name == raw } ?: AppLanguage.BENGALI
  }

  fun currentProfilePhotoPathSync(userId: String): String? {
    val path = fastPrefs.getString("profile_photo_path_$userId", null)
    return path?.takeIf { it.isNotBlank() && File(it).exists() }
  }

  fun isProfilePhotoUserManagedSync(userId: String): Boolean {
    return fastPrefs.getBoolean("profile_photo_user_managed_$userId", false)
  }

  val themeModeFlow: Flow<AppThemeMode> =
    appContext.tutorDataStore.data
      .map { prefs ->
        val raw = prefs[KEY_THEME_MODE]
        enumValues<AppThemeMode>().firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
      }
      .onEach { mode ->
        fastPrefs.edit().putString(KEY_THEME_MODE.name, mode.name).apply()
      }

  val languageFlow: Flow<AppLanguage> =
    appContext.tutorDataStore.data
      .map { prefs ->
        val raw = prefs[KEY_LANGUAGE]
        enumValues<AppLanguage>().firstOrNull { it.name == raw } ?: AppLanguage.BENGALI
      }
      .onEach { lang ->
        fastPrefs.edit().putString(KEY_LANGUAGE.name, lang.name).apply()
      }

  fun profilePhotoPathFlow(userId: String): Flow<String?> {
    val prefKeyName = "profile_photo_path_$userId"
    val key = stringPreferencesKey(prefKeyName)
    return appContext.tutorDataStore.data
      .map { prefs ->
        prefs[key]?.takeIf { path -> path.isNotBlank() && File(path).exists() }
      }
      .onEach { validPath ->
        if (validPath != null) {
          fastPrefs.edit().putString(prefKeyName, validPath).apply()
        } else {
          fastPrefs.edit().remove(prefKeyName).apply()
        }
      }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    fastPrefs.edit().putString(KEY_THEME_MODE.name, mode.name).apply()
    appContext.tutorDataStore.edit { prefs -> prefs[KEY_THEME_MODE] = mode.name }
  }

  suspend fun setLanguage(language: AppLanguage) {
    fastPrefs.edit().putString(KEY_LANGUAGE.name, language.name).apply()
    appContext.tutorDataStore.edit { prefs -> prefs[KEY_LANGUAGE] = language.name }
  }

  suspend fun saveProfilePhoto(userId: String, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val decoded =
          AvatarImageUtils.decodeUriToSoftwareBitmap(appContext, uri, maxInputDimen = 720)
            ?: error("Unable to decode selected image from $uri")

        val scaledBitmap = AvatarImageUtils.cropAndScaleSquare(decoded, maxSquareSize = 360)
        val savedPath =
          try {
            persistTeacherAvatarBitmap(userId, scaledBitmap, markUserManaged = true)
          } finally {
            scaledBitmap.recycle()
          }
        savedPath
      }.onFailure { err ->
        Log.e(TAG, "Failed to save profile photo for uri=$uri", err)
      }
    }

  suspend fun removeProfilePhoto(userId: String) =
    withContext(Dispatchers.IO) {
      val prefKeyName = "profile_photo_path_$userId"
      val managedKeyName = "profile_photo_user_managed_$userId"
      fastPrefs.edit().remove(prefKeyName).putBoolean(managedKeyName, true).apply()
      val key = stringPreferencesKey(prefKeyName)
      val managedKey = booleanPreferencesKey(managedKeyName)
      appContext.tutorDataStore.edit { prefs ->
        prefs.remove(key)
        prefs[managedKey] = true
      }
      deleteTeacherAvatarFiles(userId)
    }

  suspend fun importGoogleProfilePhotoIfNeeded(userId: String, photoUrl: String?): Boolean =
    withContext(Dispatchers.IO) {
      if (userId.isBlank() || photoUrl.isNullOrBlank()) return@withContext false

      val prefKeyName = "profile_photo_path_$userId"
      val managedKeyName = "profile_photo_user_managed_$userId"
      val prefsSnapshot = runCatching { appContext.tutorDataStore.data.first() }.getOrNull()
      val isUserManaged =
        fastPrefs.getBoolean(managedKeyName, false) ||
          (prefsSnapshot?.get(booleanPreferencesKey(managedKeyName)) == true)
      if (isUserManaged) return@withContext false

      val existingPath =
        fastPrefs.getString(prefKeyName, null)
          ?: prefsSnapshot?.get(stringPreferencesKey(prefKeyName))
      if (!existingPath.isNullOrBlank() && File(existingPath).exists()) {
        return@withContext false
      }

      val candidates = buildGooglePhotoUrlCandidates(photoUrl)
      var downloadedBitmap: Bitmap? = null
      for (candidate in candidates) {
        val bytes = downloadImageBytes(candidate)
        if (bytes != null) {
          val bmp = AvatarImageUtils.decodeBytesToSquareBitmap(bytes, targetSize = 360)
          if (bmp != null) {
            downloadedBitmap = bmp
            break
          }
        }
      }

      val finalBitmap = downloadedBitmap ?: return@withContext false
      try {
        // Re-check userManaged right before persisting in case user edited photo while downloading
        if (fastPrefs.getBoolean(managedKeyName, false)) {
          return@withContext false
        }
        persistTeacherAvatarBitmap(userId, finalBitmap, markUserManaged = false)
        true
      } catch (e: Exception) {
        Log.w(TAG, "Failed to persist Google profile photo", e)
        false
      } finally {
        finalBitmap.recycle()
      }
    }

  private suspend fun persistTeacherAvatarBitmap(
    userId: String,
    bitmap: Bitmap,
    markUserManaged: Boolean,
  ): String {
    deleteTeacherAvatarFiles(userId)
    val avatarDir = File(appContext.filesDir, "avatars").apply { mkdirs() }
    val targetFile = File(avatarDir, "teacher_${userId}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(targetFile).use { out ->
      bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
    }

    val prefKeyName = "profile_photo_path_$userId"
    val managedKeyName = "profile_photo_user_managed_$userId"
    fastPrefs.edit().apply {
      putString(prefKeyName, targetFile.absolutePath)
      if (markUserManaged) putBoolean(managedKeyName, true)
    }.apply()

    val key = stringPreferencesKey(prefKeyName)
    val managedKey = booleanPreferencesKey(managedKeyName)
    appContext.tutorDataStore.edit { prefs ->
      prefs[key] = targetFile.absolutePath
      if (markUserManaged) prefs[managedKey] = true
    }
    return targetFile.absolutePath
  }

  private fun deleteTeacherAvatarFiles(userId: String) {
    val avatarDir = File(appContext.filesDir, "avatars")
    val filePrefix = "teacher_${userId}_"
    avatarDir.listFiles()?.forEach { oldFile ->
      if (oldFile.name.startsWith(filePrefix)) {
        oldFile.delete()
      }
    }
  }

  private fun buildGooglePhotoUrlCandidates(rawUrl: String): List<String> {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return emptyList()
    val upgraded =
      if (trimmed.contains("googleusercontent.com", ignoreCase = true)) {
        trimmed.replace(GOOGLE_SIZE_SUFFIX_REGEX, "=s400-c")
      } else {
        trimmed
      }
    return if (upgraded != trimmed) listOf(upgraded, trimmed) else listOf(trimmed)
  }

  private fun downloadImageBytes(urlString: String): ByteArray? {
    return runCatching {
      val connection =
        (URL(urlString).openConnection() as HttpURLConnection).apply {
          connectTimeout = 8_000
          readTimeout = 10_000
          instanceFollowRedirects = true
          requestMethod = "GET"
        }
      try {
        if (connection.responseCode !in 200..299) return@runCatching null
        connection.inputStream.use { input ->
          val buffer = ByteArrayOutputStream()
          val chunk = ByteArray(8192)
          var total = 0
          while (true) {
            val read = input.read(chunk)
            if (read <= 0) break
            total += read
            if (total > MAX_DOWNLOAD_BYTES) return@runCatching null
            buffer.write(chunk, 0, read)
          }
          buffer.toByteArray()
        }
      } finally {
        connection.disconnect()
      }
    }.getOrNull()
  }

  private companion object {
    const val TAG = "AppPreferencesRepo"
    const val MAX_DOWNLOAD_BYTES = 5 * 1024 * 1024
    val GOOGLE_SIZE_SUFFIX_REGEX = Regex("=s\\d+(-c)?$")
    val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    val KEY_LANGUAGE = stringPreferencesKey("language")
  }
}
