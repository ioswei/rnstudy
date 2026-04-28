//
//  MallModel.swift
//  SISYPHE
//
//  Created by blank on 2023/11/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

// MARK: - 活动楼层

/// 活动楼层样式
enum MallActivityFloorType: Int, HandyJSONEnum {
    case ONE = 1
    case TOW = 2
    case THREE = 3 // 目前只做了样式三
}

class MallActivityFloorModel: HandyJSON, Equatable {
    static func == (lhs: MallActivityFloorModel, rhs: MallActivityFloorModel) -> Bool {
        return lhs.styleList == rhs.styleList &&
            lhs.templateOneStyleExt == rhs.templateOneStyleExt &&
            lhs.floorTemplate == rhs.floorTemplate
    }

    /// 楼层模板(1,2,3) integer
    var floorTemplate: MallActivityFloorType = MallActivityFloorType.ONE
    /// 楼层样式(1,2,3) integer
    var floorStyle: MallActivityFloorType = MallActivityFloorType.ONE
    /// 样式配置列表 array
    var styleList: [StyleListModel] = [StyleListModel]()
    /// 模板一样式配置扩展信息 ActivityFloorConfigSelectResDTO#TemplateOneStyleExt
    var templateOneStyleExt: TemplateOneStyleExtModel = TemplateOneStyleExtModel()
    /// cell高度
    var height = CGFloat.leastNonzeroMagnitude
    required init() {}
    func didFinishMapping() {
        switch floorTemplate {
        case .ONE:
            height = MallActivityFloorOneCell.getCellHeight()
        case .TOW:
            height = MallActivityFloorTwoCell.getCellHeight()
        case .THREE:
            height = MallActivityFloorThreeCell.getCellHeight()
        }
    }
}

class StyleListModel: HandyJSON, Equatable {
    static func == (lhs: StyleListModel, rhs: StyleListModel) -> Bool {
        return lhs.bannerType == rhs.bannerType &&
            lhs.bannerUrl == rhs.bannerUrl &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// banner类型(1-banner1,2-banner2,依次类推) integer
    var bannerType: Int = 0
    /// banner图地址 string
    var bannerUrl: String = ""
    /// 跳转类型
    var linkType: QNewLinkType = .NONE
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer
    var subSkipType: Int = 0
    /// 二级跳转值 string
    var subSkipValue: String = ""

    required init() {}
}

class TemplateOneStyleExtModel: HandyJSON, Equatable {
    static func == (lhs: TemplateOneStyleExtModel, rhs: TemplateOneStyleExtModel) -> Bool {
        return lhs.floorBackgroundColor == rhs.floorBackgroundColor &&
            lhs.floorBackgroundStyle == rhs.floorBackgroundStyle &&
            lhs.floorBackgroundUrl == rhs.floorBackgroundUrl &&
            lhs.floorTitle == rhs.floorTitle &&
            lhs.floorTitleFrontColor == rhs.floorTitleFrontColor
    }

    /// 楼层背景色值 string
    var floorBackgroundColor: String = ""
    /// 楼层背景样式(1-背景图、2-自定义色值) integer
    var floorBackgroundStyle: Int = 0
    /// 楼层背景图地址 string
    var floorBackgroundUrl: String = ""
    /// 楼层标题 string
    var floorTitle: String = ""
    /// 楼层标题字体颜色 string
    var floorTitleFrontColor: String = ""

    required init() {}
}

// MARK: - 商城首页配置

/// 广告
class MallConfigModel: HandyJSON, Equatable {
    static func == (lhs: MallConfigModel, rhs: MallConfigModel) -> Bool {
        return lhs.marketingFloor == rhs.marketingFloor &&
            lhs.newUserData == rhs.newUserData &&
            lhs.config == rhs.config
    }

