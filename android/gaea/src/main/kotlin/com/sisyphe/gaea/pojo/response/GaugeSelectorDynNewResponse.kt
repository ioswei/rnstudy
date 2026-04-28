package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 新版规格选择器动态信息响应体
 */
@Serializable
data class GaugeSelectorDynNewResponse(val data: GaugeSelectorNewDynEntity = GaugeSelectorNewDynEntity()) :
    SuperResponse() {

    @Serializable
    data class GaugeSelectorNewDynEntity(
        /**
         * 限购信息
         */
        var purchaseLimitInfo: PurchaseLimitInfo = PurchaseLimitInfo(),


        var bottomInfo: BottomInfo = BottomInfo(),

        /**
         * 	活动信息
         */
        var activityInfo: ActivityInfo = ActivityInfo()
    ) {

        /**
         * 限购信息
         */
        @Serializable
        data class BottomInfo(
            /**
             * 底部按钮类型：
             * CART(加入购物车),
             * PRESALE_NOT_STARTED(预售未开售),
             * BUY_PRESALE(预售购买),
             * PRESALE_SOLD_OUT(预售售罄),
             * ARRIVAL_REMINDER(到货提醒),
             * BUY_NOW(立即购买),
             * SECKILL_IN_PROGRESS(秒杀中),
             * BUY_NOT_SUPPORTED(商品不支持购买),
             * BUY_NOW_DISABLED(立即购买按钮禁用),
             * CART_DISABLED(加入购物车按钮禁用)
             * GO_EXCHANGE  去兑换
             * CART_CONFIRM_CHANGE_SPEC 购物车确认切换规格
             */
            var buttonList: ArrayList<String> = arrayListOf(),
            /**
             * 秒杀信息
             */
            var seckillInfo: SeckillInfo = SeckillInfo(),
            /**
             * 开售信息
             */
            var onSaleInfo: OnSaleInfo = OnSaleInfo(),

            /**
             * 显示价格
             */
            var discountedPrice: String = ""
        )


        /**
         * 秒杀信息
         */
        @Serializable
        data class SeckillInfo(
            var skipValue: String = "",
            var hasInActivitySession: Boolean = false,
            var showContent: String = "",
            var linkType: String = "",
            var hasInReleaseCalendar: Boolean = false,
        )

        /**
         * 开售信息
         */
        @Serializable
        data class OnSaleInfo(
            var showText: String = "",
        )


        /**
         * 限购信息
         */
        @Serializable
        data class PurchaseLimitInfo(
            /**
             * 用户已购数量
             */
            var purchased: Int = 0,
            /**
             * 限购数量
             */
            var limit: Int = 0,
            /**
             * 库存数量
             */
            var stock: Int = 0,
        )

        @Serializable
        data class ActivityInfo(
            /**
             * 单品满赠活动列表
             */
            var singleReachGiftActivityList: ArrayList<SingleReachGiftActivityEntity> = arrayListOf(),

            /**
             * 普通活动列表
             */
            var activityList: ArrayList<ActivityListEntity> = arrayListOf(),

            var joinActivityInfoCheckList: ArrayList<joinActivityInfoCheckItem> = arrayListOf()
        ) {

            /**
             * 活动不足弹窗
             */
            @Serializable
            data class joinActivityInfoCheckItem(
                var activityCode: String = "",
                var visibleName: String = "",
                var userCanJoinAmount: Int = 0
            )


            /**
             * 单品满赠活动列表
             */
            @Serializable
            data class SingleReachGiftActivityEntity(
                /**
                 * 活动编码
                 */
                var activityCode: String = "",
                /**
                 * 券领取状态(activityType=COUPON时有效)
                 */
                var receive: Boolean = true,
                /**
                 * 活动子类型：条件活动类型、券活动类型共用。
                 * NORMAL_DISCOUNT("普通折扣券"),
                 * FULL_PRICE_MINUS_CASH("满金额减现金券"),
                 * FULL_QUANTITY_DISCOUNT("满数量折扣券"),
                 * FIXED_QUANTITY_DISCOUNT("固定数量折扣券"),
                 * FULL_QUANTITY_FREE("满免券"),
                 * FULL_PRICE_DISCOUNT("满金额折扣券"),
                 * REACH_MINUS_REACH_DISCOUNT("满减满折类"),
                 * EACH_REACH("每满类"),
                 * DRAW_LINE_PRICE("一口价"),
                 * REACH_GIFT("满赠类"),
                 * EACH_REACH_GIFT("每满赠类")
                 */
                var activityCategory: String = "",
                /**
                 * 活动展示文本
                 */
                var showText: String = "",
                /**
                 * 	活动可参加状态,可用值:SELECTABLE,SELECTED,USABLE
                 */
                var activityJoinStatus: String = "",
                /**
                 * 赠品是否已领完. 在赠品活动中使用
                 */
                var giftClaimedOut: Boolean = false,
                /**
                 * 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON
                 */
                var activityType: String = "",
                /**
                 * 参加活动的最小数量
                 */
                var compareValue: Int = 0,

                /**
                 * 不满足活动条件
                 */
                var ruleConditionText: String = "",
                /**
                 * 主商品最小数量
                 */
                var mainProductMinQuantity: Int = 0,

                /**
                 * 推荐的赠品商品列表
                 */
                var recGiftProductList: ArrayList<RecGiftProductList> = arrayListOf()
            )

            /**
             * 推荐的赠品商品列表
             */
            @Serializable
            data class RecGiftProductList(
                /**
                 * 推荐数量
                 */
                var quantity: Int = 0,
                /**
                 * spuCode
                 */
                var spuCode: String = "",
                /**
                 * 赠品类型,可用值:COUPON,GIVE_AWAY,QUALIFICATION_CODE,REAL_GIFT
                 */
                var giftTypeEnum: String = "",
                /**
                 * skuCode
                 */
                var skuCode: String = ""


            )


            /**
             * 普通活动列表
             */
            @Serializable
            data class ActivityListEntity(
                /**
                 * 活动编码
                 */
                var activityCode: String = "",
                /**
                 * 券领取状态(activityType=COUPON时有效)
                 */
                var receive: Boolean = true,
                /**
                 * 活动子类型：条件活动类型、券活动类型共用。
                 * NORMAL_DISCOUNT("普通折扣券"),
                 * FULL_PRICE_MINUS_CASH("满金额减现金券"),
                 * FULL_QUANTITY_DISCOUNT("满数量折扣券"),
                 * FIXED_QUANTITY_DISCOUNT("固定数量折扣券"),
                 * FULL_QUANTITY_FREE("满免券"),
                 * FULL_PRICE_DISCOUNT("满金额折扣券"),
                 * REACH_MINUS_REACH_DISCOUNT("满减满折类"),
                 * EACH_REACH("每满类"),
                 * DRAW_LINE_PRICE("一口价"),
                 * REACH_GIFT("满赠类"),
                 * EACH_REACH_GIFT("每满赠类")
                 */
                var activityCategory: String = "",

                /**
                 * 标签名称
                 */
                var activityCategoryName: String = "",
                /**
                 * 活动展示文本
                 */
                var showText: String = "",
                /**
                 * 	活动可参加状态,可用值:SELECTABLE,SELECTED,USABLE
                 */
                var activityJoinStatus: String = "",
                /**
                 * 赠品是否已领完. 在赠品活动中使用
                 */
                var giftClaimedOut: Boolean = false,
                /**
                 * 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON
                 */
                var activityType: String = "",

                /**
                 * 预售价格
                 */
                var discountedPrice: String = "",

                var recGiftProductList: ArrayList<RecGiftProductList> = arrayListOf()

            )


            /**
             * 普通活动列表
             */
            data class LocalActivityListEntity(
                /**
                 * 活动编码
                 */
                var activityCode: String = "",
                /**
                 * 券领取状态(activityType=COUPON时有效)
                 */
                var receive: Boolean = true,
                /**
                 * 活动子类型：条件活动类型、券活动类型共用。
                 * NORMAL_DISCOUNT("普通折扣券"),
                 * FULL_PRICE_MINUS_CASH("满金额减现金券"),
                 * FULL_QUANTITY_DISCOUNT("满数量折扣券"),
                 * FIXED_QUANTITY_DISCOUNT("固定数量折扣券"),
                 * FULL_QUANTITY_FREE("满免券"),
                 * FULL_PRICE_DISCOUNT("满金额折扣券"),
                 * REACH_MINUS_REACH_DISCOUNT("满减满折类"),
                 * EACH_REACH("每满类"),
                 * DRAW_LINE_PRICE("一口价"),
                 * REACH_GIFT("满赠类"),
                 * EACH_REACH_GIFT("每满赠类")
                 */
                var activityCategory: String = "",

                /**
                 * 标签名称
                 */
                var activityCategoryName: String = "",
                /**
                 * 活动展示文本
                 */
                var showText: String = "",
                /**
                 * 	活动可参加状态,可用值:SELECTABLE,SELECTED,USABLE
                 * 	   SELECTED("SELECTED", "已选"),  // 后端选中的
                 *     USABLE("USABLE", "可用"),       // 可参加
                 *     SELECTABLE("SELECTABLE", "可凑单"); // 不可参加
                 */
                var activityJoinStatus: MutableState<String> = mutableStateOf(""),
                /**
                 * 赠品是否已领完. 在赠品活动中使用
                 */
                var giftClaimedOut: Boolean = false,
                /**
                 * 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON
                 */
                var activityType: String = "",

                /**
                 * 预售价格
                 */
                var discountedPrice: MutableState<String> = mutableStateOf(""),

                /**
                 * 默认选中的赠品数据
                 */
                var recGiftProductList: SnapshotStateList<RecGiftProductList> = mutableStateListOf()
            )

        }
    }


    /**
     * 规格选择器顶部数据
     */
    data class LocalHeadData(
        var image: String = "",
        var title: String = "",
        var author: String = "",
        var spuType: Int = 0,
        var saleChannelTips: String = "",
        var salePrice: String = "",
        var standardPrice: String = "",
        //出版社
        var pressName: String = "",
        //立减
        var discountAmount: MutableState<String> = mutableStateOf(""),
        //组合商品 ，共几件
        var comboAmount: Int = 0
    )


    /**
     * 限购信息
     */
    data class LocalPurchaseLimitInfo(
        /**
         * 用户已购数量
         */
        var purchased: MutableState<Int> = mutableStateOf(0),
        /**
         * 限购数量
         */
        var limit: MutableState<Int> = mutableStateOf(0),
        /**
         * 库存数量
         */
        var stock: MutableState<Int> = mutableStateOf(0),
    )


}



