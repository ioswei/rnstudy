package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.ProductStationLocation
import kotlinx.serialization.Serializable

//@Serializable
//data class AiResponse(
//    var id: String = "",
//    var `object`: String = "",
//    var created: Long = 0L,
//    var model: String = "",
//    var system_fingerprint: String = "",
//    var choices: List<GPTChoice>?,
//    var usage: GPTUsage?
//) {
//
//    @Serializable
//    data class GPTChoice(
//        var index: Int = 0,
//        var message: GPTMessage?,
//        var logProbs: String = "",
//        var finishReason: String = ""
//    ) {
//
//        @Serializable
//        data class GPTMessage(
//            var role: String = "",
//            var content: String = "",
//        )
//    }
//
//    @Serializable
//    data class GPTUsage(
//        var prompt_tokens: Int = 0,
//        var completion_tokens: Int = 0,
//        var total_tokens: Int = 0
//    )
//
//}


//@Serializable
//data class BLAppStreamResponse(
//    val output: BLAppOutput? = null,
//    val usage: Usage? = null,
//    val request_id: String? = null
//) {
//
//
//    @Serializable
//    data class Usage(
//        val models: List<Model>?
//    ) {
//        @Serializable
//        data class Model(
//            val output_tokens: Int?,
//            val model_id: String?,
//            val input_tokens: Int?
//        )
//    }
//}
//
//@Serializable
//data class BLAppOutput(
//    val finish_reason: String = "",
//    val session_id: String,
//    val text: String
//)


@Serializable
data class AiNewResponse(
    /**
     * 创建时间戳
     */
    val created_at: String? = null,
    /**
     * 任务 ID，用于请求跟踪下方的停止响应接口
     */
    val task_id: String? = null,
    /**
     *  agent 的思考内容
     */
    val thought: String? = null,
    /**
     * LLM 返回文本块内容
     */
    val answer: String? = null,
    /**
     * HTTP 状态码
     */
    val status: Int? = null,
    /**
     * 404，对话不存在
     * 400，invalid_param，传入参数异常
     * 400，app_unavailable，App 配置不可用
     * 400，provider_not_initialize，无可用模型凭据配置
     * 400，provider_quota_exceeded，模型调用额度不足
     * 400，model_currently_not_support，当前模型不可用
     * 400，completion_request_error，文本生成失败
     * 500，服务内部异常
     */
    val code: Int? = null,
    /**
     * 消息
     */
    val message: String? = null,
    /**
     * 会话 ID
     */
    val conversation_id: String = "",
    /**
     *  消息唯一 ID
     */
    val message_id: String = "",
    /**
     * (object) 根据不同的 type 存放不同的数据  比如 卡片结构 或者功能名称
     */
    val payload: PayloadDetail? = null,
    /***
     *  (string) 'stream' | 'begin' | 'end'，渲染到什么位置
     */
    val show_time: String = "",
    /**
     * id (string) agent_thought ID，每一轮 Agent 迭代都会有一个唯一的 id
     */
    val id: String = "",

    val event: String = "",

    val type: String = ""

) {

    @Serializable
    data class PayloadDetail(
        var name: String = "",
        var desc: String = "",
        var cardID: String = "",
        var info: PayloadInfo? = null,
        var lastThought: Boolean= false
    ) {
        @Serializable
        data class PayloadInfo(
            //商品信息
            var goodsInfo: AiSearchProductResponse.AiSearchProductEntity.GoodsInfoEntity? = null,
            //当前选择的门店有库存
            var currentStation: GoodsStationInfoDTO? = null,
            //其他门店有库存
            var otherStation: List<GoodsStationInfoDTO>? = null,
            //有库存的门店数量
            var inStockStationQuantity: Int = 0,
            //展示文案信息
            var message: String = "",
            //卡片列表信息
            var cardList: List<PayloadDetail>? = null
        ) {

//            @Serializable
//            data class GoodsInfoEntity(
//                //spu编码
//                val spuCode: String = "",
//                //1书，3文创，4少儿图书
//                val spuType: Int = 1,
//                //商品封面图
//                val imgUrl: String = "",
//                //标题
//                val title: String = "",
//                //书封展示导购类标签:独家,新品,人气
//                val guideTag: String = "",
//                //推荐词
//                val recommendInfo: String = "",
//                //图书：作者和出版社，文创：暂无
//                val goodsInfo: String = "",
//                //是否售罄 true:卖完了,false:可以加入购物车
//                val soldOut: Boolean = false,
//                //排行榜信息
//                val rankInfo: String = "",
//                //价格
//                val price: Double = 0.0,
//                //是否预售
//                val presale: Boolean = false,
//                //滚动的决策引导文案（多个）
//                val rollingCopyList: ArrayList<String>? = null,
//                //营销类标签（多个
//                val marketingTagList: ArrayList<String>? = null
//            )


            @Serializable
            data class GoodsStationInfoDTO(
                //商品所在站点位置信息
                var goodsStationLocation: ProductStationLocation? = null,

                //站点信息
                var stationInfo: NearByShopResponse.NearByShopInfo? = null
            ) {
//                @Serializable
//                data class NearByShopInfo(
//                    //站点编码
//                    var stationCode: String = "",
//                    //显示名字
//                    var showName: String = "",
//                    //直线距离 单位公里
//                    var distance: Double = 0.0,
//                    //详细地址
//                    var addressDetail: String = "",
//                    //是否有货
//                    var stock: Boolean = false,
//                    //经度 百度坐标系 (BD-09)
//                    var blongitude: Double = 0.0,
//                    //纬度 百度坐标系 (BD-09)")
//                    var blatitude: Double = 0.0,
//                    //经度 火星坐标系 (GCJ-02)")
//                    var glongitude: Double = 0.0,
//                    //纬度 火星坐标系 (GCJ-02)")
//                    var glatitude: Double = 0.0,
//                    //经度 地心坐标系 (WGS-84)")
//                    var wlongitude: Double = 0.0,
//                    //纬度 地心坐标系 (WGS-84)")
//                    var wlatitude: Double = 0.0
//                )

//                @Serializable
//                data class GoodsStationLocationDTO(
//                    //区位编号
//                    val currentZoneDetail: String? = null,
//                    //区位名称
//                     val zoneName: String? = null,
//                    //陈列道具
//                     val displayProps: List<String>? = null
//                )
            }
        }
    }

}
