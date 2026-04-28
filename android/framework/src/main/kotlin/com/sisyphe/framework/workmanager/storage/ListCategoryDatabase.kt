package com.sisyphe.framework.workmanager.storage

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * 榜单列表-商品分类
 */
@Database(entities = [MarketCategoryBean::class], version = ListCategoryConstant.databaseVersion, exportSchema = false)
abstract class ListCategoryDatabase : RoomDatabase() {
    abstract fun dao(): ListCategoryDao
}