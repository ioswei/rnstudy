//
//  GoodsGroupViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection

import Foundation


class GoodsGroupViewModel: QViewModel {
    
    var groupId = ""
    var listType = GoodsGroupVC.ListType.group
    lazy var sortType = BehaviorRelay<SortType>(value: .normal)
    lazy var groupRelay = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    /// 列表展示样式 样式类型(1-图书+文创【混排】、2-文创)
    lazy var styleTypeRelay = BehaviorRelay<Int>(value: 1)

    // 更多筛选条件
    var minPrice = ""
    var maxPrice = ""
    var goodsFilterTypeEnums: [String] = [String]()
    
    func queryGoodsList(refresh: Bool = false) {
        let page = refresh ? 1 : self.groupRelay.value.pageNum + 1
        var parameters: [String: Any] = [
            "goodsGroupId": self.groupId, "pageNum": page, "pageSize": QPageSize
        ]
        switch self.sortType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .priceDesc:
            // 价格降序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .volume:
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
        default:
            // 默认排序
            break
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
        
        var token: QApiTarget!
        if self.listType == .group {
            parameters["goodsGroupId"] = self.groupId
            token = MallAPI.groupGoodsList(parameters: parameters).mapi
        } else {
            token = MallAPI.gmRecommend(parameters: parameters).mapi
        }
        
        QNetworking.request(token) { response in
            if response.code == .success {
                if let responseGroup = response.transform(type: SearchGoodsData.self) {
                    if let fristModel = responseGroup.list?.first {
                        self.styleTypeRelay.accept(fristModel.styleType)
                    }
                    self.resultObject.onNext(.refresh(nil))
                    if refresh {
                        self.groupRelay.accept(responseGroup)
                        self.refreshStatus.accept(.endHeaderRefresh)
                        self.refreshStatus.accept(
                            responseGroup.isLastPage ? .noMoreData : .endFooterRefresh
                        )
                    } else {
                        var currentGoodsList = self.groupRelay.value.list ?? [GoodsResultModel]()
                        let responseGoodsList = responseGroup.list ?? [GoodsResultModel]()
                        currentGoodsList.append(contentsOf: responseGoodsList)
                        responseGroup.list = currentGoodsList
                        self.groupRelay.accept(responseGroup)
                        self.refreshStatus.accept(
                            responseGroup.isLastPage ? .noMoreData : .endFooterRefresh
                        )
                    }
                } else {
                    QToast(message: "商品组数据解析失败")
                    self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                }
            } else {
                if response.code == .nonexistent {
                    self.resultObject.onNext(.failed)
                    self.groupRelay.accept(SearchGoodsData())
                } else {
                    QToast(message: response.message ?? "获取商品组商品列表失败")
                }
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
            }
        }
    }
    
}
