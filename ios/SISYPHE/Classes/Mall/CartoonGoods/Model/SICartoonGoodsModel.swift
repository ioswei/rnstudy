//
//  SICartoonGoodsModel.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SICartoonPropertiesModel: Codable {
    // 顶部背景颜色
    var topBackgroundColor = ""
}

class SICartoonGoodsModel: Codable {
    var channelType = ""
    var properties = SICartoonPropertiesModel()
    var cardList: [SICardModel<CartoonCellEnum>] = [SICardModel<CartoonCellEnum>]()
    init() {}
    // 解码初始化方法
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let channelType = try? container.decode(String.self, forKey: .channelType) {
            self.channelType = channelType
        }
        if let properties = try? container.decode(SICartoonPropertiesModel.self, forKey: .properties) {
            self.properties = properties
        }
        if let cardList = try? container.decode([SICardModel<CartoonCellEnum>].self, forKey: .cardList) {
            self.cardList = cardList
        }
    }

    public func encode(to encoder: Encoder) throws {
    }

    private enum CodingKeys: String, CodingKey {
        case channelType
        case properties
        case cardList = "cartList"
    }
}

/// 动漫分类
class SICartoonCategoryListModel: SICardInfoModel {
    var isReset: Bool = true

    var title: String = ""

    var cardType: String?

    var isEffective: Bool = true

    var collectionViewOffsets: CGPoint = .zero

    var layoutOffsets: CGPoint = .zero

    var categoryList: [SICartoonAdvModel] = [SICartoonAdvModel]()

    /// 分类栏-进入全部分类页（锚点至“动漫”分类）的分类编码
    var animeCategoryCode = ""
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }

        if let categoryList = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.categoryList) {
            self.categoryList = categoryList
            isEffective = self.categoryList.count > 0
        }

        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }

        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
        if let animeCategoryCode = try? container.decode(String.self, forKey: CodingKeys.animeCategoryCode) {
            self.animeCategoryCode = animeCategoryCode
        }
    }
    
}

/// 动漫banner
class SICartoonBannerListModel: SICardInfoModel {
    var isReset: Bool = true

    var title: String = ""

    var cardType: String?

    var isEffective: Bool = true

    var collectionViewOffsets: CGPoint = .zero

    var layoutOffsets: CGPoint = .zero

    var bannerList: [SICartoonAdvModel] = [SICartoonAdvModel]()

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }

        if let bannerList = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.bannerList) {
            self.bannerList = bannerList
            isEffective = self.bannerList.count > 0
        }

        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
    }
}

/// 动漫IP
class SICartoonIPListModel: SICardInfoModel {
    var isReset: Bool = true

    var title: String = ""

    var cardType: String?

    var isEffective: Bool = true

    var collectionViewOffsets: CGPoint = .zero

    var layoutOffsets: CGPoint = .zero

    var ipFloorList: [SICartoonAdvModel] = [SICartoonAdvModel]()

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }

        if let ipFloorList = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.ipFloorList) {
            self.ipFloorList = ipFloorList
            isEffective = self.ipFloorList.count > 0
        }

        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }

        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
    }
}

/// 动漫activityFloor
class SICartoonActivityFloorListModel: SICardInfoModel {
    var isReset: Bool = true

    var title: String = ""

    var cardType: String?

    var isEffective: Bool = true

    var collectionViewOffsets: CGPoint = .zero

    var layoutOffsets: CGPoint = .zero

    var activityFloorList: [SICartoonAdvModel] = [SICartoonAdvModel]()

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }

        if let activityFloorList = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.activityFloorList) {
            self.activityFloorList = activityFloorList
            isEffective = self.activityFloorList.count > 0
        }

        if let cardType = try? container.decode(String.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }

        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        }
        if let isReset = try? container.decode(Bool.self, forKey: CodingKeys.isReset) {
            self.isReset = isReset
        }
        if let collectionViewOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.collectionViewOffsets) {
            self.collectionViewOffsets = collectionViewOffsets
        }
        if let layoutOffsets = try? container.decode(CGPoint.self, forKey: CodingKeys.layoutOffsets) {
            self.layoutOffsets = layoutOffsets
        }
    }
}

