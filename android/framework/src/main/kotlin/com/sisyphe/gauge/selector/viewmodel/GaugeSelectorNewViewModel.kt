package com.sisyphe.gauge.selector.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.GaugeSelectorNewViewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.framework.event.MoreSpecificationAddSucceedEvent
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.ProductGroupResponse.ProductGroupEntity.ProductGroupComponentEntity
import com.sisyphe.gaea.entity.ProductGroupResponse.ProductGroupEntity.ProductGroupGoodsEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.market.request.PresaleInspectRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest.ComboBean
import com.sisyphe.gaea.pojo.request.ShoppingCartControlStatusRequest
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.RecGiftProductList
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.SingleReachGiftActivityEntity
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.joinActivityInfoCheckItem
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.SeckillInfo
import com.sisyphe.gaea.pojo.response.GaugeSelectorNewResponse
import com.sisyphe.gaea.pojo.response.GaugeSelectorNewResponse.GaugeSelectorNewEntity.ComboInfoListEntity
import com.sisyphe.gaea.pojo.response.LocalSalePropertyEntity
import com.sisyphe.gauge.selector.GaugeBuyNowData
import com.sisyphe.gauge.selector.VerifyBuyNowCallback
import org.greenrobot.eventbus.EventBus

/**
 * 规格选择器viewmodel
 */
class GaugeSelectorNewViewModel(application: Application) : GaugeSelectorNewViewModel(application) {


    /**
     * 当前选中商品数量
     */
    var quantity: MutableIntState = mutableIntStateOf(1)

    /**
     * 当前是否是预售
     */
    var isPresale = false

    /**
     * 当前选中spuCode
     */
    var nowChooseSpu = ""

    /**
     * 当前选中skuCode或者comboCode
     */
    var nowChooseSku = mutableStateOf("")

    /**
     * 当前选中goodsType COMBO,SKU
     */
    var goodsType = mutableStateOf("SKU")

    /**
     * 活动编码
     */
    var activityCode = mutableStateOf("")

    /**
     * 当前是否是组合
     */
    var isCombo = mutableStateOf(false)

    //-----------------------------------------------------------------

    var isCanMinus = mutableStateOf(true)

    var isCanAdd = mutableStateOf(true)

    /**
     * 当前是否是单规格
     */
    var isSingleSku = mutableStateOf(false)

    /**
     * 加入购物车状态监听
     */
    var addCardResponse = mutableStateOf(false)

    /**
     * 加入购物车回调
     */
    var addCardIsSuccess = true


    /**
     * 使用场景
     * BUY_NOW,CART,PRODUCT_DETAIL 规格
     * 购物车切换规格CART_CHANGE_SPEC,  商品兑换EXCHANGE
     */
    var usageChannel: String = ""


    val saleChannelTips = mutableStateOf("")

    /**
     * 当前是否可以弹出底部滑动栏
     */
    val isCanShowBottomSheet = mutableStateOf(false)

    /**
     * 是否显示加载框
     */
    val isShowLoadDialog = mutableStateOf(false)

    /**
     * 当前显示价格
     */
    val nowCalculatePrice = mutableStateOf("")

    /**
     * 规格选择器ui样式
     */
    val isExpanded = mutableStateOf(true)

    /**
     * 商品类型
     */
    var spuType: Int = 1

    /**
     * 组合商品ui中选中位置
     */
    var comboChoosePosition: MutableIntState = mutableIntStateOf(-1)

    /**
     * 组合商品真实在列表中数据位置
     */
    var comboChooseListPosition: MutableIntState = mutableIntStateOf(-1)

    /**
     * 销售属性列表
     */
    val salePropertyList: SnapshotStateList<LocalSalePropertyEntity> =
        mutableStateListOf()

    /**
     * 组合商品
     */
    val comboInfoList: SnapshotStateList<ComboInfoListEntity> = mutableStateListOf()

    /**
     * Sku信息列表,主要用于头部显示数据
     */
    val skuInfoList: SnapshotStateList<GaugeSelectorNewResponse.GaugeSelectorNewEntity.SkuInfoListEntity> =
        mutableStateListOf()

    /**
     * 筛选数据，当前salePropertyName ,用来查询商品名称字段
     */
    var salePropertyName = mutableStateOf("")

    /**
     * 加入购物车事件
     */
    val needAddCardCommand = mutableStateOf(false)

    /**
     * 购物车切换规格需要的数据数据
     */
    var changeGaugeSkuEntity: SkuEntity = SkuEntity()

    /**
     * 是否切换规格
     */
    var isChangeGauge = mutableStateOf(false)

    /**
     *是否关闭规格选择器
     */
    var isCloseGauge = mutableStateOf(false)

    /**
     * 购物车切换规格需要组合的数据
     */
    var comboEntity: ProductGroupResponse.ProductGroupEntity? = null

