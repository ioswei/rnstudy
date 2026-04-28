//
//  SIWSGoodsInfoModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/16.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIWSGoodsInfoLabelModel: Codable {
    
    /// 榜单分类编码. labelType=RANK时有值    string
    var categoryCode = ""
    
    /// 展示标签    string
    var label = ""
    
    /// 展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO    string
    var labelType: SIWSStronglyRecoTagType?
    
    /// 榜单类型. labelType=RANK时有值
    var rankType: NewTotalRankDetailType = .none
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let categoryCode = try? container.decode(String.self, forKey: .categoryCode) {
            self.categoryCode = categoryCode
        }
        if let label = try? container.decode(String.self, forKey: .label) {
            self.label = label
        }
        if let rankType = try? container.decode(NewTotalRankDetailType.self, forKey: .rankType) {
            self.rankType = rankType
        }
        if let labelType = try? container.decode(SIWSStronglyRecoTagType.self, forKey: .labelType) {
            self.labelType = labelType
        }
    }
}

enum SIWSGoodsInfoIntroType: String, Codable {
    case AI
    case NORMAL
}

class SIWSGoodsInfoDiscountsModel: Codable {
    
    /// 活动图片. 仅充值优惠有值
    var imgUrl = ""
    
    /// 活动子类型：条件活动类型、券活动类型共用。
    var activityCategory: ActivityCouponCategory = .NONE
    //    NORMAL_DISCOUNT("普通折扣券"),
    //    FULL_PRICE_MINUS_CASH("满金额减现金券"),
    //    FULL_QUANTITY_DISCOUNT("满数量折扣券"),
    //    FIXED_QUANTITY_DISCOUNT("固定数量折扣券"),
    //    FULL_QUANTITY_FREE("满免券"),
    //    FULL_PRICE_DISCOUNT("满金额折扣券"),
    //    REACH_MINUS_REACH_DISCOUNT("满减满折类"),
    //    EACH_REACH("每满类"),
    //    DRAW_LINE_PRICE("一口价"),
    //    REACH_GIFT("满赠类"),
    //    EACH_REACH_GIFT("每满赠类")    string
    
    /// 活动子类型名称    string
    var activityCategoryName = ""
    
    /// 活动编码    string
    var activityCode = ""
    
    /// 活动名称    string
    var activityName = ""
    
    /// 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON    string
    var activityType: ActivityType = .UNKOWN
    
    /// 优惠值. 券活动使用    string
    var discount = ""
    
    /// 活动结束时间    string
    var endDate = ""
    
    /// 营销分类    string
    var marketingCategory = ""
    
    /// 活动开始时间    string
    var startDate = ""
    
    /// 可见的活动说明
    var visibleDescription = ""
    
    /// 本地使用 时间显示
    var showTime = ""
    
    /// 本地使用 是否显示倒计时
    var displayCountdown: Bool = false
    
    /// 本地使用 时间差
    var timeInterval: Double = 0.0
    