    /// 是否有营销楼层数据
    var marketingFloor = false
    /// 是否有新人专区数据
    var newUserData = false
    var config = [MallDiamond]()
    required init() {}
}

// MARK: - 促销楼层

/// 广告字体颜色
enum MallPromotionFloorFontColor: String, HandyJSONEnum {
    case WHITE
    case BLACK
    case GREEN
    var color: UIColor {
        switch self {
        case .WHITE:
            return .white
        case .BLACK:
            return .black
        case .GREEN:
            return .x046626
        }
    }
}

/// 促销楼层背景
enum MallPromotionFloorBgType: String, HandyJSONEnum {
    /// 背景图
    case BACKGROUND_IMAGE
    /// 自定义色值
    case CUSTOM_COLOR
}

/// 促销楼层
class MallPromotionFloorModel: HandyJSON, Equatable {
    static func == (lhs: MallPromotionFloorModel, rhs: MallPromotionFloorModel) -> Bool {
        return lhs.activityCode == rhs.activityCode &&
            lhs.phaseDifferenceTimeStamp == rhs.phaseDifferenceTimeStamp &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// 活动编码 string
    var activityCode: String = ""
    /// 楼层背景样式(BACKGROUND_IMAGE:背景图，CUSTOM_COLOR：自定义色值),可用值:BACKGROUND_IMAGE,CUSTOM_COLOR string
    var floorBackgroundStyle: MallPromotionFloorBgType = MallPromotionFloorBgType.BACKGROUND_IMAGE
    /// 楼层标题 string
    var floorTitle: String = ""
    /// 商品信息 array
    var goodsInfoList: [MallPromotionFloorGoodsModel] = [MallPromotionFloorGoodsModel]()
    /// 跳转枚举字符
    var linkType: QNewLinkType = .NONE
    /// 跳转页面名称 string
    var skipName: String = ""
    /// 跳转页面值（跳转值） string
    var skipValue: String = ""
    /// 跳转子类型（1：文创，3：商品） integer
    var subSkipType: Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""
    /// 字体颜色：WHITE：白色，BLACK：黑色，GREEN：绿色,可用值:WHITE,BLACK,GREEN
    var fontColor = MallPromotionFloorFontColor.WHITE
    /// 楼层背景图url
    var floorBackgroundImage: String = ""
    /// 楼层背景颜色
    var floorColorValue = ""

    var dayString = ""
    var hourString = ""
    var minuteString = ""
    var secondString = ""
    /// 时间间隔
    var phaseDifferenceTimeStamp: Int = 0 {
        didSet {
            if phaseDifferenceTimeStamp <= 0 {
                height = CGFloat.leastNonzeroMagnitude
            }
            if phaseDifferenceTimeStamp == 0 || phaseDifferenceTimeStamp < 0 {
                timeDisplayString = "00:00:00"
                return
            }
            var displayString = ""
            let day = (phaseDifferenceTimeStamp / (24 * 3600))
            if day > 0 {
                displayString = day.string + "天"
                dayString = day.string + "天"
            } else {
                dayString = ""
            }
            let hour = (phaseDifferenceTimeStamp % (24 * 3600) / 3600)
            if hour > 0 {
                if hour < 10 {
                    hourString = "0" + hour.string
                    displayString = displayString + "0" + hour.string + ":"
                } else {
                    hourString = hour.string
                    displayString = displayString + hour.string + ":"
                }
            } else {
                hourString = "00"
                displayString = displayString + "00:"
            }
            let minute = (phaseDifferenceTimeStamp % 3600 / 60)
            if minute > 0 {
                if minute < 10 {
                    minuteString = "0" + minute.string
                    displayString = displayString + "0" + minute.string + ":"
                } else {
                    minuteString = minute.string
                    displayString = displayString + minute.string + ":"
                }
            } else {
                minuteString = "00"
                displayString = displayString + "00:"
            }
            let second = (phaseDifferenceTimeStamp % 3600 % 60)
            if second > 0 {
                if second < 10 {
                    secondString = "0" + second.string
                    displayString = displayString + "0" + second.string
                } else {
                    secondString = second.string
                    displayString = displayString + second.string
                }
            } else {
                secondString = "00"
                displayString = displayString + "00"
            }
            timeDisplayString = "\(displayString)"
        }
    }

    /// 本地使用显示倒计时文本
    var timeDisplayString = ""

    /// cell高度
    var height = CGFloat.leastNonzeroMagnitude
    required init() {}

    func didFinishMapping() {
        phaseDifferenceTimeStamp = phaseDifferenceTimeStamp / 1000
        if phaseDifferenceTimeStamp <= 0 {
            height = CGFloat.leastNonzeroMagnitude
        } else {
            height = MallMarketingFloorCell.getCellHeight()
        }
    }
}

class MallPromotionFloorGoodsModel: HandyJSON, Equatable {
    static func == (lhs: MallPromotionFloorGoodsModel, rhs: MallPromotionFloorGoodsModel) -> Bool {
        return lhs.appImgUrl == rhs.appImgUrl &&
            lhs.appShowName == rhs.appShowName &&
            lhs.skuCode == rhs.skuCode &&
            lhs.spuCode == rhs.spuCode
    }

