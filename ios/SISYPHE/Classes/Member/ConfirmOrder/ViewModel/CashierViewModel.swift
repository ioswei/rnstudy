//
//  CashierViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

// import GrowingAutoTrackKit
import protocol HandyJSON.HandyJSONEnum
import class HandyJSON.JSONDeserializer
import protocol HandyJSON.HandyJSON
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import class RxSwift.PublishSubject
import protocol RxSwift.Disposable

import UIKit


/// 支付方式
enum PayType: String, HandyJSONEnum {
    case noChose
    case alipay = "C030"
    case wechat = "C031"
    // 银联
    case alipayBank = "C042"
    case wechatBank = "C043"
    // 易宝
    case alipayYiBao = "C050"
    case wechatYiBao = "C049"
    var showText: String {
        switch self {
        case .noChose:
            return ""
        case .alipay,.alipayBank,.alipayYiBao:
            return "支付宝支付"
        case .wechat,.wechatBank,.wechatYiBao:
            return "微信支付"
        }
    }

    var showImage: UIImage? {
        switch self {
        case .noChose:
            return nil
        case .alipay,.alipayBank,.alipayYiBao:
            return R.image.ic_pay_alipay()
        case .wechat,.wechatBank,.wechatYiBao:
            return R.image.ic_pay_wechat()
        }
    }
    
    // 新增支付code（1.16.0接入银联）
    var paymentMethodCode: String {
        switch self {
        case .noChose:
            return ""
        case .alipay,.alipayBank,.alipayYiBao:
            return "M005"
        case .wechat,.wechatBank,.wechatYiBao:
            return "M007"
        }
    }
}

class CashierViewModel: QViewModel {
    /// 订单信息
    var orderInfo: QOrderInfoModel
    /// 预支付信息
    var prePayInfo: OrderPrePayModel?
    /// 选择的支付方式
    var payType: PayType = .wechat
    /// 是否需要支付（0元订单使用）
    var needPay: Bool = true
    /// 可用的支付方式
    var payTypeArray: [PayType] = [.wechat, .alipay]
    
    /// 价格显示信息
    var attributedPrice: NSAttributedString {
        let priceString = orderInfo.tradeAmount.priceString
        let attributed = NSMutableAttributedString(string: "¥ \(priceString)")
        attributed.addAttribute(.font, value: UIFont.sMedium20, range: NSRange(location: 0, length: 1))
        attributed.addAttribute(.font, value: UIFont.sBold32, range: NSRange(location: 1, length: attributed.length - 2))
        return attributed
    }

    /// 订单支付剩余时间
    var countDownInterval: Int {
        return orderInfo.payRemainingTime / 1000
    }

    private var timerDisposable: Disposable?
    let countDownSubject = PublishSubject<(String, String, String)>()
    let expireSubject = PublishSubject<Bool>()

    /// 默认初始化方法
    /// - Parameters:
    ///   - orderInfo: 订单信息
    init(orderInfo: QOrderInfoModel) {
        self.orderInfo = orderInfo
        if orderInfo.tradeModel == "SECKILL" {
            self.payTypeArray = [.alipay, .wechat]
        } else {
            self.payTypeArray = [.wechat, .alipay]
        }
        needPay = orderInfo.tradeAmount > 0
        super.init()
        refreshTimer()
        Tracker.track(event: "CashierPageView", properties: ["OrderNo":orderInfo.orderCode,"TotalToPayAmt":orderInfo.tradeAmount,"PayMethod":(payType == .wechat || payType == .wechatBank || payType == .wechatYiBao) ? "微信支付" : "支付宝支付"])
    }

    var leftTimeStr = ""
    /// 刷新计时器
    func refreshTimer() {
        timerDisposable?.dispose()
        let timer = Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
        timerDisposable = timer.subscribe(onNext: { [weak self] passedSeconds in
            guard let self = self else { return }
            let leftInterval = self.countDownInterval - passedSeconds
            // 时
            var tempTime = leftInterval
            let hour = tempTime / 3600
            tempTime = tempTime % 3600
            // 分
            let minute = tempTime / 60
            tempTime = tempTime % 60
            // 秒
            let second = tempTime
            let leftHour = String(format: "%02d", hour)
            let leftMinutes = String(format: "%02d", minute)
            let leftSeconds = String(format: "%02d", second)
            self.leftTimeStr = "\(leftHour):\(leftMinutes):\(leftSeconds)"
            if leftInterval >= 0 {
                self.countDownSubject.onNext((leftHour, leftMinutes, leftSeconds))
            } else {
                self.timerDisposable?.dispose()
                self.expireSubject.onNext(true)
            }
        })
    }

