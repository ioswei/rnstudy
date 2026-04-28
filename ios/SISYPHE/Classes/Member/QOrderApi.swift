//
//  QOrderApi.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/3.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum QOrderApi: SNetworkingProtocol {
    case addressAll
    case addressList(parameters: [String: Any])
    case addressSave(params: [String: Any])
    case addressUpdate(params: [String: Any])
    case addressDelete(params: [String: Any])
    case orderClientDelete(params: [String: Any])//我的订单->订单删除
    case orderConfirm(params: [String: Any])//我的订单->订单确认
    case orderPay(params: [String: Any])
    case orderList(params: [String: Any], verification: String)
    case orderExtendReceiptTime(params: [String: Any])//我的订单->延长收货
    case orderCancelReason(params: [String: Any])
    case queryAppOrderCancelApply(params: [String: Any])
    case orderDetail(params: [String: Any])
    case orderPayDetail(params: [String: Any]) // 1.13.2 调整信息接口
    case orderShipment(params: [String: Any]) //查询售后单出货信息
    case expressList                                                //物流公司列表
    case afterApplyRefundRequest(params: [String: Any])              //发起退款
    case afterApplyReturnGoodsRequest(params: [String: Any])         //发起退货
    case afterApplyReplaceRequest(params: [String: Any])             //发起换货
    case afterCancel(params: [String: Any])                          //售后取消
    case afterConfirm(params: [String: Any])                         //确认收货
    case afterList(params: [String: Any])                            //售后列表
    case unDeliverApplyRefund(params: [String: Any])                  //未发货申请退款

    case afterDetail(params: [String: Any])                          //售后详情
    case afterGoodsList(params: [String: Any])                       //售后商品
    case afterRefundtype(params: [String: Any])                      //取消售后原因列表
    case afterPost(params: [String: Any])                            //退货物流确认
    case offlineOrderDetail(params: [String: Any]) //线下订单详情
    //线下订单
    case orderOfflineList(params: [String: Any])
    //线下订单售后列表
    case orderOfflineAfterList(params: [String: Any])
    //线下订单售后详情
    case offlineAfterDetail(params: [String: Any])
    
    //（App）新增购方信息 （发票中台）
    case addInvoiceBuyerInfo(params: [String: Any])
    // 获取当前用户发票信息
    case getCurrentUserInvoiceInfo(params: [String: Any])
    // 获取购方信息 (不存在返回data=Null)
    case getInvoiceBuyerInfoByOrderCode(params: [String: Any])
    // 获取订单发票详情
    case getOrderInvoiceDetail(params: [String: Any])
    // 发票重新推送到邮箱
    case emailResend(params: [String: Any])
    // 保存或者更新用户发票信息
    case saveOrUpdateUserInvoiceInfo(params: [String: Any])
    /// 取消开票
    case invoiceCancel(params: [String: Any])
    /// 换开开票
    case invoiceReplace(params: [String: Any])

    /// 发票服务订单列表
    case invoiceOrderList
    /// 购物车确认订单预算价
    case cartPreCalculate(parameters: [String: Any])
    /// 立即购买确认订单预算价
    case buyPreCalculate(parameters: [String: Any])
    /// 少儿馆购买确认订单预算价
    case childPreCalculate(parameters: [String: Any])
    /// 新人专区计价
    case newUserPreCalculate(parameters: [String: Any])
    /// 购物车创建订单
    case cartCreateOrder(parameters: [String: Any])
    /// 立即购买创建订单
    case buyCreateOrder(parameters: [String: Any])
    /// 新人专区创建订单
    case newUserCreateOrder(parameters: [String: Any])
    /// 售后反计价
    case afterSaleReversedCalculatePrice(parameters: [String: Any])
    /// 商品兑换确认订单预算价
    case exchangePreCalculate(parameters: [String: Any])
    /// 下单区域限制
    case preConfirmNotice(parameters: [String: Any])
    /// 查询商品是否被管控
    case queryControlsGoods(parameters: [String: Any])
    /// 查询超限购数量的商品
    case queryPurchasingAmountGoods(parameters: [String: Any])
    /// 是否可以领取登录礼包
    case loginActivityInfo
    /// 领取登录礼包
    case receiveLoginActivity
    /// 少儿馆-阅读计划-创建订单
    case childCalculatorCreateOrder(parameters: [String: Any])
    /// 商品兑换
    case exchangeCreateOrder(parameters: [String: Any])
    /// 查询订单挽留文案
    case failedPayInfo(parameters: [String: Any])
    /// [App] 拉取全部的收货地址-针对于修改地址
    case orderChangeAddress(parameters: [String: Any])
    /// 预先检查运费是否上浮
    case precheckUpdateAddress(parameters: [String: Any])
    /// 修改地址
    case changeOrderAddress(parameters: [String: Any])
    
    /// 获取站点的信息 - 镜像店使用 判断闭店状态
    case fentchMirrorStore(parameters: [String: Any])
    
    /// 获取站点的信息 - 不管门店状态
    case fentchMirrorStoreNoStaute(parameters: [String: Any])
    
    /// 门店预售预定成功页
    case storePresale(parameters: [String: Any])
    
    /// 发票模糊搜索
    case invoiceSearch(parameters: [String: Any])
        
    var method: Moya.Method {
        switch self {
        case .orderDetail,
             .queryAppOrderCancelApply,
             .expressList,
             .afterDetail,
             .orderShipment,
             .afterGoodsList,
             .addressList,
             .addressAll,
             .getCurrentUserInvoiceInfo,
             .getInvoiceBuyerInfoByOrderCode,
             .emailResend,
             .getOrderInvoiceDetail,
             .afterRefundtype,
             .orderOfflineList,
             .offlineOrderDetail,
             .orderOfflineAfterList,
             .offlineAfterDetail,
             .orderPayDetail,
             .fentchMirrorStore,
             .fentchMirrorStoreNoStaute,
             .storePresale,
             .invoiceSearch:
            return .get
        default:
            return .post
        }
    }
    
    /// 域名选择，当多域名时使用
    var domainType: DomainType {
        switch self {
        case .addressAll:
            return .fts
        default:
            return .main
        }
    }
    
    var path: String {
        switch self {
        case .addressAll:
//            return "app-application-common-api-v2/anonymous/common/region/list/all"
            return "app/uploadOriginal/custom/app-region.json"
        case .addressList:
            return "app-application-common-api-v2/address/list/all"
        case .addressSave:
            return "app-application-common-api-v2/address/save"
        case .addressUpdate:
            return "app-application-common-api-v2/address/update"
        case .addressDelete:
            return "app-application-common-api-v2/address/remove"
        case .orderExtendReceiptTime:
            return "app-application-mall-api-v2/order/extend-receipt-time"
        case .orderClientDelete:
            return "app-application-cart-api/order/client-delete"
        case .orderPay:
            return "app-application-cart-api/order/pay"
        case .orderList:
            return "app-application-mall-api-v2/order/query/order-page"
        case .orderShipment:
            return "app-application-mall-api-v2/after-sales/query/v2/shipment"
        case .orderConfirm:
            return "app-application-mall-api-v2/order/confirm-receipt"
        case .orderCancelReason:
            return "app-application-cart-api/order/cancel-order"
        case .queryAppOrderCancelApply:
            return "app-application-mall-api-v2/order/query/order-cancel-apply"
        case .orderDetail:
            return "app-application-mall-api-v2/order/query/v2/order-detail"
        case .expressList:
            return "app-application-common-api-v2/anonymous/common/logistics/v2/query-company"
        case .afterList:
            return "app-application-mall-api-v2/after-sales/query/v2/after-sales-page"
        case .unDeliverApplyRefund:
            return "app-application-mall-api-v2/after-sales/v2/undeliver-apply-refund"
        case .afterCancel:
            return "app-application-mall-api-v2/after-sales/cancel-after-sales"
        case .afterConfirm:
            return "app-application-mall-api-v2/after-sales/v2/confirm-receipt"
        case .afterDetail:
            return "app-application-mall-api-v2/after-sales/query/v2/after-sale-detail"
        case .afterGoodsList:
            return "app-application-mall-api-v2/after-sales/query/v2/after-sales-goods"
        case .afterPost:
            return "app-application-mall-api-v2/after-sales/send-back-goods"
        case .afterApplyRefundRequest:
            return "app-application-mall-api-v2/after-sales/v2/apply-refund"
        case .afterApplyReplaceRequest:
            return "app-application-mall-api-v2/after-sales/apply-exchange"
        case .afterApplyReturnGoodsRequest:
            return "app-application-mall-api-v2/after-sales/v2/apply-return-goods"
        case .afterRefundtype:
            return "app-application-mall-api-v2/after-sales/query/refund-type"
        case .invoiceOrderList:
            return "app-application-mall-api-v2/order/invoice/invoice-order-list"
        case .addInvoiceBuyerInfo:
            return "app-application-mall-api-v2/order/invoice/add-invoice-buyer"
        case .getCurrentUserInvoiceInfo:
            return "app-application-mall-api-v2/order/invoice/query-user-invoice-info"
        case .getInvoiceBuyerInfoByOrderCode:
            return "app-application-mall-api-v2/order/invoice/query-invoice-buyer-info"
        case .getOrderInvoiceDetail:
            return "app-application-mall-api-v2/order/invoice/order-invoice-detail"
        case .emailResend:
            return "app-application-mall-api-v2/order/invoice/resend-email"
        case .saveOrUpdateUserInvoiceInfo:
            return "app-application-mall-api-v2/order/invoice/save-user-invoice-info"
        case .cartPreCalculate:
            return "app-application-cart-api/calculator/cart-price"
        case .buyPreCalculate:
            return "app-application-cart-api/calculator/buy-now-price"
        case .childPreCalculate:
            return "app-application-mall-api-v2/child/reading/calculator/price"
        case .newUserPreCalculate:
            return "app-application-cart-api/calculator/new-user-zone-buy-now-price"
        case .cartCreateOrder:
            return "app-application-cart-api/order/cart-create-order"
        case .buyCreateOrder:
            return "app-application-cart-api/order/buy-now-create-order"
        case .newUserCreateOrder:
            return "app-application-cart-api/order/new-user-zone-buy-now-create-order"
        case .afterSaleReversedCalculatePrice:
            return "app-application-mall-api-v2/calculator/v2/after-sales-price"
        case .exchangePreCalculate:
            return "app-application-cart-api/calculator/v2/exchange"
        case .preConfirmNotice:
            return "app-application-mall-api-v2/order/query/area-limit-notice"
        case .loginActivityInfo:
            return "app-application-mall-api-v2/anonymous/coupon/get-first-login-activity-info"
        case .receiveLoginActivity:
            return "app-application-mall-api-v2/coupon/receive-first-login-activity"
        case .queryControlsGoods:
            return "app-application-mall-api-v2/anonymous/goods/check-center-control-status-goods"
        case .queryPurchasingAmountGoods:
            return "app-application-cart-api/calculator/purchase-inspect"
        case .childCalculatorCreateOrder:
            return "app-application-mall-api-v2/child/reading/order/createOrder"
        case .exchangeCreateOrder:
            return "app-application-cart-api/order/exchange-create-order"
        case .orderOfflineList:
            return "app-application-mall-api-v2/offline/order/page-list"
        case .offlineOrderDetail:
            return "app-application-mall-api-v2/offline/order/detail"
        case .orderOfflineAfterList:
            return "app-application-mall-api-v2/offline/order/after-sale/page-list"
        case .offlineAfterDetail:
            return "app-application-mall-api-v2/offline/order/after-sale/detail"
        case .failedPayInfo:
            return "app-application-cart-api/order/query/order-retain-copywriting"
        case .orderChangeAddress:
            return "app-application-common-api-v2//address/shipping/all"
        case .precheckUpdateAddress:
            return "app-application-mall-api-v2/order/pre-check-update-order-address"
        case .changeOrderAddress:
            return "app-application-mall-api-v2/order/update-order-address"
        case .orderPayDetail:
            return "app-application-mall-api-v2/order/query/order-detail-for-pay"
        case .fentchMirrorStore:
            return "app-application-content-api-v2/anonymous/mirror/station/query/queryStationByCode"
        case .fentchMirrorStoreNoStaute:
            return "app-application-content-api-v2/anonymous/mirror/station/query/queryAllStationByCode"
        case .storePresale:
            return "app-application-cart-api/order/query/storePresale/result"
        case .invoiceCancel:
            return "app-application-mall-api-v2/invoice/cancel"
        case .invoiceSearch:
            return "app-application-mall-api-v2/invoice/list-company"
        case .invoiceReplace:
            return "app-application-mall-api-v2/invoice/replace"
        }
    }

    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .orderList(_, let verification):
            return VerificationRule(custom: verification)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
    
    var task: Task {
        switch self {
        case .orderExtendReceiptTime(let parameters),
             .orderClientDelete(let parameters),
             .orderPay(let parameters),
             .orderList(let parameters, _),
             .orderCancelReason(let parameters),
             .addressSave(let parameters),
             .addressUpdate(let parameters),
             .afterList(let parameters),
             .unDeliverApplyRefund(let parameters),
             .afterPost(let parameters),
             .afterApplyRefundRequest(let parameters),
             .afterApplyReplaceRequest(let parameters),
             .orderConfirm(let parameters),
             .afterApplyReturnGoodsRequest(let parameters),
             .addInvoiceBuyerInfo(let parameters),
             .saveOrUpdateUserInvoiceInfo(let parameters),
             .cartPreCalculate(let parameters),
             .buyPreCalculate(let parameters),
             .childPreCalculate(let parameters),
             .newUserPreCalculate(let parameters),
             .cartCreateOrder(let parameters),
             .afterConfirm(let parameters),
             .buyCreateOrder(let parameters),
             .newUserCreateOrder(let parameters),
             .afterSaleReversedCalculatePrice(parameters: let parameters),
             .exchangePreCalculate(let parameters),
             .queryControlsGoods(parameters: let parameters),
             .queryPurchasingAmountGoods(parameters: let parameters),
             .childCalculatorCreateOrder(parameters: let parameters),
             .failedPayInfo(parameters: let parameters),
             .orderChangeAddress(parameters: let parameters),
             .changeOrderAddress(parameters: let parameters),
             .precheckUpdateAddress(parameters: let parameters),
             .invoiceCancel(let parameters),
             .exchangeCreateOrder(parameters: let parameters),
             .invoiceReplace(let parameters):
            return .requestData(parameters.jsonData()!)
        case .orderDetail(let parameters),
             .queryAppOrderCancelApply(let parameters),
             .emailResend(let parameters),
             .getOrderInvoiceDetail(let parameters),
             .afterCancel(let parameters),
             .afterDetail(let parameters),
             .addressDelete(let parameters),
             .afterGoodsList(let parameters),
             .getInvoiceBuyerInfoByOrderCode(let parameters),
             .afterRefundtype(let parameters),
             .orderShipment(let parameters),
             .preConfirmNotice(let parameters),
             .orderOfflineList(let parameters),
             .offlineOrderDetail(let parameters),
             .orderOfflineAfterList(let parameters),
             .offlineAfterDetail(let parameters),
             .getCurrentUserInvoiceInfo(let parameters),
             .orderPayDetail(let parameters),
             .fentchMirrorStore(let parameters),
             .fentchMirrorStoreNoStaute(let parameters),
             .storePresale(let parameters),
             .invoiceSearch(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        default:
            return .requestPlain
        }
    }

    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    var showLoading: Bool {
        switch self {
        case .addressAll,
             .afterRefundtype,
             .orderCancelReason,
             .addInvoiceBuyerInfo,
             .saveOrUpdateUserInvoiceInfo,
             .getInvoiceBuyerInfoByOrderCode,
             .getCurrentUserInvoiceInfo,
             .loginActivityInfo,
             .receiveLoginActivity,
             .afterDetail,
             .preConfirmNotice,
             .orderList,
             .afterList,
             .orderOfflineList,
             .orderOfflineAfterList,
             .invoiceSearch:
            return false
        case .failedPayInfo(let parameters),
                .addressList(let parameters),
                .queryControlsGoods(let parameters):
            if let showsLoading = parameters["showsLoading"] as? Bool {
                return showsLoading
            }
            return false
        default:
            return true
        }
    }
    
    var cachedPath: String {
        switch self {
        case .orderList, .orderOfflineList, .addressAll:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case .orderList(let parameters, _), .orderOfflineList(let parameters):
            return parameters
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .orderList, .orderOfflineList:
            // 线上订单列表&线下订单列表 缓存3秒
            return 3
        case .addressAll:
            // 地区选择数据 1d
            return 60 * 60 * 24
        default:
            return 0
        }
    }
}
