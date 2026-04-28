package com.sisyphe.search.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SearchStoreBookHistoryEntity::class], version = 1, exportSchema = false)
abstract class SearchStoreBookHistoryDB : RoomDatabase() {

    companion object {
        const val databaseName = "SearchStoreBookHistory"
    }

    abstract fun dao(): SearchStoreBookHistoryDao
}