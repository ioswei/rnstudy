//
//  SecondLevelGoodsViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection

import UIKit


class SecondLevelGoodsViewModel: QViewModel {
//    var fullFirstCategory: Category?
    var currentCategory: Category?
    var category = Category() {
        didSet {
            self.frontCategoryCode = self.category.categoryCode
            self.currentCategory = self.category
        }
    }
    var frontCategoryCode = ""
    
    let goodsListVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    let sortType = BehaviorRelay<SortType>(value: .normal)
    // 更多筛选条件
    var minPrice = ""
    var maxPrice = ""
    var goodsFilterTypeEnums: [String] = [String]()
    
    func loadGoodsList(refresh: Bool = false) {
        let pageNum = refresh ? 1 : goodsListVariable.value.pageNum + 1
        let pageSize = QPageSize
        var parameters: [String: Any] = ["frontCategoryCode": [self.frontCategoryCode], "pageNum": pageNum, "pageSize": pageSize]
        switch self.sortType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListToolBarPrice.rawValue)
        case .priceDesc:
            // 价格降序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListToolBarPrice.rawValue)
        case .volume:
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListToolBarSales.rawValue)
        default:
            // 默认排序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PUBLISH_TIME.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListToolBarDefault.rawValue)
        }
        
        // 修正价格数据
        if !self.minPrice.isEmpty && !self.maxPrice.isEmpty {
            if self.minPrice.float() ?? 0 > self.maxPrice.float() ?? 0{
                let min = self.minPrice
                self.minPrice = self.maxPrice
                self.maxPrice = min
            }
        }
        
        if !minPrice.isEmpty {
            parameters.updateValue(self.minPrice, forKey: "minPrice")
        }
        
        if !maxPrice.isEmpty {
            parameters.updateValue(self.maxPrice, forKey: "maxPrice")
        }
        
        if goodsFilterTypeEnums.count != 0 {
            parameters.updateValue(self.goodsFilterTypeEnums, forKey: "goodsFilterTypeEnums")
        }
        
        let taget: QApiTarget = MallAPI.subCategoryGoods(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !refresh {
                        let data = self.goodsListVariable.value
                        let responseArray = tempModel.list ?? [GoodsResultModel]()
                        data.list = (data.list ?? [GoodsResultModel]()) + responseArray
                        data.pageNum = tempModel.pageNum
                        self.goodsListVariable.accept(data)
                    } else {
                        self.goodsListVariable.accept(tempModel)
                    }
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if tempModel.isLastPage {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
    
    
}
