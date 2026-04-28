//
//  RetainItems.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/1/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON

class RetainItems: HandyJSON {
    
    var couponItem: CouponItem?
    var integralItem: IntegralItem?
    var rightsItems: [RightsItem]?
    var valueCardExists = false
    
    var hasContent: Bool {
        if let couponItem = self.couponItem, couponItem.unusedDiscountedPrice > 0 {
            return true
        }
        if let integralItem = self.integralItem, integralItem.totalAmount > 0 {
            return true
        }
        return self.rightsItems?.first != nil
    }
    
    var dataSource = [RetainType]()
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.couponItem <-- "couponsCountDTO"
        mapper <<< self.integralItem <-- "userIntegralAmountStatisticsDTO"
        mapper <<< self.rightsItems <-- "rightsPackages"
    }
    
    func didFinishMapping() {
        if self.rightsItems?.first != nil {
            self.dataSource.append(.rights)
        }
        if self.integralItem?.totalAmount ?? 0 > 0 {
            self.dataSource.append(.integral)
        }
        if self.couponItem?.unusedDiscountedPrice ?? 0 > 0 {
            self.dataSource.append(.coupon)
        }
    }
    
    enum RetainType: Int {
        case rights = 0, integral, coupon, card
    }
    
    
    /// 用户优惠券数量
    struct CouponItem: HandyJSON {
        /// 已过期
        var expiredSpecialPrice = 0
        /// 未使用
        var unusedDiscountedPrice = 0
        /// 已使用
        var usedDiscountedPrice = 0
    }
    
    /// 用户积分信息
    struct IntegralItem: HandyJSON {
        /// 积分总数
        var totalAmount: Double = 0
        /// 已生效积分
        var validAmount: Double = 0
        /// 待生效积分
        var waitAmount: Double = 0
        /// 本月将过期时间
        var willDueAmount: Double = 0
        /// 过期时间
        var willDueDate = ""
    }
    
    /// 用户权益信息
    struct RightsItem: HandyJSON {
        /// 权益说明
        var description = ""
        /// 权益包名称
        var name = ""
        /// 权益包编码
        var rightsPackageCode = ""
        /// 权益包状态
        var status = ""
        /// 显示说明？
        var visibleDescription = ""
    }
    
    required init() {}
}
