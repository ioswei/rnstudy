//
//  CouponGiftRecordModel.swift
//  SISYPHE
//
//  Created by blank on 2024/3/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum CouponGiftRecordModelStatus: String, HandyJSONEnum {
    /// 待领取
    case DONATE_RECEIVE
    /// 已赠送
    case DONATE_SUCCESS
    /// 已取消
    case DONATE_CANCEL
    /// 已过期
    case EXPIRED
}

class CouponGiftRecordModel: HandyJSON, Equatable {
    static func == (lhs: CouponGiftRecordModel, rhs: CouponGiftRecordModel) -> Bool {
        return lhs.donateId == rhs.donateId
    }

    /// 取消发起赠送时间 string
    var cancelSendTime: String = ""
    /// 创建时间 string
    var createTime: String = ""
    /// 赠送记录ID string
    var donateId: String = ""
    /// 赠送状态         DONATE_RECEIVE(1, "待领取"),\n    DONATE_SUCCESS(2, "已赠送"),\n    DONATE_CANCEL(3, "已取消"),\n    EXPIRED(4, "已过期");,可用值:DONATE_RECEIVE,DONATE_SUCCESS,DONATE_CANCEL,EXPIRED string
    var donateStatus: CouponGiftRecordModelStatus = .DONATE_RECEIVE
    /// 失效时间 string
    var expireTime: String = ""
    /// 会员优惠券信息 会员优惠券响应实体
    var memberCouponInfoDTO: MemberCouponInfoDTOModel = MemberCouponInfoDTOModel()
    /// 领取时间 string
    var receiveTime: String = ""
    /// 受赠送用户id string
    var receiveUserId: String = ""
    /// 受赠送用户昵称 string
    var receiveUserName: String = ""
    /// 受赠送用户手机 string
    var receiveUserPhone: String = ""
    /// 发起赠送时间 string
    var sendTime: String = ""
    /// 赠送用户id string
    var sendUserId: String = ""
    /// 赠送用户昵称 string
    var sendUserName: String = ""
    /// 赠送用户手机 string
    var sendUserPhone: String = ""
    /// 分享链接
    var shareLink: String = ""
    required init() {}
}

class MemberCouponInfoDTOModel: HandyJSON {
    /// 活动名称 string
    var activityName: String = ""
    /// 券规则的准入条件 券规则的准入条件
    var activityRuleConditionDTO: ActivityRuleConditionDTOModel = ActivityRuleConditionDTOModel()
    /// 券规则的优惠结果 券规则的优惠结果
    var activityRuleResultItemDTO: ActivityRuleResultItemDTOModel = ActivityRuleResultItemDTOModel()
    /// 活动编码 string
    var couponActivityCode: String = ""
    /// 券批次名称 string
    var couponBatchName: String = ""
    /// 券号 string
    var couponCode: String = ""
    /// 使用说明 string
    var couponMemo: String = ""
    /// 状态: 0 已使用，1 未使用，2 已过期 integer
    var couponStatus: Int = 0
    ///         优惠券类别:\n        NORMAL_DISCOUNT 普通折扣券\n        FULL_PRICE_MINUS_CASH  满金额减现金券\n        FULL_QUANTITY_DISCOUNT  满数量折扣券\n        CASH_VOUCHER  代金券\n\n        EXCHANGE  兑换券\n\n        FIXED_QUANTITY_DISCOUNT  固定数量折扣券\n        FULL_QUANTITY_FREE  满免券,可用值:NORMAL_DISCOUNT,FULL_PRICE_MINUS_CASH,FULL_QUANTITY_DISCOUNT,CASH_VOUCHER,EXCHANGE,FIXED_QUANTITY_DISCOUNT,FULL_QUANTITY_FREE,FREIGHT_COUPON,FULL_PRICE_DISCOUNT string
    var couponType: String = ""
    /// 折扣值 number
    var discount: Double = 0.00
    /// 优惠值颜色值 string
    var discountValueColor: String = ""
    /// 展示名称颜色值 string
    var displayNameColor: String = ""
    /// 到期时间 string
    var endTime: String = ""
    /// 是否展示去使用 boolean
    var hasShowUse: Bool = false
    /// 图片地址 string
    var pictureUrl: String = ""
    /// 领取时间 string
    var pushTime: String = ""
    /// 有效期颜色值 string
    var receiveDateColor: String = ""
    /// 开始时间 string
    var startTime: String = ""
    /// 券名称 string
    var visibleName: String = ""

    required init() {}
}

class ActivityRuleConditionDTOModel: HandyJSON {
    /// 优惠条件：总数量 number
    var compareValue: Double = 0.00

    required init() {}
}

enum ActivityRuleResultItemDTOType: String, HandyJSONEnum {
    case REACH_CONDITON_PRODUCT
    case OVERALL_ORDER
    case SPECIFY_PRODUCT_CODE
    case PRODUCT_PRICE_ASC
    case PRODUCT_PRICE_DESC
}

class ActivityRuleResultItemDTOModel: HandyJSON {
    /// 优惠件数 integer
    var amountLimit: Int = 0
    /// 券规则的优惠结果对象类型,可用值:
    /// REACH_CONDITON_PRODUCT,
    /// OVERALL_ORDER,
    /// SPECIFY_PRODUCT_CODE,
    /// PRODUCT_PRICE_ASC,
    /// PRODUCT_PRICE_DESC string
    var type: ActivityRuleResultItemDTOType = .REACH_CONDITON_PRODUCT

    required init() {}
}

class CouponGiftShareModel: HandyJSON {
    /// 赠送记录ID
    var donateId = ""
    /// 失效时间戳
    var expirationTimeStamp:Double = 0
    /// 失效时间
    var expireTime = ""
    /// 赠送用户昵称
    var sendUserName = ""
    /// 分享链接
    var shareLink = ""
    required init() {}
    
    /// 失效时间戳 integer(本地)
    var expirationTime:Double = 0
    
    func didFinishMapping() {
        let dateTime = NSDate().timeIntervalSince1970
        let stamp = expirationTimeStamp/1000.0
        expirationTime = dateTime+stamp
    }
}

