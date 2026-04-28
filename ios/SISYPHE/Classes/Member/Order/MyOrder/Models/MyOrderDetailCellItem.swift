//
//  OrderDetailCellItem.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

//section 组
enum DetailCellIdentify {
    case topState //已完成状态
    case logistics //物流状态
    case address
    case package //全部包裹
//    case unPackage //未发货包裹
//    case unCancelPackage //未发货已取消包裹
    case ticket //发票状态
    case time //下单时间&&订单编号
    case payInfo //支付相关信息
    case score //积分相关信息
    case payTime //支付时间
    case orderNote //订单备注信息
    case redemption // 换货商品
    
    /// 线下订单状态
    case making // 制作中
    case addition // 附加商品
    case gift // 赠品
    case card // 储值卡
    case payList // 支付列表
    
    /// 线下订单逆向
    case refund // 退款
    case refundTime // 售后时间
    case orderTitle // 订单标题
    case orderTime // 订单下单时间
    
    /// 店铺预定订单
    case storeInfo  // 店铺相关信息
    case orderStatus // 订单状态
    case storePayInfo // 预定支付信息
    case depositPay // 定金需支付
    
    /// 积分订单状态
    case integralActualReturn //积分实际退回section
    
    
}
//row 行
enum SubDetailCellIdentify: Int {
    case orderNo = 0 //订单编号
    case orderTime //下单时间
    case payTime //支付时间
    case payType //支付方式
    case goodsPrice //商品原价 // 应付金额
    case express //运费
    case discountPrice //优惠金额
    case needPay //需支付(只在待付款出现)
    case tradeAccount //实际支付
    case subScore //积分
    case couponsiscountPrice //券优惠金额
    
    case expressDiscountPrice //邮费优惠金额
    
    // 线下订单新增
    case card // 储值卡
    case cutPrice // 抹零
    
    // 线下订单逆向
    case refundType // 退款类型
    case refundOrderNo // 售后单号
    
    // 店铺预定订单
    case deliveryWay  // 提货方式
    case deliveryStore  // 提货门店
    case openTime // 营业时间
    case phone  // 联系方式
    case prePayDelivery // 预付款信息和提货时间
    case preDeliveryTime // 预计提货时间
    case deliveryTime // 提货时间
    
    case preMoney // 定金
    case leftMoney // 尾款
    case payPrice // 支付价格
    case moneyNeedPay //定金须支付
    case orderNoCode //订单编号，可以点击
    
    /// 积分订单状态
    case integralReturn //实际退回积分
    case integralReturnPrice //实际退款金额
    case integralExpire //积分到期时间
    case integralConsumePoints //消耗积分
    case integralActualPayment //实际支付
    case integralOpen //展开收起
    case integralExpress //积分运费
    
    func getTitleString() -> String {
        var title = ""
        switch self {
        case .orderNo,.orderNoCode:
            title = "订单编号"
        case .orderTime:
            title = "下单时间"
        case .payType:
            title = "支付方式"
        case .goodsPrice:
            title = "应付金额"
        case .discountPrice:
            title = "优惠金额"
        case .tradeAccount:
            title = "实收金额"
        case .subScore:
            title = "积分"
        case .couponsiscountPrice:
            title = "优惠券"
        case .cutPrice:
            title = "抹零"
        case .card:
            title = "卡类型"
        case .payTime:
            title = "支付时间"
        case .deliveryWay:
            title = "提货方式："
        case .deliveryStore:
            title = "提货门店："
        case .openTime:
            title = "营业时间："
        case .phone:
            title = "联系电话："
        case .prePayDelivery:
            title = "支付尾款并提货时间："
        case .preDeliveryTime:
            title = "可提货时间："
        case .deliveryTime:
            title = "提货时间："
        case .preMoney:
            title = "订金"
        case .leftMoney:
            title = "尾款"
        case .integralConsumePoints:
            title = "消耗积分"
        case .integralActualPayment:
            title = "实际支付"
        case .integralReturn:
            title = "实际退回积分"
        case .integralReturnPrice:
            title = "实际退款金额"
        case .integralExpire:
            title = "积分到期时间"
        case .integralExpress:
            title = "运费"
        default:
            title = ""
        }
        return title
    }
}

enum OrderPageEnum: Int {
    case detail = 0 //订单详情页面
    case afterGoods = 1 //选择售后商品页面
}

class MyOrderDetailCellItem: NSObject {
    var orderType:OrderTypeEnum = .ONLINE_RETAIL
    var identifyType: DetailCellIdentify = .topState
    var datas = [Any]()
    var indexPackage = 0 //当为包裹时才有值,title包裹(indexPackage)
}

class SubMyOrderDetailCellItem: NSObject {
    var subIdentifyType: SubDetailCellIdentify = .orderNo
    var isLast = false //是否组的最后一个
    var isFirst = false //是否组的第一个
    var isLine = false //独立一行
    var title: String = ""
    var content: String = ""
}
