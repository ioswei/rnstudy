package com.sisyphe.mobile.activity.ai.data

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity
import com.sisyphe.gaea.pojo.order.response.AiIntentDataResponse
import com.sisyphe.gaea.pojo.response.AiNewResponse.PayloadDetail
import com.sisyphe.gaea.pojo.response.AiNewResponse.PayloadDetail.PayloadInfo.GoodsStationInfoDTO
import com.sisyphe.gaea.pojo.response.AiSearchByKeysResponse
import com.sisyphe.gaea.pojo.response.CouponResponseX.ListBean
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.gaea.pojo.response.NewSearchResultResponse
import com.sisyphe.gaea.pojo.user.response.UserBasicResponse
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 当个消息列表数据
 */
@Serializable
data class AiMessageData(

    /**
     * 是否是在思考  0 ：当前是ai在思考 1 ：思考完成了  2：不显示思考
     */
    var lastIsThought: MutableState<Int> = mutableStateOf(2),
    /**
     * ai思考文案
     */
    var thoughtData: MutableState<String> = mutableStateOf(""),
    /**
     * 是gtp还是用户
     */
    var isGpt: Boolean = false,
    /**
     * 单个消息
     */
    var message: MutableState<String>,
    /**
     * 当前请求本地服务位置
     */
    var requestBookPosition: Int = 0,
    /**
     * 当前数据类型
     */
    var messageType: Type = Type.AI,
    /**
     * 列表方法
     */
    var function: AiMessageDataFunction? = null,
    /**
     * 意图模型
     */
    var intentData: AiIntentDataResponse.AiIntentOutput.AiIntentText = AiIntentDataResponse.AiIntentOutput.AiIntentText(),
    /**
     * 当前序号
     */
    var itemIndex: Int = 0,

    /**
     * 我的会员码
     */
    var membershipCode: MutableState<UserMembershipDataBean> = mutableStateOf(UserMembershipDataBean()),

    /**
     * 是否显示提示
     */
    var isShowAlertCover: MutableState<Boolean> = mutableStateOf(false),
    /**
     * 消息状态
     */
    var state: MutableState<ResponseState> = mutableStateOf(ResponseState.IDLE),

    /**
     * 新版数据 start  -----------------------------
     */
    var taskId: String = "",

    var conversationId: String = "",

    var payload: PayloadDetail? = null,

    //卡片信息
    var cardID: MutableState<String> = mutableStateOf(""),

    //商品信息
    @Transient
    val goodsInfo: MutableState<AiSearchProductEntity.GoodsInfoEntity> = mutableStateOf(
        AiSearchProductEntity.GoodsInfoEntity()
    ),

    //当前的站点信息
    @Transient
    var currentStation: MutableState<GoodsStationInfoDTO> = mutableStateOf(GoodsStationInfoDTO()),

    //其他门店有库存
    @Transient
    var otherStation: SnapshotStateList<LocalGoodsStationInfoDTO> = mutableStateListOf(),

    @Transient
    var cardList: SnapshotStateList<PayloadDetail> = mutableStateListOf(),

    var cardListTopMessage: String = "",

    //有库存的门店数量
    var inStockStationQuantity: Int = 0,


    //新版数据 end --------------------------------


    /**
     * 本地请求服务数据
     */
    @Transient
    val bookDetails: SnapshotStateList<NewSearchResultResponse.DataBean.DataBeanResult> =
        mutableStateListOf(),

    /**
     * 搜索图书
     */
    @Transient
    var aiSearchByKeysItem: MutableState<AiSearchByKeysResponse.AiSearchByKeysResult> = mutableStateOf(
        AiSearchByKeysResponse.AiSearchByKeysResult()
    ),

    /**
     * 门店找书商品数据
     */
    @Transient
    var aiSearchProductEntity: MutableState<AiSearchProductEntity?> = mutableStateOf(null),

    /**
     * 门店找书商品推荐列表数据
     */
    @Transient
    var aiSearchProductRecommendEntityList: SnapshotStateList<AiSearchProductEntity> =
        mutableStateListOf(),

    /**
     * 用户基础信息
     */
    @Transient
    val userBasicEntity: MutableState<UserBasicResponse.UserBasicEntity?> = mutableStateOf(null),

    /**
     * 我的优惠券
     */
    @Transient
    var couponListBean: SnapshotStateList<ListBean> = mutableStateListOf(),

    /**
     * 是否已经请求优惠券
     */
    @Transient
    var isRequestCoupon: MutableState<Boolean> = mutableStateOf(false),

    /**
     * 数据加载状态
     */
    @Transient
    var dataIsInLoading: MutableState<Boolean> = mutableStateOf(true),


    )

