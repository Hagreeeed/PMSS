package com.example.lab7.presentation.root

/** Кореневий екран: показує помилки системи незалежно від відкритої вкладки. */
data class RootState(val running: Boolean = false)

/** Дій користувача на кореневому рівні немає: навігацію тримає AppRoot. */
sealed interface RootAction

sealed interface RootEvent {
    data class ShowMessage(val text: String) : RootEvent
}
