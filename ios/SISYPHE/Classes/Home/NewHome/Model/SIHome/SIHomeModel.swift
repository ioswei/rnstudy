//
//  SIHomeModel.swift
//  SISYPHE
//
//  Created by blank on 2024/5/6.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 首页数据模型 集合


import UIKit

public protocol CardModel: Codable {
    var title: String { get set }
    var cardType: SIHomeCardTypeEnum? { get set }
    
    /// 是否有效
    var isEffective: Bool { get set}
    
    /// 是否重置
    var isReset: Bool { get set}
    
    /// 滚动位置记录
    var collectionViewOffsets: CGPoint { get set }
    
    /// laout位置记录
    var layoutOffsets: CGPoint { get set }
}

public extension CardModel {
    var isReset: Bool { true }
}

public class CardBaseModel: CardModel {
    public var isReset: Bool = true
    public var isEffective: Bool
    public var cardType: SIHomeCardTypeEnum?
    public var title = ""
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
}

public class SITransform: Codable {
    public var cardID: SIHomeRowType
    public var hasNextPage: Bool?
    public var info: CardModel?
    private enum CodingKeys: String, CodingKey {
        case cardID
        case hasNextPage
        case info
    }

    public init(cardID: SIHomeRowType) {
        self.cardID = cardID
    }

    // 解码初始化方法
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let cardID = try? container.decode(SIHomeRowType.self, forKey: .cardID) {
            self.cardID = cardID
        } else {
            self.cardID = .none
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: .hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let info = try? container.decode(cardID.modelClass.self, forKey: .info) {
            self.info = info
        }
    }
    
    public func encode(to encoder: Encoder) throws {
        
    }
    
}

/// 请求卡片枚举
public enum SIHomeCardTypeEnum: String, Codable {
    case RELEASE_CALENDAR_BANNER /// 重磅banner
    case HIGH_POPULARITY_BIG_CARD /// ("超高人气-大卡片"),
    case HIGH_POPULARITY_SMALL_CARD /// ("超高人气-小卡片"),
    case HIGH_POPULARITY_BANNER /// ("超高人气-banner"),

    case EXCLUSIVE_BIG_CARD /// ("独家专享-大卡片"),
    case EXCLUSIVE_SMALL_CARD /// ("独家专享-小卡片"),
    case EXCLUSIVE_BANNER /// ("独家专享-banner"),

    case EXQUISITE_BIG_CARD /// ("精选新书-大卡片"),
    case EXQUISITE_SMALL_CARD /// ("精选新书-小卡片"),
    case EXQUISITE_BANNER /// ("精选新书-banner"),

    case SELL_WELL_RECOMMEND /// ("畅销推荐"),
    case CATEGORY_SELL_WELL /// ("分类畅销"),
    case SELL_WELL_RECOMMEND_BANNER /// ("畅销推荐-banner"),

    case SOON_UP_BIG_CARD /// ("即将上架-大卡片"),
    case SOON_UP_SMALL_CARD /// ("即将上架-小卡片"),
    case SOON_UP_BANNER /// ("即将上架-banner");

    /// 判断是否无超高人气
    var isHightPopularity: Bool {
        return self == .HIGH_POPULARITY_BIG_CARD || self == .HIGH_POPULARITY_SMALL_CARD || self == .HIGH_POPULARITY_BANNER
    }

    /// 判断是否独家专享
    var isExclusive: Bool {
        return self == .EXCLUSIVE_BIG_CARD || self == .EXCLUSIVE_SMALL_CARD || self == .EXCLUSIVE_BANNER
    }

    /// 判断是否精选新书
    var isExquisite: Bool {
        return self == .EXQUISITE_BIG_CARD || self == .EXQUISITE_SMALL_CARD || self == .EXQUISITE_BANNER
    }

    /// 判断是否畅销
    var isSellWell: Bool {
        return self == .SELL_WELL_RECOMMEND || self == .CATEGORY_SELL_WELL || self == .SELL_WELL_RECOMMEND_BANNER
    }
    
    /// 判断是否即将上架
    var isSoonUp: Bool {
        return self == .SOON_UP_BIG_CARD || self == .SOON_UP_SMALL_CARD || self == .SOON_UP_BANNER
    }
}

public enum SIHomeBookEnum: String, Codable {
    case NONE
    case EXCLUSIVE_INFO
    case SELL_WELL_INFO
    case POPULARITY_INFO
    var title: String {
        switch self {
        case .NONE:
            return "不显示"
        case .EXCLUSIVE_INFO:
            return "独家信息"
        case .SELL_WELL_INFO:
            return "畅销信息"
        case .POPULARITY_INFO:
            return "人气信息"
        }
    }
}

