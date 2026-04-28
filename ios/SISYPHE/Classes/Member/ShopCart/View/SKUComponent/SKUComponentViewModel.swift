//
//  SKUComponentViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel

import HandyJSON
import RxRelay

import Foundation
import SiSYPHEUIKit

enum  PreSalesInspectType {
    case success, failure, buyLimit, buyStock, salesEnd
}

class SKUComponentViewModel: QViewModel {

    var calcPrice = BehaviorRelay<String>(value: "")
    
    func addToCart(spuCode: String, sku: LifeSkuModel,
                   quantity: Int = 1, activityCode: String? = nil, giftModel: CartAddGiftModel? = nil) {
        let cartAddModel = CartAddModel(spuId: spuCode, skuId: sku.skuCode,
                                        quantity: quantity, activityCode: activityCode)
        if let gift = giftModel {
            cartAddModel.giftInfo = gift
        }
        self.addPrimaryGoodsToCart([cartAddModel])
    }

    func remindReplenishment(spuCode: String, sku: LifeSkuModel) {
        let parameters = ["spuCode": spuCode, "skuCode": sku.skuCode]
        QNetworking.request(BookDetailApi.remindToggle(params: parameters).mapi) { response in
            if response.code == .success {
                let reminded = response.data as? Bool ?? false
                QToast(message: reminded ? "已订阅到货提醒" : "已订阅到货提醒")
            } else {
                QToast(message: response.message ?? "到货提醒失败")
            }
        }
    }
    
    /// 立即购买组合商品查询
    /// - Parameter amount: 商品数量
    /// - Parameter goodsTypeEnum : 商品 和组合商品
    ///   - successBlock: 0 成功 非0失败，
    func fetchComboSalesInspect(skuCode: String, amount: Int = 0, isCombo: Bool = false,successBlock:((PreSalesInspectType) -> Void)?) {
        var goodsTypeEnum = "SKU"
        if isCombo {
            goodsTypeEnum = "COMBO"
        }
        QNetworking.request(BookDetailApi.combosaleinspect(parameters: ["amount": amount, "goodsTypeEnum": goodsTypeEnum, "skuCode": skuCode]).mapi) { (model) in
            if model.code == .success {
                successBlock?(.success)
            } else {
                successBlock?(.failure)
                QToast(message: model.message ?? "请求失败")
            }
        }
    }
    
    var pageNum = 1
    lazy var blessVariable = BehaviorRelay<[BlessGreetModel]>(value: [BlessGreetModel]())
    func loadBlessingPages(spuCode: String) {
        let parameters = ["pageNum": self.pageNum,
                          "pageSize": 5,
                          "spuCode": spuCode] as [String: Any]
        QNetworking.request(BookDetailApi.blessingPages(params: parameters).mapi) { model in

            if model.code == .success {
                let responseModel = model.transform(type: BaseListResponseModel.self)
                if let responseList = [BlessGreetModel].deserialize(from: responseModel?.list) as? [BlessGreetModel] {
                    self.blessVariable.accept(responseList)
                }
                let isLastPage = responseModel?.isLastPage ?? false
                if isLastPage {
                    self.pageNum = 1
                } else {
                    self.pageNum += 1
                }
            } else {
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }
    
    /// 领取活动券
    /// - Parameter activityCodes: activityCodes
    func cartReceiveCoupon(codeArray: [String], callBlock:((String) -> Void)? = nil) {
        QNetworking.request(BookDetailApi.tipReceiveActivitycoupon(parameters: ["activityCode": codeArray])
            .mapi) { (model) in
                if model.code == .success, let activiteModel = model.transform(type: ProductActivityModel.self) {
                    callBlock?(activiteModel.couponInfoCode ?? "")
                } else {
                    QToast(message: model.message ?? "领取优惠券失败")
                }
            }
    }
    
    
    /// 规格弹窗 sku计价
    /// - Parameters:
    ///   - activityCode: 活动
    ///   - skuCode: sku
    ///   - amount: 数量
    func fecthSkuCompontClacPrice(activityCode: String, skuCode: String, goodsTypeEnum: String, activityType: String, amount: Int = 1) {
        var parameters = ["skuCode": skuCode,
                          "goodsTypeEnum": goodsTypeEnum,
                          "quantity": amount] as [String: Any]
        if !activityCode.isEmpty {
            parameters.updateValue(activityCode, forKey: "activityCode")
        }
        
        if !activityType.isEmpty {
            parameters.updateValue(activityType, forKey: "activityType")
        }
        
        QNetworking.request(BookDetailApi.skuComponetCalcPrice(parameters: parameters)
            .mapi) { (model) in
                if model.code == .success, let amount = model.data?["amount"] as? String {
                    self.calcPrice.accept(amount)
                } else {
                    self.calcPrice.accept("")
                }
                SILoading.dismiss()
            }
    }
    
}
