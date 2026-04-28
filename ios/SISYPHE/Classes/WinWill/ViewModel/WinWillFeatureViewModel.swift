//
//  WinWillFeatureViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/8/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QPageSize
import class SiSYPHEBase.BaseListResponseModel
import enum SiSYPHEBase.SortDirection
import Foundation

class WinWillFeatureViewModel: QViewModel {
    
    var stationCode = ""
    var type = WinWillFeatureType.sale
    var goodsList = [GoodsResultModel]()
    
    private var currentPage = 0
    
    func loadGoodsList(refresh: Bool = false,
                       showsLoading: Bool = false,
                       sortType: SortType = .normal) {
        if refresh {
            self.currentPage = 0
        }
        var parameters: [String: Any] = [
            "stationCode": self.stationCode, "refCode": self.type.rawValue,
            "pageNum": self.currentPage + 1, "pageSize": QPageSize,
            "showsLoading": showsLoading
        ]
        switch sortType {
        case .priceAsc, .priceDesc:
            parameters.updateValue(sortType == .priceAsc ? SortDirection.ASC.rawValue : SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
        case .volume:
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            
        default:
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_OUT.rawValue,SortEntity.SALE_AMOUNT_30_D.rawValue], forKey: "orderField")
        }
        QNetworking.request(VirtualStoreApi.featureGoodsList(params: parameters).mapi) { response in
            if response.code == .success {
                let listResponse = response.transform(type: BaseListResponseModel.self)
                let responseArray =
                [GoodsResultModel].deserialize(from: listResponse?.list) as? [GoodsResultModel]
                ?? [GoodsResultModel]()
                if refresh {
                    self.goodsList.removeAll()
                }
                self.goodsList.append(contentsOf: responseArray)
                self.resultObject.onNext(.refresh(showsLoading))
                self.currentPage += 1
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept((listResponse?.hasNextPage ?? false) ? .endFooterRefresh : .noMoreData)
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                QToast(message: response.message ?? "获取\(self.type.description)失败")
            }
        }
    }
}
