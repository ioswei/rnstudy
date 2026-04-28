package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


@Serializable
data class ActivityConfigResponse(
    var data: ActivityConfigEntity = ActivityConfigEntity()
) : SuperResponse() {

    @Parcelize
    @Serializable
    data class ActivityConfigEntity(

        /**
         * 阅历运营位
         */
        var firstOperation: OperationBean? = null,


        /**
         *-1-否,1-是,可用值:-1,1
         */
        var indexOperationOpen: Int = -1,


        /**
         * 我的页面 勋章右边运营文案
         */
        var operationCopywriting: String = "",

        /**
         * 底部运营位
         */
        var secondOperation: OperationBean? = null,


        /**
         * 勋章运营位
         */
        var thirdOperation: OperationBean = OperationBean(),

        /**
         *广场入口
         */
        var squareState: SquareStateBean = SquareStateBean(),


        /**
         * 分享页地址
         */
        var  shareUrl:String = ""


    ) : Parcelable {

        @Parcelize
        @Serializable
        data class OperationBean(

            /**
             * 跳转枚举字符
             */
            var linkType: String = "",


            /**
             * 运营位名称
             */
            var operationPositionName: String = "",

            /**
             * 运营位样式
             */
            var operationPositionPatternUrl: String = "",

            /**
             *跳转页面名称
             */
            var skipName: String = "",

            /**
             * 跳转页面值（跳转值）
             */
            var skipValue: String = "",

            /**
             * 跳转子类型（1：文创，3：商品）
             */
            var subSkipType: String = "",

            /**
             * 跳转值子参数 如主题标签页的分类编码
             */
            var subSkipValue: String = ""
        ) : Parcelable


        @Parcelize
        @Serializable
        data class SquareStateBean(
            /**
             *跳转枚举字符（对应少儿馆业务：内容形式）
             */
            var bannerLinkType: String = "",
            /**
             *跳转页面值（跳转值）
             */
            var bannerSkipValue: String = "",
            /**
             *跳转枚举字符（对应少儿馆业务：内容形式）
             */
            var leftLinkType: String = "",
            /**
             *跳转页面值（跳转值）
             */
            var leftSkipValue: String = "",
            /**
             *跳转枚举字符（对应少儿馆业务：内容形式）
             */
            var rightLinkType: String = "",
            /**
             *跳转页面值（跳转值）
             */
            var rightSkipValue: String = "",
            /**
             * 广场入口banner
             */
            var squareBannerImage: ArrayList<String> = arrayListOf(),

            /**
             * 广场入口是否开启
             */
            var squareOpen: Boolean = false

        ) : Parcelable

    }
}

