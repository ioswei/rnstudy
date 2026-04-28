//
//  SIIntegralConfirmOrderViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Differentiator
import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import let SiSYPHEBase.QNotification
import SiSYPHEUIKit

import UIKit

public enum IntegralConfirmOrderSectionType: String {
    case address = "地址"
    case modeOfPayment = "支付方式"
    case goods = "积分商品"
    case info = "详情"
}

public enum IntegralConfirmOrdeRowType: String {
    case invoice = "发票"
    case remark = "备注"
    case integral = "消耗积分"
    case freight = "运费"
    case price = "应付金额"
}

class SIIntegralConfirmOrderViewModel: QViewModel {
    /// 外部需要调取确认订单页面使用，传入商品数组
    var inputList: [SIIntegralConfirmOrderInfoModel] = []

    /// 支付使用
    var cashierViewModel: CashierViewModel?
    
    /// 发票功能使用
    var invoiceViewModel = InvoiceOrderViewModel()
    
    /// 支付方式
    var payType: PayType = .wechat
    /// 地址
    lazy var addressRelay = BehaviorRelay<QAddressModel>(value: QAddressModel())
    /// 计价
    lazy var calculateResult = BehaviorRelay<SIIntegralConfirmOrderModel>(value: SIIntegralConfirmOrderModel())
    /// 发票
    lazy var invoiceRelay = BehaviorRelay<InvoiceModel>(value: InvoiceModel())
    /// 备注
    lazy var remarkRelay = BehaviorRelay<String>(value: "")
    /// 加载完成
    let loadCompleteSubject = PublishSubject<Any?>()
    /// 生成订单
    let createOrderCompleteSubject = PublishSubject<Bool>()
    /// 限购详情信息
    let limitedNoticeRelay = BehaviorRelay<String>(value: "")
    /// 限购
    let limitedRelay = BehaviorRelay<Bool>(value: false)
    
    private let uploadGroup = DispatchGroup()

    /// 界面显示使用
    var sectionModel: [SectionModel<IntegralConfirmOrderSectionType, Any>] {
        var array = [SectionModel<IntegralConfirmOrderSectionType, Any>]()
        // 地址
        array.append(SectionModel(model: IntegralConfirmOrderSectionType.address, items: [addressRelay.value]))
        // 支付方式
        if calculateResult.value.tradeAmount > 0 {
            array.append(SectionModel(model: IntegralConfirmOrderSectionType.modeOfPayment, items: [PayType.wechat, PayType.alipay]))
        } else {
            array.append(SectionModel(model: IntegralConfirmOrderSectionType.modeOfPayment, items: []))
        }
        // 商品
        array.append(SectionModel(model: IntegralConfirmOrderSectionType.goods, items: [calculateResult.value.integralProductInfos]))

        var infoArray: [IntegralConfirmOrdeRowType] = []
        // 发票
        if calculateResult.value.tradeAmount > 0 {
            infoArray.append(.invoice)
        }
        // 备注
        infoArray.append(contentsOf: [.remark, .integral, .freight, .price])
        array.append(SectionModel(model: IntegralConfirmOrderSectionType.info, items: infoArray))

        return array
    }

    func loadDefaultAddress() {
        QNetworking.request(UserApi.defaultAddress(params: ["showsLoading": true]).mapi) { response in
            if response.code == .success {
                let address = response.transform(type: QAddressModel.self)
                self.addressRelay.accept(address ?? QAddressModel())
            } else {
                self.addressRelay.accept(QAddressModel())
            }
        }
    }

    private func getOrderConsigneeInfoDic() -> [String: Any] {
        var orderConsigneeInfoDic: [String: Any] = [:]
        orderConsigneeInfoDic["addressDetail"] = addressRelay.value.address
        orderConsigneeInfoDic["cityCode"] = addressRelay.value.cityId
        orderConsigneeInfoDic["cityName"] = addressRelay.value.cityName
        orderConsigneeInfoDic["consignee"] = addressRelay.value.addressee
        orderConsigneeInfoDic["consigneePhone"] = addressRelay.value.telephone
        orderConsigneeInfoDic["consigneePhoneAreaCode"] = addressRelay.value.areaCode
        orderConsigneeInfoDic["districtCode"] = addressRelay.value.areaId
        orderConsigneeInfoDic["districtName"] = addressRelay.value.areaName
        orderConsigneeInfoDic["lat"] = addressRelay.value.lat
        orderConsigneeInfoDic["lng"] = addressRelay.value.lng
        orderConsigneeInfoDic["provinceCode"] = addressRelay.value.provinceId
        orderConsigneeInfoDic["provinceName"] = addressRelay.value.provinceName
        return orderConsigneeInfoDic
    }

    private func getInvoiceDic() -> [String: Any] {
        let invoiceModel = invoiceRelay.value
        var dic: [String: Any] = [:]
        dic["dutyParagraph"] = invoiceModel.buyerTaxpayerId
        dic["invoiceContent"] = "商品明细"
        dic["invoiceTitleName"] = invoiceModel.buyerName
        dic["invoiceTitleType"] = invoiceModel.buyerProperty == QInvoiceType.person ? "PERSONAL" : "ENTERPRISE"
        dic["orderCode"] = invoiceModel.orderCode ?? ""
        dic["userEmail"] = invoiceModel.buyerRecipientMail
        return dic
    }

