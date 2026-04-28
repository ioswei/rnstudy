//
//  SKUComponent+Action.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import Foundation

import UIKit
import SiSYPHEUIKit


extension SKUComponent {

    @objc func confirmAction(_ sender: UIButton) {
        if self.isChoseComb && self.selectedCombSku?.comboPreSaleControl == .PRESALE{ // 组合商品预售
            preSaleCombo()
            return
        }
        
        switch self.actionStyle {
        case .select, .cart:
            self.addToCart()
        case .buy:
            if sender == self.selectbuyButton {
                //加入购物车
                self.addToCart(activityCode: self.selectedActivity?.activityCode)
            } else {
                //立即购买
                self.buyNow()
            }
        case .articleModify:
            self.dismiss()
        case .activityPageToCart:
            self.addToCart(activityCode: self.activityPageCode)
        case .modify:
            self.updateCartSku()
        case .advanceGoodsDetail:
            let vcModel = GoodsLinkModel(spuType: self.lifeModel.spuType, spuCode: self.lifeModel.spuCode, sourcePage: "商品页")
            QLink.linkGoodsVC(from: vcModel)
            self.dismiss()
        case .exchange:
            //商品组不可兑换
            if isChoseComb {
                QToast(message: "当前商品不可参与该活动")
            } else {
                self.buyNow()
            }
        }
    }

    func addToCart(activityCode: String? = nil) {
        if QLink.hasJumpLogin() {
            // 商品组合
            if self.isChoseComb {
                guard let groupGoodsItem = self.selectedCombSku else { return }
                if groupGoodsItem.publishStatus == 1 {
                    let cardAddModel = CartAddModel(spuId: groupGoodsItem.comboCode,
                                                    skuId: groupGoodsItem.comboCode,
                                                    quantity: self.amount,
                                                    activityCode: activityCode,
                                                    skuActivityTypeEnum: .COMBO_GOODS,
                                                    comboDetail: groupGoodsItem.conversionCartAddComboDetailModels())
                    if let activityCode = selectedSingleActivity?.activityCode {
                        var giftProductInfoList = [CartAddGiftListInfoModel]()
                        self.selectedSingleGiftModels?.forEach({
                            let giftModel = CartAddGiftListInfoModel()
                            giftModel.quantity = $0.quantity
                            giftModel.skuCode = $0.skuCode
                            giftProductInfoList.append(giftModel)
                        })
                        let addGiftModel = CartAddGiftModel()
                        addGiftModel.activityCode = activityCode
                        addGiftModel.giftProductInfoList = giftProductInfoList
                        cardAddModel.giftInfo = addGiftModel
                    }
                    self.viewModel.addPrimaryGoodsToCart([cardAddModel])
                } else {
                    QToast(message: "商品组合已失效")
                }
                
     
                /// 事件埋点 - 商品页确认商品弹窗加入购物车按钮点击
                let arr = ["GoodsSpuCode": lifeModel.spuCode,
                           "GoodsSpuName": lifeModel.appShowName ?? "",
                           "GoodsSkuCode": groupGoodsItem.comboCode,
                           "GoodsSkuName": groupGoodsItem.comboName,
                           "GoodsSkuQty": self.amount] as [String: Any]
                Tracker.track(event: "GoodsPageComfirmPopupAddToCartButtonClick", properties: arr)
                self.dismiss()
            } else {
                guard let sku = self.validSku() else { return }
                if let singleActivityCode = selectedSingleActivity?.activityCode {
                    var giftProductInfoList = [CartAddGiftListInfoModel]()
                    self.selectedSingleGiftModels?.forEach({
                        let giftModel = CartAddGiftListInfoModel()
                        giftModel.quantity = $0.quantity
                        giftModel.skuCode = $0.skuCode
                        giftProductInfoList.append(giftModel)
                    })
                    let addGiftModel = CartAddGiftModel()
                    addGiftModel.activityCode = singleActivityCode
                    addGiftModel.giftProductInfoList = giftProductInfoList
                    self.viewModel.addToCart(spuCode: sku.spuCode, sku: sku,
                                             quantity: self.amount, activityCode: activityCode, giftModel: addGiftModel)
                } else {
                    self.viewModel.addToCart(spuCode: sku.spuCode, sku: sku,
                                             quantity: self.amount, activityCode: activityCode)
                }
                
                // GIO事件埋点 - 商品页确认商品弹窗加入购物车按钮点击 & 商品页加入购物车按钮点击
                var authorCode = ""
                var authorName = ""
                if let authorArr = self.lifeModel.authorAdapter {
                    for model in authorArr {
                        authorCode += model.authorCode + "|"
                        authorName += model.authorName + "|"
                    }
                    if authorCode.count > 0 {
                        authorCode.removeLast()
                    }
                    if authorName.count > 0 {
                        authorName.removeLast()
                    }
                }

                /// 事件埋点 - 商品页确认商品弹窗加入购物车按钮点击
                let arr = ["GoodsSpuCode": lifeModel.spuCode,
                           "GoodsSpuName": lifeModel.appShowName ?? "",
                           "GoodsSkuCode": sku.skuCode,
                           "GoodsSkuName": sku.skuName ?? "",
                           "GoodsSkuQty": self.amount] as [String: Any]
                Tracker.track(event: "GoodsPageComfirmPopupAddToCartButtonClick", properties: arr)
                self.dismiss()
            }
        }
    }
    
