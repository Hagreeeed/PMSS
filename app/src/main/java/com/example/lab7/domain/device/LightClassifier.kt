package com.example.lab7.domain.device

import com.example.lab7.domain.model.Prediction

interface LightClassifier : AutoCloseable {
    val windowSize: Int
    fun classify(window: FloatArray): Prediction
}
