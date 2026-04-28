package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.pojo.response.MarketCategoryListResponse
import com.sisyphe.gaea.pojo.topic.ListItemType
import com.sisyphe.toolkit.BigDecimalUtils
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 商品实体
 */
@Serializable
@Parcelize
class GoodsEntity(

    var id: String = "",
    /**
     * 商品名称
     */
    var spuName: String = "",
    /**
     * 商品封面图
     */
    var coverImage: String? = "",
    /**
     * 预售态: 0 非预售; 1 部分预售; 2 全部预售
     */
    var spuAdvanceSale: Int = 0,
    /**
     * 商品开售状态：0.未开售；1.已开售（默认已开售）
     */
    var onSaleStatus: Int = 1,
    /**
     * 是否为精选，默认否
     */
    var isSelection: Boolean? = false,
    /**
     * 商品封面图
     */
    var appImgUrl: String = "",
    /**
     * SKU主图
     */
    var imgUrl: String = "",
    /**
     * 新作者对象
     */
    var author: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * 新作者对象
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),

    @Transient
    val authorSpan: String = "",
    /**
     * 2 参与翻译；7 参与校注； 8 参与注释
     */
    var goodsRelatedAuthorType: Int = 0,
    /**
     * 是否失效
     */
    var ifExpired: Boolean? = false,
    /**
     * 是否售罄
     */
    var ifSoldOut: Boolean? = false,
    /**
     * 商品运营位设置
     */
    var operationSettings: MutableList<OperationSettings> = mutableListOf(),
    /**
     * 运营广告
     */
    var operatorAdvertise: String? = "",
    /**
     * 品管推荐
     */
    var operatorRecommend: String? = "",

    /**
     * 推荐语
     */
    var adaptedRecommend: AdaptedRecommend? = null,

    /**
     * 编辑推荐
     */
    var editorRecommend: String? = "",
    /**
     * 出版信息
     */
    var pressName: String = "",

    var press: String = "",
    /**
     * spu编码
     */
    var spuCode: String = "",
    /**
     * spu上架状态： 0 全部下架； 1 部分下架； 2 上架
     */
    var spuPublishStatus: Int = 2,
    /**
     * spu状态： 0 正常； 1 下架； 2 售罄； 3 已删除
     */
    @Deprecated(
        message = "该字段镜像店使用，商品详情页请使用spuPublishStatus",
        level = DeprecationLevel.WARNING
    )
    var spuStatus: Int = 0,
    /**
     * 1书3非书（非精选）
     */
    var spuType: Int = 1,
    /**
     * 1书3非书（精选）
     */
    var goodsType: Int? = 0,
    /**
     * 书号
     */
    var isbn: String? = "",
    /**
     * 是否有可用规格 true:有可用sku，false：无可用sku
     */
    var available: Boolean = false,
    /**
     * 出版社信息
     */
    var pressInfo: PressEntity = PressEntity(),
    /**
     * 内容简介
     */
    @Deprecated(message = "该字段只在商品列表中使用，商品详情中不显示")
    var contentBrief: String? = "",
    /**
     * 商品sku集合
     */
    var skus: ArrayList<SkuEntity> = arrayListOf(),
    /**
     * 聚合关联商品信息
     */
    var goodsAggList: ArrayList<SkuEntity> = arrayListOf(),
    /**
     * 组合关联商品信息
     */
    @Transient
    var goodsComboList: ArrayList<ProductGroupResponse.ProductGroupEntity> = arrayListOf(),
    /**
     * 商品sku集合 （一键购买弹窗使用）
     */
    var exts: MutableList<SkuEntity> = mutableListOf(),
    /**
     * Banner图片列表
     */
    var bannerImage: MutableList<MediaEntity>? = null,

    /**
     * 商品详情图
     */
    var detailImages: MutableList<MediaEntity>? = null,
    /**
     * Banner视频列表
     */
    var videos: MutableList<MediaEntity>? = mutableListOf(),
    /**
     * sku属性集合(销售属性)
     */
    var skuPrimaryProperty: ArrayList<SkuPropertiesEntity> = arrayListOf(),

    /**
     * 商品活动信息
     */
    var goodsActivityDTOS: MutableList<GoodsActivityEntity> = mutableListOf(),

    /**
     * 详情页 H5 地址
     */
    var detailUrl: String = "",

    /**
     * 赠品详情页 H5 地址
     */
    var skuLongImgUrl: String = "",
    /**
     * h5分享链接
     */
    var h5ShareSkuCodeUrl: String? = "",

    /**
     * 分享主标题
     */
    var spuShareTitle: String = "",

    /**
     * 分享副标题
     */
    var spuShareSubTitle: String = "",

    /**
     * 分享图片
     */
    var spuShareImage: String = "",

    /**
     * 海报图片
     */
    var spuPosterImage: String = "",

    /**
     * 是否收藏
     */
    var ifCollected: Boolean = false,
    /**
     * 0:正常，1：删除
     */
    var isDeleted: Int = 0,
    /**
     * 分享书摘
     */
    var shareDigest: String? = "",
    /**
     * 一键购买商品是否选中
     */
    var isSelected: Boolean = false,

    var currentNumber: Int? = 1,
    /**
     * SKU选中下标，-1未未选中，非接口字段
     */
    @Deprecated(
        message = "该字段用于标记文章详情一键加购弹窗列表是否选择规格；已废弃，请勿使用",
        replaceWith = ReplaceWith(
            expression = "OneKeyPurchaseEntity",
            imports = arrayOf("com.sisyphe.gaea.entity.GoodsEntity")
        ),
        level = DeprecationLevel.WARNING
    )
    @Transient
    var selectSkuPosition: Int = -1,

    @Transient
    var oneKeyPurchaseEntity: OneKeyPurchaseEntity = OneKeyPurchaseEntity(),
    /**
     * 站点信息
     */
    val stationsDTO: ProductStationsInfoEntity? = null,
    /**
     *上新标签, TODAY("今日上新"), THREEDAYS("三天上新"),WEEK("本周上新"),MONTH("本月上新"),可用值:TODAY,THREEDAYS,WEEK,MONTH
     */
    val timeTag: String = "",
    /**
     * 前台类目列表(目前-【2021-03-19】只会有一个对象)
     */
    val firstCategoryName: String = "",

    /**
     * 前台类目Code
     */
    val frontCategoryCode: String = "",

    /**
     * 分类
     */
    val frontCategory: MutableList<MarketCategoryListResponse.MarketCategoryEntity> = mutableListOf(),

    /**
     * 主题标签
     */
    var subjectTagList: ArrayList<SubjectTagList> = arrayListOf(),

    /**
     * 主题标签
     */
    var subjectTagNameList: ArrayList<String> = arrayListOf(),

    /**
     * 前台类目
     */
    var frontCategoryTree: ArrayList<FrontCategoryTree> = arrayListOf(),

    /**
     * 商品app展示名称
     */
    var appShowName: String = "",
    /**
     * 作者信息
     */
    var authorName: String? = null,
    /**
     * 是否收藏(用于我的收藏界面-做判断)
     */
    var isFavorites: Boolean = true,

    var listItemType: ListItemType = ListItemType.ITEM_NORMAL,

    /**
     * 系统推荐的 sku
     */
    var displaySkuCode: String = "",

    /**
     * 是否为赠送商品： 0 否（默认）； 1 是
     */
    var isSupportPresent: Int = 0,

    /**
     * 最小年龄
     */
    var minAge: Int? = null,

    /**
     * 最大年龄
     */
    var maxAge: Int? = null,

    /**
     * 出版日期
     */
    var pressPublishDate: String = "",

    /**
     * salePrice 销售价格,多sku默认取第一个（非精选）
     */
    var salePrice: Double = 0.0,

    /**
     * standardPrice 标准价格
     */
    var standardPrice: Double = 0.0,

    /**
     * minSalePrice 最低售价
     */
    var minSalePrice: Double = 0.0,

    /**
     * minStandardPrice 最低标准价
     */
    var minStandardPrice: Double = 0.0,

    /**
     * maxSalePrice 最高售价
     */
    var maxSalePrice: Double = 0.0,

    /**
     * price 价格
     */
    var price: Double = 0.0,

    /**
     * 商品中心管控状态  DO_NOT_SALE:不可销售 WITHOUT_RETURN:不可退货 DO_NOT_PURCHASE:不可进货 CP_SUSPEND_SALES:暂停卖券 NON_REFUNDABLE:不可退库
     */
    var centerControlStatus: String? = null,

    /**
     * 商品类目属性
     */
    var categoryProperties: MutableList<GoodsParams>? = null,

    /**
     * 用户触发长按删除标记位
     */
    var userDelete: Boolean = false,

    /**
     * 商品亮点
     */
    var lightSpots: MutableList<String>? = null,

    /**
     * 商品感兴趣人数
     */
    var pv: Long = 0L,

    /**
     * 精选好物商品标签. POPULARITY: 人气；NEW：新品
     */
    var label: String = "",

    val itemType: ThemeBookSearchThemeType = ThemeBookSearchThemeType.ITEM_NORMAL,
    /**
     * 目前支持：
     * 运营标签（人气、新品）
     * 特色标签（西西弗出品、独家渠道、独家文创）
     */
    var spuSubjectTag: SpuSubjectTag? = null,

    @Transient
    var dataType: DataType = DataType.TYPE_NORMAL,

    /**
     *  样式类型(1-图书+文创、2-文创)
     */
    var styleType: Int = 1,

    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,

    /**
     *  商品赠送图片url
     */
    var giftPictureUrl: String? = null,

    /**
     * 月饼：优先取商品banner，否则取app封面
     */
    var giftPictureShareUrl: String? = null,

    /**
     * 图书策划公司（出版品牌）
     */
    var publishCompany: String? = null,

    /**
     * 三级前台类目名称
     */
    var thirdFrontCategoryName: String? = null,

    /**
     * 二级前台类目名称
     */
    var secondFrontCategoryName: String? = null,

    /**
     * 一级前台类目名称
     */
    var firstFrontCategoryName: String? = null,

    /**
     * 小编推荐
     */
    var recommendContent: String? = null,

    /**
     * 是否今日更新
     */
    var updatedToday: Boolean? = false,

    /**
     * 月饼：优先取商品banner，否则取app封面：1 banner 图 2 封面图
     */
    var giftPictureShareUrlType: Int = 2,

    /**
     * 卡片颜色(只在首页新书模块使用)
     */
    var cardColor: String = "#FFFFFF",

    /**
     * 文字颜色(1-白色, 2-黑色)(只在首页新书模块使用)
     */
    var textColor: Int = 1,

    /**
     * 是否有组合商品. 如果组合商品时下架,则为false
     */
    var existCombo: Boolean = false,

    /**
     * 是否是组合商品
     */
    var isCombo: Boolean = false,

    /**
     * 组合商品包含商品件数. isCombo=true时有值
     */
    var comboProductNum: Int = 0,

    /**
     * 组合组件列表
     */
    var comboGroupList: ArrayList<ProductGroupResponse.ProductGroupEntity.ProductGroupComponentEntity> = arrayListOf(),

    /**
     * 站点code
     */
    var stationCode: String = "",
    /**
     * 站点名称
     */
    var stationName: String = "",


    ) : Parcelable {

    enum class DataType {
        TYPE_NORMAL,
        TYPE_FOOT,
    }


    enum class ThemeBookSearchThemeType {
        ITEM_NORMAL,
        ITEM_UPDATE_DONE,
        ITEM_FOOTER,
    }


    @Serializable
    @Parcelize
    data class OneKeyPurchaseEntity(
        var currentSelectIndex: Int = -1,
        var currentNumber: UInt = 1u,
        var checkButtonStatus: CheckButtonStatus = CheckButtonStatus.CHECKED
    ) : Parcelable

    enum class CheckButtonStatus {
        /**
         * 选中
         */
        CHECKED,

        /**
         * 未选中
         */
        UNCHECKED,

        /**
         * 未选择规格的未选中
         */
        UNCHECKED_WITHOUT_PROPERTIES,

        /**
         * 不可选
         */
        UNAVAILABLE
    }

    @Parcelize
    @Serializable
    data class SubjectTagList(
        var createTime: String = "",
        var tagCode: String = "",
        var tagName: String = "",
        var firstCategoryCode: String = ""
    ) : Parcelable

    @Parcelize
    @Serializable
    data class FrontCategoryTree(var categoryCode: String = "", var categoryName: String = "") :
        Parcelable

    @Parcelize
    @Serializable
    data class AdaptedRecommend(
        /**
         * 1、品管推荐2、编辑推荐 3、内容简介 4、作者简介
         */
        var contentType: Int = 0,
        var contentDesc: String = ""
    ) : Parcelable

    @Parcelize
    @Serializable
    data class GoodsParams(var propertyName: String = "", var propertyValue: String = "") :
        Parcelable


    @Parcelize
    @Serializable
    data class OperationSettings(
        /**
         * 运营图
         */
        var imgUrl: String = "",
        /**
         * 跳转枚举字符
         */
        var linkType: String = "",
        /**
         *跳转页面名称
         */
        var skipName: String = "",
        /**
         *跳转页面值（跳转值）
         */
        var skipValue: String = "",
        /**
         *跳转子类型
         */
        var subSkipType: String = "",
        /**
         *跳转值子参数 如主题标签页的分类编码
         */
        var subSkipValue: String = "",
        /**
         *运营广告位设置类型,可用值:APP,MP
         */
        var type: String = "",
    ) : Parcelable

    /**
     * 目前支持：
     * 运营标签（人气、新品）
     * 特色标签（西西弗出品、独家渠道、独家文创）
     */
    @Parcelize
    @Serializable
    data class SpuSubjectTag(
        /**
         * 是否有人气标签
         */
        var hasPopularity: Boolean = false,
        /**
         * 是否有新品标签
         */
        var hasNew: Boolean = false,
        /**
         * 是否有西西弗出品标签
         */
        var hasSisypheMade: Boolean = false,
        /**
         * 是否有独家渠道标签
         */
        var hasExclusiveChannel: Boolean = false,
        /**
         * 是否有独家文创标签
         */
        var hasExclusiveCultural: Boolean = false,
    ) : Parcelable

    /**
     * 销售价格,多sku默认取第一个（精选）
     */
    var salePrices: MutableList<String>? = null
        get() {
            val mSalePrices = mutableListOf<String>()
            if (field == null) {
                return null
            }
            field?.forEach {
                mSalePrices.add(BigDecimalUtils.round(it, 2))
            }
            return mSalePrices
        }
}