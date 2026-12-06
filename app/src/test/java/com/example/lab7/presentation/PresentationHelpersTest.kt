package com.example.lab7.presentation

import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.common.format.formatAxis
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.common.format.formatPercent
import com.example.lab7.presentation.common.format.formatSeconds
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.status.bleColor
import com.example.lab7.presentation.common.status.cloudColor
import com.example.lab7.presentation.common.text.toText
import com.example.lab7.presentation.theme.StatusColors
import com.google.gson.JsonParseException
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationHelpersTest {
    private val mapper = ErrorMessageMapper()

    @Test fun technicalErrorsAreHiddenBehindGenericMessage() {
        assertEquals("Немає зв'язку з сервером", mapper.map(ConnectionException(IOException())))
        assertEquals("Сервер тимчасово недоступний", mapper.map(ServerUnavailableException(503)))
        for (technical in listOf(JsonParseException("bad"), IllegalStateException(), IOException("disk"), RuntimeException())) {
            assertEquals(ErrorMessageMapper.GENERIC, mapper.map(technical))
        }
    }

    @Test fun systemErrorsDependOnSourceAndCause() {
        val offline = ConnectionException(IOException())
        assertEquals("Хмара недоступна: записи чекають у черзі", mapper.map(SystemError(SystemError.Source.SYNC, offline)))
        assertEquals("Хаб команд недоступний: лампу вимкнено", mapper.map(SystemError(SystemError.Source.REMOTE, ServerUnavailableException(500))))
        assertEquals(ErrorMessageMapper.GENERIC, mapper.map(SystemError(SystemError.Source.SYNC, IllegalStateException())))
        assertEquals(ErrorMessageMapper.GENERIC, mapper.map(SystemError(SystemError.Source.REMOTE, JsonParseException("x"))))
        assertEquals(ErrorMessageMapper.GENERIC, mapper.map(SystemError(SystemError.Source.STORAGE, offline)))
        assertEquals(ErrorMessageMapper.GENERIC, mapper.map(SystemError(SystemError.Source.MODEL, IOException())))
    }

    @Test fun formatters() {
        assertEquals("12.3", formatLux(12.34f))
        assertEquals("—", formatLux(null))
        assertEquals("85 %", formatPercent(0.85f))
        assertEquals("2 с", formatSeconds(2_000))
        assertEquals("0.5 с", formatSeconds(500))
        assertEquals("-1.25", formatAxis(-1.25f))
        assertEquals("—", formatAxis(null))
        assertTrue(Regex("""\d\d:\d\d:\d\d""").matches(formatTime(0)))
    }

    @Test fun fieldErrorTexts() {
        assertEquals("Введіть значення", FieldError.Empty.toText())
        assertTrue(FieldError.NotANumber.toText().startsWith("Потрібне число"))
        assertEquals("Забагато знаків після коми", FieldError.TooManyDecimals.toText())
        assertEquals("Від 10 до 10000 лк", FieldError.OutOfRange(10f, 10_000f).toText("лк"))
        for (field in SettingsField.entries) {
            assertTrue(FieldError.TooCloseTo(field, 10f).toText().contains("щонайменше на 10"))
        }
    }

    @Test fun statusColors() {
        assertEquals(StatusColors.Ok, cloudColor(SyncPhase.SYNCED))
        assertEquals(StatusColors.Ok, cloudColor(SyncPhase.IDLE))
        assertEquals(StatusColors.Warning, cloudColor(SyncPhase.SYNCING))
        assertEquals(StatusColors.Critical, cloudColor(SyncPhase.ERROR))
        assertEquals(StatusColors.Ok, bleColor(BlePhase.DATA_TRANSFER))
        assertEquals(StatusColors.Critical, bleColor(BlePhase.DISCONNECTED))
        assertEquals(StatusColors.Warning, bleColor(BlePhase.SCANNING))
    }
}
