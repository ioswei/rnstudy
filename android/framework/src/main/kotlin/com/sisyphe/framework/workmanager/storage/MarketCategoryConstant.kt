package com.sisyphe.framework.workmanager.storage

import android.content.Context
import androidx.room.Room

object MarketCategoryConstant {

    private const val databaseName = "market.db"
    internal const val databaseVersion = 3

    fun dao(context: Context): MarketCategoryDao {
        return Room.databaseBuilder(context.applicationContext, MarketCategoryDatabase::class.java, databaseName)
            .fallbackToDestructiveMigration()
            .build()
            .dao()
    }

}