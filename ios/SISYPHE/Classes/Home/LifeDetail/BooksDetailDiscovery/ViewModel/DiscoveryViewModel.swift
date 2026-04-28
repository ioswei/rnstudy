//
//  DiscoveryViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2023/1/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class DiscoveryViewModel: QViewModel {
    
    // 商品详情页-发现-多版本区域
    let multiVersionRelay = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    func queryMultiVersion(spuCode: String, refresh: Bool = false) {
        let pageNum = refresh ? 1 : multiVersionRelay.value.pageNum + 1
        let parameters = ["spuCode": spuCode,
                          "pageNum": pageNum,
                          "pageSize": 10] as [String : Any]
        QNetworking.request(DiscoveryApi.multiVersion(params: parameters).mapi) { response in
            if response.code == .success {
                if let tempModel = response.transform(type: SearchGoodsData.self) {
                    if !refresh {
                        let data = self.multiVersionRelay.value
                        let responseArray = tempModel.list ?? [GoodsResultModel]()
                        data.list = (data.list ?? [GoodsResultModel]()) + responseArray
                        data.pageNum = tempModel.pageNum
                        self.multiVersionRelay.accept(data)
                    } else {
                        self.multiVersionRelay.accept(tempModel)
                    }
                    
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if tempModel.isLastPage {
                        self.refreshStatus.accept(.noMoreData)
                    }
                } else {
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    QToast(message: response.message ?? "获取多版本区域失败")
                }
            }
        }
    }
}