    /// 商品封面图 string
    var appImgUrl: String = ""
    /// 前端展示名 string
    var appShowName: String = ""
    /// 优惠金额 number
    var discountPrice: Float = 0.00
    /// 最高售价 number
    var maxSalePrice: Float = 0.00
    /// 最高标准价 number
    var maxStandardPrice: Float = 0.00
    /// 最低售价 number
    var minSalePrice: Float = 0.00
    /// 最低标准价 number
    var minStandardPrice: Float = 0.00
    /// 销售价格,多sku默认取第一个 number
    var salePrice: Float = 0.00
    /// sku编码 string
    var skuCode: String = ""
    /// spu编码 string
    var spuCode: String = ""
    /// 1商城-3文创-4少儿图书 integer
    var spuType: Int = 0
    /// 标准价格,多sku默认取第一个 number
    var standardPrice: Float = 0.00

    required init() {}
}

// MARK: - 分类楼层

/// 分类楼层类型
enum MallCategoryFloorType: String, HandyJSONEnum {
    /// 样式一
    case STYLE_ONE
    /// 样式二
    case STYLE_TWO
    /// 样式三
    case STYLE_THREE
    /// 文创
    case STYLE_FOUR
    /// 广告
    case ADVERT

    var typeValue: Int {
        switch self {
        case .STYLE_ONE:
            return 1
        case .STYLE_TWO:
            return 2
        case .STYLE_THREE:
            return 3
        case .STYLE_FOUR:
            return 4
        case .ADVERT:
            return 0
        }
    }
}

// MARK: - 分类楼层可显示的Tab

/// 分类楼层类型
class MallCategoryFloorTabModel: HandyJSON {
    /// 展示的分类；SELL,畅销；NEW_GOODS,新品；DISCOUNT,优惠
    var showTabs: [MallCategoryFloorTabType] = []
    func didFinishMapping() {
        showTabs.insert(.ALL, at: 0)
    }

    required init() {}
}

// MARK: - 分类楼层可显示的Tab

/// 分类楼层类型
enum MallCategoryFloorTabType: String, HandyJSONEnum {
    /// 畅销
    case SELL
    /// 新品
    case NEW_GOODS
    /// 优惠
    case DISCOUNT
    /// 全部
    case ALL

    var showName: String {
        switch self {
        case .SELL:
            return "畅销"
        case .NEW_GOODS:
            return "新品"
        case .DISCOUNT:
            return "优惠"
        case .ALL:
            return "全部"
        }
    }
}

class MallCategoryFloorModel: HandyJSON, Equatable {
    static func == (lhs: MallCategoryFloorModel, rhs: MallCategoryFloorModel) -> Bool {
        return lhs.id == rhs.id &&
            lhs.type == rhs.type
    }

