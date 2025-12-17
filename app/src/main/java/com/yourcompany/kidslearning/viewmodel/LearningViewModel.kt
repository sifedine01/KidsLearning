package com.yourcompany.kidslearning.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.repository.LearningRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LearningViewModel(private val repository: LearningRepository) : ViewModel() {

    fun loadLetters(language: String) = liveData(Dispatchers.IO) {
        emit(repository.getLetters(language))
    }

    fun getLettersByLanguage(language: String) = liveData(Dispatchers.IO) {
        emit(repository.getLetters(language))
    }

    fun getLetterById(letterId: Int) = liveData(Dispatchers.IO) {
        emit(repository.getLetterById(letterId))
    }

    fun getAllVocabulary() = liveData(Dispatchers.IO) {
        emit(repository.getAllVocabulary())
    }

    fun markLetterComplete(letterId: Int, language: String, contentType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(letterId, language, true, contentType)
        }
    }

    fun markLetterCompleted(letterId: Int, language: String, contentType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(letterId, language, true, contentType)
        }
    }

    fun markWordCompleted(wordId: Int, language: String, contentType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(wordId, language, true, contentType)
        }
    }

    fun getAllProgress() = repository.getAllProgress()

    fun getProgressPercentage(language: String, contentType: String) = liveData(Dispatchers.IO) {
        val percentage = repository.getCompletionPercentage(language, contentType)
        emit(percentage)
    }
}