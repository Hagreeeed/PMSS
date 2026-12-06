package com.example.lab7.data.mapper

import com.example.lab7.data.local.entity.ReadingEntity
import com.example.lab7.data.local.entity.RuleEntity
import com.example.lab7.domain.model.LightClass
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {
    @Test fun readingRoundTripAndDto() {
        val reading = Reading(sampleId = "s1", timestamp = 42, rawLux = 510f, lux = 500f,
            lightClass = LightClass.CHANGING, confidence = 0.9f, event = "Лампа ON")
        val entity = reading.toEntity()
        assertTrue(entity.isEvent)
        assertEquals("CHANGING", entity.lightClass)
        assertEquals(reading, entity.copy(id = 0).toDomain())
        val dto = entity.toDto("dev")
        assertEquals("dev", dto.deviceId)
        assertEquals("light", dto.type)
        assertEquals(500f, dto.value)
        assertEquals("CHANGING", dto.state)
    }

    @Test fun unknownLightClassBecomesNull() {
        val entity = ReadingEntity(1, "s", 1, null, null, "DARKNESS", null, null, false, true)
        assertNull(entity.toDomain().lightClass)
    }

    @Test fun ruleWithUnknownValuesIsSkipped() {
        val rule = SmartRule(3, RuleMetric.ACCEL_Z, RuleOperator.LESS, -2f, RuleAction.LAMP_ON, enabled = false)
        assertEquals(rule, rule.toEntity().toDomain())
        assertNull(RuleEntity(1, "HUMIDITY", "GREATER", 1f, "VIBRATE", true).toDomain())
        assertNull(RuleEntity(1, "LUX", "EQUAL", 1f, "VIBRATE", true).toDomain())
        assertNull(RuleEntity(1, "LUX", "GREATER", Float.NaN, "VIBRATE", true).toDomain())
        assertNull(RuleEntity(1, "LUX", "GREATER", 1f, "SING", true).toDomain())
    }

    @Test fun hubCommandNeedsPositiveIdAndStrictBoolean() {
        val command = JsonParser.parseString("{\"id\":7,\"completed\":true}").asJsonObject.toRemoteCommand()
        assertEquals(7L, command.id)
        assertTrue(command.lampOn)
        for (json in listOf("{}", "{\"id\":1,\"completed\":\"true\"}", "{\"id\":1.5,\"completed\":true}",
            "{\"id\":0,\"completed\":true}", "{\"id\":\"1\",\"completed\":true}", "{\"id\":1}")) {
            assertTrue(json, runCatching { JsonParser.parseString(json).asJsonObject.toRemoteCommand() }.isFailure)
        }
    }
}
