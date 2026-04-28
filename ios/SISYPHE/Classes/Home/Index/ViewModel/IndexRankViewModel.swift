//
//  IndexRankViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/2/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit

// 月度榜单详情页
class IndexRankViewModel: QViewModel {
    var index: Int = 1
    var pageSize = 10
    var dataListRelay = BehaviorRelay<[ArticleListModel]>(value: [ArticleListModel]())

    func detailListNet(isLoadMore: Bool = false) {
        var params = [String: Any]()
        if !isLoadMore {
            self.index = 1
        }
        params["pageNum"] = index
        params["pageSize"] = pageSize

        
        QNetworking.request(IndexApi.queryHomeArticleRank(params: params).mapi) { (model) in
            if model.code == .success {
                if let array = model.transform(type: ArticleListModel.self, data: model.data?["records"] as? [Any]) {
                    if self.index == 1 {
                        self.dataListRelay.accept(array)
                    } else {
                        var items = self.dataListRelay.value
                        items.append(contentsOf: array)
                        self.dataListRelay.accept(items)
                    }
                    if self.index == 1 {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if self.index == model.pages || model.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.index += 1
            } else {
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
}
