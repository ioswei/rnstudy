//
//  RankListViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/4/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class RankListViewModel: QViewModel {
    private var index: Int = 1
    private var pageSize = 10
    var dataListRelay = BehaviorRelay(value: [GoodsResultModel]())
    var topInfoRelay = BehaviorRelay(value: LifeLibraryRankTopModel())
    
    
    var timeType:RankDetailTimeType = RankDetailTimeType.day
    
    func fetchRankList(_ isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        } else {
            index = index + 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        params["rankType"] = "BA_TOTAL_RANKING"
        params["rankTimeType"] = timeType.rawValue
        
        QNetworking.request(LifeLibraryApi.lifeRankList(params: params).mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .success {
                
                var items = self.dataListRelay.value
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                    items.removeAll()
                }
                
                if let array = responseModel.transform(type: GoodsResultModel.self, data: responseModel.data?["records"] as? [Any]) {
                    items.append(contentsOf:array)
                }
                
                self.dataListRelay.accept(items)
                /// 分页数量限制
                if responseModel.hasNextPage {
                    let size = self.topInfoRelay.value.top.int ?? 50
                    if size > 10 && self.index*self.pageSize >= size {
                        self.refreshStatus.accept(.noMoreData)
                    }else{
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                }else{
                    self.refreshStatus.accept(.noMoreData)
                }
                
                
                self.resultObject.onNext(.refresh(true))
                
                if (items.count > self.pageSize) && self.index == 1 && responseModel.hasNextPage {//当下拉刷新且大于10条 且还有下一页
                    self.resultObject.onNext(.next(nil))
                }
                
            } else {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(responseModel.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.toast(responseModel.message ?? "商品列表获取失败"))
            }
        }
    }
    
    func fetchShareInfo(resultBlock:((String?)->(Void))?) {
        QNetworking.request(LifeLibraryApi.rankShareconfig.mapi) { (responseModel) in
            if responseModel.code == .success {
                let shareUrl = responseModel.data as? String
                resultBlock?(shareUrl)
            }else{
                resultBlock?(nil)
            }
        }
    }
    
    func fetchTopInfo() {
        QNetworking.request(LifeLibraryApi.rankTopPost.mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .success {
                if let model = responseModel.transform(type: LifeLibraryRankTopModel.self) {
                    self.topInfoRelay.accept(model)
                }
            }
        }
    }
}