/////  首页顶部S大图广告
//public class SIHomeTopSAdsModel: Codable, Equatable {
//    var operationPositionPatternUrl: String = ""
//    var linkType: QNewLinkType = .NONE
//    var skipName: String = ""
//    var skipValue: String = ""
//    var subSkipType: Int = 0
//    var subSkipValue: String = ""
//    public static func == (lhs: SIHomeTopSAdsModel, rhs: SIHomeTopSAdsModel) -> Bool {
//        return lhs.operationPositionPatternUrl == rhs.operationPositionPatternUrl &&
//            lhs.linkType == rhs.linkType &&
//            lhs.skipName == rhs.skipName &&
//            lhs.skipValue == rhs.skipValue &&
//            lhs.subSkipType == rhs.subSkipType &&
//            lhs.subSkipValue == rhs.subSkipValue
//    }
//
//    init() {
//    }
//
//    public required init(from decoder: Decoder) throws {
//        let container = try decoder.container(keyedBy: CodingKeys.self)
//        if let operationPositionPatternUrl = try? container.decode(String.self, forKey: CodingKeys.operationPositionPatternUrl) {
//            self.operationPositionPatternUrl = operationPositionPatternUrl
//        }
//        if let linkType = try? container.decode(QNewLinkType.self, forKey: CodingKeys.linkType) {
//            self.linkType = linkType
//        }
//        if let skipName = try? container.decode(String.self, forKey: CodingKeys.skipName) {
//            self.skipName = skipName
//        }
//        if let skipValue = try? container.decode(String.self, forKey: CodingKeys.skipValue) {
//            self.skipValue = skipValue
//        }
//        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
//            self.subSkipType = subSkipType
//        }
//        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
//            self.subSkipValue = subSkipValue
//        }
//    }
//
//    enum CodingKeys: String, CodingKey {
//        case operationPositionPatternUrl
//        case linkType
//        case skipName
//        case skipValue
//        case subSkipType
//        case subSkipValue
//    }
//}

/// 图书
public class SIHomeBookModel: Codable, Equatable {
    var spuCode: String = ""
    var spuType: Int = 0
    var coverUrl: String = ""
    var productName: String = ""
    var description: String = ""
    var label: String = ""
    var labelType: SIHomeBookEnum = .NONE
    
    var hasClicked = false

    public static func == (lhs: SIHomeBookModel, rhs: SIHomeBookModel) -> Bool {
        return lhs.spuCode == rhs.spuCode &&
            lhs.spuType == rhs.spuType &&
            lhs.productName == rhs.productName &&
            lhs.coverUrl == rhs.coverUrl &&
            lhs.description == rhs.description &&
            lhs.label == rhs.label
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let coverUrl = try? container.decode(String.self, forKey: CodingKeys.coverUrl) {
            self.coverUrl = coverUrl
        }
        if let productName = try? container.decode(String.self, forKey: CodingKeys.productName) {
            self.productName = productName
        }
        if let description = try? container.decode(String.self, forKey: CodingKeys.description) {
            self.description = description
        }
        if let label = try? container.decode(String.self, forKey: CodingKeys.label) {
            self.label = label
        }
        if let labelType = try? container.decode(SIHomeBookEnum.self, forKey: CodingKeys.labelType) {
            self.labelType = labelType
        }
        if let spuType = try? container.decode(Int.self, forKey: CodingKeys.spuType) {
            self.spuType = spuType
        }
    }
    
    init(spuCode: String = "", spuType: Int = 0, coverUrl: String = "", productName: String = "", description: String = "", label: String = "", labelType: SIHomeBookEnum = .NONE) {
        self.spuCode = spuCode
        self.spuType = spuType
        self.coverUrl = coverUrl
        self.productName = productName
        self.description = description
        self.label = label
        self.labelType = labelType
    }
    
}

///  图片跳转
public class SIHomeImageLinkModel: Codable, Equatable {
    var imgUrl: String = ""
    var linkType: QNewLinkType = .NONE
    var skipName: String = ""
    var skipValue: String = ""
    var subSkipType: Int = 0
    var subSkipValue: String?
    public static func == (lhs: SIHomeImageLinkModel, rhs: SIHomeImageLinkModel) -> Bool {
        return lhs.imgUrl == rhs.imgUrl &&
            lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue
    }

    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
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
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
    }
}

