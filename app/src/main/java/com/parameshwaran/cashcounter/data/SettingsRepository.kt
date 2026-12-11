package com.parameshwaran.cashcounter.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

/**
 * App settings: extra note values the user added, and custom photos for notes.
 * Photos chosen from the gallery are copied (downscaled) into app-private storage,
 * so they keep working even if the original is deleted and need no permissions.
 */
class SettingsRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("cash_counter_settings", Context.MODE_PRIVATE)
    private val imageDir = File(context.filesDir, "note_images").apply { mkdirs() }

    fun customNotes(): Set<Int> =
        prefs.getStringSet(KEY_CUSTOM_NOTES, emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()

    fun setCustomNotes(values: Set<Int>) {
        prefs.edit().putStringSet(KEY_CUSTOM_NOTES, values.map { it.toString() }.toSet()).apply()
    }

    /** Map of denomination key ("n500") to the absolute path of its photo. */
    fun noteImages(): Map<String, String> =
        imageDir.listFiles().orEmpty()
            .filter { it.isFile && it.name.endsWith(".jpg") }
            .associate { it.nameWithoutExtension to it.absolutePath }

    /** Copies the picked image into app storage as a small JPEG. Returns false on failure. */
    fun saveNoteImage(key: String, uri: Uri): Boolean = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return false
        val tmp = File(imageDir, "$key.tmp")
        tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        bitmap.recycle()
        tmp.renameTo(File(imageDir, "$key.jpg").also { it.delete() })
    }.getOrDefault(false)

    fun removeNoteImage(key: String) {
        File(imageDir, "$key.jpg").delete()
    }

    companion object {
        private const val KEY_CUSTOM_NOTES = "custom_notes"
        private const val MAX_SIDE = 800
    }
}