/// 动漫馆 瀑布流卡片类型
enum SICartoonRecordsType: Int, Codable {
    case goods = 1
    case banner = 2
}

/// 动漫馆 瀑布流
class SICartoonRecordsModel: Codable {
    /// 广告图 AnimeFeedAdvDTO
    var adv: SICartoonAdvModel = SICartoonAdvModel()
    /// 商品信息 AnimeFeedProductDTO
    var productInfo: SICartoonProductInfoModel = SICartoonProductInfoModel()
    /// 卡片类型 1 商品 2 广告图 integer
    var type: SICartoonRecordsType = .goods

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let adv = try? container.decode(SICartoonAdvModel.self, forKey: CodingKeys.adv) {
            self.adv = adv
        }
        if let productInfo = try? container.decode(SICartoonProductInfoModel.self, forKey: CodingKeys.productInfo) {
            self.productInfo = productInfo
        }
        if let type = try? container.decode(SICartoonRecordsType.self, forKey: CodingKeys.type) {
            self.type = type
        }
    }
}

/// 动漫馆 广告
public class SICartoonAdvModel: Codable, Equatable {
    /// 图片地址 string
    var imgUrl: String = ""
    
    var imageUrl: String = ""
    /// 跳转类型,可用值:ACTIVITY,ACTIVITY_APPLY_SUCCESS,ACTIVITY_LINK,AFTER_ORDER,APP_ACTIVITY_LIST_PAGE,APP_ANNIVERSARY_GROWTH,APP_BOOK_DASH,APP_BOOK_LIST,APP_CALENDAR,APP_CHILD,APP_CLASSIFICATION,APP_CONTENT_TOPIC,APP_CULTURAL_ACTIVITY_LIST,APP_CULTURAL_CLASSIFY,APP_CULTURAL_CREATIVITY,APP_CUSTOMIZED,APP_DAILY_RECOMMENDATION,APP_DIGEST_BOOK_REVIEW,APP_FAMILY_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_GENERAL_PAVILION,APP_HEAVYWEIGHT_RELEASE,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GET_COUPON,APP_INNER_GOOD_CATEGORY,APP_INNER_GOOD_DETAIL,APP_INNER_GOOD_GROUP,APP_LIST,APP_MAIN_CARD_DETAILS,APP_MIRROR_STORE,APP_MY_CARD_BAG,APP_MY_COLLECT,APP_MY_DYNAMIC_QR_CODE,APP_MY_POINTS,APP_NEW_BOOK,APP_NEW_USER_ZONE,APP_OFFLINE_ORDER,APP_PRESS,APP_SHOP_HOMEPAGE,APP_STORE_SEARCH_BOOK,APP_SUBJECT_SEARCH,APP_THEME_BOOK_SELECTION,APP_YEAR_PRODUCT_COLLECTION,AUTHOR,BOOK_RECOMMEND,CATEGORY,CHILD_RANK,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_CATEGORY_PAGE,CHILD_TOPIC_TAG,COMMENT,COMPLETE,CORNER_GOOD_BOOK,COUPON,DELIVER_ALREADY,DELIVER_PENDING,EXTERNAL_LINK,IMPORTANT,INTEGRAL_LOTTERY_ACTIVITY,INTEGRAL_MALL,MARKETING_UTIL,NONE,ORDER,POPULAR_BOOK,PRODUCT_COLLECTION,RANK,READING_REVIEW_RESOURCES,REPLENISH,REVIEW_RESOURCES,SEARCH_RESULT,SINGLE_ACTIVITY,THEME_TAG,TOUR_ACTIVITY,USER,VIDEO_DETAIL string
    var linkType: QNewLinkType = .NONE
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer
    var subSkipType: Int = 0
    /// 二级跳转值 string
    var subSkipValue: String = ""
    /// 标题 string
    var title: String = ""
    init() {}
    enum CodingKeys: String, CodingKey {
        case imgUrl
        case linkType
        case skipName
        case skipValue
        case subSkipType
        case subSkipValue
        case title
        case imageUrl
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let imageUrl = try? container.decode(String.self, forKey: CodingKeys.imageUrl) {
            self.imageUrl = imageUrl
        }
        if let linkType = try? container.decode(QNewLinkType.self, forKey: CodingKeys.linkType) {
            self.linkType = linkType
        }
        if let skipName = try? container.decode(String.self, forKey: CodingKeys.skipName) {
            self.skipName = skipName
        }
        if let skipValue = try? container.decode(String.self, forKey: CodingKeys.skipValue) {
            self.skipValue = skipValue
        }
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
    }

