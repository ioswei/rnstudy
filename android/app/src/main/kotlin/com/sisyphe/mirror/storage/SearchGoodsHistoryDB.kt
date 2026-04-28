package com.sisyphe.mirror.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SearchGoodsHistoryEntity::class, SearchStoreHistoryEntity::class], version = 1, exportSchema = false)
abstract class SearchGoodsHistoryDB : RoomDatabase() {

    companion object {
        const val databaseName = "MirrorSearchGoodsHistory"
    }

    abstract fun dao(): SearchGoodsHistoryDao

    abstract fun daoStore(): SearchStoreHistoryDao
}