    /// 组合商品预售购买
    func preSaleCombo() {
        if QLink.hasJumpLogin() {
            guard let selectedComboSku = self.selectedCombSku else { return  }
            self.viewModel.fetchPreSalesInspect(skuCode: selectedComboSku.comboCode, preSalesId: selectedComboSku.presaleId, amount: self.amount, isCombo: true) { type in
                if type == .success {
                    ///2.4.0组合营销新增
                    var giftModels = [ConfirmOrderGoodsModel]()
                    self.selectedGiftModels?.forEach({ giftModels.append( $0.assembleBuyGiftModel()) })
                    
                    var activityCode = self.selectedActivity?.createOrderActivityCode
                    if (self.selectedActivity?.activityCategory == .REACH_GIFT ||
                        self.selectedActivity?.activityCategory == .EACH_REACH_GIFT) && giftModels.count <= 0 {
                        activityCode = nil
                    }
                    
                    ///单品赠送
                    var singleGiftModels = [ConfirmOrderGoodsModel]()
                    self.selectedSingleGiftModels?.forEach({ singleGiftModels.append( $0.assembleBuyGiftModel()) })
                    
//                    let inputs = selectedComboSku.assembleComboConfirmOrderInput(quantity: self.amount, activityCode: activityCode, advanceId: selectedComboSku.presaleId, giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}) )

                    let singleModel = ConfirmOrderGiftGoodsModel()
                    singleModel.activityCode = self.selectedSingleActivity?.activityCode ?? ""
                    singleModel.giftProductList = singleGiftModels
                    
                    let input = selectedComboSku.assembleComboConfirmOrderInputV2(quantity: self.amount, activity: self.selectedActivity, activityCode: activityCode, singleModel: singleGiftModels.count > 0 ? singleModel : nil, advanceId: nil, giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))
                    
                    let confirmOrderVC = ConfirmOrderVC()
                    let address = AddressStoreManager.instance.fetchAddressModal()
                    if address.addressId != 0 {
                        confirmOrderVC.viewModel.addressRelay.accept(address)
                    }
                    confirmOrderVC.viewModel.calculatorInput = input
                    confirmOrderVC.source = .buy
                    self.parent?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                    self.dismiss()
                }
            }
        }
    }

    @objc func buyNow() {
        if QLink.hasJumpLogin() {
            guard let sku = self.validSku() else { return }
            /// 新人专区，跳转订单详情
            if self.skuPageChannel == .newUser {
                let confirmOrderVC = ConfirmOrderVC()
                let address = AddressStoreManager.instance.fetchAddressModal()
                if address.addressId != 0 {
                    confirmOrderVC.viewModel.addressRelay.accept(address)
                }
                confirmOrderVC.source = self.actionStyle == .exchange ? .exchange : .buy
                var giftModels = [ConfirmOrderGoodsModel]()
                self.selectedGiftModels?.forEach({ giftModels.append( $0.assembleBuyGiftModel()) })
                
                var activityCode = self.selectedActivity?.createOrderActivityCode
                if (self.selectedActivity?.activityCategory == .REACH_GIFT ||
                    self.selectedActivity?.activityCategory == .EACH_REACH_GIFT) && giftModels.count <= 0 {
                    activityCode = nil
                }
                
                let input = sku.assembleConfirmOrderInput(quantity: self.amount,
                                                          activityCode: activityCode,
                                                          advanceId: self.lifeModel.salesDetailModel?.id,
                                                          giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))
                if actionStyle == .exchange {
                    if let selectedActivity = self.selectedActivity {
                        input.coupon = selectedActivity
                    }
                }
                confirmOrderVC.viewModel.calculatorInput = input
                var queryStockAmountGoods = [ConfirmOrderPurchasingGoodsListModel]()
                input.orderGoodsDetailList?.forEach({queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: true))})
                confirmOrderVC.viewModel.isNewUser = true
                self.parent?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                self.dismiss()
                return
            }
            // 商品组合
            if self.isChoseComb {
                guard let selectedComboSku = self.selectedCombSku else { return }
                // 处理最优解领劵
//                if let activity = self.selectedActivity, activity.isNeedGetCoupon {
//                    self.viewModel.cartReceiveCoupon(codeArray: [activity.activityCode]) { infoCode in
//                        SIToast.makeToast("已成功为您领取优惠券")
//                        comboBuy(code: infoCode)
//                    }
//                } else {
//                    comboBuy(code: "")
//                }
                
                comboBuy()
                
                func comboBuy() {
                    self.viewModel.fetchComboSalesInspect(skuCode: selectedComboSku.comboCode, amount: self.amount, isCombo: true) { type in
                        if type == .success {
                            ///2.4.0组合营销新增
                            var giftModels = [ConfirmOrderGoodsModel]()
                            self.selectedGiftModels?.forEach({ giftModels.append( $0.assembleBuyGiftModel()) })
                            
                            var activityCode = self.selectedActivity?.createOrderActivityCode
                            if (self.selectedActivity?.activityCategory == .REACH_GIFT ||
                                self.selectedActivity?.activityCategory == .EACH_REACH_GIFT) && giftModels.count <= 0 {
                                activityCode = nil
                            }
                            
                            ///单品赠送
                            var singleGiftModels = [ConfirmOrderGoodsModel]()
                            self.selectedSingleGiftModels?.forEach({ singleGiftModels.append( $0.assembleBuyGiftModel()) })
                            
//                            let inputs = selectedComboSku.assembleComboConfirmOrderInput(quantity: self.amount, activityCode: activityCode, advanceId: nil, giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))

                            let singleModel = ConfirmOrderGiftGoodsModel()
                            singleModel.activityCode = self.selectedSingleActivity?.activityCode ?? ""
                            singleModel.giftProductList = singleGiftModels
                            
                            let input = selectedComboSku.assembleComboConfirmOrderInputV2(quantity: self.amount, activity: self.selectedActivity, activityCode: activityCode, singleModel: singleGiftModels.count > 0 ? singleModel : nil, advanceId: nil, giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))
                            
                            let confirmOrderVC = ConfirmOrderVC()
                            let address = AddressStoreManager.instance.fetchAddressModal()
                            if address.addressId != 0 {
                                confirmOrderVC.viewModel.addressRelay.accept(address)
                            }
                            confirmOrderVC.viewModel.calculatorInput = input
                            confirmOrderVC.source = .buy
                            
                            /// 事件埋点 - 商品页确认商品弹窗加入购物车按钮点击
                            let arr = ["GoodsSpuCode": self.lifeModel.spuCode,
                                       "GoodsSpuName": self.lifeModel.appShowName ?? "",
                                       "GoodsSkuCode": selectedComboSku.comboCode,
                                       "GoodsSkuName": selectedComboSku.comboName,
                                       "GoodsSkuQty": self.amount] as [String: Any]
                            
                            if self.confirmButton.titleLabel?.text == "预售购买" {
                                Tracker.track(event: "GoodsPageComfirmPopupBuyPresaleButtonClick", properties: arr)
                            } else {
                                Tracker.track(event: "GoodsPageComfirmPopupBuyNowButtonClick", properties: arr)
                            }
                            
                            self.parent?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                            self.dismiss()
                        }
                    }
                }
                
            } else {
                guard let sku = self.validSku() else { return }
                
                // GIO事件埋点 - 商品页确认商品弹窗立即购买按钮点击 and 商品页确认商品弹窗预售购买按钮点击
                var authorCode = ""
                var authorName = ""
                if let authorArr = self.lifeModel.authorAdapter {
                    for model in authorArr {
                        authorCode += model.authorCode + "|"
                        authorName += model.authorName + "|"
                    }
                    if authorCode.count > 0 {
                        authorCode.removeLast()
                    }
                    if authorName.count > 0 {
                        authorName.removeLast()
                    }
                }
                
               /// 重磅详情 购买 大数据统计上报
                if self.skuPageChannel == .h5blockbuster {
                    //首页重磅
                    var pram = ["GoodsSpuCode":self.lifeModel.spuCode, "GoodsSpuName":self.lifeModel.spuName, "GoodsSkuCode":sku.skuCode, "GoodsSkuName":sku.skuName ?? "", "GoodsSkuQty":self.amount, "MajorReleaseId": self.blockbusterID] as [String : Any]
                    if self.confirmButton.titleLabel?.text == "预售购买" {
                        ///重磅详情弹窗 预售购买
                        pram.updateValue("预售购买", forKey: "BuyType")
                    } else {
                        ///重磅详情弹窗 立即购买
                        pram.updateValue("立即购买", forKey: "BuyType")
                    }
                    Tracker.track(event: QBuryPoint.MajorReleaseGoodsPageComfirmPopupComfirmButtonClick, properties: pram)
                } else {
                    /// 事件埋点 - 商品页确认商品弹窗加入购物车按钮点击
                    let arr = ["GoodsSpuCode": lifeModel.spuCode,
                               "GoodsSpuName": lifeModel.appShowName ?? "",
                               "GoodsSkuCode": sku.skuCode,
                               "GoodsSkuName": sku.skuName ?? "",
                               "GoodsSkuQty": self.amount] as [String: Any]
                    
                    if self.confirmButton.titleLabel?.text == "预售购买" {
                        Tracker.track(event: "GoodsPageComfirmPopupBuyPresaleButtonClick", properties: arr)
                    }else if self.confirmButton.titleLabel?.text == "确 定" {
                        Tracker.track(event: "GoodsPageComfirmPopupComfirmButtonClick", properties: arr)
                    } else {
                        Tracker.track(event: "GoodsPageComfirmPopupBuyNowButtonClick", properties: arr)
                    }
                }
                
                // 处理最优解领劵
//                if let activity = self.selectedActivity, activity.isNeedGetCoupon {
//                    self.viewModel.cartReceiveCoupon(codeArray: [activity.activityCode]) { infoCode in
//                        SIToast.makeToast("已成功为您领取优惠券")
//                        self.goNextBuy(sku: sku)
//                    }
//                } else {
//                    self.goNextBuy(sku: sku)
//                }
                
                self.goNextBuy(sku: sku)
                
            }
        }
    }
    
    func goNextBuy(sku: LifeSkuModel) {
        self.viewModel.queryControlsGoods(goodsSkuList: [sku.skuCode]) { message in
            if message.count <= 0 {
                if sku.advanceSale != 0 {
                    if self.lifeModel.salesDetailModel?.advanceStatus == 1 {
                        self.dismiss()
                        QToast(message: "预售未开始")
                        return
                    }
                    self.nextConfirmOrderVC(sku: sku, presaleId: self.lifeModel.salesDetailModel?.id)
                } else {
                    self.nextConfirmOrderVC(sku: sku)
                }
                let clickParams = ["skuCodes": sku.skuCode]
                Tracker.track(event: SysAnalyticsCartEventName.clickCartBuyNow.rawValue, properties: clickParams)
            } else {
                QToast(message: message)
            }
        }
    }

    private func nextConfirmOrderVC(sku: LifeSkuModel, presaleId: String? = nil) {
        
        let confirmOrderVC = ConfirmOrderVC()
        let address = AddressStoreManager.instance.fetchAddressModal()
        if address.addressId != 0 {
            confirmOrderVC.viewModel.addressRelay.accept(address)
        }
        confirmOrderVC.source = self.actionStyle == .exchange ? .exchange : .buy
        var giftModels = [ConfirmOrderGoodsModel]()
        self.selectedGiftModels?.forEach({ giftModels.append( $0.assembleBuyGiftModel()) })
        
        var activityCode = self.selectedActivity?.createOrderActivityCode
        if (self.selectedActivity?.activityCategory == .REACH_GIFT ||
            self.selectedActivity?.activityCategory == .EACH_REACH_GIFT) && giftModels.count <= 0 {
            activityCode = nil
        }
        
//        let inputs = sku.assembleConfirmOrderInput(quantity: self.amount,
//                                                  activityCode: activityCode,
//                                                  advanceId: presaleId,
//                                                  giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))
        
        ///单品赠送
        var singleGiftModels = [ConfirmOrderGoodsModel]()
        self.selectedSingleGiftModels?.forEach({ singleGiftModels.append( $0.assembleBuyGiftModel()) })

        let singleModel = ConfirmOrderGiftGoodsModel()
        singleModel.activityCode = selectedSingleActivity?.activityCode ?? ""
        singleModel.giftProductList = singleGiftModels
        
        let input = sku.assembleConfirmOrderInputv2(quantity: self.amount, activity: self.selectedActivity, activityInfoCode: activityCode, singleModel: singleGiftModels.count > 0 ? singleModel : nil, advanceId: presaleId, giftGoodsList: giftModels.filter({$0.giftTypeEnum == .REAL_GIFT}))
        
        if actionStyle == .exchange {
            if let selectedActivity = self.selectedActivity {
                input.coupon = selectedActivity
            }
        }
        confirmOrderVC.viewModel.calculatorInput = input
        var queryStockAmountGoods = [ConfirmOrderPurchasingGoodsListModel]()
        input.orderGoodsDetailList?.forEach({queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: true))})
        input.giftGoodsList?.forEach({
            if $0.giftTypeEnum == .REAL_GIFT {
                queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: false))
            }
        })
        //查询超限购数量的商品
        let requestAPI = QOrderApi.queryPurchasingAmountGoods(parameters: ["orderGoodsDetailList": queryStockAmountGoods.toJSON()]).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                if let orderPurchasingGoodsModel = response.transform(type: ConfirmOrderPurchasingGoodsModel.self) {
                    if orderPurchasingGoodsModel.stockOutOfLimitList.count <= 0 && orderPurchasingGoodsModel.quantityOutOfLimitList.count <= 0 {
                        if self.lifeModel.displaySkuCommentSentiment == 1 {
                            let blessVC = BlessViewController()
                            blessVC.calculatorInput = input
                            self.parent?.navigationController?.pushViewController(blessVC, animated: true)
                            self.dismiss()
                        } else {
                            // 处理活动次数
                            let activityCode = self.selectedActivity?.activityCode ?? ""
                            let activityArray = self.activityModel.activityInfoCheckResponses.filter({ $0.activityCode == activityCode })
                            if activityArray.count > 0  {
                                
                                ActivityNumberAlertView().show(modelList: activityArray) { [weak self] in
                                    //点击确认后处理
                                    guard let self = self else { return }
                                    self.parent?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                                    self.dismiss()
                                }

                            } else {
                                self.parent?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                                self.dismiss()
                            }

                        }
                        
                    } else if orderPurchasingGoodsModel.quantityOutOfLimitList.count > 0 {
                        self.commonRefresh()
                        QToast(message: "已超过限购数量")
                    } else  {
                        self.commonRefresh()
                        QToast(message: "数量超过库存范围")
                    }
                }
            } else {
                if response.code == .preSalesBuyLimit ||
                    response.code == .preSalesBuyStock {
                    self.commonRefresh()
                } else if response.code == .preSalesSalesEnd {
                    self.dismiss()
                }
            }
        }
    }

    func remindReplenishment() {
        if QLink.hasJumpLogin() {
            guard let sku = self.selectedSku else { return }
            self.viewModel.remindReplenishment(spuCode: self.lifeModel.spuCode, sku: sku)
            self.dismiss()
            
            /// 事件埋点 - 商品页确认商品弹窗提醒补货按钮点击
            let arr = ["GoodsSpuCode": lifeModel.spuCode,
                       "GoodsSpuName": lifeModel.appShowName ?? "",
                       "GoodsSkuCode": sku.skuCode,
                       "GoodsSkuName": sku.skuName ?? ""] as [String: Any]
            Tracker.track(event: "GoodsPageComfirmPopupReplenishButtonClick", properties: arr)
        }
    }

    func updateCartSku() {
        guard let sku = self.validSku() else { return }
        self.skuUpdated?(sku, amount)
        self.dismiss()
    }

    func validSku() -> LifeSkuModel? {
        if let sku = self.selectedSku {
            if sku.publishStatus == 1 || sku.publishStatus == 0 {
                QToast(message: "商品已下架")
                return nil
            }
            if sku.stockAmount <= 0 {
                self.remindReplenishment()
                return nil
            }
            return sku
        } else {
            QToast(message: "请选择规格")
            return nil
        }
    }
}
