package com.sisyphe.mobile.commodity

import android.Manifest
import android.app.Application
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.amap.api.location.AMapLocationClient
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ProductViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.GoodsSimilarityEntity
import com.sisyphe.gaea.pojo.request.MarketCategoryProductsRequest
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.request.ProductsSimilarityRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.GiftProductInfo
import com.sisyphe.gaea.pojo.response.CommodityClassifyEntity.CommodityCategoryEntity
import com.sisyphe.gaea.pojo.response.CommodityDetailBaseRequest
import com.sisyphe.gaea.pojo.response.CommodityDetailResponse
import com.sisyphe.gaea.pojo.response.CommodityLabelType
import com.sisyphe.gaea.pojo.response.CommodityPromiseEntity.PromiseEntity
import com.sisyphe.gaea.pojo.response.CommoditySalePropertiesEntity.CommodityAuthorEntity
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.activity.repository.LocationEntity
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class CommodityMaterialViewModel(private val application: Application) : ProductViewModel(application) {

    val trojan by lazy { Trojan.getFactory(CommodityMaterialViewModel::class.java) }

    /**
     * WebView 动态高度 (px)
     */
    val webViewHeight = mutableIntStateOf(0)

    fun updateWebViewHeight(height: Int) {
        this.webViewHeight.intValue = height
    }

    val isToastVisible = mutableStateOf(false)
    val toastMessage = mutableStateOf("")
    val toastType = mutableStateOf(ToastType.NORMAL)
    val toastPosition = mutableStateOf(Alignment.TopCenter)

    fun showToast(message: String, toastType: ToastType, toastPosition: Alignment = Alignment.TopCenter) {
        this.toastMessage.value = message
        this.isToastVisible.value = true
        this.toastType.value = toastType
        this.toastPosition.value = toastPosition
    }

    enum class ToastType {
        SUCCESS,
        FAILURE,
        NORMAL
    }

    /**
     * 骨架图显示控制
     */
    val isSkeletonVisible = mutableStateOf(true)

    fun closeSkeleton() {
        this.isSkeletonVisible.value = false
    }

    val isScrollToTop = mutableStateOf(false)

    fun doingScrollToTop() {
        isScrollToTop.value = true
    }

    fun resetScrollStatus() {
        isScrollToTop.value = false
    }

    /**
     * 页面滚动偏移量
     */
    val pageScrollOffsetHeight = mutableIntStateOf(0)

    fun syncPageScrollOffsetHeight(offset: Int) {
        trojan.debug("页面滚动距离：\t$offset")
        this.pageScrollOffsetHeight.intValue = offset
    }

    /**
     * 页面滚动偏移量百分比
     */
    val pageScrollOffsetHeightPercent = mutableFloatStateOf(0F)

    fun changePageScrollOffsetHeight(offset: Int) {
        if (0 == firstItemHeight.intValue) {
            this.pageScrollOffsetHeightPercent.floatValue = 0f
        } else {
            this.pageScrollOffsetHeightPercent.floatValue = (offset / firstItemHeight.intValue.toFloat()).coerceIn(0F..1F)
        }
    }

    /**
     * 顶部第一个模块的高度（根据宽的按照比例计算出来）
     */
    val firstItemHeight = mutableIntStateOf(0)

    fun syncFirstItemHeight(height: Int) {
        this.firstItemHeight.value = height
    }

    /**
     * 购物车按钮的坐标
     */
    val shoppingCartPosition = mutableStateOf(Offset.Zero)

    fun syncShoppingCartPosition(position: Offset) {
        trojan.debug("购物车坐标：$position")
        this.shoppingCartPosition.value = position
    }

    /**
     * 加入购物车动画是否显示
     */
    val isShoppingCartAnimationRunning = mutableStateOf(false)

    /**
     * 商品图片（用于加入购物车动画）
     */
    val productImgUrl = mutableStateOf("")

    fun syncProductImgUrl(imgUrl: String) {
        this.productImgUrl.value = imgUrl
    }

    /**
     * 播放加入购物车动画
     */
    fun playShoppingCartAnimation() {
        isShoppingCartAnimationRunning.value = true
    }

    /**
     * 重置动画位置
     */
    fun resetPlayShoppingCartAnimation() {
        isShoppingCartAnimationRunning.value = false
    }

    /**
     * 商详页结构数据
     */
    val commodityStructList = mutableStateListOf<Any>()

    fun syncCommodityStructList(commodityStructList: List<Any>) {
        this.commodityStructList.clear()
        this.commodityStructList.addAll(commodityStructList)
    }

    /**
     * 商详页底部交互区域数据
     */
    val commodityBottomEntity = mutableStateOf(CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity())

    fun syncCommodityBottomEntity(commodityBottomEntity: CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity) {
        this.commodityBottomEntity.value = commodityBottomEntity
    }

    /**
     * 购物车数量
     */
    val shoppingCartCount = mutableIntStateOf(0)

    fun syncShoppingCartCount(count: Int) {
        this.shoppingCartCount.value = count
    }

    /**
     * 营销标签
     */
    val labelList = mutableStateListOf<CommodityBasicEntity.LabelEntity>()

    fun syncLabelList(labelList: List<CommodityBasicEntity.LabelEntity>?) {
        this.labelList.clear()
        if (true == labelList?.isNotEmpty()) {
            this.labelList.addAll(labelList)
        }
    }

    /**
     * 赠品信息
     */
    val giftProductInfo = mutableStateOf<GiftProductInfo?>(null)

    fun syncGiftEntity(giftProductInfo: GiftProductInfo?) {
        this.giftProductInfo.value = giftProductInfo
    }

    /**
     * 使用营销活动编码和类型匹配更新优惠券的领取状态
     * 如果 labelList 为空时，则将状态全部置为未领取（用于退出登录状态）
     */
    fun syncLabelListState(labelList: List<CommodityBasicEntity.LabelEntity> = arrayListOf()) {
        if (labelList.isNotEmpty()) {
            labelList.forEach { labelEntity ->
                this.labelList.find { it.code == labelEntity.code && labelEntity.type == CommodityLabelType.COUPON }?.let {
                    val newLabelEntity = it.copy(receive = labelEntity.receive)

                    val index = this.labelList.indexOf(it)
                    if (-1 != index) {
                        this.labelList[index] = newLabelEntity
                    }
                }
            }
        } else {
            this.labelList.forEachIndexed { index, labelEntity ->
                this.labelList[index] = labelEntity.copy(receive = false)
            }
        }
    }

    val receiveCouponTag = MediatorLiveData<Unit>().apply {
        addSource(receiveCouponOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val couponCode = response.response?.tracker
                    val targetIndex = labelList.indexOfFirst { it.code == couponCode }
                    if (targetIndex in 0..labelList.lastIndex) {
                        labelList[targetIndex] = labelList[targetIndex].copy(receive = true)
                    }

                    showToast(message = "领券成功，快去下单吧", toastType = ToastType.SUCCESS)
                }
            }
        }
    }

    /**
     * 领取优惠券
     */
    fun receiveCoupon(couponCode: String) {
        receiveCouponForCompose(
            tracker = couponCode,
            ReceiveCouponRequest(
                mutableListOf(couponCode)
            )
        )
    }

    /**
     * 作者信息弹窗控制
     */
    val onAuthorDialogVisible = mutableStateOf(false)

    /**
     * 作者列表
     */
    val authorList = mutableStateListOf<CommodityAuthorEntity>()

    fun syncAuthorList(authorList: List<CommodityAuthorEntity>) {
        this.authorList.clear()
        this.authorList.addAll(authorList)
    }

    fun showAuthorDialog() {
        this.onAuthorDialogVisible.value = true
    }

    fun hideAuthorDialog() {
        this.onAuthorDialogVisible.value = false
    }

    /**
     * 出版社展示地址
     */
    val pressUrl = mutableStateOf("")

    fun syncPressUrl(pressUrl: String) {
        this.pressUrl.value = pressUrl
    }

    /**
     * 出版社展示名称
     */
    val pressName = mutableStateOf("")

    fun syncPressName(pressName: String) {
        this.pressName.value = pressName
    }

    /**
     * 出版社信息弹窗控制
     */
    val onPressDialogVisible = mutableStateOf(false)

    fun showPressDialog() {
        this.onPressDialogVisible.value = true
    }

    fun hidePressDialog() {
        this.onPressDialogVisible.value = false
    }

    /**
     * 最小价格
     */
    val minPrice = mutableDoubleStateOf(0.0)

    /**
     * 最大价格
     */
    val maxPrice = mutableDoubleStateOf(0.0)

    fun syncPrice(minPrice: Double, maxPrice: Double) {
        this.minPrice.doubleValue = minPrice
        this.maxPrice.doubleValue = maxPrice
    }

    /**
     * 分享实体
     */
    val shareEntity = mutableStateOf<CommodityDetailResponse.CommodityDetailEntity.CommodityShareInfo?>(null)

    fun syncShareEntity(shareEntity: CommodityDetailResponse.CommodityDetailEntity.CommodityShareInfo) {
        this.shareEntity.value = shareEntity
    }

    /**
     * 售后权益信息弹窗控制
     */
    val onPromiseDialogVisible = mutableStateOf(false)

    /**
     * 售后权益信息
     */
    val promiseList = mutableStateListOf<PromiseEntity>()

    fun syncPromiseList(promiseList: List<PromiseEntity>) {
        this.promiseList.clear()
        this.promiseList.addAll(promiseList)
    }

    fun showPromiseDialog() {
        this.onPromiseDialogVisible.value = true
    }

    fun hidePromiseDialog() {
        this.onPromiseDialogVisible.value = false
    }

    val isPPTModel = mutableStateOf(false)

    fun togglePPTModel() {
        this.isPPTModel.value = !this.isPPTModel.value
    }

    /**
     * 大图预览弹窗控制
     */
    val onLargeImageDialogVisible = mutableStateOf(false)

    fun showOnLargeImageDialog() {
        this.onLargeImageDialogVisible.value = true
    }

    fun hideOnLargeImageDialog() {
        this.onLargeImageDialogVisible.value = false
    }

    /**
     * 商品失效弹窗控制
     */
    val onExpiredDialogVisible = mutableStateOf(false)

    fun showOnExpiredDialog() {
        this.onExpiredDialogVisible.value = true
    }

    /**
     * 请求失败弹窗控制
     */
    val onErrorDialogVisible = mutableStateOf(false)

    fun showOnErrorDialog() {
        this.onErrorDialogVisible.value = true
    }

    fun hideOnErrorDialog() {
        this.onErrorDialogVisible.value = false
    }

    /**
     * 更多门店弹窗控制
     */
    val onMoreStoreDialogVisible = mutableStateOf(false)

    /**
     * 更多门店数据
     */
    val storeList = mutableStateListOf<NearByShopResponse.NearByShopInfo>()

    private fun syncStoreList(storeList: List<NearByShopResponse.NearByShopInfo>) {
        this.storeList.clear()
        this.storeList.addAll(storeList)
    }

    fun showMoreStoreDialog() {
        this.onMoreStoreDialogVisible.value = true
    }

    fun hideMoreStoreDialog() {
        this.onMoreStoreDialogVisible.value = false
    }

    /**
     * 导航弹窗控制
     */
    val onNavigationDialogVisible = mutableStateOf(false)

    /**
     * 门店信息（用于导航）
     */
    val storeName = mutableStateOf("")
    val distance = mutableStateOf(0.0)
    val storeBLatAndLng = mutableStateOf(0.0 to 0.0)
    val storeGLatAndLng = mutableStateOf(0.0 to 0.0)

    fun syncStoreLatAndLng(
        storeName: String,
        distance: Double,
        bLatitude: Double,
        bLongitude: Double,
        gLatitude: Double,
        gLongitude: Double
    ) {
        this.distance.value = distance
        this.storeName.value = storeName
        this.storeBLatAndLng.value = bLatitude to bLongitude
        this.storeGLatAndLng.value = gLatitude to gLongitude
    }

    fun showNavigationDialog() {
        this.onNavigationDialogVisible.value = true
    }

    fun hideNavigationDialog() {
        this.onNavigationDialogVisible.value = false
    }

    val amapSoftAvailable = mutableStateOf(false)
    val baiduSoftAvailable = mutableStateOf(false)
    val tencentSoftAvailable = mutableStateOf(false)

    /**
     * 检测导航软件是否可用
     */
    fun checkNavigationSoftIsAvailable() {
        viewModelScope.launch {
            amapSoftAvailable.value = isMapInstalled(0)
            baiduSoftAvailable.value = isMapInstalled(1)
            tencentSoftAvailable.value = isMapInstalled(2)
        }
    }

    /**
     * 0 高德 1 百度 2 腾讯
     */
    private fun isMapInstalled(type: Int): Boolean {
        val packageManager = application.packageManager
        val intent = packageManager.getLaunchIntentForPackage(
            when (type) {
                0 -> "com.autonavi.minimap"
                1 -> "com.baidu.BaiduMap"
                2 -> "com.tencent.map"
                else -> ""
            }
        )
        return intent != null
    }

    /**
     * 定位权限是否开启
     */
    val onLocationPermissionGranted = mutableStateOf(false)

    fun toggleLocationPermission(granted: Boolean) {
        this.onLocationPermissionGranted.value = granted
    }

    /**
     * 定位权限申请启动器
     */
    private val locationPermissionLauncher = mutableStateOf<ActivityResultLauncher<String>?>(null)

    fun initLocationPermissionLauncher(locationPermissionLauncher: ActivityResultLauncher<String>) {
        this.locationPermissionLauncher.value = locationPermissionLauncher
    }

    /**
     * 请求定位权限
     */
    fun requestGrantLocationPermission() {
        locationPermissionLauncher.value?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    /**
     * 定位客户端
     */
    private val locationClient = mutableStateOf<AMapLocationClient?>(null)

    fun initLocationClient(locationClient: AMapLocationClient) {
        this.locationClient.value = locationClient
    }

    /**
     * 当前经纬度
     */
    val latAndLng = mutableStateOf(0.0 to 0.0)

    fun syncLatAndLng(latitude: Double, longitude: Double) {
        this.latAndLng.value = latitude to longitude
    }

    val isStoreModuleVisible = mutableStateOf(true)

    fun hideStoreModuleVisible() {
        this.isStoreModuleVisible.value = false
    }

    /**
     * 当前省市
     */
    val cityInfo = mutableStateOf("" to "")

    fun syncCityInfo(province: String, city: String) {
        this.cityInfo.value = province to city
    }

    /**
     * 请求定位
     */
    fun requestLocation() {
        if (null != locationEntity.value && 1000 * 60 * 30 > System.currentTimeMillis() - (locationEntity.value?.timestamp ?: 0)) {
            /* 如果定位有缓存并且缓存时间在半小时内则使用定位缓存；避免频繁的请求定位导致定位失败 */
            syncLatAndLng(locationEntity.value?.latitude ?: 0.0, locationEntity.value?.longitude ?: 0.0)
        } else {
            locationClient.value?.startLocation()
        }
    }

    /**
     * 定位缓存
     */
    private val locationEntity = mutableStateOf<LocationEntity?>(null)

    fun insertLocationEntity(locationEntity: LocationEntity) {
        this.locationEntity.value = locationEntity
    }

    /**
     * 当前商品的 spuCode
     */
    val spuCode = mutableStateOf("")

    /**
     * 当前商品的 spuName
     */
    val spuName = mutableStateOf("")

    /**
     * 当前商品的 spuType
     */
    val spuType = mutableIntStateOf(0)

    fun syncSpuCode(spuCode: String) {
        this.spuCode.value = spuCode
    }

    fun syncSpuName(spuName: String) {
        this.spuName.value = spuName
    }

    fun syncSpuType(spuType: Int) {
        this.spuType.value = spuType
    }

    /**
     * 当前规格的 skuCode
     */
    val skuCode = mutableStateOf("")

    fun syncSkuCode(skuCode: String) {
        this.skuCode.value = skuCode
    }

    /**
     * 商品类型（sku， combo）
     */
    val goodsType = mutableStateOf("")

    fun syncGoodsType(goodsType: String) {
        this.goodsType.value = goodsType
    }

    /**
     * 请求附近门店信息
     */
    fun requestStore() {
        queryNearByShopForCompose(
            NearByShopRequest(
                spuCode = spuCode.value,
                skuCode = skuCode.value,
                glatitude = latAndLng.value.first,
                glongitude = latAndLng.value.second
            )
        )
    }

    /**
     * 附近门店数据对象
     */
    val nearestStoreEntity = mutableStateOf<NearByShopResponse.NearByShopInfo?>(null)

    val tag = MediatorLiveData<NearByShopResponse.NearByShopInfo>().apply {
        addSource(queryNearByShopOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val storeList = response.response?.data

                    if (true == storeList?.isNotEmpty()) {
                        val nearByList = response.response?.data
                        if (true == nearByList?.isNotEmpty()) {
                            if (nearByList.any { it.stock }) {
                                val nearestStoreEntity = nearByList.first { it.stock }
                                this@CommodityMaterialViewModel.nearestStoreEntity.value = nearestStoreEntity
                                syncStoreList(storeList)
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 切换商品收藏状态
     */
    fun toggleCollectStatus() {
        if (commodityBottomEntity.value.collected) {
            doCancelCollectForCompose(spuCode.value)
        } else {
            doCollectForCompose(spuCode.value)
        }
    }

    /**
     * 本地切换商品的手残个状态
     */
    fun toggleCollectStatus(collected: Boolean) {
        commodityBottomEntity.value = commodityBottomEntity.value.copy(collected = collected)
    }

    val collectStateTag = MediatorLiveData<Boolean>().apply {
        addSource(doCancelCollectOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    toggleCollectStatus(false)
                }
            }
        }

        addSource(doCollectOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    toggleCollectStatus(true)
                }
            }
        }
    }

    /**
     * 通知到货提醒
     */
    fun doRemindReplenishStock() {
        remindReplenishStockForCompose(skuCode.value, spuCode.value)
    }

    val remindReplenishStockTag = MediatorLiveData<Unit>().apply {
        addSource(remindReplenishStockOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    if (true == response.response?.data) {
                        showToast(message = "已订阅到货提醒", toastType = ToastType.SUCCESS)
                    } else {
                        showToast(message = "操作失败", toastType = ToastType.FAILURE)
                    }
                }
            }
        }
    }

    /**
     * 记录预售是否开始
     */
    val isPreSaleStarting = mutableStateOf(false)

    /**
     * 预售开始剩余时间
     */
    val remainingTime = mutableLongStateOf(0L)

    private val preSaleTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)

    /**
     * 计算预售开始时间与当前时间的差值
     */
    fun calculateIsPreSaleStartingState(preSaleStartTime: String) {
        try {
            val date = preSaleTimeFormat.parse(preSaleStartTime)
            val currentTime = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
            val startTime = date?.time ?: 0L
            val timeDelta = startTime - currentTime
            this.isPreSaleStarting.value = 0 < timeDelta
            this.remainingTime.value = timeDelta
        } catch (e: Exception) {
            trojan.exception(e)
        }
    }

    /**
     * 倒计时结束后调用此方法刷新页面
     */
    fun timeRunsOut() {
        this.isPreSaleStarting.value = false

        commodityBottomEntity.value = commodityBottomEntity.value.copy(
            buttonList = arrayListOf(
                CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.CART,
                CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.BUY_PRESALE,
            )
        )
    }

    val preSaleRemindStateTag = MediatorLiveData<Unit>().apply {
        addSource(togglePreSaleRemindOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val isRemind = response.response?.data
                    if (true == isRemind) {
                        commodityBottomEntity.value = commodityBottomEntity.value.copy(
                            buttonList = arrayListOf(CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBED_PRESALE)
                        )
                    } else {
                        commodityBottomEntity.value = commodityBottomEntity.value.copy(
                            buttonList = arrayListOf(CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBE_PRESALE)
                        )

                        showToast(message = "已取消订阅开售通知", toastType = ToastType.NORMAL)
                    }
                }
            }
        }
    }

    /**
     * 更改订阅按钮的状态
     */
    fun toggleActionButtonToSubscribe(isScribe: Boolean) {
        if (commodityBottomEntity.value.buttonList.any {
                CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBE_PRESALE == it
                        || CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBED_PRESALE == it
            }) {
            /* 只有当前按钮状态为订阅或者未订阅的状态时才更新 */
            if (isScribe) {
                commodityBottomEntity.value = commodityBottomEntity.value.copy(
                    buttonList = arrayListOf(CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBED_PRESALE)
                )
            } else {
                commodityBottomEntity.value = commodityBottomEntity.value.copy(
                    buttonList = arrayListOf(CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType.SUBSCRIBE_PRESALE)
                )
            }
        }
    }

    /**
     * 切换预售提醒状态
     */
    fun togglePreSaleRemindState() {
        togglePreSaleRemindForCompose(CommodityDetailBaseRequest(spuCode = this.spuCode.value, skuCode = this.skuCode.value))
    }

    val recommendProductListTag = MediatorLiveData<List<GoodsSimilarityEntity>>().apply {
        addSource(findSimilarityOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val commodityDetailResponse = response.response?.data
                    recommendProductList.clear()
                    recommendProductList.addAll(commodityDetailResponse ?: arrayListOf())
                }
            }
        }
    }

    /**
     * 推荐商品列表
     */
    val recommendProductList = mutableStateListOf<GoodsSimilarityEntity>()

    /**
     * 请求推荐商品列表
     */
    fun doRequestRecommendProductList() {
        trojan.warn("请求推荐商品列表")

        findSimilarityForCompose(
            ProductsSimilarityRequest(
                spuCode = this.spuCode.value
            )
        )
    }

    val classifyProductListTag = MediatorLiveData<String>().apply {
        addSource(getClassifyGoodsListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val commodityDetailResponse = response.response?.data
                    classifyProductList.clear()
                    classifyProductList.addAll(commodityDetailResponse?.records ?: arrayListOf())
                }
            }
        }
    }

    /**
     * 分类商品列表
     */
    val classifyProductList = mutableStateListOf<GoodsEntity>()

    /**
     * 请求分类商品列表
     */
    fun doRequestClassifyProductList(commodityCategoryEntityList: List<CommodityCategoryEntity>) {
        if (commodityCategoryEntityList.isNotEmpty()) {
            trojan.warn("请求分类商品列表")

            getClassifyGoodsListForCompose(
                MarketCategoryProductsRequest(
                    pageNum = 1,
                    pageSize = 21,
                    frontCategoryCode = arrayListOf(commodityCategoryEntityList.last().categoryCode),
                )
            )
        }
    }

    val mediaEntityList = mutableStateListOf<MediaEntity>()

    fun syncMediaList(videoList: List<String>, imageList: List<String>) {
        mediaEntityList.clear()

        videoList.forEach {
            mediaEntityList.add(
                MediaEntity(
                    mediaTypeEnum = MediaEntity.MediaTypeEnum.VIDEO,
                    mediaUrl = it
                )
            )
        }

        imageList.forEach {
            mediaEntityList.add(
                MediaEntity(
                    mediaTypeEnum = MediaEntity.MediaTypeEnum.IMAGE,
                    mediaUrl = it
                )
            )
        }
    }

    /**
     * 播放器状态
     */
    val playerState = mutableStateOf(Player.STATE_IDLE)

    fun updatePlayerState(playerState: Int) {
        this.playerState.value = playerState
    }

    /**
     * 播放状态
     */
    val playbackState = mutableStateOf(PlayStatus.STOP)

    fun updatePlaybackState(playbackState: PlayStatus) {
        this.playbackState.value = playbackState
    }

    /**
     * 是否静音
     */
    val isMute = mutableStateOf(true)

    fun toggleMuteState() {
        this.isMute.value = !isMute.value
    }

    /**
     * 是否自动播放
     */
    val isAutoPlay = mutableStateOf(true)

    fun getConfigFromPreference() {
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
        isMute.value = configInfo?.isMute ?: true
        isAutoPlay.value = "CLOSE" != configInfo?.videoAutoPlayType
    }

    /**
     * 手动开启权限弹窗提示
     */
    val onGrantPermissionDialogVisible = mutableStateOf(false)

    fun showGrantPermissionDialog() {
        this.onGrantPermissionDialogVisible.value = true
    }

    fun hideGrantPermissionDialog() {
        this.onGrantPermissionDialogVisible.value = false
    }

    /**
     * 预售订阅确认弹窗
     */
    val onSubscribedDialogVisible = mutableStateOf(false)

    fun showOnSubscribedDialog() {
        this.onSubscribedDialogVisible.value = true
    }

    fun hideOnSubscribedDialog() {
        this.onSubscribedDialogVisible.value = false
    }

    /**
     * 预售订阅取消弹窗
     */
    val onCancelSubscribedDialogVisible = mutableStateOf(false)

    fun showOnCancelSubscribedDialog() {
        this.onCancelSubscribedDialogVisible.value = true
    }

    fun hideOnCancelSubscribedDialog() {
        this.onCancelSubscribedDialogVisible.value = false
    }

    var bannerIndex = mutableIntStateOf(0)

    fun updateBannerIndex(bannerIndex: Int) {
        this.bannerIndex.intValue = bannerIndex
    }

    /**
     * 多媒体播放器
     */
    val exoPlayer by mutableStateOf(
        ExoPlayer.Builder(application).build().apply {
            prepare()
            volume = if (this@CommodityMaterialViewModel.isMute.value) 0f else .5f
        }
    )

    fun pauseVideo() {
        if (exoPlayer.isPlaying) {
            viewModelScope.launch {
                exoPlayer.pause()
            }
        }
    }

    fun stopVideo() {
        viewModelScope.launch {
            exoPlayer.stop()
            exoPlayer.seekTo(0L)
        }
    }

    val isGiftDialogVisible = mutableStateOf(false)

    fun showGiftDialog() {
        this.isGiftDialogVisible.value = true
    }

    fun hideGiftDialog() {
        this.isGiftDialogVisible.value = false
    }

    override fun onCleared() {
        super.onCleared()
        if (exoPlayer.isPlaying) {
            exoPlayer.stop()
        }
        exoPlayer.release()

        locationClient.value?.stopLocation()
    }
}

data class MediaEntity(
    val mediaTypeEnum: MediaTypeEnum,
    val mediaUrl: String,
) {
    enum class MediaTypeEnum {
        VIDEO,
        IMAGE,
    }
}

enum class PlayStatus {
    PLAYING,
    STOP
}