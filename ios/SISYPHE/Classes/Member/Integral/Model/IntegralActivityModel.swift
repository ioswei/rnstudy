//
//  IntegralActivityModel.swift
//  SISYPHE
//
//  Created by sy.best on 2022/7/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

///奖品等级(ONE-一等奖、TWO-二等奖、THREE-三等奖、FOUR-四等奖、FIVE-五等奖),可用值:ONE,TWO,THREE,FOUR,FIVE
enum IntegralGrade: String, HandyJSONEnum {
    ///一等奖
    case ONE
    ///二等奖
    case TWO
    ///三等奖
    case THREE
    ///四等奖
    case FOUR
    ///五等奖
    case FIVE
    /// 默认值
    case NONE
}

class IntegralActivityModel: HandyJSON, Equatable {
    static func == (lhs: IntegralActivityModel, rhs: IntegralActivityModel) -> Bool {
        return lhs.activityId == rhs.activityId && lhs.imgUrl == rhs.imgUrl
    }
    /// 活动ID
    var activityId = ""
    /// 活动封面
    var imgUrl = ""
    /// 活动名称
    var name = ""
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.activityId <-- "id"
    }
    
    required init() {}
}

// 积分抽奖活动主页
class IntegralActivityMainModel: HandyJSON {
    
    /// 广告位列表
    var bannerList: [BannerList]?
    /// 抽奖活动基本信息
    var base: IntegralActivityBaseInfo?
    /// 活动奖品列表
    var prizeList: [PrizeList]?
    
    required init() {}
}

// 广告位列表
class BannerList: HandyJSON {
    
    /// ????
    var targetSubVal = ""
    /// ????
    var targetVal = ""
    /// 跳转类型,可用值: APP_INNER_ARTICLE_DETAIL,APP_INNER_GOODS_DETAIL,APP_INNER_TOPIC,APP_INNER_GOODS_GROUP,SINGLE_CULTURAL_ACTIVITY,TOUR_CULTURAL_ACTIVITY,EXTERNAL_LINK
//    var targetType = [String: Any]()
    var linkType: QNewLinkType = .NONE
    // 1图书  3是文创
    var subSkipType = 0
    
    /// 广告位ID
    var adsId = ""
    /// 图片地址
    var imgUrl = ""
    /// 广告位名称
    var name = ""
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.adsId <-- "id"
    }
    
    required init() {}
}

// 活动奖品列表
class PrizeList: HandyJSON {
    
    /// 是否有售
    var available = false
    /// 类型(1:图书 2:咖啡 3:文创)
    var contentType = 1
    /// 奖品ID
    var prizeId = ""
    /// 奖品图片地址
    var imgUrl = ""
    /// 奖品名称
    var name = ""
    /// 奖品详细说明
    var prizeDetailDesc = ""
    /// 奖品关联编码(积分事件编码/商品SKU编码/券编码)
    var redeemCode = ""
    /// 奖品关联名称(积分事件名称/商品SKU名称/券名称)
    var prizeRelationName = ""
    /// 奖品个数总限制数
    var prizeTotalLimitAmount = 1
    /// 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
    var prizeType = [String: Any]()
    /// 实物奖品spuCode
    var spuCode = ""
    /// 奖品等级(ONE-一等奖、TWO-二等奖、THREE-三等奖、FOUR-四等奖、FIVE-五等奖),可用值:ONE,TWO,THREE,FOUR,FIVE
    var prizeGrade = [String: Any]()
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.prizeId <-- "id"
    }
    
    required init() {}
}

// 抽奖活动基本信息
class IntegralActivityBaseInfo: HandyJSON {
    
