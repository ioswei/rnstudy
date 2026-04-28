package com.sisyphe.gaea.pojo.user.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient


/**
 * 我的勋章
 */
@Serializable
@Parcelize
data class UserMedalResponse(

    var data: UserMedalBean = UserMedalBean()

) : Parcelable, SuperResponse() {


    @Serializable
    @Parcelize
    data class UserMedalBean(
        var data: ArrayList<UserMedalEntity> = arrayListOf(),

        /**
         * 是否展示白标勋章
         */
        var more: Boolean = false,

        /**
         * 分享海报底部文案
         */
        var sharText: String = "",
    ) : Parcelable {

        @Serializable
        @Parcelize
        data class UserMedalEntity(

            /**
             * 勋章编码
             */
            var badgeCode: String = "",

            /**
             * 勋章背景图
             */
            var badgeImage: String = "",

            /**
             * 勋章名称
             */
            var badgeName: String = "",

            /**
             * 勋章描述
             */
            var badgeRemark: String = "",

            /**
             * 获取时间 ,未点亮时为 null
             */
            var getTime: Long = 0L,

            /**
             * 是否点亮
             */
            var light: Boolean = false,

            /**
             * 排行数 ,未点亮时为 null
             */
            var ranking: Int = 0,

            /**
             * 未点亮勋章图
             */
            var closeBadgeImage: String = "",

            /**
             * 分享地址
             */
            var sharUrl: String = "",

            /**
             * 分享海报底部文案
             */
            var sharText: String = "",

            /**
             * 跳转类型
             */
            var linkType: String = "",

            /**
             * 跳转链接
             */
            var skipValue: String = "",

            /**
             * 跳转目的页面
             */
            var skipTarget: String = "",

            /**
             * 获取方式
             */
            var badgeCopywriting: String = "",

            /**
             * 是否首次获得勋章
             */
            @Transient
            var isFirst: Boolean = false,

            /**
             * 如果type为空表示非30周年，否则是30周年（type=badge_30）
             */
            var type: String = "",


            ) : Parcelable
    }

}
