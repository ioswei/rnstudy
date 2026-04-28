//
//  SIChildrenViewModel.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import RxRelay

class SIChildrenViewModel: QViewModel {
    
    var homeData: SIChildrenModel = SIChildrenModel()
    
    var childItems = BehaviorRelay<[SIChildListItemModel]>(value: [SIChildListItemModel]())
    var pageIndex = 1
    
    func getHomeData() {
        QNetworking.request(SIChildrenApi.home.mapi) { response in
            if response.code == .success, let responseModel = SIConversionTool<SIChildrenModel>().parseDic(response.data as? [String: Any]) {
                self.homeData = responseModel
                self.resultObject.onNext(.refresh(responseModel))
            } else {
                self.toastStateObject.onNext((response.message ?? "加载童书馆数据失败", .failure))
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    
    /// 获取卡片列表
    /// - Parameter categoryCode: 分类code
    func fetchChildItemListPage(isRefrsh: Bool, categoryCode: String) {
        if categoryCode.isEmpty {
            self.resultObject.onNext(.refresh(true))
            self.refreshStatus.accept(.noMoreData)
            return
        }
        if isRefrsh {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        let pram = ["categoryCode":categoryCode, "pageNum": pageIndex, "pageSize":"10"] as [String : Any]
        QNetworking.request(SIChildrenApi.goodsFeeds(params: pram).mapi) { response in
            if response.code == .success, let responseModel = SIConversionTool<SIChildListReponse>().parseDic(response.data as? [String: Any]) {
                if self.pageIndex > 1 {
                    var currentItems = self.childItems.value
                    currentItems.append(contentsOf: responseModel.records ?? [])
                    self.childItems.accept(currentItems)
                } else {
                    self.childItems.accept(responseModel.records ?? [])
                }
                self.pageIndex = responseModel.current
                self.resultObject.onNext(.refresh(true))
                self.refreshStatus.accept(responseModel.hasNextPage ? .endFooterRefresh : .noMoreData)
            } else {
                self.pageIndex -= 1
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
    
}
