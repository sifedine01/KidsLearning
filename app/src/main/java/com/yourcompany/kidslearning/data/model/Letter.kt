package com.yourcompany.kidslearning.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Letter(
    val id: Int,
    val char: String,
    val language: String,
    val soundFileName: String,
    val tracingPoints: List<List<Float>>,
    val associatedWords: List<Vocabulary>
) : Parcelable