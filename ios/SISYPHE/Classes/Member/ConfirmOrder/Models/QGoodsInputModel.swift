//
//  QGoodsInputModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/2.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class QCreateOrderModel: HandyJSON {
    /// 订单创建响应(原结构) ，当前属性与 限购 属性 为互斥，即有一个为NULL
    var orderResult: QOrderInfoModel = QOrderInfoModel()
    /// 购买数量超限购商品 ， 限购属性不为NULL 时，表示当前包含限购商品，需要弹窗提示
    var quantityOutOfLimitList = [ConfirmOrderPurchasingGoodsListModel]()
    
    required init() {}
}

class QOrderInfoModel: HandyJSON {
    
    required init() {}
    
    /// 免邮金额
    var freeFreightThreshold = 0.0
    /// 运费
    var freightAmount = 0.0
    /// 运费优惠金额
    var freightDiscountAmount = 0.0
    /// 积分
    var integral = 0.0
    /// 商品优惠金额
    var productDiscountAmount = 0.0
    /// 订单总金额
    var totalAmount = 0.0
    /// 应付金额
    var tradeAmount = 0.0
    /// 应付运费
    var tradeFreightAmount = 0.0
    /// 订单支付剩余时间（毫秒）
    var payRemainingTime = 0
    
    //系统自动取消间隔时间（单位：毫秒） ,
    var systemCancelDuration = 0 //系统自动取消间隔时间（单位：毫秒） ,
    
    /// 订单详情获取的扩展信息,用于支付成功分享
    var orderExtInfoDTO = OrderExtInfo()
    
    /// 订单交易模式，H5传过来
    var tradeModel = "RETAIL"  //RETAIL：零售  SECKILL：秒杀  交易模式,可用值:RETAIL,INTEGRAL_EXCHANGE,TAK_OUT,WHOLESALE,WHOLE_SELL,SECKILL,ECP,EEP

    var orderType:OrderTypeEnum = .ONLINE_RETAIL
    /// 至多保留两位小数
    var tradeAmountString: String {
        let number = NSDecimalNumber(floatLiteral: self.tradeAmount)
        if number.stringValue.contains(".") {
            return String(format: "%.2f", number.floatValue)
        } else {
            return number.stringValue
        }
    }
    
    /// 订单编号
    var orderCode = ""

    class func transform(from orderInfo: OrderInfoModel) -> QOrderInfoModel {
        let info = QOrderInfoModel()
        info.orderCode = orderInfo.orderCode ?? ""
        info.freightAmount = orderInfo.freightAmount
        info.freightDiscountAmount = orderInfo.freightDiscountAmount
        info.integral = orderInfo.predictIntegral?.double() ?? 0
        info.productDiscountAmount = orderInfo.discountAmount
        info.totalAmount = orderInfo.totalAmount
        info.tradeAmount = orderInfo.tradeAmount
        info.tradeFreightAmount = orderInfo.tradeFreightAmount
        info.payRemainingTime = orderInfo.payRemainingTime
        info.orderType = orderInfo.orderType
        info.systemCancelDuration = orderInfo.systemCancelDuration
        return info
    }
    
    class func transformOffline(from orderInfo: OfflineOrderModel) -> QOrderInfoModel {
        let info = QOrderInfoModel()
        info.orderCode = orderInfo.orderCode
        info.integral = orderInfo.predictIntegral
        info.productDiscountAmount = orderInfo.preferentialAmount
        info.tradeAmount = orderInfo.depositAmount
        info.payRemainingTime = orderInfo.payRemainingTime
        info.orderType = OrderTypeEnum.init(rawValue: orderInfo.orderType.rawValue) ?? .PRE_SALE_SELF_PICKUP
        return info
    }
}


class OrderPrePayModel: HandyJSON {
    
    required init() {}
    
    var signStr = ""
    
    var package = ""
    var appid = ""
    var sign = ""
    var partnerid = ""
    var prepayid = ""
    var noncestr = ""
    var timestamp = ""
    ///不需要支付时返回false,需要时返回true
    var needPay: Bool = false
    // 1.16.0 新增字段 支付渠道编码 channelCode （支付宝官方渠道：C030；微信官方渠道：C031；银联支付宝在线支付渠道：C042；银联微信在线支付渠道：C043）
    var channelCode:PayType = .wechat
    // 银联相关
    var prePayData = ""
    // 易宝支付
    var miniProgramPath = ""
    var prePayTn = ""
}

class OrderPrePayInfoModel: HandyJSON {
    
    required init() {}
    ///不需要支付时返回false,需要时返回true
    var needPay: Bool = false
    var prePayData = ""
    // 1.16.0 新增字段 支付渠道编码 channelCode （支付宝官方渠道：C030；微信官方渠道：C031；银联支付宝在线支付渠道：C042；银联微信在线支付渠道：C043）
    var channelCode:PayType = .wechat
}
