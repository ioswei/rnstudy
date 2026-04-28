//
//  ActivitiesToolsViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/2/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class ActivitiesToolsViewModel: QViewModel {
    ///一键购买商品列表
    let bookList: BehaviorRelay = BehaviorRelay<[ArticleGoodsModel]>(value: [])
    func getBookList(ids: [String]) {
        QNetworking.request(ArticleApi.getBookList(params: ["spuList": ids, "showsLoading":true]).mapi) { (model) in
          if model.code == .success {
            if let tempModel = model.transform(type: ArticleGoodsModel.self, data: model.data as? [Any]) {
                for item in tempModel {
                    item.buyViewType = .h5
                    /// 黄晓涵需求，需要和文字不一致逻辑，此处逻辑缺货也可以加入购物车
                    if item.ifSoldOut {
                        item.ifSoldOut = false
                        item.stockAmount = 1
                        item.number = 1
                        item.selectSKUModel?.stockAmount = 1
                        item.selectSKUModel?.number = 1
                    }
                }
                self.bookList.accept(tempModel)
            }
          } else {
              self.bookList.accept([])
          }
        }
    }
    var mainInfoVariable = BehaviorRelay<ReviewExcerptListModel>(value: ReviewExcerptListModel())
    func fetchReadMonthDetailInfo(reviewId: String, showHud:Bool = false) {
            let parameters = ["reviewId": reviewId,"showsLoading":showHud] as [String : Any]
            QNetworking.request(UGCApi.publicReadMonthReviewInfo(params: parameters).mapi) { response in
                if response.code == .success {
                    if let model = response.transform(type: ReviewExcerptListModel.self) {
                        self.mainInfoVariable.accept(model)
                    }
                } else if response.code == .deleteUGC || response.code == .shieldUGC {
                    let model = ReviewExcerptListModel()
                    model.responseType = response.code
                    self.mainInfoVariable.accept(model)
                }  else {
                    QToast(message: response.message ?? "获取数据失败")
                }
            }
        }
}
