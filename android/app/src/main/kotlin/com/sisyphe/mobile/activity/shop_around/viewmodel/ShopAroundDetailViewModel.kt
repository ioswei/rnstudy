package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.AssociatedRecommendEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.CouponActivityEntity

/**
 * 逛店详情
 */
open class ShopAroundDetailViewModel(application: Application) : ShopAroundViewModel(application) {

    var nowChooseTabIndex = mutableStateOf(0)

    var stationCode = ""
    var stationName = ""

    /**
     * 优惠活动
     */
    var isShowAllDataForActivity = mutableStateOf(false)

    /**
     * 优惠券
     */
    var isShowAllDataForCoupon = mutableStateOf(false)

    /**
     * 是否展开商品详情
     */
    var isExpendGoodsIntroduce = mutableStateOf(true)

    /**
     * 是否显示商品详情折叠
     */
    var isShowFold = mutableStateOf(true)

    var isShowBigImage = mutableStateOf(false)

    var verticalOffsetP = mutableStateOf(0f)

    //整个数据
    private var shopAroundDetailQueryEntity: ShopAroundDetailQueryEntity = ShopAroundDetailQueryEntity()

    //顶部数据
    var localTopHeadData = mutableStateOf(ShopAroundDetailQueryResponse.LocalTopHeadData())

    //关联推荐
    var associatedRecommendList = mutableStateListOf(AssociatedRecommendEntity())

    //条件活动
    var conditionActivityList = mutableStateListOf(ConditionActivityEntity())

    //券活动
    var couponActivityList = mutableStateListOf(CouponActivityEntity())

    //标签
    var localLabelEntity = mutableStateOf(ShopAroundDetailQueryResponse.LocalLabelEntity())

    //小西为你解读
    var localProductIntro = mutableStateOf(ShopAroundDetailQueryResponse.LocalProductIntro())

    //是否已经请求到数据
    var hasRequestData = mutableStateOf(false)


    /**
     * 逛店详情
     */
    val doProductDetailQueryTag = MediatorLiveData<Unit>().apply {
        addSource(doProductDetailQueryOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hasRequestData.value = true
                }

                is RemoteWrapResponse.Success -> {
                    hasRequestData.value = true
                    response.response?.data?.let {
                        associatedRecommendList.clear()
                        associatedRecommendList.addAll(it.associatedRecommendList)
                        conditionActivityList.clear()
                        conditionActivityList.addAll(it.conditionActivityList)
                        couponActivityList.clear()
                        couponActivityList.addAll(it.couponActivityList)
                        shopAroundDetailQueryEntity = it
                        localTopHeadData.value.author.value = it.author
                        localTopHeadData.value.appImageUrl.value = it.appImageUrl
                        localTopHeadData.value.spuCode.value = it.spuCode
                        localTopHeadData.value.salePrice.value = it.salePrice
                        localTopHeadData.value.showStatus.value = it.showStatus
                        localTopHeadData.value.storeLocation.value = it.storeLocation
                        localTopHeadData.value.title.value = it.title
                        localTopHeadData.value.collected.value = it.collected
                        localTopHeadData.value.pressName.value = it.pressName
                        localTopHeadData.value.spuType = it.spuType
                        localProductIntro.value.productIntroType.value = it.productIntro.productIntroType
                        localProductIntro.value.aiRecommendText.value = it.productIntro.aiRecommendText
                        localProductIntro.value.authorBrief.value = it.productIntro.authorBrief
                        localProductIntro.value.aiChatEnable.value = it.productIntro.aiChatEnable
                        localProductIntro.value.contentBrief.value = it.productIntro.contentBrief
                        localProductIntro.value.editorRecommend.value = it.productIntro.editorRecommend
                        localProductIntro.value.aiRecommendTextReviewType.value = it.productIntro.aiRecommendTextReviewType
                        localProductIntro.value.aiRecommendTextVersionId = it.productIntro.aiRecommendTextVersionId
                        localProductIntro.value.aiModelName.value = it.productIntro.aiModelName
                        localLabelEntity.value.label.value = it.label.label
                        localLabelEntity.value.categoryCode.value = it.label.categoryCode
                        localLabelEntity.value.labelType.value = it.label.labelType
                        localLabelEntity.value.rankType.value = it.label.rankType
                        stationName = it.stationName
                    }
                }
            }
        }
    }


    /**
     * 逛店收藏
     */
    val getCollectFromStoreTag = MediatorLiveData<Unit>().apply {
        addSource(getCollectFromStoreOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }


    /**
     * 取消收藏
     */
    val getCancelCollectFromStoreTag = MediatorLiveData<Unit>().apply {
        addSource(getCancelCollectFromStoreOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }


    /**
     * 取消收藏
     */
    val getAiRecommendTextReviewTag = MediatorLiveData<Unit>().apply {
        addSource(getAiRecommendTextReviewOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }
}