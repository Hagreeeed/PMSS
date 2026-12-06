package com.example.lab7.data.mapper

import com.example.lab7.domain.model.RemoteCommand
import com.google.gson.JsonObject

/** Команда хаба {"id": 2, "completed": true}. Некоректний JSON дає IllegalArgumentException. */
fun JsonObject.toRemoteCommand(): RemoteCommand {
    val id = get("id")
    val completed = get("completed")
    require(id != null && id.isJsonPrimitive && id.asJsonPrimitive.isNumber) { "Некоректний id: $id" }
    val number = id.asBigDecimal
    require(number.signum() > 0 && number.stripTrailingZeros().scale() <= 0) { "id має бути додатним цілим: $number" }
    require(completed != null && completed.isJsonPrimitive && completed.asJsonPrimitive.isBoolean) {
        "completed має бути boolean: $completed"
    }
    return RemoteCommand(number.longValueExact(), completed.asBoolean)
}
