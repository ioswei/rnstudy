package com.sisyphe.mirror.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "MirrorSearchGoodsHistory")
data class SearchGoodsHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    var keyword: String,
    var createTime: Long = System.currentTimeMillis(),
    var updateTime: Long = System.currentTimeMillis(),
)