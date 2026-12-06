package com.example.lab7.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metric: String,
    val operator: String,
    val threshold: Float,
    val action: String,
    val enabled: Boolean,
)
