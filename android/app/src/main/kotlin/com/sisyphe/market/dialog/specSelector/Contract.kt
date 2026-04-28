package com.sisyphe.market.dialog.specSelector

import com.gaea.ext.exec.entity.ErrorResponse
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.framework.event.GiftsListEvent

/**
 * 规格选择器
 */
interface Contract {

    interface View {


        /**
         * 设置计价
         */
        fun setCalcPrice(count: String) {}

        /**
         * 是否显示更换赠品
         */
        fun isShowChangeGift(singleReachGiftActivityList: MutableList<GoodsActivityEntity>?) {}

        /**
         * 没有活动
         */
        fun noActivity(comProperty: ComProperty ) {}

        /**
         * 设置组合商品信息控件的显示
         *
         * @param visible
         */
        fun setComboProductVisible(visible: Int)

        /**
         * 设置组合商品信息控件的数据
         *
         * @param productGroupEntity
         */
        fun setComboProductData(productGroupEntity: ProductGroupResponse.ProductGroupEntity)

        /**
         * 设置普通商品信息控件的数据
         *
         * @param visible
         */
        fun setNormalProductVisible(visible: Int)

        /**
         * 设置普通商品信息控件的数据
         *
         * @param skuEntity
         * @param selectPropertyTips 规格选择提示
         * @param comboList 组合商品列表
         */
        fun setNormalProductData(
            skuEntity: SkuEntity? = null,
            goodsEntity: GoodsEntity? = null,
            selectPropertyTips: String? = null,
            comboList: ArrayList<ProductGroupResponse.ProductGroupEntity>? = null
        )

        /**
         * 设置普通商品选中规格提示
         *
         * @param content
         */
        fun setNormalProductSelectProperty(content: String) {}

        /**
         * 设置规格展示控件数据
         *
         * @param goodsEntity
         * @param defaultSelectSkuCode 选中skuCode
         */
        fun setPropertiesSelectData(goodsEntity: GoodsEntity, defaultSelectSkuCode: String = "")

        /**
         * 设置组合商品数据
         * @param arrayList
         */
        fun setComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>)

