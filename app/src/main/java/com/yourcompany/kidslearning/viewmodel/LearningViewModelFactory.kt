package com.yourcompany.kidslearning.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.yourcompany.kidslearning.data.database.ProgressDao
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.repository.LearningRepository

class LearningViewModelFactory(
    private val jsonDataSource: JsonDataSource,
    private val progressDao: ProgressDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LearningViewModel::class.java)) {
            val repository = LearningRepository(jsonDataSource, progressDao)
            @Suppress("UNCHECKED_CAST")
            return LearningViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}