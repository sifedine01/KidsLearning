package com.yourcompany.kidslearning.data.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: ProgressEntity)

    @Query("SELECT * FROM progress_table")
    fun getAllProgress(): LiveData<List<ProgressEntity>>

    @Query("SELECT * FROM progress_table WHERE language = :language AND contentType = :contentType AND isCompleted = 1")
    suspend fun getCompletedProgress(language: String, contentType: String): List<ProgressEntity>
}