        /**
         * 重置组合商品数据
         * @param arrayList
         */
        fun resetComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>)

        /**
         * 设置普通商品计数器数据
         * @param minCount 最小限制数量
         * @param maxCount 最大限制数量
         * @param currentCount 当前数量
         */
        fun setProductCounterData(minCount: Int? = null, maxCount: Int? = null, currentCount: Int? = null, visible: Int? = null)

        /**
         * 设置普通商品超过数量后是否toast提示（默认false）
         */
        fun isProductCounterNotify(isNotify: Boolean)

        /**
         * 设置普通商品是否可以编辑（默认false）
         */
        fun enableProductCounterEditor(enableEditor: Boolean)

        /**
         * 设置组合商品计数器数据
         * @param minCount 最小限制数量
         * @param maxCount 最大限制数量
         * @param currentCount 当前数量
         */
        fun setComboCounterData(minCount: Int? = null, maxCount: Int? = null, currentCount: Int? = null)

        /**
         * 设置组合商品超过数量后是否toast提示（默认false）
         */
        fun isComboCounterNotify(isNotify: Boolean)

        /**
         * 设置组合商品是否可以编辑（默认false）
         */
        fun enableComboCounterEditor(enableEditor: Boolean)

        /**
         * 设置限购提示是否显示
         */
        fun setPurchaseLimitVisible(visible: Int? = null, data: QueryPurchaseLimitBySkuResponse.DataBean? = null) {}

        /**
         * 设置商品活动是否显示
         *
         * @param visible
         * @param data 活动列表
         * @param quantity 已选数量
         * @param skuCode
         * @param giftsListEvent
         * @param activityCode
         */
        fun setProductActivityVisible(
            visible: Int? = null,
            data: MutableList<GoodsActivityEntity>? = null,
            quantity: Int = 0,
            skuCode: String = "",
            isCombo: Boolean = false,
            giftsListEvent: GiftsListEvent? = null,
            activityCode: String? = null,
        ) {
        }

        /**
         * 设置商品提示样式一是否显示
         */
        fun setProductTipStyleOneVisible(visible: Int)

        /**
         * 设置商品提示样式二是否显示
         */
        fun setProductTipStyleTwoVisible(visible: Int, contentStr: String? = null)

        /**
         * 设置商品优惠提示
         */
        fun setProductPreferentialTip(
            visible: Int? = null,
            isRefreshData: Boolean? = null,
            hintStr: String? = "",
            moneyNum: String? = "0.00",
            clickBlock: (() -> Unit)? = null
        ) {
        }

        /**
         * 设置加入购物车按钮是否显示
         */
        fun setAddShoppingCartButtonVisible(visible: Int)

        /**
         * 设置加入购物车按钮样式
         */
        fun setAddShoppingCartButtonStyle(textStr: String? = null, textColor: Int? = null, backGroundColor: Int? = null, isEnabled: Boolean? = true, visible: Int? = null) {}

        /**
         * 设置立即购买按钮是否显示
         */
        fun setBuyNowButtonVisible(visible: Int)

        /**
         * 设置立即购买按钮样式
         */
        fun setBuyNowButtonStyle(textStr: String? = null, textColor: Int? = null, backGroundColor: Int? = null, isEnabled: Boolean? = true)

        /**
         * 设置组合立即购买按钮样式
         */
        fun setComboBuyNowButtonStyle(textStr: String? = null, textColor: Int? = null, backGroundColor: Int? = null, isEnabled: Boolean? = true) {}

        /**
         * 设置组合加入购物车按钮样式
         */
        fun setComboAddShoppingCartButtonStyle(textStr: String? = null, textColor: Int? = null, backGroundColor: Int? = null, isEnabled: Boolean? = true) {}

        /**
         * 设置组合商品加购和购买按钮是否显示
         */
        fun setComboAddShoppingAndBuyButtonVisible(visible: Int)

        /**
         * 关闭弹窗
         */
        fun dismissDialog()

        /**
         * 显示toast提示
         */
        fun showToast(content: String)

        /**
         * 判断登录
         */
        fun judgmentLoginAndBack(isJumpLogin: Boolean): Boolean

        /**
         * 显示加载动画
         */
        fun showLoading() {}

        fun getPerFullSkuList(list:ArrayList<String>){}

        /**
         * 停止加载动画
         */
        fun dismissLoading() {}

        /**
         * 显示活动参数次数不足弹窗
         */
        fun showActivityInsufficient(hintList: MutableList<String>) {}

        /**
         * 设置组合商品加购按钮显示和隐藏
         */
        fun setComboAddShoppingCartButtonVisible(visible: Int) {}

        /**
         * 设置组合商品购买按钮显示和隐藏
         */
        fun setComboBuyNowButtonVisible(visible: Int) {}

        /**
         * 设置组合商品计数器显示和隐藏
         */
        fun setComboStepVisible(visible: Int) {}

        /**
         * 设置普通商品加购和购买按钮是否显示
         */
        fun setNormalAddShoppingAndBuyButtonVisible(visible: Int) {}

        /**
         * 设置普通商品活动控件的tag
         */
        fun setProductActivityViewTag(tag: Any?) {}

        /**
         * 获取普通商品活动控件的tag
         */
        fun getProductActivityViewTag(): Any? {
            return null
        }

        /**
         * 获取普通商品活动控件的Visible
         */
        fun getProductActivityViewVisible(): Int? {
            return null
        }

        /**
         * 设置普通商品限购提示控件的tag
         */
        fun setProductLimitViewTag(tag: Any?) {}

        /**
         * 获取普通商品限购提示控件的tag
         */
        fun getProductLimitViewTag(): Any? {
            return null
        }

        /**
         * 获取普通商品限购提示控件的Visible
         */
        fun getProductLimitViewVisible(): Int? {
            return null
        }

    }

    interface Presenter {

        /**
         * 初始化数据
         */
        fun initData(data: MutableMap<String, Any>, property: ComProperty? = null, isNotRequestData: Boolean? = false)

        /**
         * 重置底部按钮
         */
        fun resetBottomStyle(){}

        /**
         * 设置规格展示控件选择回调
         * @param selectTip 选中规格提示
         * @param skuState 状态说明
         * @param priceRange 包含选中规格的所有sku的价格区间
         * @param inventory 库存
         * @param skuEntity 选中的sku
         */
        fun propertiesSelectCallBack(selectTip: String, skuState: String, priceRange: String, inventory: Int, skuEntity: SkuEntity?) {}

        /**
         * 设置规格展示控件选择回调
         * @param isCheck 是否有选中
         * @param productGroupEntity 组合商品对象
         */
        fun comboPropertiesSelectCallBack(isCheck: Boolean, productGroupEntity: ProductGroupResponse.ProductGroupEntity) {}

        /**
         * 普通商品计数器数据修改回调
         * @param count 修改后数量
         * @param isActionEditor 是否是编辑修改
         */
        fun productCounterCallBack(count: Int, isActionEditor: Boolean) {}

        /**
         * 组合商品计数器数据修改回调
         * @param count 修改后数量
         * @param isActionEditor 是否是编辑修改
         */
        fun comboCounterCallBack(count: Int, isActionEditor: Boolean) {}

        /**
         * 点击立即购买回调
         */
        fun clickBuyNowButtonCallBack() {}


        /**
         * 请求计价接口
         */
        fun requestCalcPrice() {}

        /**
         * 点击加入购物车回调
         */
        fun clickAddShoppingCartCallBack() {}

        /**
         * 点击组合立即购买回调
         */
        fun clickComboBuyNowButtonCallBack() {}

        /**
         * 点击组合加入购物车回调
         */
        fun clickComboAddShoppingCartCallBack() {}

        /**
         * 选中活动回调
         * @param goodsActivityEntity 选中活动
         * @param isHandChoice 是否手动选择
         */
        fun activitySelectedCallBack(goodsActivityEntity: GoodsActivityEntity, isHandChoice: Boolean) {}

        /**
         * 设置商品信息
         */
        fun setProductInfo(goodsEntity: GoodsEntity) {}

        /**
         * 提醒补货回调
         * @param isSuccess 是否成功
         * @param errorMessage 请求错误信息
         */
        fun remindReplenishmentCallBack(isSuccess: Boolean? = null, errorMessage: String? = null) {}


        /**
         * 获得计价结果
         */
        fun getCalcPrice(count: String) {

        }

        /**
         * 获得每满赠数据
         */
        fun getPerFullGifts(specGiftsListEvent: SpecGiftsListEvent) {

        }


        /**
         * 设置活动详情信息
         * @param goodsActivityEntity
         */
        fun setActivityDetailInfo(goodsActivityEntity: GoodsActivityEntity? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置组合数据信息
         * @param data
         */
        fun setComboDataInfo(data: ArrayList<ProductGroupResponse.ProductGroupEntity>? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置预售详情数据信息
         * @param data
         */
        fun setPresaleDetailInfo(data: PreSaleEntity? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置限购数据信息
         * @param data
         */
        fun setPurchaseLimitInfo(data: QueryPurchaseLimitBySkuResponse.DataBean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置活动列表信息
         * @param data
         */
        fun setActivityListInfo(data: GoodsSkuActivityListResponse.DataBean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置领取优惠券信息
         * @param data
         */
        fun setPickUpCouponInfo(data: Boolean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置商品管控状态信息
         * @param data
         */
        fun setProductControlStatusInfo(data: Boolean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 显示活动参数次数不足弹窗回调
         */
        fun showActivityInsufficientBack(isSure: Boolean) {}

        /**
         * 设置预售检查信息
         * @param data
         */
        fun setPresaleInspectInfo(data: Boolean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置组合购买前检测信息
         * @param data
         */
        fun setComboPurchaseCheckInfo(data: Boolean? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置赠品列表信息
         * @param data
         */
        fun setGiftListInfo(data: List<ActivityGiftGoodsEntity>? = null, errorResponse: ErrorResponse? = null) {}

        /**
         * 设置赠品列表回调
         * @param data
         */
        fun setGiftListEventCallBack(data: GiftsListEvent) {}

        /**
         * 设置单品赠品列表回调 购物车
         * @param data
         */
        fun setItemGiftListEventCallBack(data: SpecGiftsListEvent) {}


        /**
         * 设置单品赠品列表回调 购买
         * @param data
         */
        fun setItemGiftListBuyNowEventCallBack(data: SpecGiftsListEvent) {}

        /**
         * 设置加入购物车回调
         * @param data
         */
        fun setAddShoppingCartCallBack(data: Boolean? = null, errorResponse: ErrorResponse? = null, shoppingCardCount: Int = 0) {}

        /**
         * 设置组合商品加入购物车回调
         * @param data
         */
        fun setComboAddShoppingCartCallBack(data: Boolean? = null, errorResponse: ErrorResponse? = null, shoppingCardCount: Int = 0) {}

        /**
         * 关闭dialog回调
         */
        fun onDismissCallBack() {}

    }

    interface Model {

        /**
         * 初始化数据
         */
        fun initData(data: MutableMap<String, Any>)

        /**
         * 获取商品信息
         * @param spuCode
         * @stationCode 镜像店Code
         * @displayChannel 渠道
         */
        fun getProductInfo(spuCode: String? = null, stationCode: String? = null, displayChannel: String? = null)

        /**
         * 提醒补货
         */
        fun requestRemindReplenishment(spuCode: String, skuCode: String)

        /**
         * 获取活动详情
         */
        fun requestActivityDetail(activityCode: String?, couponCode: String?) {}

        /**
         * 获取组合商品列表
         */
        fun requestComboList(spuCode: String, skuCode: String) {}

        /**
         * 请求预售详情
         */
        fun requestPresaleDetail(spuCode: String) {}

        /**
         * 请求限购详情
         * @param skuCode
         * @param presaleId 预售ID
         */
        fun requestPurchaseLimit(skuCode: String, presaleId: String) {}

        /**
         * 请求活动列表
         * @param skuCode
         * @param quantity 商品数量
         * @param filterCoupon 是否需要过滤券活动 1需要（默认） 2不需要
         */
        fun requestActivityList(skuCode: String, quantity: Int, filterCoupon: Int = 1) {}

        /**
         * 请求组合活动列表
         * @param comboCode
         * @param quantity 商品数量
         */
        fun requestComboActivityList(comboCode: String, quantity: Int) {}

        /**
         * 请求领取优惠券
         * @param baseCouponCodes
         */
        fun requestPickUpCoupon(baseCouponCodes: MutableList<String>) {}

        /**
         * 请求商品管控状态
         * @param skuCodes
         */
        fun requestProductControlStatus(skuCodes: MutableList<String>) {}

        /**
         * 请求预售检查
         * @param buyCount 购买数量
         * @param skuCode
         * @param goodsTypeEnum 商品类型：COMBO（组合）
         * @param presaleId 预售ID
         */
        fun requestPresaleInspect(buyCount: Int, skuCode: String, goodsTypeEnum: String, presaleId: String) {}

        /**
         * 请求组合购买前检测
         * @param buyCount 购买数量
         * @param skuCode
         * @param goodsTypeEnum 商品类型：COMBO（组合）
         */
        fun requestComboPurchaseCheck(buyCount: Int, skuCode: String, goodsTypeEnum: String) {}

        /**
         * 请求组合购买前检测
         * @param activityCode 活动code
         * @param cancelAll 用户放弃赠品 1放弃
         * @param gifts 用户已选赠品
         * @param productInfoList 商品详情列表
         */
        fun requestGiftList(
            activityCode: String? = null,
            cancelAll: Int = 0,
            gifts: MutableList<MarketActivityGiftRequest.GiftEntity>? = null,
            productInfoList: MutableList<MarketActivityGiftRequest.ProductEntity>? = null
        ) {
        }

        /**
         * 请求加入购物车
         * @param cartExecuteCommandRequest
         */
        fun requestAddShoppingCart(cartExecuteCommandRequest: CartExecuteCommandRequest) {}

        /**
         * 记录商品加购物车
         * @param quantity 数量
         * @param spuCode 商品编码
         * @param stationCode 商品编码
         */
        fun requestAddGoodsTypeRecord(
            quantity: Int,
            spuCode: String,
            stationCode: String
        ) {
        }

        /**
         * 请求组合商品加入购物车
         * @param cartExecuteCommandRequest
         */
        fun requestComboAddShoppingCart(cartExecuteCommandRequest: CartExecuteCommandRequest) {}


        /**
         * 请求计价接口
         */
        fun requestCalcPrice(activityCode: String ?, quantity: Int, skuCode: String, goodsTypeEnum:String, activityType:String?) {}

        /**
         * 请求每满赠数据
         */
        fun requestPerFullGift(
            activityCode: String, quantity: Int, skuCode: String, isCombo: Boolean
        ) {
        }

    }

}