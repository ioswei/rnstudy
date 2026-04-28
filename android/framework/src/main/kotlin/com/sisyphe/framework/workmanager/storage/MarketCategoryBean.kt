package com.sisyphe.framework.workmanager.storage

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "MarketCategory")
data class MarketCategoryBean(
    @PrimaryKey(autoGenerate = true) var id: Long = 0L,
    var categoryCode: String = "",
    var categoryName: String = "",
    var categoryFullName: String = "",
    var categoryDescription: String = "",
    var parentCode: String = "-1",
    var createTime: Long = System.currentTimeMillis(),
    var isPicked: Boolean = false,
    @ColumnInfo(defaultValue = "-1") var level: Int = -1,
    var isSelect: Boolean = false,
    var isHeader: Boolean = false,

    /**
     * 是否为文创类目
     */
    var hasCulture: Boolean = false,
    /**
     * 图标地址()
     */
    var iconUrl: String = ""
) {
    @Ignore
    var childList: MutableList<MarketCategoryBean> = mutableListOf()
}