    /**
     * 是否显示活动不足弹窗
     */
    var isShowUnderActivity: MutableState<Boolean> = mutableStateOf(false)
    var isShowUnderActivityFrom: Int = 0

    /**
     * 动态信息-限购信息
     */
    var purchaseLimitInfo: MutableState<GaugeSelectorDynNewResponse.LocalPurchaseLimitInfo> =
        mutableStateOf(GaugeSelectorDynNewResponse.LocalPurchaseLimitInfo())

    //活动不足弹窗
    var joinActivityInfoCheckList: ArrayList<joinActivityInfoCheckItem> = arrayListOf()

    /**
     * 最大限购数
     */
    var maxLimit = mutableIntStateOf(0)

    /**
     * 动态信息-底部按钮
     */
    var buttonList: SnapshotStateList<String> = mutableStateListOf()

    /**
     * 动态信息-单品满赠
     */
    var singleReachGiftActivityList: SnapshotStateList<SingleReachGiftActivityEntity> =
        mutableStateListOf()

    /**
     * 动态信息-单品满赠（更换赠品选择数据）
     */
    private var recGiftProductList: SnapshotStateList<RecGiftProductList> =
        mutableStateListOf()


    /**
     * 动态信息-活动列表
     */
    var activityList: SnapshotStateList<GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.LocalActivityListEntity> =
        mutableStateListOf()

    /**
     * 秒杀信息
     */
    private var seckillInfo: SeckillInfo = SeckillInfo()
    private var onSaleInfoText = ""

    /**
     * 组合列表
     */
    var nowShowComboCodeList: SnapshotStateList<ComboInfoListEntity> = mutableStateListOf()

    /**
     * 规格选择器顶部数据
     */
    var localHeadData: MutableState<GaugeSelectorDynNewResponse.LocalHeadData> =
        mutableStateOf(GaugeSelectorDynNewResponse.LocalHeadData())

    /**
     * 点击补货提醒
     */
    var isClickArrivalReminder: MutableState<Boolean> = mutableStateOf(false)

    private var marketViewModel: MarketViewModel? = null
    private var shoppingCartViewModel: ShoppingCartViewModel? = null

    fun setModel(marketViewModel: MarketViewModel, shoppingCartViewModel: ShoppingCartViewModel) {
        this.marketViewModel = marketViewModel
        this.shoppingCartViewModel = shoppingCartViewModel
    }


    /**
     * 满赠数据
     */
    var perFullSkuList: ArrayList<String> = arrayListOf()
    private fun updateFullSkuList(list: ArrayList<String>) {
        perFullSkuList.clear()
        perFullSkuList.addAll(list)
    }


    /**
     * 每满赠数据
     */
    var perSingleReachGiftActivityList: SnapshotStateList<GoodsActivityEntity> =
        mutableStateListOf()


    /**
     * 满赠数据兼容老版本
     */
    private fun updateSingleReachGiftActivity(data: ArrayList<SingleReachGiftActivityEntity>) {
        if (data.size > 0) {
            perSingleReachGiftActivityList.clear()
            val singleReachGiftActivityEntity = data[0]
            val goodsActivityEntity = GoodsActivityEntity()
            goodsActivityEntity.activityCode = singleReachGiftActivityEntity.activityCode
            goodsActivityEntity.activityType = singleReachGiftActivityEntity.activityType
            goodsActivityEntity.conditionActivityType =
                singleReachGiftActivityEntity.activityCategory
            goodsActivityEntity.visibleName = singleReachGiftActivityEntity.showText
            goodsActivityEntity.noStock = singleReachGiftActivityEntity.giftClaimedOut
            goodsActivityEntity.receive = singleReachGiftActivityEntity.receive
            goodsActivityEntity.activityJoinStatus =
                singleReachGiftActivityEntity.activityJoinStatus
            val selectedGoods: ArrayList<ActivityGiftGoodsEntity> = arrayListOf()
            singleReachGiftActivityEntity.recGiftProductList.forEach {
                val activityGiftGoodsEntity = ActivityGiftGoodsEntity()
                activityGiftGoodsEntity.spuCode = it.spuCode
                activityGiftGoodsEntity.skuCode = it.skuCode
                activityGiftGoodsEntity.quantity = it.quantity
                activityGiftGoodsEntity.giftTypeEnum = it.giftTypeEnum
                selectedGoods.add(activityGiftGoodsEntity)
            }
            goodsActivityEntity.selectedGoods = selectedGoods
            goodsActivityEntity.compareValue = singleReachGiftActivityEntity.compareValue.toString()
            goodsActivityEntity.ruleConditionText = singleReachGiftActivityEntity.ruleConditionText
            perSingleReachGiftActivityList.add(goodsActivityEntity)
        }
    }


