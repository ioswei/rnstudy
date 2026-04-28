//
//  SIHeavyweightAggModel.swift
//  SISYPHE
//
//  Created by blank on 2024/6/6.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

public class SIHighValueCollectiblesModel: Codable, Equatable, Hashable {
    /// 图片地址
    var imgUrl = ""
    /// 视频地址
    var videoUrl: String?
    /// 卡片背景颜色
    var cardBackgroundColor = ""
    /// spu名称
    var spuName = ""
    /// 卡片字体颜色(1-白色, 2-黑色)
    var cardTextColor: Int = 1
    /// 推荐语
    var recommendText  = ""
    /// 类型(1:图书 2:咖啡 3:文创 4:少儿图书)
    var spuType  = 1
    /// spuCode
    var spuCode = ""
    /// 标签文案 小卡片使用
    var label = ""
    /// 出版社名称
    var pressName = ""
    /// 作者名称
    var authorName = ""
    /// 本地页面使用
    private let identifier: UUID = UUID()
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(spuCode)
        hasher.combine(spuType)
        hasher.combine(identifier)
    }

    public static func == (lhs: SIHighValueCollectiblesModel, rhs: SIHighValueCollectiblesModel) -> Bool {
        return lhs.spuCode == rhs.spuCode &&
            lhs.spuType == rhs.spuType &&
        lhs.identifier == rhs.identifier
    }
    
    init() {}
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let videoUrl = try? container.decode(String.self, forKey: CodingKeys.videoUrl) {
            self.videoUrl = videoUrl
        }
        if let cardBackgroundColor = try? container.decode(String.self, forKey: CodingKeys.cardBackgroundColor) {
            self.cardBackgroundColor = cardBackgroundColor
        }
        if let spuName = try? container.decode(String.self, forKey: CodingKeys.spuName) {
            self.spuName = spuName
        }
        if let cardTextColor = try? container.decode(Int.self, forKey: CodingKeys.cardTextColor) {
            self.cardTextColor = cardTextColor
        }
        if let recommendText = try? container.decode(String.self, forKey: CodingKeys.recommendText) {
            self.recommendText = recommendText
        }
        if let spuType = try? container.decode(Int.self, forKey: CodingKeys.spuType) {
            self.spuType = spuType
        }
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let label = try? container.decode(String.self, forKey: CodingKeys.label) {
            self.label = label
        }
        if let pressName = try? container.decode(String.self, forKey: CodingKeys.pressName) {
            self.pressName = pressName
        }
        if let authorName = try? container.decode(String.self, forKey: CodingKeys.authorName) {
            self.authorName = authorName
        }
    }
    
}

public enum SIHeavyweightAggNoSalesStatus: Int {
    /// 今日开售
    case today
    /// 未开售没有开售时间
    case noTime
    /// 未开售有开售时间
    case normal
    /// 其他
    case none
}

