//
//  VirtualStoreNewsViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import class SiSYPHEBase.BaseListResponseModel


import Foundation

class VirtualStoreNewsViewModel: QViewModel {

    var stationCode = ""
    var arrivalDate = ""
    var pageNum = 1
    lazy var newsVariable = BehaviorRelay<[VirtualStoreNewsModel]>(value: [VirtualStoreNewsModel]())
    lazy var newsDetailVariable = BehaviorRelay<[GoodsResultModel]>(value: [GoodsResultModel]())

    func loadNewsList(firstPage: Bool = true) {

        pageNum = firstPage ? 1 : (pageNum + 1)

        let parameters = ["stationCode": self.stationCode, "pageNum": self.pageNum, "pageSize": QPageSize] as [String: Any]
        QNetworking.request(VirtualStoreApi.queryMirrorStoreNews(params: parameters).mapi) { model in

            if model.code == .success {

                let responseModel = model.transform(type: BaseListResponseModel.self)

                if let responseList = [VirtualStoreNewsModel].deserialize(from: responseModel?.list) as? [VirtualStoreNewsModel] {

                    for listModel in responseList {
                        GoodsResultModel.checkGoodsGroupIsActivity(listModel.goodsList)
                    }

                    if self.pageNum == 1 {
                        self.newsVariable.accept(responseList)
                    } else {
                        var list = self.newsVariable.value
                        list.append(contentsOf: responseList)
                        self.newsVariable.accept(list)
                    }

                    self.pageNum = model.pageNum

                }

                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                let isLastPage = responseModel?.isLastPage ?? false
                self.refreshStatus.accept(isLastPage ? .noMoreData : .endFooterRefresh)
            } else {
                self.refreshStatus.accept(firstPage ? .endHeaderRefresh : .endFooterRefresh)
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }

    var morePageNub: Int = 1
    func loadNewsDetail() {
        
        let parameters = ["stationCode": self.stationCode, "arrivalDate": self.arrivalDate, "pageNum": morePageNub, "pageSize": QPageSize] as [String: Any]
        QNetworking.request(VirtualStoreApi.queryMirrorStoreNewsDetail(params: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(type: GoodsResultModel.self, data: response.data?["records"] as? [Any]) {
                    self.morePageNub  = self.morePageNub + 1
                    var list = self.newsDetailVariable.value
                    list.append(contentsOf: responseList)
                    self.newsDetailVariable.accept(list)
                    if responseList.count < QPageSize {
                        self.refreshStatus.accept(.noMoreData)
                    }else{
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                }
            } else {
                QToast(message: response.message ?? "获取数据失败")
            }
        }
    }
}