    func getGoodsInfoDic(_ needRmove: Bool = false) -> [[String: Any]] {
        return inputList.map({ model -> [String: Any] in
            do {
                let encoder = JSONEncoder()
                let data = try encoder.encode(model)
                var dict = try JSONSerialization.jsonObject(with: data, options: .allowFragments) as? Dictionary<String, Any>
                if needRmove {
                    dict?.removeValue(forKey: "productImg")
                    dict?.removeValue(forKey: "needValue")
                    dict?.removeValue(forKey: "productName")
                }
                return dict ?? [String: Any]()
            } catch {
                return [String: Any]()
            }
        })
    }

    func preCaculateAmount() {
        fetchRegionLimited()
        var parameters: [String: Any] = [:]
        if addressRelay.value.addressId != 0 {
            parameters["orderConsigneeInfo"] = getOrderConsigneeInfoDic()
        }
        parameters["integralInfoList"] = getGoodsInfoDic(true)
        uploadGroup.enter()
        QNetworking.request(SIIntegralConfirmOrderApi.integralProductCalculator(params: parameters).mapi) { response in
            self.uploadGroup.leave()
            if let jsonDic = response.data as? [String: Any], response.code == .success, let model = SIConversionTool<SIIntegralConfirmOrderModel>().parseDic(jsonDic) {
                self.calculateResult.accept(model)
            } else {
                SIToast.makeToast(response.message ?? "订单金额计算错误", .failure)
            }
        }
        uploadGroup.notify(queue: .main) {
            self.loadCompleteSubject.onNext(nil)
        }
    }

    func createOrder() {
        if addressRelay.value.addressId == 0 {
            SIToast.makeToast("请选择收货地址", .failure)
            return
        }
        var parameters: [String: Any] = [:]
        parameters["memo"] = remarkRelay.value
        parameters["orderConsigneeInfo"] = getOrderConsigneeInfoDic()
        if invoiceRelay.value.buyerProperty != .none {
            parameters["orderInvoiceApplyDTO"] = getInvoiceDic()
        }
        parameters["integralInfoList"] = getGoodsInfoDic()
        QNetworking.request(SIIntegralConfirmOrderApi.integralCreateOrder(params: parameters).mapi) { response in
            if response.code == .success, let result = response.transform(type: QOrderInfoModel.self) {
                // 上传发票
                if self.invoiceRelay.value.buyerProperty != .none {
                    self.invoiceRelay.value.orderCode = result.orderCode
                    self.invoiceViewModel.addInvoiceBuyerInfo(model: self.invoiceRelay.value, type: .createOrderAddTicket)
                }
                self.pay(orderInfo: result)
            } else {
                self.createOrderCompleteSubject.onNext(false)
                SIToast.makeToast(response.message ?? "创建订单失败", .failure)
            }
        }
    }

    /// 获取下单区域限制信息
    func fetchRegionLimited() {
        uploadGroup.enter()
        let address = addressRelay.value
        if address.addressId == 0 {
            uploadGroup.leave()
            return
        }
        let parameters = ["provinceCode": address.provinceId ?? "",
                          "cityCode": address.cityId ?? "",
                          "districtCode": address.areaId ?? "",
                          "channel": "1"] // 1.app   2. 小程序
        QNetworking.request(QOrderApi.preConfirmNotice(parameters: parameters).mapi) { response in
            self.uploadGroup.leave()
            if response.code == .success {
                if let dictionary = response.data as? [String: Any] {
                    if let isExist = dictionary["isExist"] as? Bool {
                        self.limitedRelay.accept(isExist)
                        let content = dictionary["content"] as? String ?? ""
                        self.limitedNoticeRelay.accept(content)
                        return
                    }
                }
                self.limitedRelay.accept(false)
                self.limitedNoticeRelay.accept("")
            } else {
                self.limitedRelay.accept(false)
                self.limitedNoticeRelay.accept("")
                SIToast.makeToast(response.message ?? "获取下单区域限制信息失败", .failure)
            }
        }
    }
    
    /// 支付
    /// - Parameter orderInfo: 订单信息
    private func pay(orderInfo: QOrderInfoModel) {
        cashierViewModel = CashierViewModel(orderInfo: orderInfo)
        cashierViewModel?.payType = payType
        bindCashierViewModel()
        cashierViewModel?.loadPrePayInfo()
        QNotification.post(name: QNotificationKey.orderFresh.name, object: orderInfo.orderCode)
    }

    private func bindCashierViewModel() {
        cashierViewModel?.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(response):
                if let prePayModel = response as? OrderPrePayModel {
                    self.createOrderCompleteSubject.onNext(true)
                    self.resultObject.onNext(.next(prePayModel))
                } else {
                    self.createOrderCompleteSubject.onNext(false)
                }
            default:
                self.createOrderCompleteSubject.onNext(false)
            }
        }).disposed(by: rx.disposeBag)
    }
}
