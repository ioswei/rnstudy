//
//  ConfirmOrderViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/22.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes
import Differentiator


import Foundation
import RxCocoa


/// 确认订单页来源
enum ConfirmOrderSource {
    /// 购物车
    case cart
    /// 立即购买
    case buy
    /// 少儿馆购买
    case child
    /// 兑换（兑换券兑换商品）
    case exchange
    /// 常规
    case nomal
}

class ConfirmOrderViewModel: QViewModel {
    var isNewUser: Bool = false

    /// 界面显示使用
    var sectionModel: [SectionModel<ConfirmOrderSectionType, Any>] {
        var array = [SectionModel<ConfirmOrderSectionType, Any>]()
        // 地址
        array.append(SectionModel(model: ConfirmOrderSectionType.address, items: [addressRelay.value]))
        // 支付方式
        if (calculateResult.value.tradeAmount.double() ?? 0.0) > 0 {
            array.append(SectionModel(model: ConfirmOrderSectionType.modeOfPayment, items: [PayType.wechat, PayType.alipay]))
        }
        // 商品
        array.append(SectionModel(model: ConfirmOrderSectionType.goods, items: [calculateResult.value.normalGoodsList + calculateResult.value.redeemGoodsList]))
        // 赠品
        if calculateResult.value.giftGoodsList.count > 0 || calculateResult.value.singleReachGiftProductList.count > 0 {
            array.append(SectionModel(model: ConfirmOrderSectionType.gifts, items: [calculateResult.value.giftGoodsList + calculateResult.value.singleReachGiftProductList]))
        }
        // 换购
        if let redemption = calculateResult.value.replacementGoods {
            if redemption.count > 0 {
                array.append(SectionModel(model: ConfirmOrderSectionType.redemption, items: [redemption]))
            }
        }

        // 价格区域
        let isDiscountAmount = (calculateResult.value.activityTotalDiscountAmount.double() ?? 0) > 0 ? true : false
//        let isCoupons = calculateResult.value.couponDetail.count > 0 ? true : false
        let isFreightCoupons = calculateResult.value.freightDiscountDetailList.count > 0 ? true : false

        var priceArray: [ConfirmOrderPriceModel] = [ConfirmOrderPriceModel]()

        priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.discountDetails))
        priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.totalAmount))

        if (calculateResult.value.comboTotalDiscountAmount.double() ?? 0) > 0 { // 组合优惠
            priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.group))
        }

        if isDiscountAmount { // 优惠金额
            priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.productDiscountAmount))
        }

