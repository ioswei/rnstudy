package com.sisyphe.market.dialog.specSelector.common

import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse


/**
 * 公共变量类
 */
data class ComProperty(
    var goodsEntity: GoodsEntity? = null,
    var currentSkuEntity: SkuEntity? = null,
    var currentSkuCode: String = "",
    var currentSpuCode: String = "",
    var currentCount: Int = 1,

    var currentComboEntity: ProductGroupResponse.ProductGroupEntity? = null,
    var currentComboCount: Int = 1,
    var isSelectAllProperties: Boolean = false,
    var config: ProductDetailDialogConfig? = null,
    var sourceName: String? = null,

    /**
     * 当前选中商品类型
     */
    var currentGoodsType: GoodsType = GoodsType.NORMAL_GOODS,

    // 组合商品数据
    var comboProductList: ArrayList<ProductGroupResponse.ProductGroupEntity> = arrayListOf(),

    // 当前选中的活动对象
    var selectGoodsActivityEntity: GoodsActivityEntity? = null,

    // 是否手动选择活动
    var isHandChoiceActivity: Boolean = false,

    // 是否用户主动放弃赠品
    var isUserAbandonGift: Boolean = false,

    // 活动列表数据
    var activityListData: GoodsSkuActivityListResponse.DataBean? = null,

    //单品满赠(购物车)
    var giftInfo: CartExecuteCommandRequest.CartExecuteCommandGoods.GiftInfo? = null,

    //单品满赠(立即购买)
    var giftBuyInfo: ProductBean.SingleSkuGiftEntity?=null,

    var requestActivityDetailOk: Boolean = false,
    var requestComboOk: Boolean = false,
    var requestProductOk: Boolean = false,
    var requestPresaleOk: Boolean = false,
    var requestLimitOk: Boolean = false,
    var requestActivityListOk: Boolean = false,
    var singleReachGiftActivityList: MutableList<GoodsActivityEntity>? = null,

    // 预售信息
    var presaleEntity: PreSaleEntity? = null,

    // 限购信息
    var limitBySkuInfo: QueryPurchaseLimitBySkuResponse.DataBean? = null,

    // 确认购买按钮显示内容
    var sureButtonContentStr: String = "",

    // 组合确认购买按钮显示内容
    var comboSureButtonContentStr: String = "",

    // 立即购买商品列表
    var buyNowProductList: ArrayList<ProductBean> = arrayListOf(),

    /**
     * 上一次请求活动列表参数
     */
    var prevRequestActivityListParams: MutableMap<String, Any> = mutableMapOf(),

    /**
     * 调用链路
     */
    var dialogEntrance: IProductDetailDialogGlue.DialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,

    /**
     * 实际链路
     */
    var actualEntrance: IProductDetailDialogGlue.DialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,

    /**
     * 当前规格是否可以参与该活动
     */
    var isBelongActivity: Boolean = true
) {

    /**
     * 当前选中商品code
     */
    val currentSelectGoodsCode: String
        get() {
            return if (currentGoodsType == GoodsType.COMBO_GOODS) {
                currentComboEntity?.comboCode ?: ""
            } else {
                currentSkuCode
            }
        }

    /**
     * 当前选中商品的购买数量
     */
    val currentSelectGoodsCount: Int
        get() {
            return if (currentGoodsType == GoodsType.COMBO_GOODS) {
                currentComboCount
            } else {
                currentCount
            }
        }

}

enum class GoodsType {
    /**
     * 普通商品
     */
    NORMAL_GOODS,

    /**
     * 组合商品
     */
    COMBO_GOODS,
}
