package com.yourcompany.kidslearning.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Letter(
    val id: Int,
    val char: String,
    val language: Language,
    val soundFileName: String,
    val tracingPoints: List<List<Float>> = emptyList(),
    val associatedWords: List<Vocabulary> = emptyList()
) : Parcelable

enum class Language {
    FRENCH, ARABIC
}