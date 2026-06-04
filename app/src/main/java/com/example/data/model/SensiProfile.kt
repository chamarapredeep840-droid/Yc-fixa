package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensi_profiles")
data class SensiProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniper: Int,
    val freeLook: Int,
    val dpi: Int,
    val buttonSize: Int,
    val isPredefined: Boolean = false,
    val isSavedByGemini: Boolean = false,
    val deviceName: String = ""
)
