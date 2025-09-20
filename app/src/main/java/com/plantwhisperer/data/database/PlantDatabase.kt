package com.plantwhisperer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.plantwhisperer.core.models.Plant

@Database(entities = [Plant::class], version = 1)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
}