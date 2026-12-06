package com.example.lab7.domain.model

/** Метрика правила і допустимий діапазон порога для неї. */
enum class RuleMetric(val label: String, val unit: String, val min: Float, val max: Float) {
    LUX("Освітленість", "лк", 0f, 100_000f),
    ACCEL_X("Прискорення X", "м/с²", -40f, 40f),
    ACCEL_Y("Прискорення Y", "м/с²", -40f, 40f),
    ACCEL_Z("Прискорення Z", "м/с²", -40f, 40f),
}