    /**
     * 组合当前选中的sku组合的商品信息
     * 主要作用于切换规格
     */
    fun getPropertyValues() {
        salePropertyName.value = ""
        salePropertyList.forEach { it ->
            it.propertyValues.forEach {
                //实时记录当前选中的拼接字段
                if (it.defaultChecked.value) {
                    if (salePropertyName.value.isNotBlank()) {
                        salePropertyName.value += "-" + it.showText
                    } else {
                        salePropertyName.value += it.showText
                    }
                }
            }
        }

        if (salePropertyName.value.isBlank()) {
            salePropertyName.value = "请选择规格"
        }

        val skuInfoListEntity = skuInfoList.findLast {
            it.saleProperty == salePropertyName.value
        }

        skuInfoListEntity?.let {
            setHeadData(it)
            getComboGroupList(it.comboCodeList)
        }
    }

    private fun setHeadData(skuInfoListEntity: GaugeSelectorNewResponse.GaugeSelectorNewEntity.SkuInfoListEntity) {
        localHeadData.value.image = skuInfoListEntity.imgUrl
        localHeadData.value.title = skuInfoListEntity.spuName
        localHeadData.value.author = skuInfoListEntity.authorName
        localHeadData.value.spuType = skuInfoListEntity.spuType
        localHeadData.value.salePrice = skuInfoListEntity.salePrice
        localHeadData.value.standardPrice = skuInfoListEntity.standardPrice
        localHeadData.value.pressName = skuInfoListEntity.pressName
        localHeadData.value.discountAmount.value = ""
        localHeadData.value.comboAmount = 0
        saleChannelTips.value = skuInfoListEntity.saleChannelTips
        nowChooseSku.value = skuInfoListEntity.skuCode
        nowChooseSpu = skuInfoListEntity.spuCode
        isPresale = skuInfoListEntity.presale
    }


    /**
     * 切换规格后通知前置页面
     */
    fun notifyGaugeSwitchEvent() {
        val skuInfoListEntity = skuInfoList.findLast {
            it.saleProperty == salePropertyName.value
        }
        skuInfoListEntity?.let {
            EventBus.getDefault().post(
                ProductPropertiesSwitchEvent(
                    newSkuCode = it.skuCode,
                    newSpuCode = nowChooseSpu,
                    newSpuType = it.spuType,
                    primaryProperty = it.saleProperty,
                    uuid = ""
                )
            )
        }
    }


    /**
     * 来自组合商品，选择组合后更新顶部商品效果
     */
    fun updateHeadData(position: Int) {
        saleChannelTips.value = ""
        val data = comboInfoList[position]
        localHeadData.value.image = data.imgUrl
        localHeadData.value.title = data.comboName
        localHeadData.value.salePrice = data.comboPrice
        localHeadData.value.discountAmount.value = data.discountAmount
        localHeadData.value.comboAmount = data.comboAmount
    }

    /**
     * 类型
     */
    fun getBtnText(type: String): String {
        val btnName = when (type) {
            "CART" -> "加入购物车"
            "PRESALE_NOT_STARTED" -> "预售未开始"
            "BUY_PRESALE" -> "预售购买"
            "PRESALE_SOLD_OUT" -> "预售售罄"
            "SOLD_OUT" -> "库存不足"
            "ARRIVAL_REMINDER" -> "到货提醒"
            "BUY_NOW" -> "立即购买"
            "SECKILL_IN_PROGRESS" -> "商品正在秒杀，去看看"
            "BUY_NOT_SUPPORTED" -> "商品不支持购买"
            "BUY_NOW_DISABLED" -> "立即购买" //立即购买按钮禁用
            "CART_DISABLED" -> "加入购物车"//加入购物车按钮禁用
            "TIMED_SALE" -> onSaleInfoText
            "GO_EXCHANGE" -> "去兑换" //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> "确定" //购物车确认切换规格
            else -> {
                "立即购买"
            }
        }
        return btnName
    }

    fun getSingleBtnText(type: String): String {
        val btnName = when (type) {
            "CART" -> "加入购物车"
            "PRESALE_NOT_STARTED" -> "预售未开始"
            "BUY_PRESALE" -> "预售购买"
            "PRESALE_SOLD_OUT" -> "预售售罄"
            "SOLD_OUT" -> "库存不足"
            "ARRIVAL_REMINDER" -> "到货提醒"
            "BUY_NOW" -> "立即购买"
            "SECKILL_IN_PROGRESS" -> "商品正在秒杀，去看看"
            "BUY_NOT_SUPPORTED" -> "商品不支持购买"
            "BUY_NOW_DISABLED" -> "立即购买" //立即购买按钮禁用
            "CART_DISABLED" -> "加入购物车"//加入购物车按钮禁用
            "TIMED_SALE" -> onSaleInfoText
            "GO_EXCHANGE" -> "去兑换" //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> "确定" //购物车确认切换规格
            else -> {
                "立即购买"
            }
        }
        return btnName
    }


