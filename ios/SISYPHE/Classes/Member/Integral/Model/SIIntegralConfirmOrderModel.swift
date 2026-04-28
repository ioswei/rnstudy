//
//  SIIntegralConfirmOrderModel.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit 

class SIIntegralConfirmOrderModel: Codable {
    /// 消耗积分数量 number(bigdecimal)
    var consumeIntegralAmount: Double = 0
    /// 运费 number(bigdecimal)
    var freightAmount: Double = 0.00
    /// 运费优惠金额 number(bigdecimal)
    var freightDiscountAmount: Double = 0.00
    /// 积分商品 array
    var integralProductInfos: [SIIntegralConfirmOrderInfoModel] = [SIIntegralConfirmOrderInfoModel]()
    /// 订单总金额 number(bigdecimal)
    var totalAmount: Double = 0.00
    /// 应付金额 number(bigdecimal)
    var tradeAmount: Double = 0.00
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let consumeIntegralAmount = try? container.decode(Double.self, forKey: .consumeIntegralAmount) {
            self.consumeIntegralAmount = consumeIntegralAmount
        }
        if let freightAmount = try? container.decode(Double.self, forKey: .freightAmount) {
            self.freightAmount = freightAmount
        }
        if let freightDiscountAmount = try? container.decode(Double.self, forKey: .freightDiscountAmount) {
            self.freightDiscountAmount = freightDiscountAmount
        }
        if let totalAmount = try? container.decode(Double.self, forKey: .totalAmount) {
            self.totalAmount = totalAmount
        }
        if let tradeAmount = try? container.decode(Double.self, forKey: .tradeAmount) {
            self.tradeAmount = tradeAmount
        }
        if let integralProductInfos = try? container.decode([SIIntegralConfirmOrderInfoModel].self, forKey: .integralProductInfos) {
            self.integralProductInfos = integralProductInfos
        }
    }
}

//class IntegralProductInfosModel: Codable {
//    /// 所需积分 number
//    var needValue: Double = 0.00
//    /// 数量 integer
//    var number: Int = 0
//    /// 商品编码 string
//    var productCode: String = " "
//    /// 商品图片 string
//    var productImg: String = " "
//    /// 商品名称 string
//    var productName: String = " "
//
//    init() {}
//    // 解码初始化方法
//    public required init(from decoder: Decoder) throws {
//        let container = try decoder.container(keyedBy: CodingKeys.self)
//        if let needValue = try? container.decode(Double.self, forKey: .needValue) {
//            self.needValue = needValue
//        }
//        if let number = try? container.decode(Int.self, forKey: .number) {
//            self.number = number
//        }
//        if let productCode = try? container.decode(String.self, forKey: .productCode) {
//            self.productCode = productCode
//        }
//        if let productImg = try? container.decode(String.self, forKey: .productImg) {
//            self.productImg = productImg
//        }
//        if let productName = try? container.decode(String.self, forKey: .productName) {
//            self.productName = productName
//        }
//    }
//}

class SIIntegralConfirmOrderInfoModel: Codable {
    /// 所需积分 number
    var needValue: Double = 0.00
    /// 数量 integer
    var number: Int = 0
    /// 商品编码 string
    var productCode: String = " "
    /// 商品图片 string
    var productImg: String = " "
    /// 商品类型,可用
    var productType: String = " "
    /// 积分兑换规则ID
    var ruleId: Int?
    /// 商品名称
    var productName: String = " "
    init() {}
    // 解码初始化方法
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let needValue = try? container.decode(Double.self, forKey: .needValue) {
            self.needValue = needValue
        }
        if let number = try? container.decode(Int.self, forKey: .number) {
            self.number = number
        }
        if let productCode = try? container.decode(String.self, forKey: .productCode) {
            self.productCode = productCode
        }
        if let productImg = try? container.decode(String.self, forKey: .productImg) {
            self.productImg = productImg
        }
        if let productType = try? container.decode(String.self, forKey: .productType) {
            self.productType = productType
        }
        if let ruleId = try? container.decode(Int.self, forKey: .ruleId) {
            self.ruleId = ruleId
        }
        if let productName = try? container.decode(String.self, forKey: .productName) {
            self.productName = productName
        }
    }
}

//class SIIntegralConfirmOrderCreateOrderModel: Codable {
//    /// 运费
//    var freightAmount: Double = 0.00
//
//    /// 运费优惠金额
//    var freightDiscountAmount: Double = 0.00
//
//    /// 订单code
//    var orderCode: String = ""
//
//    /// 订单状态
//    var orderStatus: Int = 0
//
//    /// 待付款倒计时
//    var payRemainingTime: Int = 0
//
//    /// 商品优惠金额
//    var productDiscountAmount: Double = 0.00
//
//    /// 订单总金额
//    var totalAmount: Double = 0.00
//
//    init() {}
//    // 解码初始化方法
//    public required init(from decoder: Decoder) throws {
//        let container = try decoder.container(keyedBy: CodingKeys.self)
//        if let freightAmount = try? container.decode(Double.self, forKey: .freightAmount) {
//            self.freightAmount = freightAmount
//        }
//        if let freightDiscountAmount = try? container.decode(Double.self, forKey: .freightDiscountAmount) {
//            self.freightDiscountAmount = freightDiscountAmount
//        }
//        if let productDiscountAmount = try? container.decode(Double.self, forKey: .productDiscountAmount) {
//            self.productDiscountAmount = productDiscountAmount
//        }
//        if let totalAmount = try? container.decode(Double.self, forKey: .totalAmount) {
//            self.totalAmount = totalAmount
//        }
//        if let orderCode = try? container.decode(String.self, forKey: .orderCode) {
//            self.orderCode = orderCode
//        }
//        if let orderStatus = try? container.decode(Int.self, forKey: .orderStatus) {
//            self.orderStatus = orderStatus
//        }
//        if let payRemainingTime = try? container.decode(Int.self, forKey: .payRemainingTime) {
//            self.payRemainingTime = payRemainingTime
//        }
//    }
//}
