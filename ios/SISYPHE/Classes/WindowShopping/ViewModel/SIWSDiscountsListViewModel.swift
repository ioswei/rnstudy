//
//  SIWSDiscountsListViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/17.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSDiscountsListViewModel: QViewModel {
        
    private var pageNum = 1
    
    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .none)

    /// 顶部分类
    var categoryRelay = BehaviorRelay<[SIWSDiscountsCategoryModel]>(value: [])
    
    /// 充值图片
    var imgUrlRelay = BehaviorRelay<String?>(value: nil)
    
    var dataArray: [SIWSGoodsInfoDiscountsModel] = [SIWSGoodsInfoDiscountsModel]()
    
    var categoryModel: SIWSDiscountsCategoryModel?
    
    var dissHudRelay = BehaviorRelay<Any?>(value: nil)

    var stationCode: String?

    /// 获取顶部分类
    func getCategory() {
        var requestParams: [String: Any] = [:]
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        let api = SIWSApi.storeMarketingCategory(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.skeletonRelay.accept(response.code)
            if response.code == .success {
                if let responseList = SIConversionTool<SIWSDiscountsCategoryModel>().parseArray(response.data as? [Any]) {
                    self.categoryRelay.accept(responseList)
                    self.categoryModel = responseList.first
                    if self.categoryModel?.marketingCategory == .RECHARGE_DISCOUNT {
                        self.rechargeDiscountQuery()
                    } else {
                        self.getData(true)
                    }
                } else {
                    self.dissHudRelay.accept(nil)
                }
            } else {
                self.dissHudRelay.accept(nil)
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 获取数据
    /// - Parameter isReset: 是否重置
    func getData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        if let categoryModel = categoryModel {
            requestParams["marketingCategory"] = categoryModel.marketingCategory.rawValue
        }
        let api = SIWSApi.storeActivityPage(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIWSGoodsInfoDiscountsModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.dataArray = list
                    } else {
                        self.dataArray.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.resultObject.onNext(.refresh(isReset))
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
            self.dissHudRelay.accept(nil)
        }
    }
    
    /// 重置优惠查询
    func rechargeDiscountQuery() {
        var requestParams: [String: Any] = [:]
        requestParams["stationCode"] = self.stationCode ?? ""
        let api = SIWSApi.rechargeDiscountQuery(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            if response.code == .success {
                if let responseModel = SIConversionTool<SIWSDiscountsRechargeModel>().parseDic(response.data as? [String: Any]) {
                    self.imgUrlRelay.accept(responseModel.imgUrl)
                }
            } else {
//                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
            self.dissHudRelay.accept(nil)
        }
    }
}