    /**
     * 背景颜色
     */
    fun getBtnColor(type: String): Long {
        val color = when (type) {
            "CART" -> 0xffFCF2F2 //加入购物车
            "PRESALE_NOT_STARTED" -> 0xffF0F0F0 //预售未开售
            "BUY_PRESALE" -> 0xffC50000 //预售购买
            "PRESALE_SOLD_OUT" -> 0xffF0F0F0 //预售售罄
            "SOLD_OUT" -> 0xffF0F0F0//缺货
            "ARRIVAL_REMINDER" -> 0xffF0F0F0 //到货提醒
            "BUY_NOW" -> 0xffC50000 //立即购买
            "SECKILL_IN_PROGRESS" -> 0xFF046626 //秒杀中
            "BUY_NOT_SUPPORTED" -> 0xffF0F0F0 //商品不支持购买
            "BUY_NOW_DISABLED" -> 0xffF0F0F0 //立即购买按钮禁用
            "CART_DISABLED" -> 0xffF0F0F0//加入购物车按钮禁用
            "TIMED_SALE" -> 0xffF0F0F0 //定时开售
            "GO_EXCHANGE" -> 0xfff0f0f0 //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> 0xffC50000 //购物车确认切换规格
            else -> 0xffC50000
        }
        return color
    }

    /**
     * 背景颜色
     */
    fun getSingleBtnColor(type: String): Long {
        val color = when (type) {
            "CART" -> 0xffC50000 //加入购物车
            "PRESALE_NOT_STARTED" -> 0xffF0F0F0 //预售未开售
            "BUY_PRESALE" -> 0xffC50000 //预售购买
            "PRESALE_SOLD_OUT" -> 0xffF0F0F0 //预售售罄
            "SOLD_OUT" -> 0xffF0F0F0 //缺货
            "ARRIVAL_REMINDER" -> 0xff046626 //到货提醒
            "BUY_NOW" -> 0xffC50000 //立即购买
            "SECKILL_IN_PROGRESS" -> 0xFF046626 //秒杀中
            "BUY_NOT_SUPPORTED" -> 0xffF0F0F0 //商品不支持购买
            "BUY_NOW_DISABLED" -> 0xffF0F0F0 //立即购买按钮禁用
            "CART_DISABLED" -> 0xffF0F0F0//加入购物车按钮禁用
            "TIMED_SALE" -> 0xffF0F0F0 //定时开售
            "GO_EXCHANGE" -> 0xfff0f0f0 //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> 0xffC50000 //购物车确认切换规格
            else -> 0xffC50000
        }
        return color
    }

    /**
     * 文案颜色
     */
    fun getBtnTextColor(type: String): Long {
        val color = when (type) {
            "CART" -> 0xffC50000 //加入购物车
            "PRESALE_NOT_STARTED" -> 0x33000000 //预售未开售
            "BUY_PRESALE" -> 0xffffffff //预售购买
            "PRESALE_SOLD_OUT" -> 0x33000000 //预售售罄
            "SOLD_OUT" -> 0x33000000 //缺货
            "ARRIVAL_REMINDER" -> 0xffffffff //到货提醒
            "BUY_NOW" -> 0xffffffff //立即购买
            "SECKILL_IN_PROGRESS" -> 0xffffffff //秒杀中
            "BUY_NOT_SUPPORTED" -> 0x33000000 //商品不支持购买
            "BUY_NOW_DISABLED" -> 0x33000000 //立即购买按钮禁用
            "CART_DISABLED" -> 0x33000000//加入购物车按钮禁用
            "TIMED_SALE" -> 0x33000000 //定时开售
            "GO_EXCHANGE" -> 0x33000000 //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> 0xffffffff //购物车确认切换规格
            else -> 0xff000000
        }
        return color
    }

    /**
     * 文案颜色 (单按钮)
     */
    fun getSingleBtnTextColor(type: String): Long {
        val color = when (type) {
            "CART" -> 0xffffffff //加入购物车
            "PRESALE_NOT_STARTED" -> 0x33000000 //预售未开售
            "BUY_PRESALE" -> 0xffffffff //预售购买
            "PRESALE_SOLD_OUT" -> 0x33000000 //预售售罄
            "SOLD_OUT" -> 0x33000000 //缺货
            "ARRIVAL_REMINDER" -> 0xffffffff //到货提醒
            "BUY_NOW" -> 0xffffffff //立即购买
            "SECKILL_IN_PROGRESS" -> 0xffffffff //秒杀中
            "BUY_NOT_SUPPORTED" -> 0x33000000 //商品不支持购买
            "BUY_NOW_DISABLED" -> 0x33000000 //立即购买按钮禁用
            "CART_DISABLED" -> 0x33000000//加入购物车按钮禁用
            "TIMED_SALE" -> 0x33000000 //定时开售
            "GO_EXCHANGE" -> 0x33000000 //去兑换
            "CART_CONFIRM_CHANGE_SPEC" -> 0xffffffff //购物车确认切换规格
            else -> 0xff000000
        }
        return color
    }


