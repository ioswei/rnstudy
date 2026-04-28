package com.sisyphe.search.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SearchHistoryChildrenEntity::class,
        SearchHistoryCulturalEntity::class,
        SearchHistoryAnimeEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class SearchHistoryCommonDB : RoomDatabase() {

    companion object {
        const val databaseName = "SearchHistoryCommon"
    }

    /**
     * 少儿馆搜索
     */
    abstract fun searchHistoryChildrenDao(): SearchHistoryChildrenDao

    /**
     * 动漫馆搜索
     */
    abstract fun searchHistoryAnimeDao(): SearchHistoryAnimeDao

    /**
     * 文创馆搜索
     */
    abstract fun searchHistoryCulturalDao(): SearchHistoryCulturalDao

}