public class SIHeavyweightAggModel: Codable, Equatable, Hashable {
    /// 背景色 string
    var backgroundColor: String = ""
    /// 跳转结束时间戳 integer
    var cardLinkEndTimeStamp: Int = 0
    /// 跳转开始时间戳 integer
    var cardLinkStartTimeStamp: Int = 0
    /// 卡片跳转类型(1-重磅详情页,2-其它页面) integer
    var cardLinkType: Int = 0
    /// 当前用户是否想要 boolean
    var currentUserWanted: Bool = false
    /// 封面图 string
    var imageUrl: String = ""
    /// 跳转类型,可用值:ACTIVITY,ACTIVITY_APPLY_SUCCESS,ACTIVITY_LINK,AFTER_ORDER,APP_ACTIVITY_LIST_PAGE,APP_ANIME,APP_ANIME_ACTIVITY_FLOOR_PAGE,APP_ANNIVERSARY_GROWTH,APP_BOOK_DASH,APP_BOOK_LIST,APP_CALENDAR,APP_CHILD,APP_CLASSIFICATION,APP_CONTENT_TOPIC,APP_CULTURAL_ACTIVITY_LIST,APP_CULTURAL_CLASSIFY,APP_CULTURAL_CREATIVITY,APP_CUSTOMIZED,APP_DAILY_RECOMMENDATION,APP_DIGEST_BOOK_REVIEW,APP_FAMILY_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_GENERAL_PAVILION,APP_HEAVYWEIGHT_RELEASE,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GET_COUPON,APP_INNER_GOOD_CATEGORY,APP_INNER_GOOD_DETAIL,APP_INNER_GOOD_GROUP,APP_LIST,APP_MAIN_CARD_DETAILS,APP_MIRROR_STORE,APP_MY_CARD_BAG,APP_MY_COLLECT,APP_MY_DYNAMIC_QR_CODE,APP_MY_POINTS,APP_NEW_BOOK,APP_NEW_USER_ZONE,APP_OFFLINE_ORDER,APP_PRESS,APP_SHOP_HOMEPAGE,APP_STORE_SEARCH_BOOK,APP_SUBJECT_SEARCH,APP_THEME_BOOK_SELECTION,APP_YEAR_PRODUCT_COLLECTION,AUTHOR,BOOK_RECOMMEND,CATEGORY,CHILD_RANK,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_CATEGORY_PAGE,CHILD_TOPIC_TAG,COMMENT,COMPLETE,CORNER_GOOD_BOOK,COUPON,DELIVER_ALREADY,DELIVER_PENDING,EXTERNAL_LINK,IMPORTANT,INTEGRAL_LOTTERY_ACTIVITY,INTEGRAL_MALL,MARKETING_UTIL,NONE,ORDER,POPULAR_BOOK,PRODUCT_COLLECTION,RANK,READING_REVIEW_RESOURCES,REPLENISH,REVIEW_RESOURCES,SEARCH_RESULT,SINGLE_ACTIVITY,THEME_TAG,TOUR_ACTIVITY,USER,VIDEO_DETAIL string
    var linkType: QNewLinkType = .NONE
    /// 发售日历Id integer
    var releaseCalendarId: Int = 0
    /// 发售日期 string
    var releaseDate: String = ""
    /// 发售时间 string
    var releaseTime: String = ""
    /// 发售时间戳 integer
    var releaseTimeStamp: Int?
    /// 卖点标签 array
    var saleTagList: [String] = [String]()
    /// 跳转名称 string
    var skipName: String = ""
    /// 跳转值 string
    var skipValue: String = ""
    /// 二级跳转类型 integer
    var subSkipType: Int = 0
    /// 二级跳转值 string
    var subSkipValue: String = ""
    /// 副标题 string
    var subTitle: String = ""
    /// 字体颜色(1-白色, 2-黑色) integer
    var textColor: Int = 0
    /// 标题 string
    var title: String = ""
    /// 封面视频 string
    var videoUrl: String?
    /// 想要人数 integer
    var wantedNum: Int = 0

    /// 本地页面使用
    private let identifier: UUID = UUID()

    /// 本地页面使用，是否为空数据，占位
    var isEmptyData: Bool = false
    /// 本地页面展示使用，发售年份
    var releaseYear: Int = 0
    /// 本地页面展示使用，发售月份
    var releaseMonth: Int = 0
    /// 本地页面展示使用，发售时间
    var releaseShowTime: String = ""
    /// 本地页面，发售时间
    var releaseShowDate: Date = Date()

    /// 本地判断未开售状态
    var noSalesStatus: SIHeavyweightAggNoSalesStatus {
        set {
        }
        get {
            if !openSale {
                if let releaseTimeStamp = releaseTimeStamp {
                    if !enableCountdown {
                        return .none
                    }
                    let nowTime = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
                    func isDateToday(_ date: Date) -> Bool {
                        let calendar = Calendar.current
                        let now = Date(timeIntervalSince1970: TimeInterval(nowTime / 1000))
                        let nowComponents = calendar.dateComponents([.year, .month, .day], from: now)
                        let dateComponents = calendar.dateComponents([.year, .month, .day], from: date)

                        return dateComponents.year == nowComponents.year &&
                            dateComponents.month == nowComponents.month &&
                            dateComponents.day == nowComponents.day
                    }
                    if isDateToday(Date(timeIntervalSince1970: TimeInterval(releaseTimeStamp / 1000))) && (releaseTimeStamp < Int(nowTime) ) {
                        return .today
                    } else {
                        return .normal
                    }
                } else {
                    return .noTime
                }
            }
            return .none
        }
    }

    /// 本地判断是否开售状态
    var openSale: Bool {
        set {
        }
        get {
            guard let releaseTimeStamp = releaseTimeStamp else { return false }
            let releaseDate = Date(timeIntervalSince1970: TimeInterval(releaseTimeStamp / 1000))
            let nowTime = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
            let date = Date(timeIntervalSince1970: TimeInterval(nowTime / 1000))
            if releaseDate.compare(date) == .orderedAscending {
                return true
            } else if releaseDate.compare(date) == .orderedDescending {
                return false
            } else {
                return true
            }
        }
    }
    
    /// 是否显示倒计时
    var enableCountdown: Bool = false

