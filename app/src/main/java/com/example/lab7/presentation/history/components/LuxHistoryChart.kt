package com.example.lab7.presentation.history.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.Reading
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.common.data.ExtraStore
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** Графік освітленості з Room (ЛР5). Анімацію вимкнено, щоб графік не смикався на кожному записі. */
@Composable
fun LuxHistoryChart(records: List<Reading>, modifier: Modifier = Modifier) {
    val producer = remember { CartesianChartModelProducer() }
    val points = remember(records) { records.mapNotNull { r -> r.lux?.let { r.timestamp to it } } }
    if (points.size < 2) return
    LaunchedEffect(points) {
        producer.runTransaction {
            // x = номер точки, щоб крок осі не залежав від інтервалу між записами
            lineSeries { series(x = points.indices.toList(), y = points.map { it.second }) }
            extras { it[TimestampsKey] = points.map { point -> point.first } }
        }
    }
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(rangeProvider = StableLuxRange),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom(
                valueFormatter = TimeAxisFormatter,
                itemPlacer = remember { HorizontalAxis.ItemPlacer.aligned(spacing = { 10 }) },
            ),
        ),
        modelProducer = producer,
        modifier = modifier.fillMaxWidth().height(240.dp),
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        animationSpec = null,
        animateIn = false,
    )
}

private val TimestampsKey = ExtraStore.Key<List<Long>>()

private val TimeAxisFormatter = CartesianValueFormatter { context, value, _ ->
    context.model.extraStore.getOrNull(TimestampsKey)?.getOrNull(value.toInt())?.let(::formatTime) ?: ""
}

// Y від 0 до круглого значення (10, 20, 50, 100...), щоб вісь не мінялась на кожній точці
private object StableLuxRange : CartesianLayerRangeProvider {
    override fun getMinY(minY: Double, maxY: Double, extraStore: ExtraStore) = 0.0

    override fun getMaxY(minY: Double, maxY: Double, extraStore: ExtraStore): Double {
        if (maxY <= 10.0) return 10.0
        val magnitude = 10.0.pow(floor(log10(maxY)))
        val step = listOf(1.0, 2.0, 5.0, 10.0).first { it * magnitude >= maxY }
        return step * magnitude
    }
}

@Preview(showBackground = true)
@Composable
private fun LuxHistoryChartPreview() {
    LightTrackerTheme { LuxHistoryChart(PreviewData.readings) }
}
