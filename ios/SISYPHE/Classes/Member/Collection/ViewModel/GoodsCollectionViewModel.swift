//
//  GoodsCollectionViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import Foundation
import SiSYPHEUIKit

class GoodsCollectionViewModel: QViewModel {

    var goodsList = [GoodsResultModel]()

    var userCode: String?

    func loadCollectedGoodsList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.goodsList.count - 1) / 20 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "pageSize": 20]
        if showsLoading {
            parameters.updateValue(showsLoading, forKey: "showsLoading")
        }
        if let code = self.userCode, code != SiSYPHEAuth.userModel?.userCode {
            parameters.updateValue(code, forKey: "userCode")
        }
        QNetworking.request(BookDetailApi.personalBookCollect(params: parameters).mapi) { (response) in
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [GoodsResultModel].deserialize(from: listModel?.list)
                    as? [GoodsResultModel] ?? [GoodsResultModel]()
                if refresh {
                    self.goodsList.removeAll()
                }
                self.goodsList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))

                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 20 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.goodsList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.failed)
            }
        }
    }

    func deleteGoods(at index: Int) {
        let spuCode = self.goodsList[index].spuCode
        guard !spuCode.isEmpty else { return }
        QNetworking.request(BookDetailApi.bookCancelCollect(params: ["spuCode": spuCode]).mapi) { (response) in
            if response.code == .success {
                self.refreshObject.onNext(index)
            } else {
                SIToast.makeToast(response.message ?? "取消收藏失败", .failure)
            }
        }
    }
    
    /// 删除从店铺收藏的商品
    /// - Parameter index: 索引
    func deleteWSGoods(at index: Int) {
        let model = self.goodsList[index]
        let spuCode = self.goodsList[index].spuCode
        guard !spuCode.isEmpty else { return }
        SIWindowShoppingManager.collect(spuCode, false, model.stationCode ?? "") { response in
            if response.code == .success {
                self.refreshObject.onNext(index)
            } else {
                SIToast.makeToast(response.message ?? "取消收藏失败", .failure)
            }
        }
    }
}