/// 精选新书
public struct SIHomeSelectedBooksInfoModel: Codable, Equatable {
    var spuCode: String = ""
    var spuType: Int = 0
    var bookName: String = ""
    var themeColor = "#FF0000"
    var authorName: String = ""
    var publishing: String = ""
    var publishCompany: String = ""
    var categoryFlagList: [SIHomeCategoryLabelModel] = []
    var recommendContent: String = ""
    var coverUrl: String = ""
    var textColor: Int = 1
    var pressDate: String = ""
    public static func == (lhs: SIHomeSelectedBooksInfoModel, rhs: SIHomeSelectedBooksInfoModel) -> Bool {
        return lhs.spuCode == rhs.spuCode &&
            lhs.spuType == rhs.spuType &&
            lhs.bookName == rhs.bookName &&
            lhs.themeColor == rhs.themeColor &&
            lhs.coverUrl == rhs.coverUrl &&
            lhs.authorName == rhs.authorName &&
            lhs.publishing == rhs.publishing &&
            lhs.textColor == rhs.textColor &&
            lhs.pressDate == rhs.pressDate &&
            lhs.authorName == rhs.authorName &&
            lhs.publishing == rhs.publishing &&
            lhs.publishCompany == rhs.publishCompany &&
            lhs.categoryFlagList == rhs.categoryFlagList &&        
            lhs.recommendContent == rhs.recommendContent
    }

    init() {}
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let spuType = try? container.decode(Int.self, forKey: CodingKeys.spuType) {
            self.spuType = spuType
        }
        if let bookName = try? container.decode(String.self, forKey: CodingKeys.bookName) {
            self.bookName = bookName
        }
        if let themeColor = try? container.decode(String.self, forKey: CodingKeys.themeColor) {
            self.themeColor = themeColor
        }
        if let authorName = try? container.decode(String.self, forKey: CodingKeys.authorName) {
            self.authorName = authorName
        }
        if let publishing = try? container.decode(String.self, forKey: CodingKeys.publishing) {
            self.publishing = publishing
        }
        if let recommendContent = try? container.decode(String.self, forKey: CodingKeys.recommendContent) {
            self.recommendContent = recommendContent
        }
        if let coverUrl = try? container.decode(String.self, forKey: CodingKeys.coverUrl) {
            self.coverUrl = coverUrl
        }
        if let textColor = try? container.decode(Int.self, forKey: CodingKeys.textColor) {
            self.textColor = textColor
        }
        if let publishCompany = try? container.decode(String.self, forKey: CodingKeys.publishCompany) {
            self.publishCompany = publishCompany
        }
        if let categoryFlagList = try? container.decode([SIHomeCategoryLabelModel].self, forKey: CodingKeys.categoryFlagList) {
            self.categoryFlagList = categoryFlagList
        }
        if let pressDate = try? container.decode(String.self, forKey: CodingKeys.pressDate) {
            self.pressDate = pressDate
        }
    }
}