    var couponInfoCode: String = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: .imgUrl) {
            self.imgUrl = imgUrl
        }
        if let activityCategory = try? container.decode(ActivityCouponCategory.self, forKey: .activityCategory) {
            self.activityCategory = activityCategory
        }
        if let activityCategoryName = try? container.decode(String.self, forKey: .activityCategoryName) {
            self.activityCategoryName = activityCategoryName
        }
        if let activityCode = try? container.decode(String.self, forKey: .activityCode) {
            self.activityCode = activityCode
        }
        if let activityName = try? container.decode(String.self, forKey: .activityName) {
            self.activityName = activityName
        }
        if let activityType = try? container.decode(ActivityType.self, forKey: .activityType) {
            self.activityType = activityType
        }
        if let discount = try? container.decode(String.self, forKey: .discount) {
            self.discount = discount
        }
        if let endDate = try? container.decode(String.self, forKey: .endDate) {
            self.endDate = endDate
        }
        if let marketingCategory = try? container.decode(String.self, forKey: .marketingCategory) {
            self.marketingCategory = marketingCategory
        }
        if let startDate = try? container.decode(String.self, forKey: .startDate) {
            self.startDate = startDate
        }
        if let visibleDescription = try? container.decode(String.self, forKey: .visibleDescription) {
            self.visibleDescription = visibleDescription
        }
        if let showTime = try? container.decode(String.self, forKey: .showTime) {
            self.showTime = showTime
        }
        if let displayCountdown = try? container.decode(Bool.self, forKey: .displayCountdown) {
            self.displayCountdown = displayCountdown
        }
        if let timeInterval = try? container.decode(Double.self, forKey: .timeInterval) {
            self.timeInterval = timeInterval
        }
        if let couponInfoCode = try? container.decode(String.self, forKey: .couponInfoCode) {
            self.couponInfoCode = couponInfoCode
        }
        
        processingTimeShow()
    }
    
    func processingTimeShow() {
        // 获取当前时间
        let currentDate = Date()
        
        // 输入的目标时间字符串
        let timeString = self.endDate
        
        // 设置时间格式
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        
        // 设置时区为GMT+8"
        dateFormatter.timeZone = TimeZone(abbreviation: "GMT+8")
        
        if let targetDate = dateFormatter.date(from: timeString) {
            // 计算时间差
            let timeInterval = targetDate.timeIntervalSince(currentDate)
            self.timeInterval = timeInterval
            handeleTimeInterval()
        } else {
            // 无效时间，处理为已经过期
            displayCountdown = false
            self.showTime = timeString
        }
    }
    
    func countdown() {
        timeInterval -= 1
        handeleTimeInterval()
    }
    
    private func handeleTimeInterval() {
        // 根据不同的时间差处理格式
        if timeInterval > 0 {
            // 大于 72 小时
            if timeInterval > 72 * 60 * 60 {
                // 大于72小时，显示原时间字符串
                displayCountdown = false
                self.showTime = endDate
            }
            // 小于等于 72 小时 且 大于 24 小时
            else if 24 * 60 * 60 < timeInterval && timeInterval <= 72 * 60 * 60 {
                displayCountdown = true
                let days = Int(timeInterval) / (60 * 60 * 24)
                let hours = (Int(timeInterval) % (60 * 60 * 24)) / (60 * 60)
                let minutes = (Int(timeInterval) % (60 * 60)) / 60
                self.showTime = "剩余\(days)天\(hours)时\(minutes)分"
            }
            // 小于等于 24 小时 大于一小时
            else if 60 * 60 < timeInterval && timeInterval <= 24 * 60 * 60 {
                displayCountdown = true
                let hours = Int(timeInterval) / 3600
                let minutes = (Int(timeInterval) % 3600) / 60
                let seconds = Int(timeInterval) % 60
                self.showTime = "剩余\(hours)时\(minutes)分\(seconds)秒"
            }
            // 小于一小时 小时 大于一分钟
            else if 60  < timeInterval && timeInterval <=  60 * 60 {
                displayCountdown = true
                let minutes = (Int(timeInterval) % 3600) / 60
                let seconds = Int(timeInterval) % 60
                self.showTime = "剩余\(minutes)分\(seconds)秒"
            } else {
                displayCountdown = true
                let seconds = Int(timeInterval) % 60
                self.showTime = "剩余\(seconds)秒"
            }
        } else {
            // 时间已过期
            displayCountdown = false
            self.showTime = endDate
        }
    }
}

enum SIWSGoodsInfoAIRecommendTextReviewType: String, Codable {
    case DISLIKE
    case LIKE
    case NONE
}

enum SIWSGoodsInfoShowStatus: String, Codable {
    case NOT_FOR_SALE
    case SOLD_OUT
}

class SIWSGoodsInfoIntroModel: Codable {
    /// AI解读    string
    var aiRecommendText = ""
    
    ///  作者简介    string
    var authorBrief = ""
    
    /// 内容简介    string
    var contentBrief = ""
    
    /// 编辑推荐    string
    var editorRecommend = ""
    
    /// 商品介绍类型,可用值:AI,NORMAL
    var productIntroType: SIWSGoodsInfoIntroType = .AI
    
    /// 商品介绍  标题集合 本地使用
    var productIntroTitleArray: [String] = []
    
    /// 商品介绍  内容集合 本地使用
    var productIntroContentArray: [String] = []
    
    /// AI解读投票类型. 与aiRecommendText结合使用,可用值:DISLIKE,LIKE,NONE
    var aiRecommendTextReviewType: SIWSGoodsInfoAIRecommendTextReviewType = .NONE
    
    /// AI推荐语版本ID
    var aiRecommendTextVersionId: Int = 0
    
    var aiModelName: String = ""
    