    /// 楼层广告-只有样式才有 array
    var categoryFloorAdvertList: [CategoryFloorAdvertListModel] = [CategoryFloorAdvertListModel]()
    /// 楼层样式配置 CategoryFloorStyleConfig
    var categoryFloorStyleConfig: CategoryFloorStyleConfigModel = CategoryFloorStyleConfigModel()
    /// id integer
    var id: Int = 0
    /// 楼层类型：STYLE_ONE,样式一;ADVERT,楼层广告,可用值:STYLE_ONE,ADVERT string
    var type: MallCategoryFloorType = MallCategoryFloorType.STYLE_ONE
    /// 是否请求商品信息
    var hasQuery: Bool = false
    /// 展示的分类；SELL,畅销；NEW_GOODS,新品；DISCOUNT,优惠
    var showTabs: [MallCategoryFloorTabType]?
    /// 选择的tab类别
    var selectTab: MallCategoryFloorTabType = .ALL
    /// 当前选择的tab类别的请求页面
    var selectTabPage: Int = 1 {
        didSet {
            if selectTabPage == 1 {
                cursorStart = 1
                cursorEnd = 11
            } else {
                cursorStart = cursorEnd + 1
                cursorEnd = min(cursorStart + 9, 99)
            }
        }
    }

    /// 游标开始值
    var cursorStart = 1
    /// 游标结束值
    var cursorEnd = 11
    /// 是否含有下一页
    var hasNextPage: Bool = true
    /// 高度
    var height = 0.0

    required init() {}
    func didFinishMapping() {
        switch type {
        case .STYLE_ONE:
            // 两级标题
            height = MallFloorClassificationOneCell.getCellHeight(self)
        case .STYLE_TWO:
            height = MallFloorClassificationTwoCell.getCellHeight(self)
        case .STYLE_THREE:
            height = MallFloorClassificationThreeCell.getCellHeight(self)
        case .STYLE_FOUR:
            height = MallFloorClassificationFourCell.getCellHeight(self)
        case .ADVERT:
            // 广告
            height = MallFloorClassificationBannerCell.height
        }
    }
}

class CategoryFloorAdvertListModel: HandyJSON, Equatable {
    static func == (lhs: CategoryFloorAdvertListModel, rhs: CategoryFloorAdvertListModel) -> Bool {
        return lhs.contentAdvertImg == rhs.contentAdvertImg &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// 内容广告图 string
    var contentAdvertImg: String = ""
    /// 跳转枚举字符（对应少儿馆业务：内容形式）
    var linkType: QNewLinkType = .NONE
    /// 跳转页面名称 string
    var skipName: String = ""
    /// 跳转页面值（跳转值） string
    var skipValue: String = ""
    /// 跳转子类型（1：文创，3：商品） integer
    var subSkipType: Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""

    required init() {}
}

/// 楼层背景样式
enum CategoryFloorStyleConfigBgType: String, HandyJSONEnum {
    case BG_IMG
    case CUSTOM_COLOR
}

/// 楼层背景样式
enum CategoryFloorStyleConfigPaddingType: String, HandyJSONEnum {
    case NO_PADDING
    case PADDING_TOP
    case PADDING_BOTTOM
    case PADDING_TOP_BOTTOM
}

class CategoryFloorStyleConfigModel: HandyJSON, Equatable {
    static func == (lhs: CategoryFloorStyleConfigModel, rhs: CategoryFloorStyleConfigModel) -> Bool {
        return lhs.bgStyle == rhs.bgStyle &&
            lhs.bgStyleColor == rhs.bgStyleColor &&
            lhs.bgStyleImg == rhs.bgStyleImg &&
            lhs.categoryFloorContentList == rhs.categoryFloorContentList &&
            lhs.padding == rhs.padding &&
            lhs.priceColor == rhs.priceColor &&
            lhs.titleColor == rhs.titleColor &&
            lhs.name == rhs.name
    }

