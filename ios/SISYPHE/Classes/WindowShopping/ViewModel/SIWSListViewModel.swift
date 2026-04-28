//
//  SIWSListViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/17.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSListViewModel: QViewModel {
    
    var type: SIWSListType = .exclusive
    
    private var pageNum = 1
    
    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .none)

    /// 顶部分类
    var categoryRelay = BehaviorRelay<[SIWSCategoryModel]>(value: [])
    
    var dataArray: [SIWSGoodsListModel] = [SIWSGoodsListModel]()

    /// 排序方向，升序或者降序,可用值:ASC,DESC
    var orderDirection: String? = "DESC"
    
    /// 排序方式,可用值:LATEST,PRICE,TOTAL_SOLD_VOLUME        false
    var orderField: String? = "LATEST"

    /// 独家类型
    var exclusiveType: SIWSExclusiveType = .All
    
    /// 主推筛选类型
    var mainPromotedType: SIWSMainPromotedType = .NEW 
    
    var categoryModel: SIWSCategoryModel?
    
    var dissHudRelay = BehaviorRelay<Any?>(value: nil)

    var stationCode: String?

    /// 获取顶部分类
    func getCategory() {
        var requestParams: [String: Any] = [:]
        if exclusiveType != .All && type == .exclusive {
            requestParams["exclusiveType"] = exclusiveType.rawValue
        } else if type == .mainlyPromote {
            requestParams["mainPromotedType"] = mainPromotedType.rawValue
        }
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        let api = type == .exclusive ? SIWSApi.exclusiveRecommendCategory(parameters: requestParams) : SIWSApi.mainPromotedCategory(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.skeletonRelay.accept(response.code)
            if response.code == .success {
                if let responseList = SIConversionTool<SIWSCategoryModel>().parseArray(response.data as? [Any]) {
                    self.categoryRelay.accept(responseList)
                    self.categoryModel = responseList.first
                    self.getData(true)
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
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        if let orderDirection = orderDirection {
            requestParams["orderDirection"] = orderDirection
        }
        requestParams["orderField"] = orderField
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        if let categoryModel = categoryModel {
            requestParams["categoryCode"] = categoryModel.categoryCode
        }
        if exclusiveType != .All && type == .exclusive {
            requestParams["exclusiveType"] = exclusiveType.rawValue
        } else if type == .mainlyPromote {
            requestParams["mainPromotedType"] = mainPromotedType.rawValue
        }
        let api = type == .exclusive ? SIWSApi.exclusiveRecommendPage(parameters: requestParams) : SIWSApi.mainPromotedPage(parameters: requestParams)
        QNetworking.request(api.mapi) { response in
            self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIWSGoodsListModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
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
    
    /// 保存分类
    func categorySortSave() {
        let value = categoryRelay.value.filter({ !$0.categoryCode.isEmpty})
        let categoryCodeList = value.map({ $0.categoryCode })
        QNetworking.request(SIWSApi.categorySortSave(parameters: ["categoryCodeList": categoryCodeList,
                                                                  "stationCode": self.stationCode ?? ""]).mapi) { response in
            self.dissHudRelay.accept(nil)
            if response.code == .success {
               
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
}