fun AiMessageData.covert(): AiMessageDataSerializer {
    return AiMessageDataSerializer(
        isGpt = this.isGpt,
        message = this.message.value,
        requestBookPosition = this.requestBookPosition,
        messageType = this.messageType,
        function = this.function,
        intentData = this.intentData,
        itemIndex = this.itemIndex,
        isShowAlertCover = this.isShowAlertCover.value,
        state = this.state.value,
        aiSearchProductEntity = this.aiSearchProductEntity.value,
        aiSearchProductRecommendEntityList = this.aiSearchProductRecommendEntityList.toList(),
        dataIsInLoading = this.dataIsInLoading.value
    )
}

fun AiMessageDataSerializer.covert(): AiMessageData {
    return AiMessageData(
        isGpt = this.isGpt,
        message = mutableStateOf(this.message),
        requestBookPosition = this.requestBookPosition,
        messageType = this.messageType,
        function = this.function,
        intentData = this.intentData,
        itemIndex = this.itemIndex,
        isShowAlertCover = mutableStateOf(this.isShowAlertCover),
        state = mutableStateOf(this.state),
        aiSearchProductEntity = mutableStateOf(this.aiSearchProductEntity),
        aiSearchProductRecommendEntityList = mutableStateListOf(*this.aiSearchProductRecommendEntityList.toTypedArray()),
        dataIsInLoading = mutableStateOf(this.dataIsInLoading)
    )
}


fun GoodsStationInfoDTO.covert(): LocalGoodsStationInfoDTO {
    val oldGoodsStationLocationDTO = this.goodsStationLocation
    val goodsStationLocationDTO = AiSearchProductEntity.StationInfoEntity.ProductStationLocation(
        currentZoneDetail = oldGoodsStationLocationDTO?.currentZoneDetail ?: "",
        zoneName = oldGoodsStationLocationDTO?.zoneName ?: "",
        displayProps = oldGoodsStationLocationDTO?.displayProps ?: arrayListOf()
    )
    val oldStationInfoDTO = this.stationInfo
    val stationInfo = NearByShopResponse.NearByShopInfo(
        //站点编码
        stationCode = oldStationInfoDTO?.stationCode ?: "",
        //显示名字
        showName = oldStationInfoDTO?.showName ?: "",
        //直线距离 单位公里
        distance = oldStationInfoDTO?.distance ?: 0.0,
        //详细地址
        addressDetail = oldStationInfoDTO?.addressDetail ?: "",
        //是否有货
        stock = oldStationInfoDTO?.stock ?: false,
        //经度 百度坐标系 (BD-09)
        blongitude = oldStationInfoDTO?.blongitude ?: 0.0,
        //纬度 百度坐标系 (BD-09)")
        blatitude = oldStationInfoDTO?.blatitude ?: 0.0,
        //经度 火星坐标系 (GCJ-02)")
        glongitude = oldStationInfoDTO?.glongitude ?: 0.0,
        //纬度 火星坐标系 (GCJ-02)")
        glatitude = oldStationInfoDTO?.glatitude ?: 0.0,
        //经度 地心坐标系 (WGS-84)")
        wlongitude = oldStationInfoDTO?.wlongitude ?: 0.0,
        //纬度 地心坐标系 (WGS-84)")
        wlatitude = oldStationInfoDTO?.wlatitude ?: 0.0,
    )



    return LocalGoodsStationInfoDTO(
        goodsStationLocation = goodsStationLocationDTO,
        stationInfo = stationInfo
    )
}


/**
 * 其他门店有库存
 */