    public func hash(into hasher: inout Hasher) {
        hasher.combine(title)
        hasher.combine(subTitle)
        hasher.combine(releaseCalendarId)
        hasher.combine(releaseCalendarId)
    }

    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let backgroundColor = try? container.decode(String.self, forKey: CodingKeys.backgroundColor) {
            self.backgroundColor = backgroundColor
        }
        if let cardLinkEndTimeStamp = try? container.decode(Int.self, forKey: CodingKeys.cardLinkEndTimeStamp) {
            self.cardLinkEndTimeStamp = cardLinkEndTimeStamp
        }
        if let cardLinkStartTimeStamp = try? container.decode(Int.self, forKey: CodingKeys.cardLinkStartTimeStamp) {
            self.cardLinkStartTimeStamp = cardLinkStartTimeStamp
        }
        if let cardLinkType = try? container.decode(Int.self, forKey: CodingKeys.cardLinkType) {
            self.cardLinkType = cardLinkType
        }
        if let currentUserWanted = try? container.decode(Bool.self, forKey: CodingKeys.currentUserWanted) {
            self.currentUserWanted = currentUserWanted
        }
        if let imageUrl = try? container.decode(String.self, forKey: CodingKeys.imageUrl) {
            self.imageUrl = imageUrl
        }
        if let linkType = try? container.decode(QNewLinkType.self, forKey: CodingKeys.linkType) {
            self.linkType = linkType
        }
        if let releaseCalendarId = try? container.decode(Int.self, forKey: CodingKeys.releaseCalendarId) {
            self.releaseCalendarId = releaseCalendarId
        }
        if let releaseTime = try? container.decode(String.self, forKey: CodingKeys.releaseTime) {
            self.releaseTime = releaseTime
        }
        
        if let releaseDate = try? container.decode(String.self, forKey: CodingKeys.releaseDate) {
            self.releaseDate = releaseDate
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyyMMdd"
            dateFormatter.locale = Locale(identifier: "en_US_POSIX")
            dateFormatter.timeZone = TimeZone(secondsFromGMT: 0) // 根据需要设置时区
            var string = self.releaseDate
            if string.hasSuffix("99") && string.count > 2 {
                string =  String(string.dropLast(2)) + "01"
            }
            if let date = dateFormatter.date(from: string) {
                // 初始化日历
                let calendar = Calendar.current
                // 获取日期组件
                let components = calendar.dateComponents([.year, .month, .day], from: date)
                // 获取年、月、日
                if let year = components.year, let month = components.month, let day = components.day {
                    releaseShowTime = "\(month)月\(day)日"
                    releaseYear = year
                    releaseMonth = month
                    if self.releaseDate.hasSuffix("99") {
                        releaseShowDate = calendar.date(from: calendar.dateComponents([.year, .month], from: date))!
                    } else {
                        releaseShowDate = date
                    }
                }
            }
        }
        if let releaseShowDate = try? container.decode(Date.self, forKey: CodingKeys.releaseShowDate) {
            self.releaseShowDate = releaseShowDate
        }
        if let releaseShowTime = try? container.decode(String.self, forKey: CodingKeys.releaseShowTime) {
            self.releaseShowTime = releaseShowTime
        }

        if let releaseYear = try? container.decode(Int.self, forKey: CodingKeys.releaseYear) {
            self.releaseYear = releaseYear
        }
        if let releaseMonth = try? container.decode(Int.self, forKey: CodingKeys.releaseMonth) {
            self.releaseMonth = releaseMonth
        }

        if let releaseTimeStamp = try? container.decode(Int.self, forKey: CodingKeys.releaseTimeStamp) {
            self.releaseTimeStamp = releaseTimeStamp
        }
        if let saleTagList = try? container.decode([String].self, forKey: CodingKeys.saleTagList) {
            self.saleTagList = saleTagList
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

        if let subTitle = try? container.decode(String.self, forKey: CodingKeys.subTitle) {
            self.subTitle = subTitle
        }
        if let textColor = try? container.decode(Int.self, forKey: CodingKeys.textColor) {
            self.textColor = textColor
        }
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let videoUrl = try? container.decode(String.self, forKey: CodingKeys.videoUrl) {
            self.videoUrl = videoUrl
        }
        if let wantedNum = try? container.decode(Int.self, forKey: CodingKeys.wantedNum) {
            self.wantedNum = wantedNum
        }
        if let isEmptyData = try? container.decode(Bool.self, forKey: CodingKeys.isEmptyData) {
            self.isEmptyData = isEmptyData
        }
        if let enableCountdown = try? container.decode(Bool.self, forKey: CodingKeys.enableCountdown) {
            self.enableCountdown = enableCountdown
        }
    }

