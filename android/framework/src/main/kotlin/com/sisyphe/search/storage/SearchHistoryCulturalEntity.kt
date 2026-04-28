package com.sisyphe.search.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "SearchHistoryCulturalEntity")
data class SearchHistoryCulturalEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    var keyword: String,
    var createTime: Long = System.currentTimeMillis(),
    var updateTime: Long = System.currentTimeMillis(),
): SearchHistoryBaseEntity