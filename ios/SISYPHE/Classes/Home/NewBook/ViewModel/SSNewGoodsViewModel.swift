//
//  SSNewGoodsViewModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class SSNewGoodsViewModel: QViewModel {
    let dataGoodsVariable = BehaviorRelay<SSNGoodsResultModel>(value: SSNGoodsResultModel())
    let bookCategroys = BehaviorRelay<[SSNBookModel]>(value: [SSNBookModel]())
    let bannerCategroys = BehaviorRelay<[GoodsResultModel]>(value: [GoodsResultModel]())

    /// 分类类型(1:图书 2:文创 3:少儿)
    var categoryType: SSNewGoodsRootVCType = SSNewGoodsRootVCType.book
    /// 前台类目编码
    var frontCategoryCode: String = ""

    /// 获取头部banner
    func getQueryTopBanner() {
        let parameters: [String: Any] = ["categoryType": categoryType.rawValue,
                                         "frontCategoryCode": frontCategoryCode]
        QNetworking.request(NewBookAPI.queryTopBanner(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let tempModel = response.transform(type: GoodsResultModel.self, data: response.data as? [Any]) {
                    self.bannerCategroys.accept(tempModel)
                }
            } else {
                self.bannerCategroys.accept([GoodsResultModel]())
                QToast(message: response.message ?? "获取人气新品商品列表失败")
            }
        }
    }

    /// 获取筛选类型
    func getQueryScreenType() {
        QNetworking.request(NewBookAPI.queryScreenType(parameters: ["categoryType": categoryType.rawValue]).mapi) { response in
            if response.code == .success {
                if var tempModel = response.transform(type: SSNBookModel.self, data: response.data as? [Any]) {
                    let allModel = SSNBookModel()
                    allModel.name = "全部"
                    allModel.frontCategoryCode = ""
                    tempModel.insert(allModel, at: 0)
                    self.bookCategroys.accept(tempModel)
                }
            } else {
                self.bookCategroys.accept([SSNBookModel]())
                QToast(message: response.message ?? "获取新品速递前台类目列表失败")
            }
        }
    }

    /// 获取新书列表
    func getQueryTypeBooksList(firstPage: Bool = true) {
        let pageNum = firstPage ? 1 : dataGoodsVariable.value.pageNum + 1
        let pram: [String: Any] = ["frontCategoryCode": frontCategoryCode,
                                   "pageNum": pageNum,
                                   "pageSize": "10",
                                   "categoryType": categoryType.rawValue,
                                   "showLoading": firstPage]
        QNetworking.request(NewBookAPI.queryBooksList(parameters: pram).mapi) { response in
            if response.code == .success {
                if let tempModel = response.transform(type: SSNGoodsResultModel.self) {
                    if !firstPage {
                        let data = self.dataGoodsVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsVariable.accept(data)
                    } else {
                        self.dataGoodsVariable.accept(tempModel)
                    }
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                }
            } else {
                if pageNum <= 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
                QToast(message: response.message ?? "获取新品商品分页列表失败")
            }
        }
    }
}
