package com.sisyphe.gaea.pojo.mirror.request

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiSearchProductRequest(
    val stationCode: String = "",

    @SerialName("glongitude")
    val gLongitude: Double = 0.0,

    @SerialName("glatitude")
    val gLatitude: Double = 0.0,

    val provinceAddressName: String = "",

    val cityAddressName: String = "",

    val subject: String = "",

    val searchKeys: List<SearchKeyEntity> = arrayListOf()
) {

    @Serializable
    data class SearchKeyEntity(
        val authorName: String = "",
        val bookName: String = ""
    )
}

@Serializable
data class AiSearchProductResponse(val data: AiSearchProductBean = AiSearchProductBean()) : SuperResponse() {

    @Serializable
    data class AiSearchProductBean(
        val searchResult: List<AiSearchProductEntity> = arrayListOf(),
        val recommendResult: List<AiSearchProductEntity> = arrayListOf(),
    )

    @Serializable
    data class AiSearchProductEntity(
        val productInfo: GoodsInfoEntity? = null,
        val productStationStockInfo: ProductStationStockInfoEntity? = null,
    ) {

        @Serializable
        data class GoodsInfoEntity(
            val spuCode: String? = null,
            val spuType: Int = 1,
            val imgUrl: String? = null,
            val title: String? = null,
            val guideTag: String? = null,
            val recommendInfo: String? = null,
            val goodsInfo: String? = null,
            val soldOut: Boolean = false,
            val rankInfo: String? = null,
            val price: Double = 0.0,
            val presale: Boolean = false,
            //滚动的决策引导文案（多个）
            val rollingCopyList: ArrayList<String>? = null,
            //营销类标签（多个
            val marketingTagList: ArrayList<String>? = null
        )

        @Serializable
        data class ProductStationStockInfoEntity(
            var inStockStationQuantity: Int = 0,
            var stationInfoList: List<StationInfoEntity> = arrayListOf()
        )

        @Serializable
        data class StationInfoEntity(
            var stationInfo: NearByShopResponse.NearByShopInfo = NearByShopResponse.NearByShopInfo(),
            var stockType: StockType = StockType.ONLINE_STATION,
            var productStationLocation: ProductStationLocation = ProductStationLocation()
        ) {

            @Serializable
            enum class StockType {
                ONLINE_STATION,
                CURRENT_STATION,
                NON_CURRENT_STATION
            }

            @Serializable
            data class ProductStationLocation(
                /**
                 * 区位编号
                 */
                val currentZoneDetail: String = "",
                /**
                 * 区位名称
                 */
                val zoneName: String = "",
                /**
                 * 陈列道具
                 */
                val displayProps: List<String> = arrayListOf(),
            )
        }
    }
}