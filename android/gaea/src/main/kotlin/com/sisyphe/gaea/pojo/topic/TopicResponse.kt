package com.sisyphe.gaea.pojo.topic

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class TopicRankingListResponse(var data: ArrayList<TopicRankingEntity> = arrayListOf()) :
    SuperResponse()

@Serializable
data class TopicDetailResponse(var data: TopicRankingEntity = TopicRankingEntity()) :
    SuperResponse()

@Serializable
data class NewTopicDetailListResponse(var data: DataEntity = DataEntity()) :
    SuperResponse() {

    @Serializable
    data class DataEntity(var pageData: PageEntity<GoodsEntity> = PageEntity(), var newUpdateData: ArrayList<GoodsEntity> = arrayListOf())
}

@Serializable
data class TopicDetailListResponse(var data: PageEntity<GoodsEntity> = PageEntity()) :
    SuperResponse()


@Serializable
data class SubscribeResponse(var data: SubscribeEntity = SubscribeEntity()) :
    SuperResponse()


/**
 * 主题入口-推荐主题、主题找书
 */
@Serializable
data class TopicRecommendResponse(var data: ArrayList<TopicRecommendEntity> = arrayListOf()) :
    SuperResponse()

/**
 * 主题首页-推荐主题/主题找书/首屏标签/分类数据
 */
@Serializable
data class TopicMainListResponse(var data: MutableList<TopicMainEntity> = mutableListOf()) :
    SuperResponse()

/**
 * 主题首页-推荐主题/主题找书/首屏标签/分类数据
 */
@Serializable
data class TopicAnimAllDataListResponse(var data: MutableList<TopicAnimEntity> = mutableListOf()) :
    SuperResponse()


/**
 * 主题主页-主题排行(取Top5)
 */
@Serializable
data class TopicRankTopFive(var data: TopicTopFiveEntity = TopicTopFiveEntity()) : SuperResponse()

/**
 * 主题首页-楼层数据
 */
@Serializable
data class TopicMainFloorResponse(var data: PageEntity<TopicMainFloorEntity> = PageEntity()) :
    SuperResponse()

/**
 * 主题列表-列表/最近浏览/搜索结果列表
 */
@Serializable
data class TopicListResponse(var data: PageEntity<TopicListEntity> = PageEntity()) : SuperResponse()

@Serializable
data class TopicRankingEntity(
    var amount: String = "",
    var appImgUrl: ArrayList<String?> = arrayListOf(),
    var categoryCode: String = "",
    var categoryName: String = "",
    var level: String = "",
    var memo: String = "",
    var sort: String = "",
    var firstCategoryCode: String = "",
    var tagCode: String = "",
    var tagName: String = "",
    val itemType: TopicRankingType = TopicRankingType.ITEM_NORMAL,
    var subscribe: Boolean = false
)

enum class TopicRankingType {
    ITEM_NORMAL,
    ITEM_FOOTER,
    ITEM_NO_DATA,
}

enum class SearchBookSearchType {
    ITEM_NORMAL,
    ITEM_NO_DATA,
}

@Serializable
data class TopicTopFiveEntity(
    var content: String = "",
    var daily: MutableList<TopicRankingEntity> = mutableListOf(),
    var week: MutableList<TopicRankingEntity> = mutableListOf(),
    var month: MutableList<TopicRankingEntity> = mutableListOf(),
    var all: MutableList<TopicRankingEntity> = mutableListOf()
)


@Serializable
data class SubscribeEntity(
    var firstSub: Boolean = false,
    var message: String = ""
)

@Serializable
data class MySubscribeEntity(
    var topicCode: String = "",
    var topicName: String = "",
    var topicPath: String = "",
    val itemType: TopicRankingType = TopicRankingType.ITEM_NORMAL,
    var goodsCount: Int = 0,
    var topicImage: MutableList<String> = mutableListOf(),
    var updateCount: Int = 0,
)

@Serializable
data class SubscribeEntitySub(
    var mySub: MutableList<MySubscribeEntity> = mutableListOf(),
    var myHistory: MutableList<MySubscribeEntity> = mutableListOf(),
    var subCount: Long = 0
)

@Serializable
data class MySubscribeResponse(var data: SubscribeEntitySub = SubscribeEntitySub()) :
    SuperResponse()


