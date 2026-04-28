//
//  QOrderAction.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
//售后订单状态
enum QAfterSalesState: Int, HandyJSONEnum {
    ///未知
    case unknown = 0
    ///待退款审核
    case pendingReviewRefund = 1
    ///待退货审核
    case pendingReviewReturn = 2
    ///待退货寄回
    case courierReturn = 3
    ///待退货确认
    case confirmReturn = 4
    ///退款中
    case refunding = 5
    ///售后成功
    case sucess = 6
    ///售后失败
    case failed = 7
    ///售后取消
    case cancel = 8
    ///待仓库收货状态
    case unreciveWarehouse = 12
    
    ///待换货审核;
    case replaceCheck = 15
    ///待换货寄回
    case replaceSend = 16
    ///待仓库发货
    case unsend = 17
    ///已部分发货
    case partSend = 18
    ///待用户收货
    case unrecive = 19
}

//订单服务器请求状态
enum QOrderState: Int, HandyJSONEnum {
    ///全部
    case all = -1
    ///待付款
    case unpay = 0
    ///待发货
    case unsend = 1
    ///待收货
    case unrecive = 2
    ///已完成
    case finished = 3
    ///已取消(分两种情况，一种是付款以后，一种是未付款)
    case cancel = 4
    ///退款失败
    case refundFailed = 5
    ///退换货
    case replace = 6
    ///
}

//订单服务器请求状态
enum QAfterOrderState: Int, HandyJSONEnum {
    case unknown = 0
    ///待处理
    case pending = 1
    ///售后中
    case afterStating = 2
    ///售后完成
    case sucess = 3

}

/// 订单服务器返回状态
enum QOrderReposeState: Int, HandyJSONEnum {
    /// 待付款
    case unpay = 1
    /// 待发货
    case unsend = 2
    /// 已部分发货
    case partSend = 3
    /// 待收货
    case unrecive = 4
    /// 已完成(交易成功)
    case success = 5
    /// 已取消(分两种情况，一种是付款以后，一种是未付款)
    case cancel = 6
    /// 退款中
    case refund = 7
    /// 其他
    case normal = 0
    
    var displayText: String {
        switch self {
        case .unpay:
            return "待付款"
        case .unsend:
            return "待发货"
        case .partSend:
            return "部分发货"
        case .unrecive:
            return "待收货"
        case .success:
            return "已完成"
        case .cancel:
            return "已取消"
        case .refund:
            return "退款中"
        case .normal:
            return ""
//        case .making:
//            return "待制作"
        }
    }

    var imValue: Int {
        switch self {
        case .partSend:
            return 2
        case .unrecive:
            return 3
        case .cancel:
            return 7
        case .refund:
            return 5
        default:
            return self.rawValue
        }
    }
}

/// 退换货状态
enum QAfterState: Int {
    /// 客服待受理
    case unaccept = 0
    /// 进行中-待用户寄回
    case replaceing = 1
    /// 已完成
    case replaceSuccess = 2
    /// 失败
    case faild = 3
    /// 用户取消
    case cancel = 4
    /// 待官方收货
    case unrecive = 5
    /// 退款失败
    case systemError = 6
}

/// 订单操作
enum QOrderActionType: Int {
    /// 查看订单
    case look = 101
    /// 取消订单
    case cancel
    /// 立即支付
    case pay
    /// 确认收货
    case recive
    /// 订单追踪
    case express
    /// 取消售后
    case aftercancel
    /// 邮寄确认
    case post
    /// 申请售后
    case request
    /// 重新
    case reset
    /// 查看售后详情
    case afterlook
    /// 查看换货详情
    case replacelook
    /// 寄回商品
    case returnedLogistics
    /// 售后物流信息
    case logistics
}

/// 订单操作
enum MyOrderActionType: Int {
    ///查看订单
    case look = 101
    ///立即支付
    case pay
    ///订单详情支付
    case detailPay
    ///删除订单
    case delete
    ///订单详情删除订单
    case detailDelete
    ///取消订单
    case cancel
    ///老订单添加开发票
    case oldAddTicket
    ///创建订单添加发票
    case createOrderAddTicket
    ///补开发票
    case addTicket
    ///修改发票
    case modifyTicket
    ///发票详情
    case detailTicket
    ///确认收货
    case comfirm
    ///延长收货
    case addTime
    ///售后记录
    case record
    ///申请售后
    case applyAfterSales
    ///售后中
    case inAfterSales
    ///售后成功
    case successAfterSales
    ///批量退款
    case batchRefund

    // 线下订单
    /// 订单编码
    case orderNo
    /// 电子小票
    case receipt
    /// 去绑卡
    case bind
    
    ///换开发票
    case replaceInvoice
}

/// 发票状态
enum AppInvoiceStatus: String, HandyJSONEnum {
    /// 未申请
    case not = "NOT_INVOICE"
    /// 已申请开票
    case apply = "APPLY_INVOICE"
    /// 开票中
    case processing = "PROCESSING_INVOICE"
    /// 已开票
    case processed = "PROCESSED_INVOICE"
    /// 不可开票
    case no_opne = "NO_OPEN_INVOICE"
    /// 已取消
    case cancel = "CANCEL_INVOICE"
    /// 金额为0不可开票
    case zero = "ZERO_AMOUNT_NO_OPEN_INVOICE"
}

enum OrderInvoiceStatus: String, HandyJSONEnum {
    /// 正常
    case normal = "NORMAL"
    /// 已申请开票
    case open = "STAY_OPEN"
    /// 红冲
    case red = "RED_INVOICE"
    /// 取消
    case cancel = "CANCEL"
}

struct MyActionModel {
    /// 订单号
    var orderNo = ""
    var createTime = ""
    /// 操作类型
    var orderActionType: MyOrderActionType = .look
    /// 可申请售后的商品
    var afterSalesgoods = [MyOrderGoodsModel]()
}

enum MyOrderType: String, HandyJSONEnum {
    /// 正常
    case order = "order"
    /// 售后
    case afterOrder = "afterOrder"
}
