package com.sisyphe.search.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SearchHistoryEntity::class], version = 1, exportSchema = false)
abstract class SearchHistoryDB : RoomDatabase() {

    companion object {
        const val databaseName = "SearchHistory"
    }

    abstract fun dao(): SearchHistoryDao
}