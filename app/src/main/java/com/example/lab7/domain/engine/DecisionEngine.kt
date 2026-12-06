package com.example.lab7.domain.engine

import com.example.lab7.domain.model.formatNumber

/**
 * Поріг недостатнього освітлення з гістерезисом: увімкнення нижче [onBelow], вимкнення від [offAt].
 * Новий стан приймається тільки після того, як умова тримається [confirmMs].
 * Пороги можна змінити під час роботи через [configure].
 */
class DecisionEngine(
    onBelow: Float = 300f,
    offAt: Float = 350f,
    confirmMs: Long = 1_000,
) {
    var onBelow = onBelow
        private set
    var offAt = offAt
        private set
    var confirmMs = confirmMs
        private set

    private var active = false
    private var candidate: Boolean? = null
    private var candidateSince = 0L

    init {
        configure(onBelow, offAt, confirmMs)
    }

    fun configure(onBelow: Float, offAt: Float, confirmMs: Long) {
        require(onBelow.isFinite() && offAt.isFinite() && onBelow >= 0f && offAt > onBelow && confirmMs >= 0) {
            "Некоректні пороги: on=$onBelow off=$offAt confirm=$confirmMs"
        }
        if (onBelow != this.onBelow || offAt != this.offAt) candidate = null
        this.onBelow = onBelow
        this.offAt = offAt
        this.confirmMs = confirmMs
    }

    fun reset() {
        active = false
        candidate = null
    }

    fun evaluate(lux: Float?, now: Long): Decision {
        if (lux == null || !lux.isFinite() || lux < 0f) {
            reset()
            return Decision(false, "Немає даних датчика")
        }
        val wanted = if (active) lux < offAt else lux < onBelow
        if (wanted == active) {
            candidate = null
        } else if (candidate != wanted) {
            candidate = wanted
            candidateSince = now
        }
        if (candidate == wanted && now - candidateSince >= confirmMs) {
            active = wanted
            candidate = null
        }
        val reason = when {
            candidate != null -> "Перевірка стану (${confirmMs / 1000.0} с)"
            active -> "Мало світла: < ${formatNumber(onBelow)} лк"
            lux >= offAt -> "Достатньо світла: ≥ ${formatNumber(offAt)} лк"
            else -> "${formatNumber(onBelow)}–${formatNumber(offAt)} лк: стан без змін"
        }
        return Decision(active, reason)
    }
}
