package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundDetailQueryResponse(var data: ShopAroundDetailQueryEntity) : SuperResponse() {
    @Serializable
    data class ShopAroundDetailQueryEntity(
        //书封和图片
        var appImageUrl: String = "",
        var spuCode: String = "",
        var salePrice: String = "",
        var spuType: Int = 0,
        //店内位置
        var storeLocation: String = "",
        var stationName: String = "",
        //商品名称
        var title: String = "",
        //关联推荐
        var associatedRecommendList: ArrayList<AssociatedRecommendEntity> = arrayListOf(),
        //作者
        var author: String = "",
        //是否已收藏
        var collected: Boolean = false,
        //NOT_FOR_SALE 不可销售,SOLD_OUT  暂无库存
        var showStatus: String = "",
        //条件活动
        var conditionActivityList: ArrayList<ConditionActivityEntity> = arrayListOf(),
        //券活动
        var couponActivityList: ArrayList<CouponActivityEntity> = arrayListOf(),
        //展示标签
        var label: LabelEntity = LabelEntity(),
        //出版社
        var pressName: String = "",
        //商品介绍--小西为你解读
        var productIntro: ProductIntroEntity = ProductIntroEntity(),
    ) {

        @Serializable
        data class AssociatedRecommendEntity(
            var appImageUrl: String = "",
            var spuCode: String = "",
            var spuType: String = "",
            var title: String = "",
        )

        @Parcelize
        @Serializable
        data class ConditionActivityEntity(
            var activityCategory: String = "",
            var activityCategoryName: String = "",
            var activityCode: String = "",
            var activityName: String = "",
            var activityType: String = "",
            var discount: String = "",
            var endDate: String = "",
            var marketingCategory: String = "",
            var startDate: String = "",
            var visibleDescription: String = "",
            var couponInfoCode: String = ""
        ) : Parcelable


        @Serializable
        data class CouponActivityEntity(
            var activityCategory: String = "",
            var activityCategoryName: String = "",
            var activityCode: String = "",
            var activityName: String = "",
            var activityType: String = "",
            var discount: String = "",
            var endDate: String = "",
            var marketingCategory: String = "",
            var startDate: String = "",
            var visibleDescription: String = "",
            var couponInfoCode: String = "",
        )

        @Serializable
        data class LabelEntity(
            var categoryCode: String = "",
            var label: String = "",
            var labelType: String = "",
            var rankType: String = "",
        )

        @Serializable
        data class ProductIntroEntity(
            var aiRecommendText: String = "",
            var authorBrief: String = "",
            var contentBrief: String = "",
            var editorRecommend: String = "",
            var productIntroType: String = "",
            //AI解读投票类型与aiExplanation结合使用，可用值:DISLIKE,LIKENONE
            var aiRecommendTextReviewType: String = "",
            var aiRecommendTextVersionId: Int = 0,
            var aiModelName: String = "",
            //是否显示ai聊天
            var aiChatEnable: Boolean = false
        )
    }

    data class LocalTopHeadData(
        var appImageUrl: MutableState<String> = mutableStateOf(""),

        var spuCode: MutableState<String> = mutableStateOf(""),

        var salePrice: MutableState<String> = mutableStateOf(""),
        //店内位置
        var storeLocation: MutableState<String> = mutableStateOf(""),

        //商品名称
        var title: MutableState<String> = mutableStateOf(""),

        //作者
        var author: MutableState<String> = mutableStateOf(""),

        //是否已收藏
        var collected: MutableState<Boolean> = mutableStateOf(false),

        //出版社
        var pressName: MutableState<String> = mutableStateOf(""),

        var spuType: Int = 0,

        //NOT_FOR_SALE 不可销售,SOLD_OUT  暂无库存
        var showStatus: MutableState<String> = mutableStateOf(""),

        )


    data class LocalLabelEntity(
        var categoryCode: MutableState<String> = mutableStateOf(""),
        var label: MutableState<String> = mutableStateOf(""),
        var labelType: MutableState<String> = mutableStateOf(""),
        var rankType: MutableState<String> = mutableStateOf(""),
    )


    data class LocalProductIntro(
        var aiRecommendText: MutableState<String> = mutableStateOf(""),
        var authorBrief: MutableState<String> = mutableStateOf(""),
        var contentBrief: MutableState<String> = mutableStateOf(""),
        var editorRecommend: MutableState<String> = mutableStateOf(""),
        var productIntroType: MutableState<String> = mutableStateOf(""),
        var aiRecommendTextReviewType: MutableState<String> = mutableStateOf(""),
        var aiRecommendTextVersionId: Int = 0,
        var aiModelName: MutableState<String> = mutableStateOf(""),
        var aiChatEnable: MutableState<Boolean> = mutableStateOf(false),
    )


}