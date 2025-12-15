package com.yourcompany.kidslearning.utils

import android.content.Context
import androidx.core.content.edit

object ProgressManager {
    private const val PREFS_NAME = "GameProgressPrefs"

    fun getCurrentIndex(context: Context, key: String): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(key, 0) // يبدأ من المؤشر 0 افتراضياً
    }

    fun saveCurrentIndex(context: Context, key: String, index: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(key, index)
        }
    }

    fun resetProgress(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(key, 0)
        }
    }

    // مفاتيح لتحديد المسار
    fun getTracingKey(language: String) = "${language}_TRACING_INDEX"
    fun getSpellingKey(language: String) = "${language}_SPELLING_INDEX"
}