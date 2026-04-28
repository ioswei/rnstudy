//
//  WinWillThemeViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import class SiSYPHEBase.BaseListResponseModel
import enum SiSYPHEBase.SortDirection


import Foundation
import RxCocoa

class WinWillThemeViewModel: QViewModel {
    
    var category: Category?
    var stationCode = ""
    
    lazy var subCategories = BehaviorRelay<[Category]>(value: [Category]())
    lazy var categoriesGoodsList = [[GoodsResultModel]]()
    lazy var goodsListSubject = PublishSubject<Int>()
    
    func loadCategoryInfo() {
        let parameters = ["firstCategoryCode": self.category?.categoryCode ?? "", "stationCode": self.stationCode]
        QNetworking.request(VirtualStoreApi.storeAllCategoryList(params: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(type: Category.self, data: response.data as? [Any]) {
                    self.category?.childList = responseList
                    self.subCategories.accept(responseList)
                    self.categoriesGoodsList = Array(repeating: [GoodsResultModel](), count: responseList.count)
                    responseList.enumerated().forEach { (index, category) in
                        self.loadGoodsList(at: index, subCategoryCode: category.categoryCode)
                    }
                } else {
                    QToast(message: "解析主题分类失败")
                }
            } else {
                QToast(message: response.message ?? "获取主题分类失败")
            }
        }
    }
    
    func loadGoodsList(at index: Int, subCategoryCode: String) {
        if self.stationCode.isEmpty {
            return
        }
        let parameters: [String: Any] = ["stationCode": self.stationCode,
                                         "frontCategoryCode": subCategoryCode,
                                         "orderField": [SortEntity](),
                                         "orderDirection": SortDirection.ASC.rawValue,
                                         "type": 2, "pageNum": 1, "pageSize": 30]
        QNetworking.request(VirtualStoreApi.storeGoodsList(params: parameters).mapi) { response in
            if response.code == .success {
                if let baseResponse = response.transform(type: BaseListResponseModel.self),
                   let responseList = [GoodsResultModel].deserialize(from: baseResponse.list) as? [GoodsResultModel] {
                    self.categoriesGoodsList[index] = responseList
                    self.goodsListSubject.onNext(index)
                } else {
                    QToast(message: "解析分类商品失败")
                }
            } else {
                QToast(message: response.message ?? "获取分类商品失败")
            }
        }
    }
}