    /**
     * 重置sku选中状态
     * 主要用于选择组合后重置sku选择
     */
    fun cleanSkuData() {
        salePropertyList.forEach { it ->
            it.propertyValues.forEach {
                //实时记录当前选中的拼接字段
                if (it.defaultChecked.value) {
                    it.defaultChecked.value = false
                }
            }
        }
        getPropertyValues()
    }

    /**
     * 选择sku后重置组合数据
     */
    fun cleanComboData() {
        comboChoosePosition.intValue = -1
    }

    fun resetCountState() {
        isCanMinus.value = true
        isCanAdd.value = true
    }


    /**
     * 立即购买，
     * 加入购物车按钮逻辑点击
     */
    fun clickBtn(type: String) {
        //未选中任何规格和组合时，点击购买需要中断
        if (comboChoosePosition.intValue == -1 && salePropertyName.value == "请选择规格") {
            Toast.makeText(getApplication(), "请选择规格", Toast.LENGTH_SHORT).show()
            return
        }

        when (type) {
            //加入购物车
            "CART" -> {
                needAddCardCommand.value = true
            }


            //预售购买
            "BUY_PRESALE" -> {
                verifyBuyNow(object : VerifyBuyNowCallback {
                    override fun isSuccess(isSuccess: Boolean) {
                        if (joinActivityInfoCheckList.size > 0) {
                            isShowUnderActivityFrom = 0
                            isShowUnderActivity.value = true
                        } else {
                            val gaugeBuyNowData = GaugeBuyNowData()
                            gaugeBuyNowData.toBuyNow(this@GaugeSelectorNewViewModel)
                        }
                    }
                })
            }

            //到货提醒
            "ARRIVAL_REMINDER" -> {
                isClickArrivalReminder.value = true
            }

            //立即购买
            "BUY_NOW" -> {
                if (purchaseLimitInfo.value.limit.value != 0) {
                    val nowBuyCount = quantity.intValue + purchaseLimitInfo.value.purchased.value
                    if (nowBuyCount > purchaseLimitInfo.value.limit.value) {
                        Toast.makeText(
                            getApplication(),
                            "该商品已达购买上限，无法继续购买哟",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        verifyBuyNow(object : VerifyBuyNowCallback {
                            override fun isSuccess(isSuccess: Boolean) {
                                if (joinActivityInfoCheckList.size > 0) {
                                    isShowUnderActivityFrom = 0
                                    isShowUnderActivity.value = true
                                } else {
                                    val gaugeBuyNowData = GaugeBuyNowData()
                                    gaugeBuyNowData.toBuyNow(this@GaugeSelectorNewViewModel)
                                }

                            }
                        })
                    }
                } else {
                    verifyBuyNow(object : VerifyBuyNowCallback {
                        override fun isSuccess(isSuccess: Boolean) {

                            if (joinActivityInfoCheckList.size > 0) {
                                isShowUnderActivityFrom = 0
                                isShowUnderActivity.value = true
                            } else {
                                val gaugeBuyNowData = GaugeBuyNowData()
                                gaugeBuyNowData.toBuyNow(this@GaugeSelectorNewViewModel)
                            }

                        }
                    })
                }
            }

            //秒杀中
            "SECKILL_IN_PROGRESS" -> {
                jumpNewAction(
                    linkType = seckillInfo.linkType,
                    skipValue = seckillInfo.skipValue,
                    sourceName = "商品详情",
                )
            }
            //去兑换
            "GO_EXCHANGE" -> {
                verifyBuyNow(object : VerifyBuyNowCallback {
                    override fun isSuccess(isSuccess: Boolean) {
                        if (joinActivityInfoCheckList.size > 0) {
                            isShowUnderActivityFrom = 3
                            isShowUnderActivity.value = true
                        } else {
                            val gaugeBuyNowData = GaugeBuyNowData()
                            gaugeBuyNowData.toBuyNow(this@GaugeSelectorNewViewModel, 3)
                        }
                    }
                })
            }


            //缺货
            "SOLD_OUT" -> {

            }

            //购物车确认切换规格
            "CART_CONFIRM_CHANGE_SPEC" -> {
                changeGaugeSkuEntity.spuCode = nowChooseSpu
                changeGaugeSkuEntity.spuType = spuType
                changeGaugeSkuEntity.skuCode = nowChooseSku.value
                changeGaugeSkuEntity.count = quantity.intValue.toUInt()
                if (nowShowComboCodeList.size > 0) {
                    comboEntity = ProductGroupResponse.ProductGroupEntity()
                    comboEntity?.comboCode = nowShowComboCodeList[0].comboCode
                    comboEntity?.comboName = nowShowComboCodeList[0].comboName
                    comboEntity?.comboPrice = nowShowComboCodeList[0].comboPrice.toDouble()
                    comboEntity?.comboAmount = nowShowComboCodeList[0].comboAmount
                    val comboGroupList: ArrayList<ProductGroupComponentEntity> = arrayListOf()
                    nowShowComboCodeList[0].comboGroupList.forEach {
                        val productGroupComponentEntity = ProductGroupComponentEntity()
                        productGroupComponentEntity.type = 0
                        productGroupComponentEntity.comboGroupCode = it.comboGroupCode
                        productGroupComponentEntity.comboGroupName = it.comboGroupName
                        productGroupComponentEntity.optionalNum = it.optionalNum
                        val comboGroupDetails: ArrayList<ProductGroupGoodsEntity> = arrayListOf()
                        it.comboGroupDetails.forEach { comboGroupDetailsItem ->
                            val productGroupGoodsEntity = ProductGroupGoodsEntity()
                            productGroupGoodsEntity.skuCode = comboGroupDetailsItem.skuCode
                            productGroupGoodsEntity.spuCode = comboGroupDetailsItem.spuCode
                            comboGroupDetails.add(productGroupGoodsEntity)
                        }
                        productGroupComponentEntity.comboGroupDetails = comboGroupDetails
                        comboGroupList.add(productGroupComponentEntity)
                    }

                    comboEntity?.comboGroupList = comboGroupList
                    comboEntity?.comboPurpose = nowShowComboCodeList[0].comboPurpose
                    comboEntity?.comboType = nowShowComboCodeList[0].comboType.toInt()
                }
                isChangeGauge.value = true
            }


            else -> {}
        }
    }

    /**
     * 通过选中的数据遍历得到当前选中的组合数据
     */
    private fun getComboGroupList(comboList: ArrayList<String>) {
        nowShowComboCodeList.clear()
        val filteredItems = comboInfoList
            .filter { item -> comboList.contains(item.comboCode) } // 筛选符合条件的项
        nowShowComboCodeList.addAll(filteredItems)
    }

    /**
     * 规格选择器主数据请求
     */
    val gaugeSelectorTag = MediatorLiveData<Unit>().apply {
        addSource(getGaugeSelectDataOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    val errorMessage = response.errorResponse?.errorMessage
                    Toast.makeText(getApplication(), errorMessage, Toast.LENGTH_SHORT).show()
                    isCloseGauge.value = true
                }

                is RemoteWrapResponse.Success -> {

                    val data = response.response?.data
                    data?.let {
                        if (it.salePropertyList.size <= 1 && it.comboInfoList.size == 0 && it.salePropertyList[0].propertyValues.size <= 1 && usageChannel == "CART") {
                            //不用弹规格选择器,直接走加入购物车
                            nowChooseSku.value = it.skuInfoList[0].skuCode
                            needAddCardCommand.value = true
                            return@addSource
                        } else {
                            isCanShowBottomSheet.value = true
                        }

                        salePropertyList.clear()
                        comboInfoList.clear()
                        skuInfoList.clear()
                        //转换数据本地使用
                        it.salePropertyList.forEach { localSalePropertyEntityItem ->
                            val localSalePropertyEntity = LocalSalePropertyEntity(
                                propertyName = localSalePropertyEntityItem.propertyName,
                                propertyValues = localSalePropertyEntityItem.propertyValues.map {
                                    LocalSalePropertyEntity.LocalPropertyValuesEntity(
                                        showText = it.showText,
                                        defaultChecked = mutableStateOf(it.defaultChecked)
                                    )
                                }.toMutableStateList()
                            )
                            salePropertyList.add(localSalePropertyEntity)
                        }
                        comboInfoList.addAll(it.comboInfoList)
                        skuInfoList.addAll(it.skuInfoList)

                        //只有一个规格不显示规格
                        if (it.comboInfoList.isEmpty() && it.skuInfoList.size == 1) {
                            isSingleSku.value = true
                            setHeadData(it.skuInfoList[0])
                        }
                    }
                }
            }
        }
    }

    /**
     * 动态更新用户选择的满增数据
     */
    fun updateRecGiftProductList(giftsListEvent: SpecGiftsListEvent) {
        //满赠-赠品信息
        val skuList: ArrayList<String> = arrayListOf()
        giftsListEvent.skuCodes?.forEach {
            skuList.add(it)
        }
        updateFullSkuList(skuList)

        perSingleReachGiftActivityList[0].selectedGoods.clear()
        giftsListEvent.goodsList?.forEach {
            val activityGiftGoodsEntity = ActivityGiftGoodsEntity()
            activityGiftGoodsEntity.spuCode = it.spuCode
            activityGiftGoodsEntity.skuCode = it.skuCode
            activityGiftGoodsEntity.quantity = it.quantity
            activityGiftGoodsEntity.giftTypeEnum = it.giftTypeEnum
            perSingleReachGiftActivityList[0].selectedGoods.add(activityGiftGoodsEntity)
        }
    }


    /**
     * 动态更新用户选择的活动数据
     */
    fun unDateActivityDataList(giftsListEvent: GiftsListEvent) {
        val goodsLists = giftsListEvent.goodsList
        activityList.findLast {
            it.activityJoinStatus.value == "SELECTED"
        }.apply {
            this?.recGiftProductList?.clear()
            goodsLists.forEach {
                val recGiftProductList = RecGiftProductList()
                recGiftProductList.spuCode = it.spuCode
                recGiftProductList.skuCode = it.skuCode
                recGiftProductList.quantity = it.quantity
                recGiftProductList.giftTypeEnum = it.giftTypeEnum
                this?.recGiftProductList?.add(recGiftProductList)
            }
        }
    }


    /**
     * 规格选择器-动态信息
     */
    val gaugeSelectorDynamicTag = MediatorLiveData<Unit>().apply {
        addSource(getGaugeSelectDynDataOfLiveData) { response ->
            isShowLoadDialog.value = false
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val data = response.response?.data
                    data?.let {

                        joinActivityInfoCheckList = it.activityInfo.joinActivityInfoCheckList

                        //限购信息
                        purchaseLimitInfo.value.limit.value = it.purchaseLimitInfo.limit
                        purchaseLimitInfo.value.purchased.value = it.purchaseLimitInfo.purchased
                        purchaseLimitInfo.value.stock.value = it.purchaseLimitInfo.stock

                        if (it.purchaseLimitInfo.limit != 0 && it.purchaseLimitInfo.stock != 0) {
                            maxLimit.intValue =
                                if (it.purchaseLimitInfo.limit > it.purchaseLimitInfo.stock) {
                                    it.purchaseLimitInfo.stock
                                } else {
                                    it.purchaseLimitInfo.limit
                                }
                        } else if (it.purchaseLimitInfo.limit == 0 && it.purchaseLimitInfo.stock != 0) {
                            maxLimit.intValue = it.purchaseLimitInfo.stock
                        } else if (it.purchaseLimitInfo.limit == 0 && it.purchaseLimitInfo.stock == 0) {
                            //不支持购买计步器加减
                            maxLimit.intValue = 0
                        }

                        //底部按钮信息
                        buttonList.clear()
                        buttonList.addAll(it.bottomInfo.buttonList)
                        nowCalculatePrice.value = it.bottomInfo.discountedPrice
                        seckillInfo = it.bottomInfo.seckillInfo
                        onSaleInfoText = it.bottomInfo.onSaleInfo.showText

                        //满赠信息
                        singleReachGiftActivityList.clear()
                        singleReachGiftActivityList.addAll(it.activityInfo.singleReachGiftActivityList)
                        updateSingleReachGiftActivity(it.activityInfo.singleReachGiftActivityList)

                        //满赠-赠品信息
                        recGiftProductList.clear()
                        if (it.activityInfo.singleReachGiftActivityList.size > 0) {
                            recGiftProductList.addAll(it.activityInfo.singleReachGiftActivityList[0].recGiftProductList)
                            val skuList: ArrayList<String> = arrayListOf()
                            it.activityInfo.singleReachGiftActivityList[0].recGiftProductList.forEach { giftProductListItem ->
                                skuList.add(giftProductListItem.skuCode)
                            }
                            updateFullSkuList(skuList)
                        } else {
                            updateFullSkuList(arrayListOf())
                        }

                        //活动信息
                        activityList.clear()
                        it.activityInfo.activityList.forEach { activityItem ->
                            val localActivityListEntity =
                                GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.LocalActivityListEntity(
                                    activityCode = activityItem.activityCode,
                                    receive = activityItem.receive,
                                    activityCategory = activityItem.activityCategory,
                                    activityCategoryName = activityItem.activityCategoryName,
                                    showText = activityItem.showText,
                                    activityJoinStatus = mutableStateOf(activityItem.activityJoinStatus),
                                    giftClaimedOut = activityItem.giftClaimedOut,
                                    activityType = activityItem.activityType,
                                    discountedPrice = mutableStateOf(activityItem.discountedPrice),
                                    recGiftProductList = activityItem.recGiftProductList.toMutableStateList()
                                )
                            activityList.add(localActivityListEntity)
                        }
                    }
                }
            }
        }
    }


    /**
     * 规格选择器-计价
     */
    val calcPriceTag = MediatorLiveData<Unit>().apply {
        addSource(calcPriceOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val data = response.response?.data
                    data?.let {
                        nowCalculatePrice.value = it.amount
                    }
                }
            }
        }
    }


    /**
     * 补货提醒
     */
    val arrivalReminderTag = MediatorLiveData<Unit>().apply {
        addSource(toastReplenishStockOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {


                    val data = response.response?.data
                    data?.let {
                        Toast.makeText(getApplication(), "已订阅到货提醒", Toast.LENGTH_SHORT)
                            .show()
                        isCloseGauge.value = true
                    }
                }
            }
        }
    }


    /**
     * 加入购物车
     */
    val cartExecuteCommandTag = MediatorLiveData<Unit>().apply {
        addSource(cartExecuteCommandOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    Toast.makeText(getApplication(), response.errorResponse?.errorMessage ?: "", Toast.LENGTH_SHORT).show()
                    addCardIsSuccess = false
                    isCloseGauge.value = true
                }

                is RemoteWrapResponse.Success -> {
                    addCardIsSuccess = true
                    addCardResponse.value = true
                    //老版本代码某些地方是通过eventbus通知的
                    EventBus.getDefault().post(MoreSpecificationAddSucceedEvent(quantity.intValue))
                }
            }
        }
    }


    /**
     *购买前进行商品校验
     * */
    private fun verifyBuyNow(verifyBuyNowCallback: VerifyBuyNowCallback) {

        //组合商品走/purchase-inspect
        if (isCombo.value) {
            marketViewModel?.comboPurchaseCheck(
                PresaleInspectRequest(
                    amount = quantity.intValue,
                    skuCode = nowChooseSku.value,
                    goodsTypeEnum = "COMBO"
                )
            )?.observeForever { response ->
                response.response?.let {
                    checkLimitPay(verifyBuyNowCallback)

                } ?: response.errorResponse?.let {
                    Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            //普通商品走check-center-control-status-goods
            shoppingCartViewModel?.queryControlStatus2ShoppingCart(
                ShoppingCartControlStatusRequest(
                    goodsSkuList = arrayListOf(nowChooseSku.value)
                )
            )?.observeForever { response ->
                response.response?.let {
                    checkLimitPay(verifyBuyNowCallback)
                } ?: response.errorResponse?.let {
                    Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    /**
     * 商品校验完成后走限购查询
     */
    private fun checkLimitPay(verifyBuyNowCallback: VerifyBuyNowCallback) {
        val goodsList = mutableListOf<PurchaseInspectRequest.Bean>()
        if (!isCombo.value) {
            goodsList.add(
                PurchaseInspectRequest.Bean(
                    amount = quantity.intValue,
                    skuCode = nowChooseSku.value,
                    presaleId = "",
                    baseGoods = true,
                )
            )
        }

        //得到活动赠品对象
        val selectActivity = activityList.findLast {
            it.activityJoinStatus.value == "SELECTED"
        }

        //活动赠品数据
        selectActivity?.recGiftProductList?.forEach {
            if (it.giftTypeEnum == "REAL_GIFT") {
                goodsList.add(
                    PurchaseInspectRequest.Bean(
                        amount = it.quantity,
                        skuCode = it.skuCode,
                        baseGoods = false,
                    )
                )
            }
        }


        val purchaseInspectRequest = PurchaseInspectRequest(orderGoodsDetailList = goodsList)


        if (isCombo.value) {
            val comboData = comboInfoList[comboChooseListPosition.intValue]
            val comboBean = ComboBean(amount = comboData.comboAmount, comboCode = comboData.comboCode)
            purchaseInspectRequest.comboDetailDTOS = arrayListOf(comboBean)
        }

        purchaseInspect(purchaseInspectRequest)
            .observeForever { response ->
                response.response?.let {
                    if (true == it.data?.quantityOutOfLimitList?.isEmpty() && true == it.data?.stockOutOfLimitList?.isEmpty()) {
                        verifyBuyNowCallback.isSuccess(true)
                    } else {
                        if (true == it.data?.quantityOutOfLimitList?.isNotEmpty()) {
                            Toast.makeText(getApplication(), "已超过限购数量", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(getApplication(), "数量超过库存范围", Toast.LENGTH_SHORT).show()
                        }
                    }
                } ?: response.errorResponse?.let {
                    when (it.errorType) {
                        200102 -> {
                            // 1 toast 提示  2 关闭规格选择器
                            Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                            isCloseGauge.value = true
                        }

                        200103, 200104 -> {
                            // 1 toast 提示  2 刷新数据，调用规格选择器
                            Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                        }

                        200106 -> {
                            Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                            // 1 toast 提示  2 关闭规格选择器
                            isCloseGauge.value = true
                        }

                        else -> {

                        }
                    }
                    Toast.makeText(getApplication(), it.errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
    }

    /**
     * 去购买
     */
    fun toBuyNow() {
        val gaugeBuyNowData = GaugeBuyNowData()
        gaugeBuyNowData.toBuyNow(this@GaugeSelectorNewViewModel, isShowUnderActivityFrom)
    }

    /**
     * 规格选择器是否只选择了一个
     */
    fun nowGaugeChooseItemName(salePropertyList: SnapshotStateList<LocalSalePropertyEntity>): String {
        var splicingName = ""
        salePropertyList.forEachIndexed { index, localSalePropertyEntity ->
            localSalePropertyEntity.propertyValues.forEach {
                //实时记录当前选中的拼接字段
                if (it.defaultChecked.value) {
                    splicingName += if (splicingName.isNotBlank()) {
                        "-" + it.showText
                    } else {
                        it.showText
                    }
                }
            }
        }
        return splicingName
    }

}

