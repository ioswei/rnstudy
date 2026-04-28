package com.sisyphe.market.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SearchTopicHistoryEntity::class], version = 1, exportSchema = false)
abstract class SearchTopicHistoryDB : RoomDatabase() {

    companion object {
        const val databaseName = "SearchTopicHistory"
    }

    abstract fun dao(): SearchTopicHistoryDao
}