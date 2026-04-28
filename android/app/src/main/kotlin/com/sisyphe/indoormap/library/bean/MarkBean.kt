package com.sisyphe.indoormap.library.bean

import android.graphics.PointF

data class MarkBean(
    /**
     * 区位名称
     */
    var zonesName: String? = null,
    /**
     * 前端分类
     */
    var frontCategoryCode: String = "",
    /**
     * 道具编码
     */
    var propCode: String? = null,
    /**
     * Mark类型（1：区位，2：道具）
     */
    var type: Int,
    /**
     * 坐标点
     */
    var pointF: PointF,
    /**
     * 楼层（1：一楼；2：二楼）
     */
    var floor: Int = 1
)
