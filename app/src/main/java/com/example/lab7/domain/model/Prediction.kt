package com.example.lab7.domain.model

data class Prediction(val lightClass: LightClass, val probabilities: List<Float>) {
    val confidence: Float get() = probabilities[lightClass.ordinal]

    /** Клас, якому система довіряє при заданій мінімальній упевненості. */
    fun accepted(minConfidence: Float): LightClass? = lightClass.takeIf { confidence >= minConfidence }
}
