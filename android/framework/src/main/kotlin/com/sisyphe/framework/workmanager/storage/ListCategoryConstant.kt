package com.sisyphe.framework.workmanager.storage

import android.content.Context
import androidx.room.Room

/**
 * 榜单列表-商品分类
 */
object ListCategoryConstant {

    private const val databaseName = "market_list.db"
    internal const val databaseVersion = 2

    fun dao(context: Context): ListCategoryDao {
        return Room.databaseBuilder(context.applicationContext, ListCategoryDatabase::class.java, databaseName)
            .fallbackToDestructiveMigration()
            .build()
            .dao()
    }

}