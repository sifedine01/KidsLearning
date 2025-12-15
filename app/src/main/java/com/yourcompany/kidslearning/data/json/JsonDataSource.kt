package com.yourcompany.kidslearning.data.json

import android.content.Context
import android.util.Log // Import Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.model.Letter
import java.io.InputStreamReader

class JsonDataSource(private val context: Context) {

    // Renamed to match usage in Repository, or Repository should be updated.
    // The error was that 'getAllLetters' was called but only 'loadLetters' existed.
    // I will add getAllLetters as a wrapper or alias.

    fun loadLetters(): List<Letter> {
        try {
            val inputStream = context.resources.openRawResource(R.raw.alphabet_data)
            val reader = InputStreamReader(inputStream)
            val listType = object : TypeToken<List<Letter>>() {}.type
            val letters = Gson().fromJson<List<Letter>>(reader, listType)
            Log.d("JsonDataSource", "Successfully loaded ${letters.size} letters.")
            return letters
        } catch (e: Exception) {
            // Log the error message to the Android Logcat
            Log.e("JsonDataSource", "Error loading JSON data: ${e.message}", e)
            return emptyList() // Return empty list instead of crashing
        }
    }

    // ALIAS function to fix the error in LearningRepository
    fun getAllLetters(): List<Letter> {
        return loadLetters()
    }
}