    public static func == (lhs: SICartoonAdvModel, rhs: SICartoonAdvModel) -> Bool {
        return lhs.imgUrl == rhs.imgUrl &&
            lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.title == rhs.title
    }
}

/// 动漫馆 全部活动页
class SICartoonActivityListModel: SICartoonAdvModel {
    /// 活动日期
    var date = ""

    override init() {
        super.init()
    }

    enum CodingKeys: String, CodingKey {
        case date
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        if let date = try? container.decode(String.self, forKey: CodingKeys.date) {
            self.date = date
        }

        try super.init(from: decoder)
    }
}

/// 动漫馆 瀑布流商品
class SICartoonProductInfoModel: Codable, Equatable {
    /// 卡片底色 string
    var backgroundColor: String = ""
    /// 商品编码 string
    var spuCode: String = ""
    /// 商品名称 string
    var spuName: String = ""
    /// 字体颜色
    var frontColor: String = ""
    /// 图片类型 1 动漫馆封面图 2 商品封面图"
    var imgType: Int = 0
    /// 图片
    var imgUrl: String = ""
    var contentType: Int = 1
    /// 前台类目二级级名称
    var frontCategoryLevel2Name: String = ""
    /// 前台类目三级名称
    var frontCategoryLevel3Name: String = ""

    var frontCategory: [String] = []

    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let backgroundColor = try? container.decode(String.self, forKey: CodingKeys.backgroundColor) {
            self.backgroundColor = backgroundColor
        }
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let spuName = try? container.decode(String.self, forKey: CodingKeys.spuName) {
            self.spuName = spuName
        }
        if let frontColor = try? container.decode(String.self, forKey: CodingKeys.frontColor) {
            self.frontColor = frontColor
        }
        if let imgType = try? container.decode(Int.self, forKey: CodingKeys.imgType) {
            self.imgType = imgType
        }
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let contentType = try? container.decode(Int.self, forKey: CodingKeys.contentType) {
            self.contentType = contentType
        }
        if let frontCategoryLevel2Name = try? container.decode(String.self, forKey: CodingKeys.frontCategoryLevel2Name) {
            self.frontCategoryLevel2Name = frontCategoryLevel2Name
            if !frontCategoryLevel2Name.isEmpty {
                self.frontCategory.append(frontCategoryLevel2Name)
            }
        }
        if let frontCategoryLevel3Name = try? container.decode(String.self, forKey: CodingKeys.frontCategoryLevel3Name) {
            self.frontCategoryLevel3Name = frontCategoryLevel3Name
            if !frontCategoryLevel3Name.isEmpty {
                self.frontCategory.append(frontCategoryLevel3Name)
            }
        }
        if let frontCategory = try? container.decode([String].self, forKey: CodingKeys.frontCategory) {
            self.frontCategory = frontCategory
        }
    }

    public static func == (lhs: SICartoonProductInfoModel, rhs: SICartoonProductInfoModel) -> Bool {
        return lhs.backgroundColor == rhs.backgroundColor &&
            lhs.spuCode == rhs.spuCode &&
            lhs.spuName == rhs.spuName
    }
}
