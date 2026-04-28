package com.sisyphe.market.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "SearchTopicHistory")
data class SearchTopicHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    var keyword: String,
    var createTime: Long = System.currentTimeMillis(),
    var updateTime: Long = System.currentTimeMillis(),
)