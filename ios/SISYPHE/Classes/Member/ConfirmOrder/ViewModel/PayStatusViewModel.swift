//
//  PayStatusViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import UIKit
import UPPayment

enum PayResult {
    case success
    case failure
    case cancel
}

class PayStatusViewModel: QViewModel {
    
    /// 订单信息
    var infoModel: QOrderInfoModel!
    /// 支付类型
    var payType = PayType.wechat
    
    var prePayModel: OrderPrePayModel?
    
    /// 支付使用
    var cashierViewModel:CashierViewModel?
    
    var hasPay = false
    
    /// 支付订单
    func payOrder() {
        QNetworking.request(QOrderApi.orderPay(params: ["orderCodeList": [self.infoModel.orderCode],
                                                        "payMethodCode": self.payType.rawValue,
                                                        "paymentMethodCode": payType.paymentMethodCode]).mapi) { (model) in
            if model.code == .success {
                if let payInfoModel = model.transform(type: OrderPrePayInfoModel.self) {
                    if payInfoModel.needPay {
                        if let payModel = JSONDeserializer<OrderPrePayModel>.deserializeFrom(json: payInfoModel.prePayData) {
                            payModel.needPay = payInfoModel.needPay
                            payModel.channelCode = payInfoModel.channelCode
                            payModel.prePayData = payInfoModel.prePayData
                            self.prePayModel = payModel
                            self.resultObject.onNext(.refresh(payModel))
                            self.callPayApp()
                        }
                    } else {
                        let payModel = OrderPrePayModel()
                        payModel.needPay = payInfoModel.needPay
                        payModel.channelCode = payInfoModel.channelCode
                        payModel.prePayData = payInfoModel.prePayData
                        self.prePayModel = payModel
                        self.resultObject.onNext(.refresh(payModel))
                    }
                    return
                }
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
                self.resultObject.onNext(.toast(model.message ?? ""))
            }
            
        }
    }
    
    /// 拉起微信支付或者支付宝支付
    func callPayApp() {
        guard let payModel = self.prePayModel else { return }
        self.hasPay = true
        if payModel.channelCode == .wechatBank {
            bankPaySDK(withPayChannel: CHANNEL_WEIXIN, payData: payModel.prePayData)
            return
        } else if payModel.channelCode == .alipayBank {
            bankPaySDK(withPayChannel: CHANNEL_ALIMINIPAY, payData: payModel.prePayData)
            return
        } else if payModel.channelCode == .wechatYiBao {
//            debugPrint("prePayData:\(payModel.prePayData)")
            ///易宝 - 微信
            if let prePayData = JSONDeserializer<SIYiBaoModel>.deserializeFrom(json: payModel.prePayData) {
                QWeixin.share.jumpToMiniProgram(prePayData.miniProgramOrgId, path: prePayData.prePayTn) { (result, message) in
                    self.resultObject.onNext(.next(result))
                }
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
            }
            return
        } else if payModel.channelCode == .alipayYiBao {
            ///替换为易宝 - 支付宝
            if let url = URL(string: payModel.prePayTn) {
                UIApplication.shared.open(url)
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
            }
            return
        }
        
        if self.payType == .wechat {
            if let params = payModel.toJSON() {
                QWeixin.share.exp_pay(params:params)  { (result, message) in
                    self.resultObject.onNext(.next(result))
                }
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
            }
        } else if self.payType == .alipay {
            if payModel.signStr.count > 0 {
                self.hasPay = true
                QAlipay.share.exp_pay(info: payModel.signStr) { (result, message) in
                    self.resultObject.onNext(.next(result))
                }
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
            }
        }
    }
    
    /// 刷新订单支付状态
    func refreshOrderStatus(with payAction: Bool = false) {
        QNetworking.request(QOrderApi.orderDetail(params: ["orderCode": self.infoModel.orderCode]).mapi) { (model) in
            if model.code == .success {
                if let detail = model.transform(type: MyOrderModel.self) {
                    self.resultObject.onNext(.next((detail, payAction)))
                    return
                }
            }
        }
    }
    
    /// 银联SDK
    func bankPaySDK(withPayChannel: String, payData: String) {
        UMSPPPayUnifyPayPlugin.pay(withPayChannel:withPayChannel , payData: payData) { resultCode, resultInfo in
            if resultCode == "0000" {
                self.resultObject.onNext(.next(PayResult.success))
            } else {
                self.resultObject.onNext(.next(PayResult.failure))
            }
        }
    }
}
