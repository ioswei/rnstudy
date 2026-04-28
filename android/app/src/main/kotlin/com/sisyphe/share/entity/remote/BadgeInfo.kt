package com.sisyphe.share.entity.remote

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 勋章对象
 */
@Serializable
@Parcelize
data class BadgeInfo(
    /**
     * 勋章编码
     */
    val badgeCode: String = "",
    /**
     * 勋章图
     */
    val badgeImage: String = "",
    /**
     * 勋章背景图
     */
    val badgeBgImage: String = "",
    /**
     * 勋章名称
     */
    val badgeName: String = "",
    /**
     * 勋章描述
     */
    val badgeRemark: String = "",
    /**
     * 获取时间(yyyy.M.d)
     */
    val getTime: String = "",
    /**
     * 排名
     */
    val rank: Int = 0,
    /**
     * 字体颜色
     */
    val themeColor: String = "#FFFFFF",
) : Parcelable