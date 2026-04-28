//
//  ExclusiveViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import typealias SiSYPHEBase.Function


import RxCocoa
import UIKit

class ExclusiveViewModel: QViewModel {
    var categoryId: String = ""
    var goodsList = [ExclusiveGoodsModel]()
    var goodsCategoryList = [ExclusiveCategoryModel]()
    let bannerListRelay = BehaviorRelay<[ExclusiveBannerModel]>(value: [ExclusiveBannerModel]())

    func loadAllData(loadDataDoneBlock: (() -> Void)?) {
        let group = DispatchGroup()
        group.enter()
        fetchBannerList {
            group.leave()
        }
        group.enter()
        fetchGoodsList(refresh: true) {
            group.leave()
        }
        // 完成请求回调
        group.notify(queue: DispatchQueue.main, execute: {
            loadDataDoneBlock?()
        })
    }

    func fetchBannerList(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(IndexApi.exclusiveBanners(params: Dictionary()).mapi) { response in
            if response.code == .success {
                if let bannerList = response.transform(type: ExclusiveBannerModel.self, data: response.data as? [Any]) {
                    self.bannerListRelay.accept(bannerList)
                }
            }
            responseBlock?()
        }
    }

    func fetchGoodsCategoryList(refreshBlock: Function?) {
        QNetworking.request(IndexApi.exclusiveCategory(params: Dictionary()).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let list = response.transform(type: ExclusiveCategoryModel.self, data: response.data as? [Any]) {
                    self.goodsCategoryList = list
                    refreshBlock?()
                    return
                }
            }
            self.goodsCategoryList = [ExclusiveCategoryModel()]
            refreshBlock?()
        }
    }

    func fetchGoodsList(refresh: Bool = false, showLoading: Bool = false, responseBlock: (() -> Void)? = nil) {
        let pageSize = 10
        let currentPage = refresh ? 0 : (goodsList.count - 1) / pageSize + 1
        let parameters = ["pageNum": currentPage + 1,
                          "pageSize": pageSize,
                          "tagCode": categoryId.isEmpty ? "" : categoryId,
                          "showsLoading": showLoading] as [String: Any]
        QNetworking.request(IndexApi.exclusiveGoods(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                let dictionary = response.data as? [String: Any]
                let records = dictionary?["records"] as? [Any]
                if let array = [ExclusiveGoodsModel].deserialize(from: records) as? [ExclusiveGoodsModel] {
                    if refresh {
                        self.goodsList.removeAll()
                    }
                    self.goodsList.append(contentsOf: array)
                    let total = (dictionary?["total"] as? Int) ?? 0
                    self.refreshObject.onNext(nil)
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        if self.goodsList.count >= total {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    } else {
                        self.refreshStatus.accept(self.goodsList.count < total ?
                            .endFooterRefresh : .noMoreData)
                    }
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                    QToast(message: "独家定制商品列表数据解析失败")
                }
            } else {
                self.resultObject.onNext(.failed)
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取独家定制商品列表失败")
                }
            }
        }
        responseBlock?()
    }
}
