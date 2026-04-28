//
//  MyOrderOfflineModel.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

/// BK,CF,BA,VC,CP,MM,VS
enum AfterOfflineSaleType:String, HandyJSONEnum {
    
    case REFUND
    
    case RETURN_GOODS
    
    case EXCHANGE
    
    case WITHDRAW
    
    case REFUND_INTERCEPT_GOODS
}

class MyAfterOrderOfflineModel: HandyJSON {
    
    ///    实际商品退款金额
    var actualProductRefundAmount: Double = 0.00
    ///    售后单号
    var afterSaleOrderCode = ""
    /// 售后类型,可用值:REFUND,RETURN_GOODS,EXCHANGE,WITHDRAW,REFUND_INTERCEPT_GOODS    string
    var afterSaleType:AfterOfflineSaleType?
    /// 售后类型标识    string
    var afterSaleTypeMark = ""
    /// 售后订单内商品列表    array    OfflineOrderGoodsInfoDTO
    var goodsList = [OfflineGoodsModel]()
    /// 订单内附加商品信息列表
    var additionalList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 订单内储值卡信息列表
    var askCardList: [OfflineCardModel] = [OfflineCardModel]()
    /// 订单内赠品信息列表
    var giftList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 售后成功(已退款)订单状态标识 - 固定为已退款    string
    var orderStatusSuccessMark = ""
    ///  售后成功(已退款)订单状态展示文案
    var orderStatusSuccessShowMark = ""

    required init() {}

}

enum MyOrderOfflineOrderType: String, HandyJSONEnum {
    /// 线上零售
    case ONLINE_RETAIL
    /// 门店轻餐饮
    case STORE_LIGHT_FOOD
    /// 门店即时交易
    case STORE_REAL_TIME_TRADING
    /// 虚拟商品交易
    case VIRTUAL_GOODS_TRADING
    /// 线上预售
    case ONLINE_PRE_SALES
    /// 补差价订单
    case PAY_DIFFERENCE
    /// 预售自提
    case PRE_SALE_SELF_PICKUP
    /// 无效
    case NONE
}

class MyOrderOfflineModel: HandyJSON {
    ///    取餐码（仅咖啡订单-待制作状态下展示）    string
    var coffeeFetchNumber = ""
    ///    一级类目列表    array
    var firstCategoryList = ""
    ///    订单编号弹窗展示文案    string
    var orderCodeShowMark = ""
    ///    订单编号
    var orderCode = ""
    ///    订单状态,可用值:WAIT_PAY,WAIT_DELIVER,PART_OF_DELIVER,WAIT_RECEIVING,TRADE_SUCCEED,TRADE_CANCELED,REFUNDING,GIFT_CARD_REFUNDING    string
    var orderStatus :OrderStatus = OrderStatus.NONE
    ///   订单状态标识
    var orderStatusMark = ""
    ///   订单类型标识
    var orderTypeMark = ""
    ///   订单内商品总数量    integer
    var productTotalNum:Int = 0
    ///   站点名称    string
    var stationName = ""
    ///   订单应付金额    number
    var tradeAmount:Double = 0.0
    /// 订单内商品列表
    var goodsList = [OfflineGoodsModel]()
    /// 订单创建时间
    var createTime = ""
    /// 待付款倒计时 毫秒
    var payRemainingTime:Int = 0
    /// 订单类型,可用
    var orderType = MyOrderOfflineOrderType.NONE
    /// 尾款支付提示文案
    var tailPaymentPayShowMark = ""
    /// 提货码
    var selfPickupFetchNumber = ""
    /// 订金应付金额
    var depositAmount:Double = 0.0
    /// 订金实付金额
    var depositRealAmount:Double = 0.0
    /// 提货开始时间
    var pickupStartTime = ""
    /// 提货结束时间
    var pickupEndTime = ""
    /// 提货码弹窗展示文案
    var selfPickupFetchNumberShowMark = ""
    var payTimeDisplayString = ""
    var paySeconds:Int = 0
    required init() {}
    
    func didFinishMapping() {
//        payRemainingTime = 1695215544
//        paySeconds = payRemainingTime/1000
//        self.setPayTimeDisplay()
//        payRemainingTime = 60000
//        payRemainingTime = abs(payRemainingTime)
        if payRemainingTime > 0 && orderStatus == .WAIT_PAY {
            paySeconds = payRemainingTime/1000
            self.setPayTimeDisplay()
        }
    }
    
    /// 待支付倒计时
    func setPayTimeDisplay() {
        if paySeconds == 0  ||  paySeconds < 0 {
            //倒计时结束 更新订单状态显示 订单取消
            if orderStatus == .WAIT_PAY {
                orderStatus = .TRADE_CANCELED
                orderStatusMark = "已取消"
            }
            return
        }
        var displayString = ""
        let day = ((paySeconds) / (24 * 3600))
        if day > 0 {
            displayString = day.string + "天"
        }
        let hour = ((paySeconds) % (24 * 3600) / 3600)
        if hour > 0 {
            displayString = displayString + hour.string + "小时"
        }
        let minute = ((paySeconds) % 3600 / 60)
        if minute > 0 {
            displayString = displayString + minute.string + "分"
        }
        let second = ((paySeconds) % 3600 % 60)
        if second > 0 {
            displayString = displayString + second.string + "秒"
        }
        payTimeDisplayString = "请于\(displayString)内支付订金"
    }
}
