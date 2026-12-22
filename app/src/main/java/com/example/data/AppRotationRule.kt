package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_rotation_rules")
data class AppRotationRule(
    @PrimaryKey val packageName: String,
    val appName: String,
    val modeKey: String,
    val isEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)
