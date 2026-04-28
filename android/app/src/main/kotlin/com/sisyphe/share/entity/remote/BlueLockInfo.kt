package com.sisyphe.share.entity.remote

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class RankData(
    /**
     * 组合角色编码
     */
    val comboRoleCode: String = "",
    /**
     * 总票数
     */
    val num: Int = 0,
    /**
     * 排名
     */
    val rankNum: Int = 0,
    /**
     * 我投票的票数
     */
    val myRankNum: Int = 0,
    /**
     * 百分比
     */
    val percentage: Double = 0.0,
    /**
     * 角色信息
     */
    val roleInfo: List<RoleInfo> = arrayListOf(),
    /**
     * 前三名数据
     */
    val rankList: List<RankList> = arrayListOf(),
) : Parcelable {

    @Parcelize
    @Serializable
    data class RoleInfo(
        /**
         * 角色图片
         */
        val img: String = "",
        /**
         * 角色名
         */
        val name: String = "",
    ) : Parcelable
}


/**
 * 搭档信息里面的排名
 */
@Parcelize
@Serializable
data class RankList(
    /**
     * 组合角色编码
     */
    val comboRoleCode: String = "",
    /**
     * 总票数
     */
    val num: Int = 0,

    /**
     * 百分比
     */
    val percentage: Double = 0.0,
    /**
     * 角色信息
     */
    val roleInfo: List<RoleInfo> = arrayListOf()
) : Parcelable {

    @Parcelize
    @Serializable
    data class RoleInfo(
        /**
         * 角色图片
         */
        val img: String = "",
        /**
         * 角色名
         */
        val name: String = "",
    ) : Parcelable
}