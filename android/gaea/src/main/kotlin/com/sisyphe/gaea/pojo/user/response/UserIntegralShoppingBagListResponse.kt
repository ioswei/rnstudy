package com.sisyphe.gaea.pojo.user.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 购物袋商品分页查询
 */
@Serializable
data class UserIntegralShoppingBagListResponse(var data: ShoppingBagAllData) : SuperResponse() {


    @Serializable
    data class ShoppingBagAllData(
        var page: PageEntity<ShoppingBagListInfo> = PageEntity(),
        var userIntegralAmountStatistics: DataBean,
    )


    @Parcelize
    @Serializable
    data class DataBean(
        /**
         * 总积分（当前有效积分+待生效积分)
         */
        val totalAmount: Double = 0.0,
        /**
         * 当前有效积分
         */
        val validAmount: Double = 0.0,
        /**
         * 待生效积分
         */
        val waitAmount: Double = 0.0,
        /**
         * 本月到期积分
         */
        val willDueAmount: Double = 0.0,

        /**
         * 本月到期时间
         */
        val willDueDate: String? = null
    ) : Parcelable


    @Serializable
    @Parcelize
    data class ShoppingBagListInfo(
        var tooltipMsg: String = "",
        //商品描述
        var desc: String = "",
        //积分商城类目id
        var integralShopCategoryId: Long = 0L,
        //积分商城类目名称
        var integralShopCategoryName: String = "",
        //true 为券商品，false 不是券商品
        var isCouponProduct: Boolean = false,
        //商品编码
        var productCode: String = "",
        /**
         * 商品详情图
         */
        var productDetailImages: MutableList<String>? = mutableListOf(),
        /**
         * 商品头部图
         */
        var productImgList: MutableList<String> = mutableListOf(),
        //商品名称
        var productName: String = "",
        //商品类型
        var productType: String = "",
        //积分商品状态信息
        var stateInfoDTO: IntegralProductStateInfoEntity? = null,
        //商品数量
        var number: Int = 0,

        /**
         * 自定义字段，当前是否选中
         */
        @Transient
        var isChooseCheckbox: Boolean = true,

//        /**
//         * 自定义字段,当前购物车数量
//         */
//        @Transient
//        var shoppingBagNumber: Int = 1,

        /**
         * 自定义字段,当前是否正在长按删除状态
         */
        @Transient
        var isLongClickState: Boolean = false

    ) : Parcelable


    /**
     * 积分商品状态
     */
    @Parcelize
    @Serializable
    data class IntegralProductStateInfoEntity(
        /**
         * 用户已经兑换次数
         */
        var userUseAmount: Int = 0,
        /**
         * 是否售光
         */
        var isSellOut: Boolean? = false,
        /**
         * 限制类型,默认未限制，0 未限制，1 限制日，2 限制周，3 限制月，4 限制年,可用值:NO_LIMIT,LIMIT_DAY,LIMIT_WEEK,LIMIT_MONTH,LIMIT_YEAR
         */
        var limitDateType: String? = "",
        /**
         * 限制时间值，如果 xx 天/周/月/年
         */
        var limitDateValue: String? = "",
        /**
         * 是否限制
         */
        var isLimit: Boolean? = false,
        /**
         * 限制条件内，用户剩余兑换次数，剩余兑换次数
         */
        var userLeftAmount: Int? = 0,
        /**
         * 限制条件内，用户总共兑换次数，最多兑换次数
         */
        var userTotal: Int? = 0,
        /**
         * 积分兑换规则
         */
        var ruleId: Long = 0L,
        /**
         * 所需积分
         */
        var needValue: Double? = 0.0,
        /**
         * 上架，下架状态 UP：上架, DOWN:下架,可用值:NO_UP,UP,DOWN,CANCEL
         */
        var shelfStatus: String = "UP",

        ) : Parcelable

    /**
     * 积分商品基本信息
     */
    @Serializable
    @Parcelize
    data class IntegralProductBaseInfoEntity(
        /**
         * 详情描述
         */
        val description: String? = "",
        /**
         * 商品Banner主图
         */
        val imgUrl: String? = "",
        /**
         * SKU编码
         */
        val skuCode: String? = "",
        /**
         *  spu编码
         */
        val spuCode: String? = ""
    ) : Parcelable

}


