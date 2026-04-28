package com.sisyphe.mobile.repository

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PaletteColorTable::class],
    version = 1,
    exportSchema = false
)
internal abstract class PaletteColorDatabase : RoomDatabase() {
    abstract fun paletteColorDao(): PaletteColorDao
}

fun paletteColorDao(application: Application) = run {
    Room.databaseBuilder(
        application.applicationContext,
        PaletteColorDatabase::class.java,
        "palette-color-database"
    ).build().paletteColorDao()
}