    /// 楼层背景样式,可用值:BG_IMG,CUSTOM_COLOR string
    var bgStyle: CategoryFloorStyleConfigBgType = CategoryFloorStyleConfigBgType.BG_IMG
    /// 楼层背景样式色值 string
    var bgStyleColor: String = ""
    /// 楼层背景图 string
    var bgStyleImg: String = ""
    /// 楼层内容-只有样式时才有 array
    var categoryFloorContentList: [CategoryFloorContentListModel] = [CategoryFloorContentListModel]()
    /// 楼层标题 string
    var name: String = ""
    /// 楼层副标题
    var subName: String = ""
    /// 楼层边距 0 无边距 1 上边距 2 下边距 3 上+下边距,可用值:NO_PADDING,PADDING_TOP,PADDING_BOTTOM,PADDING_TOP_BOTTOM string
    var padding: CategoryFloorStyleConfigPaddingType = CategoryFloorStyleConfigPaddingType.NO_PADDING
    /// 价格字体颜色 string
    var priceColor: String = ""
    /// 标题/副标题字体颜色
    var titleColor: String = ""
    /// 分类描述字体颜色 string
    var categoryDescColor: String = ""
    /// banner1
    var banner1: CategoryFloorStyleConfigBanerModel?
    /// banner2
    var banner2: CategoryFloorStyleConfigBanerModel?

    required init() {}
}

class CategoryFloorStyleConfigBanerModel: HandyJSON, Equatable {
    static func == (lhs: CategoryFloorStyleConfigBanerModel, rhs: CategoryFloorStyleConfigBanerModel) -> Bool {
        return lhs.bannerImg == rhs.bannerImg &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// 内容广告图 string
    var bannerImg: String = ""
    /// 跳转枚举字符（对应少儿馆业务：内容形式）
    var linkType: QNewLinkType = .NONE
    /// 跳转页面名称 string
    var skipName: String = ""
    /// 跳转页面值（跳转值） string
    var skipValue: String = ""
    /// 跳转子类型（1：文创，3：商品） integer
    var subSkipType: Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""

    required init() {}
}

/// 分类楼层内容类型
enum CategoryFloorContentType: String, HandyJSONEnum {
    /// 样式
    case CATEGORY_TYPE
    /// 广告
    case ADVERT_TYPE
}

class CategoryFloorContentListModel: HandyJSON, Equatable {
    static func == (lhs: CategoryFloorContentListModel, rhs: CategoryFloorContentListModel) -> Bool {
        return lhs.type == rhs.type &&
            lhs.contentAdvert == rhs.contentAdvert &&
            lhs.contentCategory == rhs.contentCategory
    }

    /// 内容广告 ContentAdvertDTO
    var contentAdvert: ContentAdvertModel = ContentAdvertModel()
    /// 内容分类 ContentCategoryDTO
    var contentCategory: ContentCategoryModel = ContentCategoryModel()
    /// 内容类型：CATEGORY_TYPE，分类；ADVERT_TYPE，广告,可用值:CATEGORY_TYPE,ADVERT_TYPE string
    var type: CategoryFloorContentType = .CATEGORY_TYPE

    required init() {}
}

class ContentAdvertModel: HandyJSON, Equatable {
    static func == (lhs: ContentAdvertModel, rhs: ContentAdvertModel) -> Bool {
        return lhs.color == rhs.color &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.title == rhs.title &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// 广告图标题颜色 string
    var color: String = ""
    /// 跳转枚举字符
    var linkType: QNewLinkType = .NONE
    /// 跳转页面名称 string
    var skipName: String = ""
    /// 跳转页面值（跳转值） string
    var skipValue: String = ""
    /// 跳转子类型（1：文创，3：商品） integer
    var subSkipType: Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""
    /// 广告图标题 string
    var title: String = ""
    var advertImg: String = ""
    required init() {}
}

class ContentCategoryModel: HandyJSON, Equatable {
    static func == (lhs: ContentCategoryModel, rhs: ContentCategoryModel) -> Bool {
        return lhs.contentCategoryId == rhs.contentCategoryId &&
            lhs.color == rhs.color &&
            lhs.description == rhs.description &&
            lhs.title == rhs.title &&
            lhs.productInfoList == rhs.productInfoList
    }

