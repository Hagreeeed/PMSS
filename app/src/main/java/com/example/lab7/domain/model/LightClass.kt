package com.example.lab7.domain.model

/** Класи моделі ЛР6 у порядку виходів тензора. */
enum class LightClass(val label: String) {
    STABLE("Стабільне світло"),
    CHANGING("Зміна освітленості"),
    SHADOW("Різке затемнення"),
}
