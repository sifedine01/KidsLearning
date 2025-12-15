package com.yourcompany.kidslearning.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_table")
data class ProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val letterId: Int,
    val language: String,
    val isCompleted: Boolean,
    val contentType: String
)

object ContentType {
    const val LETTER = "LETTER"
    const val WORD = "WORD"
}