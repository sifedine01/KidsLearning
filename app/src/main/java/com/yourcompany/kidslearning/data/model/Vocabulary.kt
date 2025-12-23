package com.yourcompany.kidslearning.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Vocabulary(
    val id: Int = 0,
    val word: String,
    val imageFileName: String,
    val soundFileName: String,
    val language: Language,
    val letterId: Int
) : Parcelable