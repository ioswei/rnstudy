package com.sisyphe.framework.workmanager.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MarketCategoryBean::class], version = MarketCategoryConstant.databaseVersion, exportSchema = false)
abstract class MarketCategoryDatabase : RoomDatabase() {
    abstract fun dao(): MarketCategoryDao
}