//
//  SobotGoodsViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QPageSize
import class SiSYPHEBase.BaseListResponseModel
import UIKit

class SobotGoodsViewModel: QViewModel {

    var cartItemList = [CartItemModel]()
    var collectedGoodsList = [GoodsResultModel]()

    func loadCartItemList() {
        QNetworking.request(UserApi.robotCatList.mapi) { [weak self] response in
            if response.code == .success {
                if let responseList = response.transform(type: CartItemModel.self, data: response.data as? [Any]) {
                    self?.cartItemList.removeAll()
                    self?.cartItemList.append(contentsOf: responseList)
                }
                self?.refreshObject.onNext(nil)
            } else {
                QToast(message: response.message ?? "")
            }
        }
    }

    func loadCollectedGoodsList() {
        let pageSize = QPageSize
        let currentPage = self.collectedGoodsList.count > 0 ? (self.collectedGoodsList.count - 1) / 10 + 1 : 0
        let parameters = ["pageSize": pageSize, "pageNum": currentPage + 1]
        QNetworking.request(BookDetailApi.personalBookCollect(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = response.transform(type: BaseListResponseModel.self) {
                    if let responseList = [GoodsResultModel].deserialize(from: responseModel.list) as? [GoodsResultModel] {
                        if currentPage == 0 {
                            self.collectedGoodsList.removeAll()
                        }
                        self.collectedGoodsList.append(contentsOf: responseList)
                        self.refreshObject.onNext(nil)
                    }
                    if responseModel.hasNextPage {
                        self.refreshStatus.accept(.endFooterRefresh)
                    } else {
                        self.refreshStatus.accept(.noMoreData)
                    }
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            } else {
                QToast(message: response.message ?? "获取收藏商品失败")
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
}
