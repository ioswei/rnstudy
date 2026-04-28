//
//  StoreSearchViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection

import UIKit


class StoreSearchViewModel: QViewModel {
    /// 跳转来源
    var sourceType: SourceType = .other
    var keyword: String?
    var stationCode: String = ""
    ///图书商品搜索结果
    let dataGoodsVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    ///精准图书商品搜索结果
    let dataGoodsAccurateVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    ///商品多条件属性
    let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    
    /// 新搜索商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func searchStoreNewBook(firstPage: Bool = true, showsLoading: Bool = false, goodsSourceCategory: GoodsSourceCategory) {
        guard self.keyword != nil else { return }
        if self.sortGoodsType.value == .normal {
            if firstPage {
                self.searchStoreAccurateBook(goodsSourceCategory: goodsSourceCategory)
            } else {
                self.searchStoreBook(firstPage: false, showsLoading: false, goodsSourceCategory: goodsSourceCategory)
            }
        } else {
            self.searchStoreBook(firstPage: firstPage, showsLoading: showsLoading, goodsSourceCategory: goodsSourceCategory)
        }
    }
    /// 精准搜索图书商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func searchStoreAccurateBook(goodsSourceCategory: GoodsSourceCategory) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        
        let pageSize = 50
        var parameters: [String: Any] = ["keywords": searchKeywords,
                                         "pageNum": 1,
                                         "stationCode": self.stationCode,
                                         "pageSize": pageSize]
        switch goodsSourceCategory {
        case .book:
            parameters.updateValue("1", forKey: "spuType")
        case .culturalCreation:
            parameters.updateValue("3", forKey: "spuType")
        default:
            break
        }
        let taget: QApiTarget =  IndexApi.goodsAccurateSearch(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    self.dataGoodsAccurateVariable.accept(tempModel)
                }
            }
            self.searchStoreBook(goodsSourceCategory: goodsSourceCategory)
        }
    }
    
    /// 搜索图书商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    /// - Parameter stationCode: 站点编码
    func searchStoreBook(firstPage: Bool = true,
                         showsLoading: Bool = false,
                         goodsSourceCategory: GoodsSourceCategory) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        let pageNum = firstPage ? 1 : self.dataGoodsVariable.value.pageNum + 1
        let pageSize = QPageSize
        var parameters: [String: Any] = ["keywords": searchKeywords,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "stationCode": self.stationCode,
                                         "showsLoading": showsLoading]
        switch goodsSourceCategory {
        case .book:
            parameters.updateValue("1", forKey: "spuType")
        case .culturalCreation:
            parameters.updateValue("3", forKey: "spuType")
        default:
            break
        }
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
        case .priceDesc:
            // 价格降序
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
        case .volume:
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarSales.rawValue)
        default:
            // 默认排序
            //            parameters.updateValue([SortEntity.PUBLISH_TIME.rawValue], forKey:"orderField")
            
            parameters.removeValue(forKey: "orderField")
            parameters.removeValue(forKey: "orderDirection")
            
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarDefault.rawValue)
        }
        if sourceType == .findBook || sourceType == .noUseFindBook {
            //门店找书来源
            parameters.updateValue(true, forKey:"isUploadSearch")
            parameters.updateValue("3", forKey:"searchPageDetailChannel")
        }
        let taget: QApiTarget =  IndexApi.goodsSearch(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if self.sortGoodsType.value == .normal {
                        if !firstPage {
                            let data = self.dataGoodsVariable.value
                            if let responseList = tempModel.list,
                               let goodsAccurateList = self.dataGoodsAccurateVariable.value.list {
                                let resultList = SearchViewModel.goodsWithoutDuplicates(
                                    pageArrays: responseList, accurateArrays: goodsAccurateList
                                )
                                data.list?.append(contentsOf: resultList)
                            }
                            data.pageNum = tempModel.pageNum
                            self.dataGoodsVariable.accept(data)
                        } else {
                            self.dataGoodsVariable.accept(tempModel)
                            if let goodsAccurateList = self.dataGoodsAccurateVariable.value.list, !goodsAccurateList.isEmpty {
                                let data = self.dataGoodsVariable.value
                                if let responseList = tempModel.list {
                                    data.list = (goodsAccurateList + responseList).withoutDuplicates(keyPath: \GoodsResultModel.spuCode)
                                } else {
                                    data.list = goodsAccurateList
                                }
                                self.dataGoodsVariable.accept(data)
                            }
                        }
                    } else {
                        self.dataGoodsAccurateVariable.accept(SearchGoodsData())
                        if !firstPage {
                            let data = self.dataGoodsVariable.value
                            if let responseList = tempModel.list, data.list != nil {
                                data.list = data.list! + responseList
                            }
                            data.pageNum = tempModel.pageNum
                            self.dataGoodsVariable.accept(data)
                        } else {
                            self.dataGoodsVariable.accept(tempModel)
                        }
                    }
                    
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                }
            } else {
                if pageNum <= 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
}
