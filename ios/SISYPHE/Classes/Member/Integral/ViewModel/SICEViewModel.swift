//
//  SICEViewModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import RxRelay
import HandyJSON
import SiSYPHEBase
import SiSYPHEUIKit

class SICEViewModel: QViewModel {

    ///单例 获取兑换袋总数量
    static let share = SICEViewModel()
    
    ///兑换袋商品列表
    let goodsList = BehaviorRelay<[IntegralGoodsModel]>(value: [IntegralGoodsModel]())
    ///兑换袋商品数量
    let goodsCount = BehaviorRelay<Int>(value: 0)
    ///兑换袋当前选中的商品
    let selectedGoodsList = BehaviorRelay<[IntegralGoodsModel]>(value: [IntegralGoodsModel]())
    ///成功删除指定商品
    let delGoodCode = BehaviorRelay<Dictionary<String, Any>>(value: Dictionary<String, Any>())
    ///兑换袋商品列表 - 去兑换时 超过限制的商品
    let noCheckGoodsList = BehaviorRelay<[IntegralGoodsModel]>(value: [IntegralGoodsModel]())
    ///兑换袋 可用积分 信息
    let canUseInteger = BehaviorRelay<IntegralUserAmountModel>(value: IntegralUserAmountModel())
    ///兑换袋当前商品列表所有可兑换状态的数量
    let canPayGoodsNum = BehaviorRelay<Int>(value: 0)
    
    ///兑换商品详情页-加入兑换袋
    func fetchAddIntegralProduct(productCode: String, productName: String, productType: String, ruleId: Int) {
//        QLoadActivity.share.loading()
        QNetworking.request(UserApi.addIntegralProduct(parameters: ["productCode": productCode,
                                                                    "productName": productName,
                                                                    "productType": productType,
                                                                    "ruleId": ruleId]).mapi) { response in
//            QLoadActivity.share.dismiss()
            if response.code == .success {
                Self.share.fetchScreditsExchangeAllCount()
                SIToast.makeToast("加入兑换袋成功", .success)
                ///将兑换袋当前商品置为选中
                
                QData.creditsiCache.set(value: true, forKey: productCode)
                
            } else {
                SILoading.dismiss(.window)
                SIToast.makeToast(response.message, .failure)
            }
            
        }
    }
    
    /// 兑换袋-总数量
    func fetchScreditsExchangeAllCount() {
        QNetworking.request(UserApi.findCreditsAll.mapi) { response in
            if response.code == .success, let count = response.data as? Int {
                self.goodsCount.accept(count)
            }
        }
    }
    
    ///兑换袋-兑换商品分页查询
    func fetchScreditsExchange(_ isRefrsh: Bool = false) {
        let pageSize = 100
        let currentPage = self.goodsList.value.count > 0 ? (self.goodsList.value.count - 1) / 10 + 1 : 1
        let parameters = ["pageNum": isRefrsh ? 1 : currentPage + 1, "pageSize": pageSize]
        QNetworking.request(UserApi.findIntegralProductPage(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataModel = response.transform(type: IntegralDataViewModel.self) {
                    if isRefrsh {
                        self.goodsList.accept([])
                    }
                    var oldList = self.goodsList.value
                    oldList.append(contentsOf: dataModel.page.records)
                    
                    ///获取可兑数量
                    let canPays = oldList.filter({
                        !$0.isTied
                    })
                    self.canPayGoodsNum.accept(canPays.count)
                    
                    ///可用积分
                    self.canUseInteger.accept(dataModel.userIntegralAmountStatistics)
                    
                    self.goodsList.accept(oldList)
                    
                    if dataModel.page.hasNextPage {
                        self.refreshStatus.accept(.endFooterRefresh)
                    } else {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "获取兑换袋失败！", .failure)
                }
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
    
    ///兑换袋-全部清空
    func fetchDelAllIntegralProduct() {
        QNetworking.request(UserApi.delAllIntegralProduct.mapi) { response in
            if response.code == .success {
                self.goodsList.accept([])
                SICEViewModel.share.goodsCount.accept(0)
            } else {
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "清空失败！", .failure)
                }
            }
        }
    }
    
    ///兑换袋-删除指定商品
    func fetchDelIntegralProduct(productType: String, productCode: String, ruleId: Int) {
        let parameters = ["productType": productType, "productCode": productCode, "ruleId": ruleId] as [String : Any]
        QNetworking.request(UserApi.delIntegralProduct(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.delGoodCode.accept(parameters)
            } else {
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "删除失败！", .failure)
                }
            }
        }
    }
    
    /// 兑换袋-加减商品
    /// - Parameters:
    ///   - number: 数量
    ///   - productCode: code
    ///   - ruleId: 规则ID
    func fetchExchangeIntegralProduct(number: Int, productCode: String, ruleId: Int) {
        let parameters = ["number": number, "productCode": productCode, "ruleId": ruleId] as [String : Any]
        QNetworking.request(UserApi.exchangeIntegralProduct(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.refreshObject.onNext(number)
            } else {
                self.refreshObject.onNext(nil)
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "操作失败！", .failure)
                }
            }
        }
    }
    
    /// 兑换袋-检查积分兑换袋商品是否可以兑换
    /// - Parameter list: 当前选中的商品
    func fetchCheckIntegralBagProduct(list: [IntegralGoodsModel]) {
        var infos = [Dictionary<String, Any>]()
        list.forEach({
            let parm = [
                "number": $0.number,
                "productCode": $0.productCode,
                "productType": $0.productType,
                "ruleId": $0.stateInfoDTO?.ruleId ?? 0
            ]
            infos.append(parm)
        })
        let parameters = ["productInfoList": infos] as [String : Any]
        QNetworking.request(UserApi.checkIntegralProduct(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(type: IntegralGoodsModel.self, data: response.data as? [Any]) {
                    self.noCheckGoodsList.accept(responseList)
                }
            } else {
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "操作失败！", .failure)
                }
            }
        }
    }
    
    
    /// 兑换袋-批量-设置商品数量
    /// - Parameter list: 当前
    func fetchBatchSetProductNum(list: [IntegralGoodsModel], success: (() -> Void)?) {
        SILoading.loading()
        var infos = [Dictionary<String, Any>]()
        list.forEach({
            let parm = [
                "number": $0.number,
                "productCode": $0.productCode,
                "ruleId": $0.stateInfoDTO?.ruleId ?? 0
            ]
            infos.append(parm)
        })
        let parameters = ["productList": infos] as [String : Any]
        QNetworking.request(UserApi.integralBatchSetProductNum(parameters: parameters).mapi) { response in
            if response.code == .success {
                success?()
            } else {
                if response.code != .cancle {
                    SIToast.makeToast(response.message ?? "操作失败！", .failure)
                }
            }
            SILoading.dismiss()
        }
    }
    
}