    class func dataAssignment(_ aModel: SIHeavyweightAggModel, to bModel: SIHeavyweightAggModel) {
        bModel.backgroundColor = aModel.backgroundColor
        bModel.cardLinkEndTimeStamp = aModel.cardLinkEndTimeStamp
        bModel.cardLinkStartTimeStamp = aModel.cardLinkStartTimeStamp
        bModel.cardLinkType = aModel.cardLinkType
        bModel.currentUserWanted = aModel.currentUserWanted
        bModel.imageUrl = aModel.imageUrl
        bModel.linkType = aModel.linkType
        bModel.releaseCalendarId = aModel.releaseCalendarId
        bModel.releaseDate = aModel.releaseDate
        bModel.releaseTime = aModel.releaseTime
        bModel.releaseTimeStamp = aModel.releaseTimeStamp
        bModel.saleTagList = aModel.saleTagList
        bModel.skipName = aModel.skipName
        bModel.skipValue = aModel.skipValue
        bModel.subSkipType = aModel.subSkipType
        bModel.subSkipValue = aModel.subSkipValue
        bModel.subTitle = aModel.subTitle
        bModel.textColor = aModel.textColor
        bModel.title = aModel.title
        bModel.videoUrl = aModel.videoUrl
        bModel.wantedNum = aModel.wantedNum
        bModel.isEmptyData = aModel.isEmptyData
        bModel.releaseYear = aModel.releaseYear
        bModel.releaseMonth = aModel.releaseMonth
        bModel.releaseShowTime = aModel.releaseShowTime
        bModel.releaseShowDate = aModel.releaseShowDate
    }
    
    public static func == (lhs: SIHeavyweightAggModel, rhs: SIHeavyweightAggModel) -> Bool {
        return lhs.title == rhs.title &&
            lhs.subTitle == rhs.subTitle &&
            lhs.releaseCalendarId == rhs.releaseCalendarId
    }
}

public class SISmallCardGoodsModel: Codable, Equatable {
    /// 商品封面图 string
    var appImage: String = ""
    /// 作者名称 string
    var authorName: String = ""
    /// 类型(1:图书 2:咖啡 3:文创 4:少儿图书) integer
    var contentType: Int = 0
    /// 独家信息 string
    var exclusiveInfo: String = ""
    /// 当前用户是否已订阅到货提醒 boolean
    var hasSubscribe: Bool = false
    /// 人气信息 string
    var popularityInfo: String = ""
    /// 出版日期 string
    var pressDate: String = ""
    /// 出版社名称 string
    var pressName: String = ""
    /// 出版品牌-图书策划公司 string
    var publishCompany: String = ""
    /// 9字推荐 string
    var recommendation9w: String = ""
    /// 畅销信息 string
    var sellWellInfo: String = ""
    /// spu编码 string
    var spuCode: String = ""
    /// spu名称 string
    var spuName: String = ""

    public static func == (lhs: SISmallCardGoodsModel, rhs: SISmallCardGoodsModel) -> Bool {
        return lhs.spuCode == rhs.spuCode &&
            lhs.contentType == rhs.contentType &&
            lhs.spuName == rhs.spuName &&
            lhs.appImage == rhs.appImage
    }

    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let appImage = try? container.decode(String.self, forKey: CodingKeys.appImage) {
            self.appImage = appImage
        }
        if let authorName = try? container.decode(String.self, forKey: CodingKeys.authorName) {
            self.authorName = authorName
        }
        if let contentType = try? container.decode(Int.self, forKey: CodingKeys.contentType) {
            self.contentType = contentType
        }
        if let exclusiveInfo = try? container.decode(String.self, forKey: CodingKeys.exclusiveInfo) {
            self.exclusiveInfo = exclusiveInfo
        }
        if let hasSubscribe = try? container.decode(Bool.self, forKey: CodingKeys.hasSubscribe) {
            self.hasSubscribe = hasSubscribe
        }
        if let popularityInfo = try? container.decode(String.self, forKey: CodingKeys.popularityInfo) {
            self.popularityInfo = popularityInfo
        }
        if let pressDate = try? container.decode(String.self, forKey: CodingKeys.pressDate) {
            self.pressDate = pressDate
        }
        if let pressName = try? container.decode(String.self, forKey: CodingKeys.pressName) {
            self.pressName = pressName
        }

        if let publishCompany = try? container.decode(String.self, forKey: CodingKeys.publishCompany) {
            self.publishCompany = publishCompany
        }
        if let recommendation9w = try? container.decode(String.self, forKey: CodingKeys.recommendation9w) {
            self.recommendation9w = recommendation9w
        }

        if let sellWellInfo = try? container.decode(String.self, forKey: CodingKeys.sellWellInfo) {
            self.sellWellInfo = sellWellInfo
        }

        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let spuName = try? container.decode(String.self, forKey: CodingKeys.spuName) {
            self.spuName = spuName
        }
    }
}

/// 重磅顶部分类列表
public class SIReleaseCCategoryModel: Codable {
    var categoryId: Int?
    var categoryName = ""

    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let categoryId = try? container.decode(Int.self, forKey: CodingKeys.categoryId) {
            self.categoryId = categoryId
        }
        if let categoryName = try? container.decode(String.self, forKey: CodingKeys.categoryName) {
            self.categoryName = categoryName
        }
    }
}
