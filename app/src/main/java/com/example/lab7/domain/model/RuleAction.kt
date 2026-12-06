package com.example.lab7.domain.model

enum class RuleAction(val label: String) {
    VIBRATE("вібрація"),
    LAMP_ON("увімкнути лампу"),
    BLE_ALERT("сигнал на BLE-хаб"),
}