class LocalGoodsStationInfoDTO(
    //商品所在站点位置信息
    var goodsStationLocation: AiSearchProductEntity.StationInfoEntity.ProductStationLocation? = null,

    //站点信息
    var stationInfo: NearByShopResponse.NearByShopInfo? = null
) {
//    class StationInfoDTO(
//        //站点编码
//        var stationCode: String = "",
//        //显示名字
//        var showName: String = "",
//        //直线距离 单位公里
//        var distance: Double = 0.0,
//        //详细地址
//        var addressDetail: String = "",
//        //是否有货
//        var stock: Boolean = false,
//        //经度 百度坐标系 (BD-09)
//        var blongitude: Double = 0.0,
//        //纬度 百度坐标系 (BD-09)")
//        var blatitude: Double = 0.0,
//        //经度 火星坐标系 (GCJ-02)")
//        var glongitude: Double = 0.0,
//        //纬度 火星坐标系 (GCJ-02)")
//        var glatitude: Double = 0.0,
//        //经度 地心坐标系 (WGS-84)")
//        var wlongitude: Double = 0.0,
//        //纬度 地心坐标系 (WGS-84)")
//        var wlatitude: Double = 0.0
//    )

//    class GoodsStationLocationDTO(
//        //区位编号
//        private val currentZoneDetail: String? = null,
//        //区位名称
//        private val zoneName: String? = null,
//        //陈列道具
//        private val displayProps: List<String>? = null
//    )
}


/**
 * 会员码数据
 */
@Serializable
data class UserMembershipDataBean(
    var rightsPackagesName: String? = "",
    var userCode: MutableState<String> = mutableStateOf(""),
    var type: Int? = 2,
    var isOffScreen: MutableState<Boolean> = mutableStateOf(false)
)

@Serializable
data class AiMessageDataSerializer(

    /**
     * 是gtp还是用户
     */
    var isGpt: Boolean = false,
    /**
     * 单个消息
     */
    var message: String = "",
    /**
     * 当前请求本地服务位置
     */
    var requestBookPosition: Int = 0,
    /**
     * 当前数据类型
     */
    var messageType: Type = Type.AI,
    /**
     * 列表方法
     */
    var function: AiMessageDataFunction? = null,
    /**
     * 意图模型
     */
    var intentData: AiIntentDataResponse.AiIntentOutput.AiIntentText = AiIntentDataResponse.AiIntentOutput.AiIntentText(),
    /**
     * 当前序号
     */
    var itemIndex: Int = 0,
    /**
     * 是否显示提示
     */
    var isShowAlertCover: Boolean = false,
    /**
     * 消息状态
     */
    var state: ResponseState = ResponseState.IDLE,

    /**
     * 门店找书商品数据
     */
    var aiSearchProductEntity: AiSearchProductEntity? = null,

    /**
     * 门店找书商品推荐列表数据
     */
    var aiSearchProductRecommendEntityList: List<AiSearchProductEntity> = arrayListOf(),

    /**
     * 数据加载状态
     */
    var dataIsInLoading: Boolean = true,
)

/**
 * 方法跳转
 */
@Serializable
data class AiMessageDataFunction(
    /**
     * 跳转类型
     */
    var isType: FunctionType
)

/**
 * 方法类型
 */
@Serializable
enum class FunctionType {
    /**
     * 会员码
     */
    MEMBERSHIP_CODE,

    /**
     * 积分
     */
    INTEGRAL,

    /**
     * 订单
     */
    ORDER,

    /**
     * 卡包
     */
    CARD_BAG,

    /**
     * 优惠券
     */
    COUPON,
}

/**
 * 消息类型
 */
@Serializable
enum class Type {
    /**
     * 搜索作者
     */
    SEARCH_AUTHOR,

    /**
     * 搜索图书
     */
    SEARCH_BOOK,

    /**
     * 图书推荐
     */
    RECOMMENDED_BOOK,

    /**
     * 门店找书
     */
    INDOOR_SEARCH,

    /**
     * 门店库存
     */
    STORE_INVENTORY,

    /**
     * app功能
     */
    FUNCTION,

    /**
     * ai 智能聊天
     */
    AI,


    /**
     * 登录
     */
    LOGIN,


    /**
     * 系统异常
     */
    EXCEPTION,

    /**
     * 中断回答
     */
    INTERRUPT_ANSWER,


    /**
     * 新版
     */
    NEW_VERSION
}

@Serializable
enum class ResponseState {
    /**
     * 加载中。在聊天回复的前置阶段
     */
    LOADING,

    /**
     * LLM正在回复
     */
    RESPONDING,

    /**
     * 空闲状态,已经回复完成
     */
    IDLE,

    /**
     * 回复失败
     */
    FAILED
}

@Serializable
enum class DataLoadingState {

    /**
     * 未加载
     */
    NOT_LOADING,

    /**
     * 加载中
     */
    IN_LOADING,

    /**
     * 加载完成
     */
    LOADING_COMPLETE,

}