    /// 获取订单详情
    func loadOrderDetailInfo(willPay: Bool = false) {
        let arr = ["OrderNo": orderInfo.orderCode,
                   "TotalToPayAmt": orderInfo.tradeAmount,
                   "PayMethod": (payType == .wechat || payType == .wechatBank || payType == .wechatYiBao) ? "微信支付" : "支付宝支付",
                   "LeftPayTime": leftTimeStr] as [String: Any]
        Tracker.track(event: "CashierPagePayButtonClick", properties: arr)        
        QNetworking.request(QOrderApi.orderPayDetail(params: ["orderCode": orderInfo.orderCode]).mapi) { model in
            if model.code == .netLost { QToast(message: "请求超时，请重新尝试") }
            if model.code == .success {
                if let detail = model.transform(type: MyOrderModel.self) {
                    self.orderInfo.orderExtInfoDTO = detail.orderExtInfoDTO
                    self.orderInfo.systemCancelDuration = detail.orderMainInfoDTO.systemCancelDuration
                    var tradeAmount = 0.00
                    if self.orderInfo.orderType == .PRE_SALE_SELF_PICKUP && detail.orderMainInfoDTO.tradeModel == "RETAIL" && detail.orderMainInfoDTO.preSaleType == "DEPOSIT" {
                        // 取订金应付
                        tradeAmount = detail.orderMainInfoDTO.depositTotalAmount
                    } else {
                        tradeAmount = detail.orderMainInfoDTO.tradeAmount
                    }
                    if tradeAmount != self.orderInfo.tradeAmount || !willPay {
                        // 获取订单详情价格与当前显示价格不一致 或 仅刷新当前价格
                        self.resultObject.onNext(.next(detail))
                    } else {
                        self.loadPrePayInfo()
                    }
                    return
                }
            } else {
                QToast(message: model.message ?? "请求超时，请重新尝试")
            }
        }
    }

    /// 获取预支付信息
    func loadPrePayInfo() {
        QNetworking.request(QOrderApi.orderPay(params: ["orderCodeList": [orderInfo.orderCode], "payMethodCode": payType.rawValue,"paymentMethodCode": payType.paymentMethodCode]).mapi) { model in
            if model.code == .netLost { return }
            if model.code == .success {
                if let payInfoModel = model.transform(type: OrderPrePayInfoModel.self) {
                    if payInfoModel.needPay {
                        if let payModel = JSONDeserializer<OrderPrePayModel>.deserializeFrom(json: payInfoModel.prePayData) {
                            payModel.needPay = payInfoModel.needPay
                            payModel.channelCode = payInfoModel.channelCode
                            payModel.prePayData = payInfoModel.prePayData
                            self.resultObject.onNext(.next(payModel))
                        }
                    } else {
                        let payModel = OrderPrePayModel()
                        payModel.needPay = payInfoModel.needPay
                        payModel.channelCode = payInfoModel.channelCode
                        payModel.prePayData = payInfoModel.prePayData
                        self.resultObject.onNext(.next(payModel))
                    }
                    return
                }
            }
            QToast(message: model.message ?? "获取支付信息失败，请重试！")
        }
    }

    /// 查询订单挽留文案
    func fetchFailedOrderInfo(resultBlock: ((FailedInfoItem?) -> Void)?) {
        let params = ["orderCode": orderInfo.orderCode, "type": "EXIT_CHECKSTAND", "showsLoading": true] as [String: Any]
        QNetworking.request(QOrderApi.failedPayInfo(parameters: params).mapi) { model in
            if model.code == .success {
                if let detail = model.transform(type: FailedInfoItem.self) {
                    resultBlock?(detail)
                } else {
                    resultBlock?(nil)
                }
            } else {
                resultBlock?(nil)
            }
        }
    }

    deinit {
        self.timerDisposable?.dispose()
    }
}
