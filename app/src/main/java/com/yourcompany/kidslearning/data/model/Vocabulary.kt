package com.yourcompany.kidslearning.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Vocabulary(
    val word: String,
    val imageFileName: String
) : Parcelable