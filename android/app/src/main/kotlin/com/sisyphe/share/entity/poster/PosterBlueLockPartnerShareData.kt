package com.sisyphe.share.entity.poster

import android.os.Parcelable
import com.sisyphe.share.entity.remote.RankData
import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
class PosterBlueLockPartnerShareData(var data: BluePartner) : PosterShareTracker, Parcelable {

    @Parcelize
    @Serializable
    data class BluePartner(
        val ranks: List<RankData> = mutableListOf(),
        val data: PartnerData,
        val shareUrl: String = ""
    ) : Parcelable

    /**
     * 主数据
     */

    @Parcelize
    @Serializable
    data class PartnerData(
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

}


