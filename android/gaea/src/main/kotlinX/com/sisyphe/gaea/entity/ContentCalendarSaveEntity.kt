package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 获取明天见
 */
@Serializable
data class ContentCalendarSaveEntity(
    /**
     * 获取主题保存样式
     * norm 标准版   zodiac 阅历版
     */
    var kCalendarType: String = "",

) : SuperResponse()