/// 精选新书
public class SIHomeSelectedBooksModel: CardModel, Equatable {
    public var isReset: Bool = true
    public var isEffective: Bool = false
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    var newArrivalBookEntity: [SIHomeSelectedBooksInfoModel] = []
    public static func == (lhs: SIHomeSelectedBooksModel, rhs: SIHomeSelectedBooksModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.newArrivalBookEntity == rhs.newArrivalBookEntity &&
            lhs.cardType == rhs.cardType
    }
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let newArrivalBookEntity = try? container.decode([SIHomeSelectedBooksInfoModel].self, forKey: CodingKeys.newArrivalBookEntity) {
            self.newArrivalBookEntity = newArrivalBookEntity
            self.isEffective = self.newArrivalBookEntity.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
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

    enum CodingKeys: String, CodingKey {
        case title
        case newArrivalBookEntity
        case cardType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// 分类标签
public class SIHomeCategoryLabelModel: Codable, Equatable {
    var categoryCode: String = ""
    var categoryName: String = ""
    
    /// 本地记录筛选的条件
    var filterSecondCategory: Category?
    var filterThreeCategory: Category?

    init() {}
    public static func == (lhs: SIHomeCategoryLabelModel, rhs: SIHomeCategoryLabelModel) -> Bool {
        return lhs.categoryCode == rhs.categoryCode &&
            lhs.categoryName == rhs.categoryName
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let categoryCode = try? container.decode(String.self, forKey: CodingKeys.categoryCode) {
            self.categoryCode = categoryCode
        }
        if let categoryName = try? container.decode(String.self, forKey: CodingKeys.categoryName) {
            self.categoryName = categoryName
        }
        if let filterSecondCategory = try? container.decode(Category.self, forKey: CodingKeys.filterSecondCategory) {
            self.filterSecondCategory = filterSecondCategory
        }
        if let filterThreeCategory = try? container.decode(Category.self, forKey: CodingKeys.filterThreeCategory) {
            self.filterThreeCategory = filterThreeCategory
        }
    }
}

/// 分类
public class SIHomeCategoryModel: CardModel, Equatable {
    public var isReset: Bool = true
    public var isEffective: Bool = false
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    var pageNumber: Int = 2
    var hasNextPage = false
    var categoryLabelList: [SIHomeCategoryLabelModel] = []
    var categoryFirstPageList: [SIHomeBookModel] = []

    public static func == (lhs: SIHomeCategoryModel, rhs: SIHomeCategoryModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.pageNumber == rhs.pageNumber &&
            lhs.categoryFirstPageList == rhs.categoryFirstPageList &&
            lhs.categoryLabelList == rhs.categoryLabelList &&
            lhs.cardType == rhs.cardType
    }

    /// 已经选择的分类
    var selectCategoryLabelModel: SIHomeCategoryLabelModel?
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: CodingKeys.hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let categoryLabelList = try? container.decode([SIHomeCategoryLabelModel].self, forKey: CodingKeys.categoryLabelList) {
            self.categoryLabelList = categoryLabelList
            self.isEffective = self.categoryLabelList.count > 0
            self.selectCategoryLabelModel = categoryLabelList.first
        }
        if let categoryFirstPageList = try? container.decode([SIHomeBookModel].self, forKey: CodingKeys.categoryFirstPageList) {
            self.categoryFirstPageList = categoryFirstPageList
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        if let pageNumber = try? container.decode(Int.self, forKey: CodingKeys.pageNumber) {
            self.pageNumber = pageNumber
        }
        if let selectCategoryLabelModel = try? container.decode(SIHomeCategoryLabelModel.self, forKey: CodingKeys.selectCategoryLabelModel) {
            self.selectCategoryLabelModel = selectCategoryLabelModel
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

    enum CodingKeys: String, CodingKey {
        case title
        case hasNextPage
        case categoryLabelList
        case categoryFirstPageList
        case cardType
        case pageNumber
        case selectCategoryLabelModel
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// 推荐
public class SIHomeRecommendModel: CardModel, Equatable {
    public static func == (lhs: SIHomeRecommendModel, rhs: SIHomeRecommendModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.recommendLabelList == rhs.recommendLabelList &&
            lhs.recommendFirstPageList == rhs.recommendFirstPageList &&
            lhs.cardType == rhs.cardType
    }
    public var isReset: Bool = true
    public var isEffective: Bool = false
    
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var hasNextPage = false
    var recommendLabelList: [SIHomeCategoryLabelModel] = []
    var recommendFirstPageList: [SIHomeBookModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    /// 已经选择的分类
    var selectCategoryLabelModel: SIHomeCategoryLabelModel?

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: CodingKeys.hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let recommendLabelList = try? container.decode([SIHomeCategoryLabelModel].self, forKey: CodingKeys.recommendLabelList) {
            self.recommendLabelList = recommendLabelList
            self.selectCategoryLabelModel = recommendLabelList.first
            self.isEffective = self.recommendLabelList.count > 0
        }
        if let recommendFirstPageList = try? container.decode([SIHomeBookModel].self, forKey: CodingKeys.recommendFirstPageList) {
            self.recommendFirstPageList = recommendFirstPageList
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        if let selectCategoryLabelModel = try? container.decode(SIHomeCategoryLabelModel.self, forKey: CodingKeys.selectCategoryLabelModel) {
            self.selectCategoryLabelModel = selectCategoryLabelModel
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

    enum CodingKeys: String, CodingKey {
        case title = "recommendTitle"
        case hasNextPage
        case recommendLabelList
        case recommendFirstPageList
        case cardType
        case selectCategoryLabelModel
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// bannerInfo
public struct SIHomeBannerInfoModel: Codable {
    var operationPositionPatternUrl = ""
    var themeColor: String = ""
    var linkType: QNewLinkType = .NONE
    var skipName: String = ""
    var skipValue: String = ""
    var subSkipType: Int = 0
    var subSkipValue: String = ""

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let operationPositionPatternUrl = try? container.decode(String.self, forKey: CodingKeys.operationPositionPatternUrl) {
            self.operationPositionPatternUrl = operationPositionPatternUrl
        }
        if let themeColor = try? container.decode(String.self, forKey: CodingKeys.themeColor) {
            self.themeColor = themeColor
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
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
    }

    enum CodingKeys: String, CodingKey {
        case operationPositionPatternUrl
        case themeColor
        case linkType
        case skipName
        case skipValue
        case subSkipType
        case subSkipValue
    }
}

/// banner
public class SIHomeBannerModel: CardModel {
    public var isReset: Bool = true
    public var isEffective: Bool = false

    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var bannerList: [SIHomeBannerInfoModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let bannerList = try? container.decode([SIHomeBannerInfoModel].self, forKey: CodingKeys.bannerList) {
            self.bannerList = bannerList
            self.isEffective = self.bannerList.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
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

    enum CodingKeys: String, CodingKey {
        case title
        case bannerList
        case cardType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

public class SIHomeSpecialShortModel: CardModel, Equatable {
    public var isReset: Bool = true
    public var isEffective: Bool = false
    
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    // 大接口已经请求到了第一页数据
    public var pageNumber: Int = 2
    var hasNextPage = false
    var specialShortEntityList: [SIHomeBookModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: CodingKeys.hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let specialShortEntityList = try? container.decode([SIHomeBookModel].self, forKey: CodingKeys.specialShortEntityList) {
            self.specialShortEntityList = specialShortEntityList
            self.isEffective = self.specialShortEntityList.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        if let pageNumber = try? container.decode(Int.self, forKey: CodingKeys.pageNumber) {
            self.pageNumber = pageNumber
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

    public static func == (lhs: SIHomeSpecialShortModel, rhs: SIHomeSpecialShortModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.cardType == rhs.cardType &&
            lhs.specialShortEntityList == rhs.specialShortEntityList
    }

    enum CodingKeys: String, CodingKey {
        case title
        case hasNextPage
        case specialShortEntityList
        case cardType
        case pageNumber
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

public class SIHomeSpecialLargeModel: CardModel, Equatable {
    public var isEffective: Bool = false
    public var isReset: Bool = true

    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var hasNextPage = false
    var specialLargeEntityList: [SIHomeImageLinkModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public static func == (lhs: SIHomeSpecialLargeModel, rhs: SIHomeSpecialLargeModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.cardType == rhs.cardType &&
            lhs.hasNextPage == rhs.hasNextPage &&
            lhs.specialLargeEntityList == rhs.specialLargeEntityList
    }
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let hasNextPage = try? container.decode(Bool.self, forKey: CodingKeys.hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        if let specialLargeEntityList = try? container.decode([SIHomeImageLinkModel].self, forKey: CodingKeys.specialLargeEntityList) {
            self.specialLargeEntityList = specialLargeEntityList
            self.isEffective = self.specialLargeEntityList.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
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

    enum CodingKeys: String, CodingKey {
        case title
        case hasNextPage
        case specialLargeEntityList
        case cardType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// 金刚区Info
public class SIHomeKingKongInfoModel: Codable, Equatable {
    var imgUrl: String = ""
    var name: String = ""
    var floatingRed: Bool = false
    var linkType: QNewLinkType = .NONE
    var skipName: String = ""
    var skipValue: String = ""
    var subSkipType: Int = 0
    var subSkipValue: String = ""
    public static func == (lhs: SIHomeKingKongInfoModel, rhs: SIHomeKingKongInfoModel) -> Bool {
        return lhs.imgUrl == rhs.imgUrl &&
            lhs.name == rhs.name &&
            lhs.floatingRed == rhs.floatingRed &&
            lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let name = try? container.decode(String.self, forKey: CodingKeys.name) {
            self.name = name
        }
        if let floatingRed = try? container.decode(Bool.self, forKey: CodingKeys.floatingRed) {
            self.floatingRed = floatingRed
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
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
    }

    enum CodingKeys: String, CodingKey {
        case imgUrl
        case name
        case floatingRed
        case linkType
        case skipName
        case skipValue
        case subSkipType
        case subSkipValue
    }
}

/// 金刚区
public class SIHomeKingKongModel: CardModel {
    public var isEffective: Bool = false
    public var isReset: Bool = true
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var kingKongList: [SIHomeKingKongInfoModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let kingKongList = try? container.decode([SIHomeKingKongInfoModel].self, forKey: CodingKeys.kingKongList) {
            self.kingKongList = kingKongList
            self.isEffective = self.kingKongList.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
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

    enum CodingKeys: String, CodingKey {
        case title
        case kingKongList
        case cardType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// 重磅想要
public class SIHomeHeavyWantedAModel: Codable, Equatable {
    var userCode: String = ""
    var url: String = ""

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let userCode = try? container.decode(String.self, forKey: CodingKeys.userCode) {
            self.userCode = userCode
        }
        if let url = try? container.decode(String.self, forKey: CodingKeys.url) {
            self.url = url
        }
    }

    enum CodingKeys: String, CodingKey {
        case userCode
        case url
    }

    public static func == (lhs: SIHomeHeavyWantedAModel, rhs: SIHomeHeavyWantedAModel) -> Bool {
        return lhs.userCode == rhs.userCode &&
            lhs.url == rhs.url
    }
}

/// 重磅标签
public class SIHomeHeavyTagsModel: Codable, Equatable {
    var saleTag: String = ""
    var saleTagContent: String = ""
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let saleTag = try? container.decode(String.self, forKey: CodingKeys.saleTag) {
            self.saleTag = saleTag
        }
        if let saleTagContent = try? container.decode(String.self, forKey: CodingKeys.saleTagContent) {
            self.saleTagContent = saleTagContent
        }
    }

    enum CodingKeys: String, CodingKey {
        case saleTag
        case saleTagContent
    }

    public static func == (lhs: SIHomeHeavyTagsModel, rhs: SIHomeHeavyTagsModel) -> Bool {
        return lhs.saleTag == rhs.saleTag &&
            lhs.saleTagContent == rhs.saleTagContent
    }
}

/// 重磅商品
public class SIHomeHeavyGoodsModel: Codable, Equatable, Hashable {
    var todaySale: Bool = false
    var openSale: Bool = false
    var releaseDate: String = ""
    var releaseTime: String = ""
    var homeDateTag: String = ""
    var releaseCalendarId: Int = 0
    var homeTitle: String = ""
    var homeSubTitle: String = ""
    var homeImageUrl: String = ""
    var homeVideoUrl: String?
    var wantedNum: Int = 0
    var saleButtonShow: String = ""
    var homeBackgroundColor: String = ""
    var saleTimeStamp: CGFloat = 0
    var wanted: Bool = false
    var wantedAvatarUrl: [SIHomeHeavyWantedAModel] = []

    var cardLinkType: Int = 0
    var cardLinkEndTimeStamp: CGFloat = 0
    var cardLinkStartTimeStamp: CGFloat = 0
    var linkType: QNewLinkType = .NONE
    var skipName: String = ""
    var skipValue: String = ""
    var subSkipType: Int = 0
    var subSkipValue: String = ""

    /// 字体颜色(1-白色, 2-黑色)
    var homeTextColor: Int = 1

    var sellingPoint: [SIHomeHeavyTagsModel] = []

    /// 用于时间轴上展示的发售时间
    var showDateTime = ""

    /// 是否展示倒计时
    var enableCountdown: Bool = false
    
    private let identifier: UUID = UUID()

    public func hash(into hasher: inout Hasher) {
        hasher.combine(self.identifier)
    }
    
    init() {
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let todaySale = try? container.decode(Bool.self, forKey: CodingKeys.todaySale) {
            self.todaySale = todaySale
        }
        if let openSale = try? container.decode(Bool.self, forKey: CodingKeys.openSale) {
            self.openSale = openSale
        }
        if let releaseDate = try? container.decode(String.self, forKey: CodingKeys.releaseDate) {
            self.releaseDate = releaseDate
        }
        if let releaseTime = try? container.decode(String.self, forKey: CodingKeys.releaseTime) {
            self.releaseTime = releaseTime
        }
        if let releaseCalendarId = try? container.decode(Int.self, forKey: CodingKeys.releaseCalendarId) {
            self.releaseCalendarId = releaseCalendarId
        }
        if let homeTitle = try? container.decode(String.self, forKey: CodingKeys.homeTitle) {
            self.homeTitle = homeTitle
        }
        if let homeSubTitle = try? container.decode(String.self, forKey: CodingKeys.homeSubTitle) {
            self.homeSubTitle = homeSubTitle
        }
        if let homeImageUrl = try? container.decode(String.self, forKey: CodingKeys.homeImageUrl) {
            self.homeImageUrl = homeImageUrl
        }
        if let homeVideoUrl = try? container.decode(String.self, forKey: CodingKeys.homeVideoUrl) {
            self.homeVideoUrl = homeVideoUrl
        }
        if let wantedNum = try? container.decode(Int.self, forKey: CodingKeys.wantedNum) {
            self.wantedNum = wantedNum
        }
        if let saleButtonShow = try? container.decode(String.self, forKey: CodingKeys.saleButtonShow) {
            self.saleButtonShow = saleButtonShow
        }
        if let homeBackgroundColor = try? container.decode(String.self, forKey: CodingKeys.homeBackgroundColor) {
            self.homeBackgroundColor = homeBackgroundColor
        }
        if let saleTimeStamp = try? container.decode(CGFloat.self, forKey: CodingKeys.saleTimeStamp) {
            self.saleTimeStamp = saleTimeStamp
        }
        if let wanted = try? container.decode(Bool.self, forKey: CodingKeys.wanted) {
            self.wanted = wanted
        }
        if let wantedAvatarUrl = try? container.decode([SIHomeHeavyWantedAModel].self, forKey: CodingKeys.wantedAvatarUrl) {
            self.wantedAvatarUrl = wantedAvatarUrl
        }

        if let cardLinkType = try? container.decode(Int.self, forKey: CodingKeys.cardLinkType) {
            self.cardLinkType = cardLinkType
        }
        if let cardLinkEndTimeStamp = try? container.decode(CGFloat.self, forKey: CodingKeys.cardLinkEndTimeStamp) {
            self.cardLinkEndTimeStamp = cardLinkEndTimeStamp
        }
        if let cardLinkStartTimeStamp = try? container.decode(CGFloat.self, forKey: CodingKeys.cardLinkStartTimeStamp) {
            self.cardLinkStartTimeStamp = cardLinkStartTimeStamp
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
        if let subSkipType = try? container.decode(Int.self, forKey: CodingKeys.subSkipType) {
            self.subSkipType = subSkipType
        }
        if let subSkipValue = try? container.decode(String.self, forKey: CodingKeys.subSkipValue) {
            self.subSkipValue = subSkipValue
        }
        if let sellingPoint = try? container.decode([SIHomeHeavyTagsModel].self, forKey: CodingKeys.sellingPoint) {
            self.sellingPoint = sellingPoint
        }
        if let homeTextColor = try? container.decode(Int.self, forKey: CodingKeys.homeTextColor) {
            self.homeTextColor = homeTextColor
        }
        if let showDateTime = try? container.decode(String.self, forKey: CodingKeys.showDateTime) {
            self.showDateTime = showDateTime
        }
        if let enableCountdown = try? container.decode(Bool.self, forKey: CodingKeys.enableCountdown) {
            self.enableCountdown = enableCountdown
        }
    }

    enum CodingKeys: String, CodingKey {
        case todaySale
        case openSale
        case releaseDate
        case releaseTime
        case homeDateTag
        case releaseCalendarId
        case homeTitle
        case homeSubTitle
        case homeImageUrl
        case homeVideoUrl
        case wantedNum
        case saleButtonShow
        case homeBackgroundColor
        case saleTimeStamp
        case wanted
        case wantedAvatarUrl
        case cardLinkType
        case cardLinkEndTimeStamp
        case cardLinkStartTimeStamp
        case linkType
        case skipName
        case skipValue
        case subSkipType
        case subSkipValue
        case sellingPoint
        case homeTextColor
        case showDateTime
        case enableCountdown
    }

    public static func == (lhs: SIHomeHeavyGoodsModel, rhs: SIHomeHeavyGoodsModel) -> Bool {
        return lhs.todaySale == rhs.todaySale &&
            lhs.openSale == rhs.openSale &&
            lhs.releaseDate == rhs.releaseDate &&
            lhs.releaseTime == rhs.releaseTime &&
            lhs.releaseCalendarId == rhs.releaseCalendarId &&
            lhs.homeTitle == rhs.homeTitle &&
            lhs.homeSubTitle == rhs.homeSubTitle &&
            lhs.homeImageUrl == rhs.homeImageUrl &&
            lhs.homeVideoUrl == rhs.homeVideoUrl &&
            lhs.wantedNum == rhs.wantedNum &&
            lhs.saleButtonShow == rhs.saleButtonShow &&
            lhs.homeBackgroundColor == rhs.homeBackgroundColor &&
            lhs.saleTimeStamp == rhs.saleTimeStamp &&
            lhs.wanted == rhs.wanted &&
            lhs.wantedAvatarUrl == rhs.wantedAvatarUrl &&
            lhs.cardLinkType == rhs.cardLinkType &&
            lhs.cardLinkEndTimeStamp == rhs.cardLinkEndTimeStamp &&
            lhs.cardLinkStartTimeStamp == rhs.cardLinkStartTimeStamp &&
            lhs.linkType == rhs.linkType &&
            lhs.skipName == rhs.skipName &&
            lhs.skipValue == rhs.skipValue &&
            lhs.subSkipType == rhs.subSkipType &&
            lhs.subSkipValue == rhs.subSkipValue &&
            lhs.sellingPoint == rhs.sellingPoint
    }
}

/// 重磅Info
public class SIHomeHeavyInfoModel: Codable, Equatable {
    var releaseDate: String = ""
    var showDate: String = ""
    var highlight: Bool?
    var releaseTag: String = ""
    var goods: [SIHomeHeavyGoodsModel] = []

    //==========本地字段
    /// 埋点序号
    var pointIndex = 0
    
    init() {
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let releaseTag = try? container.decode(String.self, forKey: CodingKeys.releaseTag) {
            self.releaseTag = releaseTag
        }
        if let showDate = try? container.decode(String.self, forKey: CodingKeys.showDate) {
            self.showDate = showDate
        }
        if let releaseDate = try? container.decode(String.self, forKey: CodingKeys.releaseDate) {
            self.releaseDate = releaseDate
        }
        if let highlight = try? container.decode(Bool.self, forKey: CodingKeys.highlight) {
            self.highlight = highlight
        }
        if let goods = try? container.decode([SIHomeHeavyGoodsModel].self, forKey: CodingKeys.goods) {
            self.goods = goods
        }
    }

    enum CodingKeys: String, CodingKey {
        case releaseDate
        case showDate
        case highlight
        case releaseTag
        case goods
    }

    public static func == (lhs: SIHomeHeavyInfoModel, rhs: SIHomeHeavyInfoModel) -> Bool {
        return lhs.releaseDate == rhs.releaseDate &&
            lhs.showDate == rhs.showDate &&
            lhs.highlight == rhs.highlight &&
            lhs.releaseTag == rhs.releaseTag &&
            lhs.goods == rhs.goods
    }
}

/// 重磅

public class SIHomeHeavyModel: CardModel, Equatable {
    public var isEffective: Bool = false
    public var isReset: Bool = true
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var heavyList: [SIHomeHeavyInfoModel] = []
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let heavyList = try? container.decode([SIHomeHeavyInfoModel].self, forKey: CodingKeys.heavyList) {
            self.heavyList = heavyList
            self.isEffective = self.heavyList.count > 0
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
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

    enum CodingKeys: String, CodingKey {
        case title = "heavyTitle"
        case heavyList
        case cardType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
    
    public static func == (lhs: SIHomeHeavyModel, rhs: SIHomeHeavyModel) -> Bool {
        return lhs.isEffective == rhs.isEffective &&
            lhs.title == rhs.title &&
            lhs.cardType == rhs.cardType &&
            lhs.heavyList == rhs.heavyList
    }
}

/// 标题
public class SIHomeHeaderModel: CardModel {
    public var isReset: Bool = true
    public var isEffective: Bool = true
    public var title: String = ""
    public var cardType: SIHomeCardTypeEnum?
    var hasMore: Bool = false
    public var sectionType: SIHomeRowType = .newArrivalBook
    public var collectionViewOffsets: CGPoint = .zero
    public var layoutOffsets: CGPoint = .zero
    
    public init(title: String) {
        self.title = title
    }

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let hasMore = try? container.decode(Bool.self, forKey: CodingKeys.hasMore) {
            self.hasMore = hasMore
        }
        if let cardType = try? container.decode(SIHomeCardTypeEnum.self, forKey: CodingKeys.cardType) {
            self.cardType = cardType
        }
        if let sectionType = try? container.decode(SIHomeRowType.self, forKey: CodingKeys.sectionType) {
            self.sectionType = sectionType
        }
        if let isEffective = try? container.decode(Bool.self, forKey: CodingKeys.isEffective) {
            self.isEffective = isEffective
        } else {
            self.isEffective = true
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

    enum CodingKeys: String, CodingKey {
        case title
        case hasMore
        case cardType
        case sectionType
        case isEffective
        case isReset
        case collectionViewOffsets
        case layoutOffsets
    }
}

/// 重磅瓦片
public class SIHomeBlockTiles: Codable {
    /// 跳转类型,可用值:ACTIVITY,ACTIVITY_APPLY_SUCCESS,ACTIVITY_LINK,AFTER_ORDER,APP_ACTIVITY_LIST_PAGE,APP_ANNIVERSARY_GROWTH,APP_BOOK_DASH,APP_BOOK_LIST,APP_CALENDAR,APP_CHILD,APP_CLASSIFICATION,APP_CONTENT_TOPIC,APP_CULTURAL_ACTIVITY_LIST,APP_CULTURAL_CLASSIFY,APP_CULTURAL_CREATIVITY,APP_CUSTOMIZED,APP_DAILY_RECOMMENDATION,APP_DIGEST_BOOK_REVIEW,APP_FAMILY_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_GENERAL_PAVILION,APP_HEAVYWEIGHT_RELEASE,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GET_COUPON,APP_INNER_GOOD_CATEGORY,APP_INNER_GOOD_DETAIL,APP_INNER_GOOD_GROUP,APP_LIST,APP_MAIN_CARD_DETAILS,APP_MIRROR_STORE,APP_MY_CARD_BAG,APP_MY_COLLECT,APP_MY_DYNAMIC_QR_CODE,APP_MY_POINTS,APP_NEW_BOOK,APP_NEW_USER_ZONE,APP_OFFLINE_ORDER,APP_PRESS,APP_SHOP_HOMEPAGE,APP_STORE_SEARCH_BOOK,APP_SUBJECT_SEARCH,APP_THEME_BOOK_SELECTION,APP_YEAR_PRODUCT_COLLECTION,AUTHOR,BOOK_RECOMMEND,CATEGORY,CHILD_RANK,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_CATEGORY_PAGE,CHILD_TOPIC_TAG,COMMENT,COMPLETE,CORNER_GOOD_BOOK,COUPON,DELIVER_ALREADY,DELIVER_PENDING,EXTERNAL_LINK,IMPORTANT,INTEGRAL_LOTTERY_ACTIVITY,INTEGRAL_MALL,MARKETING_UTIL,NONE,ORDER,POPULAR_BOOK,PRODUCT_COLLECTION,RANK,READING_REVIEW_RESOURCES,REPLENISH,REVIEW_RESOURCES,SEARCH_RESULT,SINGLE_ACTIVITY,THEME_TAG,TOUR_ACTIVITY,USER,VIDEO_DETAIL string
    var linkType: QNewLinkType = .NONE
    /// 贴片样式 string
    var patchImage: String = ""
    /// 贴片名称 string
    var patchName: String = ""
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer(int32)
    var subSkipType: Int?
    /// 二级跳转值 string
    var subSkipValue: String?
}
