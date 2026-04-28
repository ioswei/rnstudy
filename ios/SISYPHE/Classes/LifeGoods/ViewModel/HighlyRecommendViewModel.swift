//
//  HighlyRecommendViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/4/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class HighlyRecommendViewModel: QViewModel {
    
    private var pageSize = 10
    var dataList = [LifeModel]()
    
    var timeType:RankDetailTimeType = RankDetailTimeType.day
    
    func fetchRecommendList(_ refresh: Bool = false, showsLoading: Bool = false) {
        var currentPage = 0
        if refresh == false {
            currentPage = (self.dataList.count - 1) / pageSize + 1
        }
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "pageSize": pageSize]
        if showsLoading {
            parameters.updateValue(showsLoading, forKey: "showsLoading")
        }
        
        QNetworking.request(LifeLibraryApi.highlyRecommendList(params: parameters).mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .success {
                if let array = responseModel.transform(type: LifeModel.self, data: responseModel.data?["records"] as? [Any]) {
                    if refresh {
                        self.dataList.removeAll()
                    }
                    self.dataList.append(contentsOf: array)
                    self.resultObject.onNext(.next(true))
                    
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(array.count < self.pageSize ? .noMoreData : .endFooterRefresh)
                }
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(responseModel.message ?? "获取视频列表失败"))
                self.resultObject.onNext(responseModel.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    func fetchGoodsPv(spuCode: String, resultBlock:((String)->(Void))?) {
        QNetworking.request(LifeLibraryApi.goodsPvFetch(params: ["spuCode":spuCode]).mapi) { model in
            if model.code == .success {
                if let lifeModel = model.transform(type: HightRecommendPvModel.self) {
                    resultBlock?(lifeModel.pv)
                }
            }
        }
    }
}
