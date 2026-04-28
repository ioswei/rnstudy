package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.framework.manager.LocationManage
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import com.sisyphe.gaea.pojo.response.ShopAroundHomeResponse
import com.sisyphe.gaea.pojo.response.ShopAroundHomeResponse.ShopAroundHomeEntity.BannerListEntity
import com.sisyphe.gaea.pojo.response.ShopAroundHomeResponse.ShopAroundHomeEntity.MarketingActivityEntity

/**
 * 逛店首页
 */
open class ShopAroundHomeViewModel(application: Application) : ShopAroundViewModel(application) {

    //选择门店点击
    var isClickChooseStore = mutableStateOf(false)

    var selectedStoreIndex = mutableStateOf(-1)

    var isShowWaitDialog = mutableStateOf(false)

    var isShowAutoIntoAlert = mutableStateOf(true)

    /**
     * 站点code
     */
    var stationCode = mutableStateOf("")

    var stationName = mutableStateOf("")

    var stationAddress = mutableStateOf("")

    //定位城市
    var locationCity = LocationManage.AiLocationCity()

    //方法列表
    var functionList = mutableStateListOf<String>()

    //banner
    var bannerList = mutableStateListOf<BannerListEntity>()

    //独家专享
    var exclusiveRecommendList = mutableStateListOf(ShopAroundHomeResponse.ShopAroundHomeEntity.LocalExclusiveRecommendListItem())

    //主推商品
    var mainPromotedList = mutableStateListOf<ShopAroundHomeResponse.ShopAroundHomeEntity.MainPromotedLocalEntity>()

    //本店优惠
    var marketingActivityList = mutableStateListOf<MarketingActivityEntity>()

    //门店列表信息
    var nearByShopInfoList = mutableStateListOf<NearByShopInfo>()

    //重磅推荐
    var heavyRecommend: MutableState<ShopAroundHomeResponse.ShopAroundHomeEntity.LocalHeavyRecommendEntity> = mutableStateOf(
        ShopAroundHomeResponse.ShopAroundHomeEntity.LocalHeavyRecommendEntity()
    )

    var hasRequestData = false

    //重磅推荐背景
    var heavyRecommendHead = mutableStateOf(Color(0xFFFAFAFA))

    /**
     * 请求门店数据
     */
    val doGetNearbyStationListTag = MediatorLiveData<Unit>().apply {
        addSource(doGetNearbyStationListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        nearByShopInfoList.clear()
                        nearByShopInfoList.addAll(it)
                        if (it.size > 0) {
                            stationCode.value = it[0].stationCode
                            stationName.value = it[0].showName
                            stationAddress.value = it[0].addressDetail
                        }
                    }
                }
            }
        }
    }

    /**
     * 请求首页数据
     */
    val doShopAroundHomePageListTag = MediatorLiveData<Unit>().apply {

        addSource(doShopAroundHomePageListOfLiveData) { response ->
            isShowWaitDialog.value = false
            hasRequestData = true
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        functionList.clear()
                        functionList.addAll(it.functionList)
                        bannerList.clear()
                        bannerList.addAll(it.bannerList)
                        exclusiveRecommendList.clear()
                        it.exclusiveRecommendList.forEach {
                            val exclusiveRecommendListItem =
                                ShopAroundHomeResponse.ShopAroundHomeEntity.LocalExclusiveRecommendListItem()
                            exclusiveRecommendListItem.appImageUrl = it.appImageUrl
                            exclusiveRecommendListItem.spuType = it.spuType
                            exclusiveRecommendList.add(exclusiveRecommendListItem)
                        }
                        mainPromotedList.clear()
                        it.mainPromotedList.forEach {
                            val mainPromotedLocalEntity =
                                ShopAroundHomeResponse.ShopAroundHomeEntity.MainPromotedLocalEntity()
                            mainPromotedLocalEntity.author = it.author
                            mainPromotedLocalEntity.title = it.title
                            mainPromotedLocalEntity.appImageUrl = it.appImageUrl
                            mainPromotedLocalEntity.spuType = it.spuType
                            mainPromotedList.add(mainPromotedLocalEntity)
                        }
                        marketingActivityList.clear()
                        marketingActivityList.addAll(it.marketingActivityList)
                        heavyRecommend.value.label = it.heavyRecommend.label
                        heavyRecommend.value.appImageUrl = it.heavyRecommend.appImageUrl
                        heavyRecommend.value.author = it.heavyRecommend.author
                        heavyRecommend.value.labelType = it.heavyRecommend.labelType
                        heavyRecommend.value.title.value = it.heavyRecommend.title
                    }
                }
            }
        }
    }


    var integral = mutableStateOf(0.0)

    var balance = mutableStateOf(0.0)

    /**
     * 基础信息
     */
    val userBasicInfoTag = MediatorLiveData<Unit>().apply {
        addSource(getUserBasicInfoOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        integral.value = it.integral
                        balance.value = it.balance
                    }
                }
            }
        }
    }

    var hasGetSelectedTagMutable = mutableStateOf(false)
    var hasGetSelectedTag = false

    /**
     * 是否保存过标签
     */
    val getTagIsSelectedTag = MediatorLiveData<Unit>().apply {
        addSource(getTagIsSelectedOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        hasGetSelectedTag = it
                        hasGetSelectedTagMutable.value = true
                    }
                }
            }
        }
    }

}