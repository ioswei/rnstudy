package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class DragonWordExplainResponse(val data: DragonWordExplainEntity = DragonWordExplainEntity()) : SuperResponse() {

    @Serializable
    data class DragonWordExplainEntity(
        /**
         * 点亮时间
         */
        val litUpTime: String = "",
        /**
         * 全国第几位点亮的书友
         */
        val ranking: Int = 0,
        /**
         * 生肖介绍
         */
        val shengxiaoDescription: String = "",
        /**
         * 生肖标题
         */
        val shengxiaoTitle: String = "",
        /**
         * 生肖图地址
         */
        val shengxiaoUrl: String = "",
        /**
         * 农历
         */
        val lunarCalendar: String = "",
        /**
         * 本地是否有点亮操作（true 显示点亮弹窗； false 不做任何处理）
         */
        val litUp: Boolean = false,
    )
}