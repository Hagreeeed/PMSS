package com.example.lab7.presentation.theme

import androidx.compose.ui.graphics.Color

/** Кольори станів, однакові для світлої і темної теми: вони стоять на власних підкладках. */
object StatusColors {
    val Ok = Color(0xFF2E9D4F)
    val Warning = Color(0xFFF2A100)
    val Critical = Color(0xFFD93A3A)
    val Neutral = Color(0xFF8A94A6)
    val LampOn = Color(0xFFFFC21A)

    val NormalGradient = listOf(Color(0xFF3949AB), Color(0xFF00838F))
    val CriticalGradient = listOf(Color(0xFFC62828), Color(0xFFEF6C00))
    val StoppedGradient = listOf(Color(0xFF4E5A6B), Color(0xFF78869A))
}