    /// 是否启用A［聊天
    var aiChatEnable: Bool = false
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let aiRecommendText = try? container.decode(String.self, forKey: .aiRecommendText) {
            self.aiRecommendText = aiRecommendText
        }
        if let authorBrief = try? container.decode(String.self, forKey: .authorBrief) {
            self.authorBrief = authorBrief
        }
        if let contentBrief = try? container.decode(String.self, forKey: .contentBrief) {
            self.contentBrief = contentBrief
        }
        if let editorRecommend = try? container.decode(String.self, forKey: .editorRecommend) {
            self.editorRecommend = editorRecommend
        }
        if let productIntroType = try? container.decode(SIWSGoodsInfoIntroType.self, forKey: .productIntroType) {
            self.productIntroType = productIntroType
        }
        if let aiRecommendTextReviewType = try? container.decode(SIWSGoodsInfoAIRecommendTextReviewType.self, forKey: .aiRecommendTextReviewType) {
            self.aiRecommendTextReviewType = aiRecommendTextReviewType
        }
        if let aiRecommendTextVersionId = try? container.decode(Int.self, forKey: .aiRecommendTextVersionId) {
            self.aiRecommendTextVersionId = aiRecommendTextVersionId
        }
        if let aiModelName = try? container.decode(String.self, forKey: .aiModelName) {
            self.aiModelName = aiModelName
        }
        if let aiChatEnable = try? container.decode(Bool.self, forKey: .aiChatEnable) {
            self.aiChatEnable = aiChatEnable
        }
        if !self.contentBrief.isEmpty {
            productIntroTitleArray.append("内容简介")
            productIntroContentArray.append(self.contentBrief)
        }
        if !self.editorRecommend.isEmpty {
            productIntroTitleArray.append("编辑推荐")
            productIntroContentArray.append(self.editorRecommend)
        }
        if !self.authorBrief.isEmpty {
            productIntroTitleArray.append("作者简介")
            productIntroContentArray.append(self.authorBrief)
        }
    }
}

class SIWSGoodsInfoModel: Codable {
    
    /// 书封图片URL    string
    var appImageUrl = ""
    
    /// 关联推荐    array    AssociatedRecommendResponse
    var associatedRecommendList: [SIWSGoodsListModel] = []
    
    /// 作者    string
    var author = ""
    
    /// 是否已收藏    boolean
    var collected = false
    
    /// 条件活动    array    MarketingActivityResponse
    var conditionActivityList: [SIWSGoodsInfoDiscountsModel] = []
    
    /// 券活动    array    MarketingActivityResponse
    var couponActivityList: [SIWSGoodsInfoDiscountsModel] = []
    
    /// 展示标签    ProductLabelResponse    ProductLabelResponse
    var label: SIWSGoodsInfoLabelModel = SIWSGoodsInfoLabelModel()
    
    /// 出版社    string
    var pressName = ""
    
    /// 商品介绍    ProductIntroResponse    ProductIntroResponse
    var productIntro: SIWSGoodsInfoIntroModel = SIWSGoodsInfoIntroModel()
    
    /// SPU编码    string
    var spuCode = ""
    
    /// spuType
    var spuType: Int = 1
    
    /// 店内位置    string
    var storeLocation = ""
    
    /// 站点名称
    var stationName = ""
    
    /// 商品名称
    var title = ""
    
    /// 产品价格信息
    var salePrice: String = "0.00"
    
    /// 展示状态
    var showStatus: SIWSGoodsInfoShowStatus?
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let collected = try? container.decode(Bool.self, forKey: .collected) {
            self.collected = collected
        }
        if let appImageUrl = try? container.decode(String.self, forKey: .appImageUrl) {
            self.appImageUrl = appImageUrl
        }
        if let author = try? container.decode(String.self, forKey: .author) {
            self.author = author
        }
        if let pressName = try? container.decode(String.self, forKey: .pressName) {
            self.pressName = pressName
        }
        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
        if let storeLocation = try? container.decode(String.self, forKey: .storeLocation) {
            self.storeLocation = storeLocation
        }
        if let spuType = try? container.decode(Int.self, forKey: .spuType) {
            self.spuType = spuType
        }
        if let productIntro = try? container.decode(SIWSGoodsInfoIntroModel.self, forKey: .productIntro) {
            self.productIntro = productIntro
        }
        if let conditionActivityList = try? container.decode([SIWSGoodsInfoDiscountsModel].self, forKey: .conditionActivityList) {
            self.conditionActivityList = conditionActivityList
        }
        if let couponActivityList = try? container.decode([SIWSGoodsInfoDiscountsModel].self, forKey: .couponActivityList) {
            self.couponActivityList = couponActivityList
        }
        if let label = try? container.decode(SIWSGoodsInfoLabelModel.self, forKey: .label) {
            self.label = label
        }
        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let associatedRecommendList = try? container.decode([SIWSGoodsListModel].self, forKey: .associatedRecommendList) {
            self.associatedRecommendList = associatedRecommendList
        }
        if let salePrice = try? container.decode(String.self, forKey: .salePrice) {
            self.salePrice = salePrice
        }
        if let stationName = try? container.decode(String.self, forKey: .stationName) {
            self.stationName = stationName
        }
        if let showStatus = try? container.decode(SIWSGoodsInfoShowStatus.self, forKey: .showStatus) {
            self.showStatus = showStatus
        }
    }
}
