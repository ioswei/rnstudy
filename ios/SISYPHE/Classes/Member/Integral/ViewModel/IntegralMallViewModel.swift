//
//  IntegralMallViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/10/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import typealias SiSYPHEBase.Function


import Foundation
import RxCocoa
import SiSYPHEUIKit

class IntegralMallViewModel: QViewModel {
    
    let statisticsRelay = BehaviorRelay<IntegralStatisticsModel>(value: IntegralStatisticsModel())
    var goodsList = [IntegralGoodsModel]()
    var goodsCategoryList = [IntegralGoodsCategory]()
    ///选中的分类Id
    var selectCategoryId: String = ""
    var hasRepertory: Bool = false
    /// 获取积分商品分类
    /// - Parameter refreshBlock: refreshBlock
    func fetchGoodsCategoryList(refreshBlock: Function?) {
        QNetworking.request(UserApi.fetchIntegralGoodsCategory.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let list = response.transform(type: IntegralGoodsCategory.self, data:  response.data as? [Any]) {
                    self.goodsCategoryList = list
                    refreshBlock?()
                }
            }
        }
    }
    
    func fetchIntegralStatistics() {
        QNetworking.request(UserApi.integralStatistics.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let model = response.transform(type: IntegralStatisticsModel.self) {
                    IntegralStatisticsModel.instance = model
                    self.statisticsRelay.accept(model)
                } else {
                    QToast(message: "用户积分统计解析失败")
                }
            } else {
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取用户积分统计失败")
                }
            }
        }
    }
    
    /* 查询积分兑换商品 --- 排序规则
            STOCK_PRIORITY：优先有货排序（默认排序基础上）
            INTEGRAL_NUM_ASC：积分值正序排序
            INTEGRAL_NUM_DESC：积分值倒序排序
            INTEGRAL_BACKEND_CONFIG：默认排序
     */
    func fetchIntegralGoodsList(refresh: Bool = false, orderBy: String = "INTEGRAL_BACKEND_CONFIG") {
        let pageSize = 20
        let currentPage = refresh ? 0 : (self.goodsList.count - 1) / pageSize + 1
        var parameters = ["pageNum": currentPage + 1, "pageSize": pageSize, "orderBy": orderBy, "integralShopCategoryIds": (self.selectCategoryId.count <= 0 ? nil : [self.selectCategoryId]) as Any] as [String : Any]
        if hasRepertory {
            parameters["queryStockType"] = "IN_STOCK"
        } else {
            parameters["queryStockType"] = "ALL"
        }
        QNetworking.request(UserApi.integralGoodsList(parameters: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                let dictionary = response.data as? [String: Any]
                let records = dictionary?["records"] as? [Any]
                if let array = [IntegralGoodsModel].deserialize(from: records) as? [IntegralGoodsModel] {
                    if refresh {
                        self.goodsList.removeAll()
                    }
                    self.goodsList.append(contentsOf: array)
                    let total = (dictionary?["total"] as? Int) ?? 0
                    self.refreshObject.onNext(nil)
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        if self.goodsList.count >= total {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    } else {
                        self.refreshStatus.accept(self.goodsList.count < total ?
                            .endFooterRefresh : .noMoreData)
                    }
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            } else {
                self.resultObject.onNext(.failed)
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取积分兑换商品列表失败")
                }
            }
        }
    }
    
    /// 立即兑换
    /// - Parameter model: 模型
    func exchangeGoods(_ model: IntegralGoodsModel) {
        guard let stateInfo = model.stateInfoDTO else { return }
        SILoading.loading()
        let integralInfo: [String: Any] = [
            "productCode": model.productCode,
            "productType": model.productType,
            "ruleId": stateInfo.ruleId,
            "number": 1
        ]
        QNetworking.request(SIIntegralConfirmOrderApi.integralCreateOrder(params: ["integralInfoList": [integralInfo]]).mapi) { response in
            if response.code == .success, let result = response.transform(type: QOrderInfoModel.self) {
                self.resultObject.onNext(.next(result.orderCode))
            } else {
                SIToast.makeToast(response.message ?? "兑换失败", .failure)
            }
            SILoading.dismiss()
        }
        
    }
    
    func fetchGoodsDetail(_ model: IntegralGoodsModel) {
        let parameters: [String: Any] = [
            "productCode": model.productCode,
            "productType": model.productType,
            "ruleId": model.stateInfoDTO?.ruleId ?? 0,
            "productName": model.productName
        ]
        // 获取积分兑换商品详情
        QNetworking.request(UserApi.integralGoodsDetail(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: IntegralGoodsModel.self) {
                    self.resultObject.onNext(.refresh(model))
                }
            } else {
                if response.code != .fail {
                    QToast(message: response.message ?? "获取积分商品详情失败")
                }
                self.resultObject.onNext(.failed)
            }
        }
        
    }
}
