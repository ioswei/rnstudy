package com.sisyphe.framework.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 通用配置：视频自动播放配置（对应H5函数getAppConfig相关字段）
 */
@Serializable
@Parcelize
class AutoVideoConfig(
    /**
     *  视频自动播放类型
     *  videoAutoPlayType: 'ALL' | 'WIFI' | 'CLOSE'
     */
    var videoAutoPlayType: String = "ALL",
    /**
     * 是否静音
     */
    var isMute: Boolean = true,
    /**
     * 记录时间
     */
    var time: String = ""
) : Parcelable