data class TopicFiveLocalEntity(
    var title: String = "今日热门",
    var data: MutableList<TopicRankingEntity> = mutableListOf()
)

@Serializable
@Parcelize
data class TopicMainEntity(
    var categoryCode: String = "",
    var parentCategoryCode: String = "",
    var categoryName: String = "",
    var codePath: String = "",
    var level: String = "",
    var memo: String = "",
    var sort: String = "",
    var children: MutableList<TopicMainEntity> = mutableListOf(),
) : Parcelable

@Serializable
@Parcelize
data class TopicAnimEntity(
    var categoryCode: String = "",
    var parentCategoryCode: String = "",
    var categoryName: String = "",
    var codePath: String = "",
    var level: String = "",
    var memo: String = "",
    var sort: String = "",
    var amount: String = "",
    var topicType: String = "",
    var children: MutableList<TopicAnimEntity> = mutableListOf(),
    var appImgUrl: MutableList<String> = mutableListOf(),

    // 以下为自己添加数据
    var firstParentCategoryCode: String = "",
    //当前点的x中心点
    var x_center: Int = 0,
    //当前点的y中心点
    var y_center: Int = 0,
    //父类中心点
    var last_x_center: Int = 0,
    //父类中心点
    var last_y_center: Int = 0,
    //当前点所在的区域。用于放置图片证据的时候进行判断不覆盖
    var rectPoint: RectPoint = RectPoint(),
    //背景颜色,第三层随机颜色对应序号
    var bgColorIndex: Int = 0,
    //当前是否是中间的view
    var isCenterView: Boolean = false,
    //父类id
    var parentId: String = "",
    //当前真实的级别 中心点0层，外圈1层,后续依次+1
    var realLeve: Int = 0,
    //是否是展开状态
    var isOpen: Boolean = false,
    //当前是否有复制形态
    var hasCopyItem: Boolean = false,
    //当前点的x中心点
    var copy_x_center: Int = 0,
    //当前点的y中心点
    var copy_y_center: Int = 0,
    //父类中心点
    var copy_last_x_center: Int = 0,
    //父类中心点
    var copy_last_y_center: Int = 0,
    //当前是否是复制的中心点
    var isCopyCenter: Boolean = false,
    //当前按钮的背景颜色
    var nowChooseBg: Int = 0,
    //当前是否是复制出来的按钮
    var isCopyItem: Boolean = false,

    ) : Parcelable {
    @Serializable
    @Parcelize
    data class RectPoint(
        var left_x: Int = 0,
        var left_top_y: Int = 0,
        var right_x: Int = 0,
        var right_bottom_y: Int = 0,
        var id: String = ""
    ) : Parcelable
}

@Serializable
@Parcelize
data class TopicListEntity(
    var amount: String = "0",
    var appImgUrl: MutableList<String>? = null,
    var memo: String = "",
    var sort: String = "",
    var firstCategoryCode: String = "",
    var categoryPath: String = "",
    var tagCode: String = "",
    var tagName: String = "",
    var itemType: SearchBookSearchType = SearchBookSearchType.ITEM_NORMAL,
) : Parcelable

@Serializable
@Parcelize
data class TopicRecommendEntity(
    var content: String = "",
    var createTime: String = "",
    var id: String = "",
    var name: String = "",
    var relId: String = "",
    var tagName: String = "",
    var updateTime: String = "",
    var tagList: MutableList<TopicMainEntity>? = mutableListOf(),//主题中滚动标签

    /***非接口字段***/
    //本地图片
    var imageUrl: Int = 0,
    var isHeader: Boolean = false,//是否头部信息
    var isHistory: Boolean = false,//是否最近浏览
    var fontColor: String = "#E6FFFFFF,#E6FFFFFF",//字体颜色（主标题和描述）
    var historyBeans: MutableList<TopicListEntity>? = mutableListOf(),//最近浏览主题
) : Parcelable

@Serializable
data class TopicMainFloorEntity(
    var rankDTOS: MutableList<TopicListEntity>? = null,
    var memo: String = "",
    var sort: String = "",
    var tagCode: String = "",
    var tagName: String = "",
)

enum class ListItemType {
    ITEM_HEADER,
    ITEM_FILTER_BUTTON,
    ITEM_NORMAL,
    ITEM_EMPTY,
}