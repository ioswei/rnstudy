package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 执行购物车命令
 */
@Serializable
data class CartExecuteCommandRequest(

    /**
     * 主商品的 skuCode
     */
    val giftMainSkuCode: String? = null,
    /**
     * 活动编码
     */
    val giftActivityCode: String = "",
    /**
     * 购物车执行操作类型
     */
    val buggyExecuteCommandEnum: BuggyExecuteCommand = BuggyExecuteCommand.ADD_GOODS_COMMAND,
    /**
     * 商品列表
     */
    val goodsList: List<CartExecuteCommandGoods>? = null,
    /**
     * 是否返回购物车列表、true=需要、false=不需要
     */
    val responseResult: Boolean = false,
    /**
     * 收货地址id
     */
    val addressId: String? = null

) {

    /**
     * 购物车执行操作类型
     */
    enum class BuggyExecuteCommand {

        /**
         * 获取购物车列表
         */
        REFRESH_SHOPPING_CART_LIST_COMMAND,

        /**
         * 变更商品规格
         */
        CHANGE_SKU_CODE_COMMAND,

        /**
         * 变更营销活动
         */
        CHANGE_MARKETING_ACTIVITY_COMMAND,

        /**
         * 新增商品（凑单）
         */
        ADD_GOODS_COMMAND,

        /**
         * 改变商品数量
         */
        CHANGE_GOODS_QUANTITY_COMMAND,

        /**
         * 删除商品
         */
        DELETE_GOODS_COMMAND,

        /**
         * 选中或者取消选中
         */
        SELECTED_COMMAND,

        /**
         * 变更赠品
         */
        CHANGE_GIFT_COMMAND,
    }

    @Serializable
    data class CartExecuteCommandGoods(
        /**
         * 活动编码
         */
        val activityCode: String? = null,
        /**
         * 购物车表（主键id）
         */
        val cartId: String? = null,
        /**
         * 状态:0=取消勾选、1=勾选
         */
        val chooseStatus: String? = null,
        /**
         * 商品sku数量
         */
        val quantity: Int? = null,
        /**
         * 商品类型
         */
        val skuActivityTypeEnum: SkuActivityTypeEnum = SkuActivityTypeEnum.NORMAL_GOODS,
        /**
         * skuCode
         */
        val skuCode: String,
        /**
         * spuCode
         */
        val spuCode: String? = null,
        /**
         * 是否删除
         */
        val status: SkuDeleteEnum? = SkuDeleteEnum.NORMAL,
        /**
         * 组合商品
         */
        var comboDetail: ArrayList<ComboDetail>? = null,

        /**
         * 赠品信息
         */
        val giftInfo: GiftInfo? = null,
        /**
         * 赠品类型
         */
        val giftTypeEnum: String? = null,
    ) {

        @Serializable
        data class ComboDetail(
            val comboName: String?,
            val optionalNum: Int?,
            val spuCode: String?,
            val comboGroupName: String?,
            val comboCode: String?,
            val skuCode: String?,
            val comboGroupCode: String?,
        )

        @Serializable
        data class GiftInfo(
            val activityCode: String = "",
            val giftProductInfoList: List<GiftProductEntity> = arrayListOf(),
        ) {

            @Serializable
            data class GiftProductEntity(
                var quantity: Int = 0,
                var skuCode: String = "",
            )
        }
    }

    /**
     * 商品类型
     */
    enum class SkuActivityTypeEnum(description: String) {
        NORMAL_GOODS("正常商品"),
        REDEMPTION_GOODS("换购商品"),
        GIFT_GOODS("满赠商品"),
        EXCITATION_GIFT("赠品激励"),
        COMBO_GOODS("组合商品加购"),
    }

    /**
     * 是否删除
     */
    enum class SkuDeleteEnum(description: String) {
        NORMAL("未删除"),
        DELETED("已删除"),
    }

}