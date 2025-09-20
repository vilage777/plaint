package com.plantwhisperer.core.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val type: String,
    val ageDays: Int,
    val mood: String,
    val wateringInterval: Int,
    val lastPhotoUrl: String?,
    val lastCare: Long,
    val location: String?
)