//        if isCoupons { // 优惠券
//            priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.couponUse))
//        }
        // 运费
        priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.tradeFreightAmount))

        if isFreightCoupons { // 运费优惠
            priceArray.append(ConfirmOrderPriceModel(type: ConfirmOrderPriceType.tradeFreightDiscountAmount))
        }

        // 合计
        let tradeAmountModel = ConfirmOrderPriceModel(type: ConfirmOrderPriceType.tradeAmount)
        if calculateResult.value.integral > 0 {
            tradeAmountModel.isShowIntegral = true
        }
        priceArray.append(tradeAmountModel)

        array.append(SectionModel(model: ConfirmOrderSectionType.price, items: priceArray))

        // 发票
        if Float(calculateResult.value.tradeAmount) ?? 0.0 > 0 {
            array.append(SectionModel(model: ConfirmOrderSectionType.invoice, items: [invoiceRelay.value]))
        }
        // 备注
        array.append(SectionModel(model: ConfirmOrderSectionType.remark, items: [remarkRelay.value]))

        return array
    }

    /// ===============以下需要外部传入的数据来源===============
    /// 支付方式
    var payType: PayType = .wechat
    /// 来源
    var source = ConfirmOrderSource.cart
    /// 外部需要传入的付款商品信息
    var calculatorInput = ConfirmOrderInput()

    /// ==============================
    /// 发票功能使用
    var invoiceViewModel = InvoiceOrderViewModel()
    /// 支付使用
    var cashierViewModel: CashierViewModel?

    /// ==============================
    /// 限购
    lazy var limitedRelay = BehaviorRelay<Bool>(value: false)
    /// 限购详情信息
    lazy var limitedNoticeRelay = BehaviorRelay<String>(value: "")
    /// 地址
    lazy var addressRelay = BehaviorRelay<QAddressModel>(value: QAddressModel())
    /// 发票
    lazy var invoiceRelay = BehaviorRelay<InvoiceModel>(value: InvoiceModel())
    /// 备注
    lazy var remarkRelay = BehaviorRelay<String>(value: "")
    /// 计价
    lazy var calculateResult = BehaviorRelay<ConfirmOrderCalculateResult>(value: ConfirmOrderCalculateResult())

    lazy var calculateErrorObject = PublishSubject<Any?>()

    /// 是否为第一次计价
    var isFirstPreCalculate = true

    let uploadGroup = DispatchGroup()

    override init() {
        super.init()
    }

    func loadDefaultAddress() {
        QNetworking.request(UserApi.defaultAddress(params: ["showsLoading": true]).mapi) { response in
            var address: QAddressModel?
            if response.code == .success {
                address = response.transform(type: QAddressModel.self)
            }
            self.addressRelay.accept(address ?? QAddressModel())
        }
    }
    
    func preCouponsCaculateAmount(selectedCoupons: [ProductCouponActivityModel], isRequest: Bool = true) {
        if source == .exchange {
            if selectedCoupons.count > 0 {
                // 兑换券不能叠加券使用
                let couponModel = ProductActivityModel()
                couponModel.activityCode = selectedCoupons[0].activityCode
                couponModel.couponInfoCode = selectedCoupons[0].couponInfoCode
                calculatorInput.coupon = couponModel
            } else {
                calculatorInput.coupon = nil
            }
        } else {
            if selectedCoupons.count > 0 {
                calculatorInput.orderGoodsDetailList?.forEach({ orderGoods in
                    if let coupon = selectedCoupons.first(where: { childCoupon in
                        if childCoupon.superposition {
                            return childCoupon.skuCodes.filter({ skuCode in
                                orderGoods.skuCode == skuCode
                            }).count > 0
                        } else {
                            if childCoupon.skuCodes.count > 0 {
                                return childCoupon.skuCodes.filter({ skuCode in
                                    orderGoods.skuCode == skuCode
                                }).count > 0
                            } else {
                                return childCoupon.allSkuCodes.filter({ skuCode in
                                    orderGoods.skuCode == skuCode
                                }).count > 0
                            }
                        }
                    }) {
                        orderGoods.couponActivityInfoCode = coupon.activityCode
                        orderGoods.couponActivityInstanceCode = coupon.couponInfoCode
                    } else {
                        orderGoods.couponActivityInfoCode = nil
                        orderGoods.couponActivityInstanceCode = nil
                    }
                })
            } else {
                calculatorInput.orderGoodsDetailList?.forEach({
                    $0.couponActivityInfoCode = nil
                    $0.couponActivityInstanceCode = nil
                })
            }
        }
        if isRequest {
            preCaculateAmount()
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
                QToast(message: response.message ?? "获取下单区域限制信息失败")
            }
        }
    }
    
    /// 计价
    func preCaculateAmount() {
        var parameters = [String: Any]()
        // 兑换券处理
        if source == .exchange {
            if let coupon = calculatorInput.coupon {
                parameters["couponActivityInstanceCode"] = coupon.couponInfoCode
            }
            if let addressModel = calculatorInput.orderConsigneeInfo, let addressJson = addressModel.toJSON() {
                parameters["orderConsigneeInfo"] = addressJson
            }
            calculatorInput.orderGoodsDetailList?.forEach({ model in
                parameters["skuCode"] = model.skuCode
                parameters["quantity"] = model.quantity
            })
        } else {
            guard let parameter = calculatorInput.toJSON() else {
                QToast(message: "计算价格参数错误")
                return
            }
            parameters = parameter
            let orderGoodsDetailList = calculatorInput.orderGoodsDetailList?.map({ model -> [String: Any] in
                var dictionary = model.toJSON()
                dictionary?.removeValue(forKey: "redeemPrice")
                /// 没有活动的商品移除activityInfoCode字段
                if let activityCode = dictionary?["activityInfoCode"] as? String,
                   activityCode.isEmpty || activityCode == "-1" {
                    dictionary?.removeValue(forKey: "activityInfoCode")
                }
                if self.source != .cart {
                    dictionary?.removeValue(forKey: "cartId")
                }
                if self.source == .child {
                    if model.spuCode.isEmpty {
                        dictionary?.removeValue(forKey: "spuCode")
                    }
                    if model.skuName.isEmpty {
                        dictionary?.removeValue(forKey: "skuName")
                    }
                    if model.standardPrice.isEmpty || model.standardPrice == "0" {
                        dictionary?.removeValue(forKey: "standardPrice")
                    }
                    if model.advanceSale == 0 {
                        dictionary?.removeValue(forKey: "advanceSale")
                    }
                    dictionary?.removeValue(forKey: "greaterStockAmount")
                    dictionary?.removeValue(forKey: "skuType")
                    dictionary?.removeValue(forKey: "imgUrl")
                }
                if self.source != .buy {
                    dictionary?.removeValue(forKey: "singleReachGiftProductInfo")
                }
                return dictionary ?? [String: Any]()
            })
            
            /// 营销换购 选择商品
            let replacementGoodsList = calculatorInput.replacementChoiceGood?.map({ model -> [String: Any] in
                model.toJSON() ?? [String: Any]()
            })
            parameters["orderGoodsDetailList"] = orderGoodsDetailList
            parameters["replacementChoiceGood"] = replacementGoodsList
            parameters["shouldCheck"] = isFirstPreCalculate
        }

        uploadGroup.enter()
        /// 1.10.0 增加少儿馆跳转购买 营销判断
        var api: QOrderApi?
        switch source {
        case .cart:
            api = .cartPreCalculate(parameters: parameters)
        case .buy:
            api = .buyPreCalculate(parameters: parameters)
        case .child:
            api = .childPreCalculate(parameters: parameters)
        case .exchange:
            api = .exchangePreCalculate(parameters: parameters)
        case .nomal:
            api = .buyPreCalculate(parameters: parameters)
        }
        if isNewUser {
            api = .newUserPreCalculate(parameters: parameters)
        }
        guard let api = api else { return }

        QNetworking.request(api.mapi) { response in
            if response.code == .success, let result = response.transform(type: ConfirmOrderCalculateResult.self) {
                // 处理第一次请求
                if self.isFirstPreCalculate {
                    let counponArray = result.couponDetail.filter({ $0.check == true })
                    if counponArray.count > 0 {
                        self.preCouponsCaculateAmount(selectedCoupons: counponArray, isRequest: false)
                    }
                    self.isFirstPreCalculate = false
                }

                if result.activityIsInvalid {
                    QToast(message: response.message ?? "活动已失效，请在购物车重新选择活动")
                }
                /// 1.10.0 新增营销换购 换购数量变更提示
                if result.replaceMessage.count > 0 {
                    QToast(message: result.replaceMessage)
                    self.replacementGoods()
                }

                self.calculateResult.accept(result)
                self.loadSkuDetails()
            } else if response.code == .replaceSweepOutCount { //
                self.uploadGroup.leave()
                // 1.10.0 营销换购 超限提示
                QToast(message: response.message ?? "换购超数量")
                self.replacementGoods()
            } else if response.code == .replaceSweepOutBankCount { //
                self.uploadGroup.leave()
                // 1.10.0 营销换购 超库存
                QToast(message: response.message ?? "换购超库存")
                self.replacementGoods()
            } else if response.code == .replaceSweepInvalid { //
                self.uploadGroup.leave()
                if self.isFirstPreCalculate {
                    self.isFirstPreCalculate = false
                }
                QToast(message: response.message ?? "营销商品不可用")
            } else if response.code == .replaceSweepActivityInvalid { //
                self.uploadGroup.leave()
                if self.isFirstPreCalculate {
                    self.isFirstPreCalculate = false
                }
                QToast(message: response.message ?? "换购活动已失效")
            } else if response.code == .toCartActivityExpired { //
                self.uploadGroup.leave()
                if self.isFirstPreCalculate {
                    self.isFirstPreCalculate = false
                }
                QToast(message: response.message ?? "活动失效")
            } else {
                self.uploadGroup.leave()
                if self.isFirstPreCalculate {
                    self.isFirstPreCalculate = false
                }
                self.calculateErrorObject.onNext(nil)
//                self.calculateResult.accept(ConfirmOrderCalculateResult())
                QToast(message: response.message ?? "订单金额计算错误")
            }
        }

        fetchRegionLimited()

        uploadGroup.notify(queue: .main) {
            // GIO事件埋点 - 订单确认页提交订单曝光
            var allCount = 0
            var goodsSkuCode: [String] = []
            var goodsSkuName: [String] = []

            if let list = self.calculatorInput.orderGoodsDetailList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }
            if let list = self.calculatorInput.giftGoodsList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }

            if let list = self.calculatorInput.redeemGoodsList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }//
            let arr: [String: Any] = ["GoodsSkuCode": goodsSkuCode,
                                      "GoodsSkuName": goodsSkuName,
                                      "GoodsSkuQty": allCount,
                                      "GoodsTotalAmt": Double(self.calculateResult.value.totalAmount) ?? 0.00,
                                      "GoodsToPayAmt": Double(self.calculateResult.value.tradeAmount) ?? 0.00,
                                      "GoodsDiscountedAmt": Double(self.calculateResult.value.activityTotalDiscountAmount) ?? 0.00,
                                      "FreightTotalAmt": Double(self.calculateResult.value.freightAmount) ?? 0.00,
                                      "FreightDiscountedAmt": Double(self.calculateResult.value.freightDiscountAmount) ?? 0.00,
                                      "FreightToPayAmt": Double(self.calculateResult.value.tradeFreightAmount) ?? 0.00,
                                      "TotalToPayAmt": Double(self.calculateResult.value.tradeAmount) ?? 0.00,
                                      "PayMethod": self.payType == .wechat ? "微信支付" : "支付宝支付"]
            Tracker.track(event: QBuryPoint.OrderConfirmPageView, properties: arr)
            self.refreshObject.onNext(nil)
        }
    }

    func replacementGoods() {
        /// 如果请求 换购超限 将请求model替换为 上次返回的数据
        var inputModels = [ReplacementChoiceGoodModel]()
        if let models: [ReplacementGoodsModel] = calculateResult.value.replacementGoods {
            _ = models.map({
                let model = ReplacementChoiceGoodModel()
                model.activityCode = $0.activityCode
                model.skuCode = $0.skuCode
                model.quantity = $0.quantity
                inputModels.append(model)
            })
        }

        calculatorInput.replacementChoiceGood = inputModels
    }

    func loadSkuDetails() {
        let result = calculateResult.value

        let normalGoodsList = result.normalGoodsList.count > 0 ? result.normalGoodsList : calculatorInput.orderGoodsDetailList ?? [ConfirmOrderGoodsModel]()
        let giftGoodsList = result.giftGoodsList
        let redeemGoodsList = result.redeemGoodsList
       
        var singleReachGiftProductList = [ConfirmOrderGoodsModel]()
        normalGoodsList.filter({ $0.singleReachGiftProductInfo != nil }).forEach {
            if let singleReachGiftProductInfo = $0.singleReachGiftProductInfo {
                singleReachGiftProductList.append(contentsOf: singleReachGiftProductInfo.giftProductList)
            }
        }
        
        var skuCodes = normalGoodsList.filter({ !$0.isComboGoods }).map({ $0.skuCode })
        normalGoodsList.filter({ $0.isComboGoods }).forEach {
            if let comboDetail = $0.comboDetail {
                skuCodes.append(contentsOf: comboDetail.map({ $0.skuCode }))
            }
        }
        skuCodes.append(contentsOf: singleReachGiftProductList.map({ $0.skuCode }))
        skuCodes.append(contentsOf: giftGoodsList.map({ $0.skuCode }))
        skuCodes.append(contentsOf: redeemGoodsList.map({ $0.skuCode }))
        skuCodes.removeDuplicates()
        if skuCodes.isEmpty { uploadGroup.leave(); return }
        QNetworking.request(BookDetailApi.skuDetails(parameters: skuCodes).mapi) { response in
            if response.code == .success {
                let responseArray = response.transform(type: LifeModel.self,
                                                       data: response.data as? [Any]) ?? [LifeModel]()

                func handleNormalGoodsList(array: [ConfirmOrderGoodsModel]) -> [ConfirmOrderGoodsModel] {
                    array.forEach { goods in
                        if goods.isComboGoods {
                            goods.comboDetail?.forEach({ comboGoodsDetail in
                                comboGoodsDetail.lifeModel = responseArray.first(where: {
                                    if $0.isAssociatedSPU {
                                        return $0.skus.first(where: { $0.skuCode == comboGoodsDetail.skuCode })?.spuCode == $0.spuCode
                                    } else {
                                        return $0.skus.first(where: { $0.skuCode == comboGoodsDetail.skuCode }) != nil
                                    }
                                })
                                if let lifeModel = comboGoodsDetail.lifeModel {
                                    for (key, value) in lifeModel.primaryPropertySkuMap {
                                        if value == comboGoodsDetail.skuCode {
                                            comboGoodsDetail.primaryProperty = key
                                        }
                                    }
                                }
                            })
                        } else {
                            goods.lifeModel = responseArray.first(where: {
                                if $0.isAssociatedSPU {
                                    return $0.skus.first(where: { $0.skuCode == goods.skuCode })?.spuCode == $0.spuCode
                                } else {
                                    return $0.skus.first(where: { $0.skuCode == goods.skuCode }) != nil
                                }
                            })
                        }
                    }
                    return array
                }

                func handleGiftlGoodsOrRedeemGoodsList(array: [ConfirmOrderGoodsModel]) -> [ConfirmOrderGoodsModel] {
                    array.forEach { goods in
                        goods.lifeModel = responseArray.first(where: {
                            if $0.isAssociatedSPU {
                                return $0.skus.first(where: { $0.skuCode == goods.skuCode })?.spuCode == $0.spuCode
                            } else {
                                return $0.skus.first(where: { $0.skuCode == goods.skuCode }) != nil
                            }
                        })
                    }
                    return array
                }

                result.normalGoodsList = handleNormalGoodsList(array: normalGoodsList)

                result.giftGoodsList = handleGiftlGoodsOrRedeemGoodsList(array: giftGoodsList)

                result.redeemGoodsList = handleGiftlGoodsOrRedeemGoodsList(array: redeemGoodsList)
                
                result.singleReachGiftProductList = handleGiftlGoodsOrRedeemGoodsList(array: singleReachGiftProductList)

                self.calculateResult.accept(result)
            } else {
                QToast(message: response.message ?? "获取商品信息失败")
            }
            self.uploadGroup.leave()
        }
    }

    /// 生成订单
    func createOrder() {
        if addressRelay.value.addressId == 0 {
            QToast(message: "请选择收货地址")
            return
        }

        var parameters = [String: Any]()
        // 兑换券处理
        if source == .exchange {
            if let coupon = calculatorInput.coupon {
                parameters["couponActivityInstanceCode"] = coupon.couponInfoCode
                parameters["couponActivityInfoCode"] = coupon.activityCode
            }
            if let addressModel = calculatorInput.orderConsigneeInfo, let addressJson = addressModel.toJSON() {
                parameters["orderConsigneeInfo"] = addressJson
            }
            calculatorInput.orderGoodsDetailList?.forEach({ model in
                parameters["skuCode"] = model.skuCode
                parameters["quantity"] = model.quantity
            })
        } else {
            let orderGoodsDetailList = calculatorInput.orderGoodsDetailList?.map({ model -> [String: Any] in
                var dictionary = model.toJSON()
                dictionary?.removeValue(forKey: "redeemPrice")
                dictionary?.removeValue(forKey: "giftTypeEnum")
                dictionary?.removeValue(forKey: "greaterStockAmount")
                /// 没有活动的商品移除activityInfoCode字段
                if let activityCode = dictionary?["activityInfoCode"] as? String,
                   activityCode.isEmpty || activityCode == "-1" {
                    dictionary?.removeValue(forKey: "activityInfoCode")
                }
                if self.source != .cart {
                    dictionary?.removeValue(forKey: "cartId")
                }
                if self.source != .buy {
                    dictionary?.removeValue(forKey: "singleReachGiftProductInfo")
                }
                return dictionary ?? [String: Any]()
            })

            /// 营销换购 选择商品
            let replacementGoodsList = calculatorInput.replacementChoiceGood?.map({ model -> [String: Any] in
                model.toJSON() ?? [String: Any]()
            })

            guard let parameter = calculatorInput.toJSON() else {
                QToast(message: "创建订单参数错误")
                return
            }
            parameters = parameter
            parameters["replacementChoiceGood"] = replacementGoodsList
            parameters["orderGoodsDetailList"] = orderGoodsDetailList
            // 订单备注
            let orderRemark = remarkRelay.value.disableEmojis
            if orderRemark.count > 0 {
                parameters["memo"] = orderRemark
            }

            // GIO事件埋点 - 订单确认页提交订单按钮点击
            var allCount = 0
            var goodsSkuCode: [String] = []
            var goodsSkuName: [String] = []

            if let list = calculatorInput.orderGoodsDetailList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }

            if let list = calculatorInput.giftGoodsList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }

            if let list = calculatorInput.redeemGoodsList {
                for model in list {
                    allCount += model.userChooseAmount
                    goodsSkuCode.append(model.skuCode)
                    goodsSkuName.append(model.skuName)
                }
            }
            
            let arr: [String: Any] = ["GoodsSkuCode": goodsSkuCode,
                                      "GoodsSkuName": goodsSkuName,
                                      "GoodsSkuQty": allCount,
                                      "GoodsTotalAmt": Double(calculateResult.value.totalAmount) ?? 0.00,
                                      "GoodsToPayAmt": Double(calculateResult.value.tradeAmount) ?? 0.00,
                                      "GoodsDiscountedAmt": Double(self.calculateResult.value.activityTotalDiscountAmount) ?? 0.00,
                                      "FreightTotalAmt": Double(calculateResult.value.freightAmount) ?? 0.00,
                                      "FreightDiscountedAmt": Double(calculateResult.value.freightDiscountAmount) ?? 0.00,
                                      "FreightToPayAmt": Double(calculateResult.value.tradeFreightAmount) ?? 0.00,
                                      "TotalToPayAmt": Double(calculateResult.value.tradeAmount) ?? 0.00,
                                      "PayMethod": payType == .wechat ? "微信支付" : "支付宝支付"]
            Tracker.track(event: QBuryPoint.OrderConfirmPagePlaceOrderButtonClick, properties: arr)
        }

        var api: QOrderApi?
        switch source {
        case .cart:
            api = .cartCreateOrder(parameters: parameters)
        case .buy:
            api = .buyCreateOrder(parameters: parameters)
        case .child:
            api = .childCalculatorCreateOrder(parameters: parameters)
        case .exchange:
            api = .exchangeCreateOrder(parameters: parameters)
        case .nomal:
            api = .buyCreateOrder(parameters: parameters)
        }
        if isNewUser {
            api = .newUserCreateOrder(parameters: parameters)
        }
        guard let api = api else { return }
        QNetworking.request(api.mapi) { response in
            if response.code == .success {
                if let createInfo = response.transform(type: QCreateOrderModel.self) {
                    if createInfo.quantityOutOfLimitList.count > 0 {
                        let cartView = CartStockAmountTipsView()
                        cartView.purchasingAmountGoods = createInfo.quantityOutOfLimitList
                        cartView.present()
                        return
                    }
                    let orderInfo = createInfo.orderResult
                    // 上传发票
                    if self.invoiceRelay.value.buyerProperty != .none {
                        self.invoiceRelay.value.orderCode = orderInfo.orderCode
                        self.invoiceViewModel.addInvoiceBuyerInfo(model: self.invoiceRelay.value, type: .createOrderAddTicket)
                    }

                    if self.source == .cart {
                        var cartIds = [String]()
                        var skuIds = [String]()
                        let input = self.calculatorInput
                        cartIds.append(contentsOf: input.orderGoodsDetailList?.map({ $0.cartId }) ?? [String]())
                        cartIds.append(contentsOf: input.redeemGoodsList?.map({ $0.cartId }) ?? [String]())
                        skuIds.append(contentsOf: input.orderGoodsDetailList?.map({ $0.skuCode }) ?? [String]())
                        skuIds.append(contentsOf: input.redeemGoodsList?.map({ $0.skuCode }) ?? [String]())
                        guard cartIds.count == skuIds.count else { return QToast(message: "删除购物车参数异常") }
                        if !cartIds.isEmpty {
                            var cardAddModels = [CartAddModel]()
                            for index in 0 ..< cartIds.count {
                                let cardAddModel = CartAddModel(skuId: skuIds[index],
                                                                cartId: cartIds[index],
                                                                status: .DELETED)
                                cardAddModels.append(cardAddModel)
                            }
                            let cartOperationParamModel = CartOperationParamModel()
                            cartOperationParamModel.buggyExecuteCommandEnum = .DELETE_GOODS_COMMAND
                            cartOperationParamModel.goodsList = cardAddModels
                            cartOperationParamModel.responseResult = false
                            let parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
                            self.cartExecuteCommand(parameters) { response in
                                if response.code != .success {
                                    QToast(message: response.message ?? "删除购物车商品失败")
                                }
                            }
                        }
                    }
                    // 支付
                    self.pay(orderInfo: orderInfo)
                    return
                }
            }
            QToast(message: response.message ?? "订单创建失败")
        }
    }

    /// 支付
    /// - Parameter orderInfo: 订单信息
    func pay(orderInfo: QOrderInfoModel) {
        orderInfo.integral = calculateResult.value.integral
        cashierViewModel = CashierViewModel(orderInfo: orderInfo)
        cashierViewModel?.payType = payType
        bindCashierViewModel()
        cashierViewModel?.loadOrderDetailInfo(willPay: true)
        QNotification.post(name: QNotificationKey.orderFresh.name, object: orderInfo.orderCode)
    }

    private func bindCashierViewModel() {
        cashierViewModel?.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(response):
                if let prePayModel = response as? OrderPrePayModel {
                    self.resultObject.onNext(.next(prePayModel))
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
    }
}
