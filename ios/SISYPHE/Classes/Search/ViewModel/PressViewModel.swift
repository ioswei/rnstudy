//
//  PressViewModel.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/12/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection


import UIKit

class PressViewModel: QViewModel {
    var pressName = ""
    var pressType = ""
    lazy var sortType = BehaviorRelay<SortType>(value: .normal)
    lazy var groupRelay = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    
    func queryGoodsList(refresh: Bool = false) {
        let page = refresh ? 1 : self.groupRelay.value.pageNum + 1
        var parameters: [String: Any] = [
            "pressName": self.pressName, "pageNum": page, "pageSize": QPageSize,"type": pressType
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
    
        QNetworking.request(NewSearchApi.pressInfoGoodsList(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let responseGroup = response.transform(type: SearchGoodsData.self) {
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
                    QToast(message: "商品数据解析失败")
                    self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                }
            } else {
                if response.code == .nonexistent {
                    self.resultObject.onNext(.failed)
                    self.groupRelay.accept(SearchGoodsData())
                } else {
                    QToast(message: response.message ?? "获取商品列表失败")
                }
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
            }
        }
    }
}
