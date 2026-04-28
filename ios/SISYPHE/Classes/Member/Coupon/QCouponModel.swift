//
//  QCouponModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

/// 优惠券数量
class CouponCount: HandyJSON {
    /// 未使用数量
    var unused = 0
    /// 已使用数量
    var used = 0
    /// 过期数量
    var expired = 0
    
    required init() {}
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< unused <-- "unusedDiscountedPrice"
        mapper <<< used <-- "usedDiscountedPrice"
        mapper <<< expired <-- "expiredSpecialPrice"

    }
}

public class QCouponModel: HandyJSON {
    ///可用数量
    var couponNum: Int = 0
    ///过期数量
    var overdueCouponNum: Int = 0
    ///已使用数量
    var usedCouponNum: Int = 0
    var displayCoupon: QCouponModel?
    var visibleName: String?
    var couponBatchName: String?
    var couponCode = ""
    var couponMemo = ""
    var couponStatus = QCouponType.nomarl
    var endTime: String?
    var pictureUrl: String?
    var pushTime: String?
    var startTime: String?
    var isExpand: Bool = false
    var hasShowUse: Bool = false

    //活动编码
    var couponActivityCode = ""
    /// 类型
    var conditionActivityType: ActivityCouponCategory = .NONE
    /// 面值
    var discount = ""
    /// 有效期
    var validityTime: String = ""
    /// 优惠值颜色值
    var discountValueColor: String = "#046626"
    /// 展示名称颜色值
    var displayNameColor: String = "#046626"
    /// 有效期颜色值
    var receiveDateColor: String = "#7A7A7A"
    /// 优惠值颜色值
    var showDiscountColor: UIColor = UIColor.x046626
    /// 展示名称颜色值
    var showDisplayColor: UIColor = UIColor.x046626
    /// 有效期颜色值
    var showReceiveColor: UIColor = UIColor.x7A7A7A
    
    /// 券规则的准入条件
    var activityRuleConditionDTO: ActivityRuleConditionModel?
    /// 券规则的优惠结果
    var activityRuleResultItemDTO: ActivityRuleResultModel?
    
    /// 是否选中
    var isChose = false
    
    public func mapping(mapper: HelpingMapper) {
        mapper <<< self.conditionActivityType  <-- "couponType"
    }
    
    public func didFinishMapping() {
        let startStr = self.startTime?.replacingOccurrences(of: "-", with: ".")
        let endStr = self.endTime?.replacingOccurrences(of: "-", with: ".")
        
        self.validityTime = "有效期：\(startStr ?? "")至\(endStr ?? "")"
        
        self.showDiscountColor = UIColor.init(hexString: self.discountValueColor) ?? UIColor.x046626
        self.showDisplayColor = UIColor.init(hexString: self.displayNameColor) ?? UIColor.x046626
        self.showReceiveColor = UIColor.init(hexString: self.receiveDateColor) ?? UIColor.x7A7A7A
    }

    required public init() {}
}


class ActivityRuleConditionModel: HandyJSON {
    ///     优惠条件：总数量
    var compareValue: Int = 0
    required init() {}
}

class ActivityRuleResultModel: HandyJSON {
    /// 优惠件数
    var amountLimit: Int = 0
    /// 券规则的优惠结果对象类型,可用值:REACH_CONDITON_PRODUCT,OVERALL_ORDER,SPECIFY_PRODUCT_CODE,PRODUCT_PRICE_ASC,PRODUCT_PRICE_DESC
    var type = ""
    
    required init() {}
}