    /// 活动ID
    var activityId = ""
    /// '活动状态',可用值:NOT_START,PROCESSING,OVER
    var activityStatus = [String: Any]()
    /// 活动开始时间
    var startTime = ""
    /// 活动结束时间
    var endTime = ""
    /// 活动规则文案
    var ruleContent = ""
    /// 活动名称
    var name = ""
    /// 图片地址
    var imgUrl = ""
    /// 单次抽奖消耗积分值
    var integralExpendVal = "0"
    /// 三连抽消耗积分值
    var threeIntegralExpendVal :String?
    /// 十连抽消耗积分值
    var tenIntegralExpendVal :String?
    /// 十连抽营销文案
    var tenConsecutiveMarketingCopywriting = ""
    /// 参与次数
    var participateCount = 0
    /// 参与次数限制数
    var joinCount = 0
    /// 参与次数时间段限定方式,可用值:DAY,WEEK,MONTH
    var joinCountTimeLimitWay = [String: Any]()
    /// 端上是否显示参与次数
    var isShow = false
    
    /// 分享标题
    var shareMainTitle = ""
    /// 分享副标题
    var shareSubtitles = ""
    /// 分享图片
    var sharePicturesUrl = ""
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.activityId <-- "id"
    }
    
    required init() {}
}

// 抽奖


class LotteryDrawListModel: HandyJSON {
    /// 是否中奖
    var hasHit = false
    /// 中奖文案
    var hitShow = ""
    /// 参与次数
    var participateCount = ""
    
    /// 图片地址
    var imgUrl = ""
    /// 奖品名称
    var name = ""
    /// 奖品等级,可用值:ONE,TWO,THREE,FOUR,FIVE
    var prizeGrade = [String: Any]()
    /// 奖品关联编码(积分事件编码/商品SKU编码/券编码
    var redeemCode = ""
    var prizeTypeValue = 0
    /// 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON,AGAIN
    var prizeType = [String: Any]()
    /// 中奖记录Id
    var recordId = ""
    /// 再抽一次的令牌token
    var againToken = ""
    
    var prizeInfos = [LotteryDrawModel]()
    
    ///======================本地数据
    ///区分点击事件
    var clickTag = 0
    
    func didFinishMapping() {
        if let model = prizeInfos.first {
            imgUrl = model.imgUrl
            name = model.name
            prizeGrade = model.prizeGrade
            redeemCode = model.redeemCode
            prizeTypeValue = model.prizeTypeValue
            prizeType = model.prizeType
            recordId = model.recordId
            againToken = model.againToken
        }
    }
    
    required init() {}
}

class LotteryDrawModel: HandyJSON {
    /// 图片地址
    var imgUrl = ""
    /// 奖品名称
    var name = ""
    /// 奖品等级,可用值:ONE,TWO,THREE,FOUR,FIVE
    var prizeGrade = [String: Any]()
    /// 奖品关联编码(积分事件编码/商品SKU编码/券编码
    var redeemCode = ""
    var prizeTypeValue = 0
    /// 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON,AGAIN
    var prizeType = [String: Any]()
    /// 中奖记录Id
    var recordId = ""
    /// 再抽一次的令牌token
    var againToken = ""

    required init() {}
}

// 查询当前积分抽奖活动的中奖记录轮播列表 and  查询当前积分抽奖活动的我的中奖记录列表
class WinListModel: HandyJSON {
    /// '活动状态',可用值:NOT_START,PROCESSING,OVER
    var activityStatus = [String: Any]()
    /// 活动ID
    var activityId = ""
    /// 奖品名称
    var prizeName = ""
    /// 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
    var prizeType = [String: Any]()
    /// 兑换码
    var redeemCode = ""
    /// 中奖用户头像地址
    var userImgUrl = ""
    /// 中奖用户昵称
    var userNickname = ""
    /// 中奖是否已注销
    var userDisabled = false
    /// 中奖时间
    var createTime = ""
    /// 收件地址
    var consigneeAddress = ""
    /// 收件人姓名
    var consigneeName = ""
    /// 收件人电话
    var consigneeTel = ""
    /// 提醒备注. prizeType in {REAL,CUSTOM}时有值
    var remark = ""
    /// 是否展示快递信息 true:显示 false:不显示 仅实物类奖品需要判断
    var hasLogistics = false
    /// 快递公司名称 仅实物类奖品需要判断
    var logisticsCompany = ""
    /// 快递单号 仅实物类奖品需要判断
    var logisticsCode = ""
    var userCode = ""
    
    var prizeGrade = [String: Any]()
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.activityId <-- "id"
    }
    
    required init() {}
}
