package com.yourcompany.kidslearning.data.repository

import com.yourcompany.kidslearning.data.database.ProgressDao
import com.yourcompany.kidslearning.data.database.ProgressEntity
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Letter
import androidx.lifecycle.LiveData

class LearningRepository(
    private val jsonDataSource: JsonDataSource,
    private val progressDao: ProgressDao
) {

    private val allLetters: List<Letter> by lazy {
        jsonDataSource.getAllLetters()
    }

    suspend fun saveProgress(letterId: Int, language: String, isCompleted: Boolean, contentType: String) {
        val progress = ProgressEntity(
            letterId = letterId,
            language = language,
            isCompleted = isCompleted,
            contentType = contentType
        )
        progressDao.saveProgress(progress)
    }

    fun getLetters(language: String): List<Letter> {
        return allLetters.filter { it.language == language }
    }

    fun getLetterById(letterId: Int): Letter? {
        return allLetters.find { it.id == letterId }
    }

    fun getAllVocabulary(): List<com.yourcompany.kidslearning.data.model.Vocabulary> {
        return allLetters.flatMap { letter ->
            letter.associatedWords.mapIndexed { index, vocab ->
                vocab.copy(
                    id = letter.id * 100 + index,
                    language = letter.language
                )
            }
        }
    }

    fun getAllProgress(): LiveData<List<ProgressEntity>> {
        return progressDao.getAllProgress()
    }

    suspend fun getCompletionPercentage(language: String, contentType: String): Int {
        val allContentInLanguage = allLetters.filter { it.language == language }
        val totalCount = allContentInLanguage.size

        if (totalCount == 0) return 0

        val completedProgressList = progressDao.getCompletedProgress(language, contentType)

        val completedUniqueIds = completedProgressList.map { it.letterId }.toSet()
        val completedCount = completedUniqueIds.size

        return (completedCount * 100) / totalCount
    }
}