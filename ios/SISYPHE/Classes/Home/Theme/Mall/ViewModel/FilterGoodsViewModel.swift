//
//  FilterGoodsViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class FilterGoodsViewModel: NSObject {
    
    var dataList = BehaviorRelay(value: [FilterGoodsModel]())

    func getGoodsFilterEnum() {
        QNetworking.request(FilterGoodsApi.filterGoodsApi.mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .netLost {
                return
            }
            if responseModel.code == .success {
                let array = responseModel.transform(type: FilterGoodsModel.self, data: responseModel.data as? [Any] )
                self.dataList.accept(array ?? [FilterGoodsModel()])
            }
        }
    }
    
}
