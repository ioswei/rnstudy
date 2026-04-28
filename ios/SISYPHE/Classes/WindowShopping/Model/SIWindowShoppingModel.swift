//
//  SIWindowShoppingModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit


enum SIWSHomeActivityType: String, Codable {
    case RECHARGE_DISCOUNT // 充值优惠
    case BOOK // 图书
    case CHILDREN // 少儿
    case CULTURAL_CREATION // 文创
    case CAFE // 咖啡
    
    var image: UIImage? {
        switch self {
        case .RECHARGE_DISCOUNT:
            return UIImage.init(named: "ws_tag3")
        case .BOOK:
            return UIImage.init(named: "ws_tag4")
        case .CHILDREN:
            return UIImage.init(named: "ws_tag1")
        case .CULTURAL_CREATION:
            return UIImage.init(named: "ws_tag5")
        case .CAFE:
            return UIImage.init(named: "ws_tag2")
        }
    }
}

class SIWSHomeActivityModel: Codable {
    
    /// 活动分类    string
    var marketingCategory: SIWSHomeActivityType = .BOOK
    
    /// 活动名称    string
    var activityName = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let marketingCategory = try? container.decode(SIWSHomeActivityType.self, forKey: .marketingCategory) {
            self.marketingCategory = marketingCategory
        }
        if let activityName = try? container.decode(String.self, forKey: .activityName) {
            self.activityName = activityName
        }
    }
}

class SIWSBannerModel: Codable {
    
    /// banner图片URL
    var imgUrl = ""
    
    /// 跳转枚举字符
    var linkType: QNewLinkType = .NONE
    
    /// 跳转页面名称
    var skipName = ""
    
    /// 跳转页面值（跳转值）    string
    var skipValue = ""
    
    /// 跳转子类型（1：文创，3：商品）    integer
    var subSkipType:Int = 1
    
    /// 跳转值子参数 如主题标签页的分类编码
    var subSkipValue = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: .imgUrl) {
            self.imgUrl = imgUrl
        }
        if let linkType = try? container.decode(QNewLinkType.self, forKey: .linkType) {
            self.linkType = linkType
        }
        if let skipName = try? container.decode(String.self, forKey: .skipName) {
            self.skipName = skipName
        }
        if let skipValue = try? container.decode(String.self, forKey: .skipValue) {
            self.skipValue = skipValue
        }
        if let subSkipType = try? container.decode(Int.self, forKey: .subSkipType) {
            self.subSkipType = subSkipType
        }
        if let subSkipValue = try? container.decode(String.self, forKey: .subSkipValue) {
            self.subSkipValue = subSkipValue
        }
    }
}

class SIWSRecommendModel: Codable {
    
    /// 书封图片URL
    var appImageUrl = ""
    
    /// 作者    string
    var author = ""
    
    /// 展示标签
    var label = ""
    
    /// 展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO
    var labelType: SIWSStronglyRecoTagType = .RANK
    
    /// 商品名称
    var title = ""
    
    /// spuType
    var spuType = 1
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let appImageUrl = try? container.decode(String.self, forKey: .appImageUrl) {
            self.appImageUrl = appImageUrl
        }
        if let author = try? container.decode(String.self, forKey: .author) {
            self.author = author
        }
        if let label = try? container.decode(String.self, forKey: .label) {
            self.label = label
        }
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let labelType = try? container.decode(SIWSStronglyRecoTagType.self, forKey: .labelType) {
            self.labelType = labelType
        }
        if let spuType = try? container.decode(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
    }
}

public enum SIWSAppFunction: String, Codable {

    case rewardPoints = "POINTS"
    case cards = "CARD_PACKS"
    case order = "ORDERS"
    case coupon = "COUPONS"
    case collect = "COLLECTION"
    case culturalActivity = "STATION_CULTURAL_ACTIVITY"
    case memberCode = "MEMBERSHIP_CODE"

    var iconImage: UIImage {
        switch self {
        case .rewardPoints:
            return UIImage.kitIcon(.points).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)
        case .cards:
            return UIImage.kitIcon(.card).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)
        case .order:
            // ???
            return UIImage.kitIcon(.card).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)
        case .coupon:
            return UIImage.init(named: "ws_home_coupon_default")?.withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1) ?? UIImage()
        case .collect:
            return UIImage.kitIcon(.save_line).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)
        case .culturalActivity:
            return UIImage.kitIcon(.crowd).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)
        case .memberCode:
            return UIImage.kitIcon(.vip_code).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1)

        }
    }
    
    var title: String {
        switch self {
        case .rewardPoints:
            return "积分"
        case .cards:
            return "卡包"
        case .order:
            return "订单"
        case .coupon:
            return "优惠券"
        case .collect:
            return "我的收藏"
        case .culturalActivity:
            return "活动报名"
        case .memberCode:
            return "会员码"
        }
    }
}

class SIWindowShoppingModel: Codable {
    /// banner列表
    var bannerList: [SIWSBannerModel] = []
    
    /// 常用功能列表.
    var functionList: [SIWSAppFunction] = []
    
    /// 重磅推荐
    var heavyRecommend: SIWSRecommendModel?
    
    /// 主推商品
    var mainPromotedList: [SIWSRecommendModel] = []
    
    /// 本店优惠    array    StoreMarketingActivityResponse
    var marketingActivityList: [SIWSHomeActivityModel] = []
    
    /// 独家推荐
    var exclusiveRecommendList: [SIWSRecommendModel] = []
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let bannerList = try? container.decode([SIWSBannerModel].self, forKey: .bannerList) {
            self.bannerList = bannerList
        }
        if let functionList = try? container.decode([SIWSAppFunction].self, forKey: .functionList) {
            self.functionList = functionList
        }
        if let heavyRecommend = try? container.decode(SIWSRecommendModel.self, forKey: .heavyRecommend) {
            self.heavyRecommend = heavyRecommend
        }
        if let mainPromotedList = try? container.decode([SIWSRecommendModel].self, forKey: .mainPromotedList) {
            self.mainPromotedList = mainPromotedList
        }
        if let marketingActivityList = try? container.decode([SIWSHomeActivityModel].self, forKey: .marketingActivityList) {
            self.marketingActivityList = marketingActivityList
        }
        if let exclusiveRecommendList = try? container.decode([SIWSRecommendModel].self, forKey: .exclusiveRecommendList) {
            self.exclusiveRecommendList = exclusiveRecommendList
        }
    }
}