    /// 内容分类Id
    var contentCategoryId = ""
    /// 分类标题颜色 string
    var color: String = ""
    /// 分类描述 string
    var description: String = ""
    /// 商品信息 array
    var productInfoList: [ProductInfoListModel] = [ProductInfoListModel]() {
        didSet {
            productNameList.removeAll()
            if productInfoList.count > 0 {
                productNameList.append(productInfoList[0].spuName)
            }
            if productInfoList.count > 1 {
                productNameList.append(productInfoList[1].spuName)
            }
            if productInfoList.count > 2 {
                productNameList.append(productInfoList[2].spuName)
            }
        }
    }

    /// 分类标题 string
    var title: String = ""
    /// 前三个商品名称
    var productNameList: [String] = [String]()
    required init() {}
}

class ProductInfoListModel: HandyJSON, TagPropertyProtocol, Equatable {
    static func == (lhs: ProductInfoListModel, rhs: ProductInfoListModel) -> Bool {
        return lhs.appImgUrl == rhs.appImgUrl &&
            lhs.marketingTag == rhs.marketingTag &&
            lhs.price == rhs.price &&
            lhs.spuCode == rhs.spuCode
    }

    var spuName = ""
    /// 封面图 string
    var appImgUrl: String = ""
    /// 营销标签 string
    var marketingTag: String = ""
    /// 商品定价 number
    var price: Float = 0.00
    /// spu编码 string
    var spuCode: String = ""
    /// 商品主题标签 SpuSubjectTagDTO
    var spuSubjectTag: GoodsTagModel = GoodsTagModel()
    var spuType: Int = 1
    required init() {}
}

// MARK: - 热搜词

class MallHotSearchModel: HandyJSON, Equatable {
    static func == (lhs: MallHotSearchModel, rhs: MallHotSearchModel) -> Bool {
        return lhs.hotSearchWordsList == rhs.hotSearchWordsList &&
            lhs.hotSearchWordsCategoryName == rhs.hotSearchWordsCategoryName
    }

    /// 热词分类名称 string
    var hotSearchWordsCategoryName: String = ""
    /// 热搜词列表 array
    var hotSearchWordsList: [HotSearchWordsListModel] = [HotSearchWordsListModel]()

    required init() {}
}

class HotSearchWordsListModel: HandyJSON, Equatable {
    static func == (lhs: HotSearchWordsListModel, rhs: HotSearchWordsListModel) -> Bool {
        return lhs.hotSearchWordsName == rhs.hotSearchWordsName &&
            lhs.hotSearchWordsName == rhs.hotSearchWordsName &&
            lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// 是否飘红 boolean
    var hasRed: Bool = false
    /// 热搜词名称 string
    var hotSearchWordsName: String = ""
    /// 跳转类型
    var linkType: QNewLinkType = .NONE
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer
    var subSkipType: Int = 0
    /// 二级跳转值 string
    var subSkipValue: String = ""

    required init() {}
}

// MARK: - 热门策划

class MallHotPlanModel: HandyJSON, Equatable {
    static func == (lhs: MallHotPlanModel, rhs: MallHotPlanModel) -> Bool {
        return lhs.linkType == rhs.linkType &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.subSkipType == rhs.subSkipType
    }

    /// banner图地址 string
    var bannerUrl: String = ""
    /// 跳转类型
    var linkType: QNewLinkType = .NONE
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer
    var subSkipType: Int = 0
    /// 二级跳转值 string
    var subSkipValue: String = ""

    required init() {}
}

class MallNewUserModel: HandyJSON {
    /// 图片url string
    var imgUrl: String = ""
    required init() {}
}
