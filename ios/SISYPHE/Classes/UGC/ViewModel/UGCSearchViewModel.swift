//
//  UGCSearchViewModel.swift
//  SISYPHE
//
//  Created by alw on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class UGCSearchViewModel: QViewModel {

    let recommendRelay = BehaviorRelay<UGCSearchRecommendModel>(value: UGCSearchRecommendModel())
    func loadRecommendList() {

        QNetworking.request(NewSearchApi.addPageSearchDetail.mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: UGCSearchRecommendModel.self)  {
                    self.recommendRelay.accept(dataList)
                }
            }
        }
    }

    let resultRelay = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    // 搜索结果
    func loadResultList(refresh:Bool, searchKey: String) {

        let pageNum = refresh ? 1 : self.resultRelay.value.pageNum + 1

        let parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "correctKey": "",
                                         "searchKey": searchKey,
                                         "searchType": "2",
                                         "searchPageDetailChannel": 4]

        QNetworking.request(NewSearchApi.getSearchResult(parameters: parameters).mapi) { model in

            if model.code == .success {
                if let responseList = model.transform(type: SearchResult.self) {
                    let responseModel = responseList.good.goodsPage
                    if pageNum == 1 {
                        self.resultRelay.accept(responseModel)
                    } else {
                        if let oldList = self.resultRelay.value.list, var newList = responseModel.list {
                            newList = oldList + newList
                            responseModel.list = newList
                            self.resultRelay.accept(responseModel)
                        }
                    }
                    if pageNum == responseModel.pages || responseModel.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                }

            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }


    // 联想词  searchType可用值:1-综合,2-商品,3-文章,4-用户
    let lenovoRelay = BehaviorRelay<AssociateWordModel>(value: AssociateWordModel())
    func loadLenovoList(searchKey: String, searchType: String) {
        let parameters = ["searchKey": searchKey, "searchType": searchType, "searchPageDetailChannel": 1] as [String : Any]
        QNetworking.request(NewSearchApi.getAssociateWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: AssociateWordModel.self)  {
                    self.lenovoRelay.accept(dataList)
                }
            }
        }
    }
}
