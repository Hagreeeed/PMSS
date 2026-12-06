package com.example.lab7.domain.system

/** Технічні інтервали конвеєра. Те, що має сенс змінювати користувачу, лежить в AlertSettings. */
data class PipelineConfig(
    val tickMs: Long = 50,
    val predictEveryTicks: Int = 4,
    val recordMs: Long = 2_000,
    val fastRecordMs: Long = 500,
    val remotePollMs: Long = 3_000,
    /** Скільки прогнозів поспіль модель має бачити затемнення, щоб система йому повірила. */
    val shadowVotes: Int = 3,
    /** Затемнення підтверджується, лише якщо світло нижче цієї частки від максимуму у вікні. */
    val shadowDropRatio: Float = 0.7f,
    val logSize: Int = 30,
)
