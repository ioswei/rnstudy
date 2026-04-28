//
//  ArticleFullCategoryViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay

import UIKit

enum ArticleAllCategoryLeftUIType: Int {
    /// 书单
    case book = 0
    /// 专栏
    case column = 1
}

enum ArticleCategoryStyle: String {
    /// 书单
    case book
    /// 专栏
    case column
    /// 全部
    case all
}

class ArticleFullCategoryViewModel: QViewModel {
    static let instance = ArticleFullCategoryViewModel()
    /// 书单分类数据过滤末级分类没有挂书单
    let categoryFilterList: BehaviorRelay = BehaviorRelay<[ArticleBookListCategoryDTO]>(value: [])
    /// 书单分类数据
    let categoryList: BehaviorRelay = BehaviorRelay<[ArticleBookListCategoryDTO]>(value: [])
    /// 专栏分类数据
    let articleColumnList: BehaviorRelay = BehaviorRelay<[ArticleBookListCategoryDTO]>(value: [])
    /// 获取分类
    func fetchArticleCategory() {
        let articleCategoryListJson = QData.cache.string(forKey: QKeys.articleCategoryKey.rawValue)
        categroyListJson = articleCategoryListJson
        if let tempModel = [ArticleBookListCategoryDTO].deserialize(from: articleCategoryListJson) as? [ArticleBookListCategoryDTO] {
            self.categoryList.accept(self.filterArticleBookListCategory(filter: false, lists: tempModel))
        }
        let articleCategoryThreeFourListJson = QData.cache.string(forKey: QKeys.articleCategoryFilterKey.rawValue)
        if let tempModel = [ArticleBookListCategoryDTO].deserialize(
            from: articleCategoryThreeFourListJson
        ) as? [ArticleBookListCategoryDTO] {
            self.categoryFilterList.accept(self.filterArticleBookListCategory(filter: false, lists: tempModel))
        }
        self.queryBookListCategory()
        self.queryBookListFilterCategory()
    }

    /// 第一次读取的数据json
    var categroyListJson: String = ""
    /// 获取独立的分类数据，需要对数据改造
    func fetchAloneCategroyList() -> [ArticleBookListCategoryDTO] {
        if categroyListJson.count <= 0 {
            categroyListJson = QData.cache.string(forKey: QKeys.articleCategoryKey.rawValue)
        }
        if let tempModel = [ArticleBookListCategoryDTO].deserialize(from: categroyListJson) as? [ArticleBookListCategoryDTO] {
            return tempModel
        }
        return [ArticleBookListCategoryDTO]()
    }

    /// 查找第一级分类
    func filterCategory(by categoryId: String) -> ArticleBookListCategoryDTO? {
        if let category = self.categoryList.value.first(where: {
            if categoryId == $0.categoryId { return true }
            if $0.childNodes?.first(where: {
                if categoryId == $0.categoryId { return true }
                if ($0.childNodes?.first(where: { categoryId == $0.categoryId })) != nil {
                    return true
                }
                return false
            }) != nil {
                return true
            }
            return false
        }) {
            return category
        }
        return nil
    }

    /// 获取书单全部分类
    private func queryBookListCategory() {
        QNetworking.request(ArticleApi.getArticleCategory.mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleBookListCategoryDTO.self, data: model.data as? [Any]) {
                    self.categoryList.accept(self.filterArticleBookListCategory(filter: false, lists: tempModel))
                    QData.cache.set(string: tempModel.toJSONString() ?? "", forKey: QKeys.articleCategoryKey.rawValue)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 获取书单全部分类过滤的
    private func queryBookListFilterCategory() {
        QNetworking.request(ArticleApi.getArticleFilterCategory.mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleBookListCategoryDTO.self, data: model.data as? [Any]) {
                    self.categoryFilterList.accept(self.filterArticleBookListCategory(filter: false, lists: tempModel))
                    QData.cache.set(string: tempModel.toJSONString() ?? "", forKey: QKeys.articleCategoryFilterKey.rawValue)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 获取专栏全部分类
    private func getAllColumnCategory() {
        QNetworking.request(ArticleApi.getColumnCategory.mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleBookListCategoryDTO.self, data: model.data as? [Any]) {
                    self.articleColumnList.accept(self.filterArticleBookListCategory(filter: false, lists: tempModel))
                    QData.cache.set(string: tempModel.toJSONString() ?? "", forKey: QKeys.articleColumnCategoryDataKey.rawValue)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 子分类没有是否过滤
    /// - Parameter filter: true 过滤，false不过滤
    private func filterArticleBookListCategory(filter: Bool, lists: [ArticleBookListCategoryDTO]) -> [ArticleBookListCategoryDTO] {
        if !filter || lists.count <= 0 {
            return lists
        } else {
            var tempLists = [ArticleBookListCategoryDTO]()
            for tempItem in lists {
                if tempItem.childNodes?.count ?? 0 > 0 {
                    tempLists.append(tempItem)
                }
            }
            return tempLists
        }
    }

//    /// 过滤下级分类
//    /// - Parameters:
//    ///   - categoryCode: categoryCode
//    ///   - type: ArticleCategoryStyle
//    /// - Returns: [ArticleBookListCategoryDTO]
//    func filterArticleBookListSubCategory(categoryCode: String, type: ArticleCategoryStyle = .book) -> [ArticleBookListCategoryDTO]? {
//        if type == .book {
//            for tempItem in self.categoryList.value {
//                if tempItem.categoryId == categoryCode {
//                    return tempItem.childNodes
//                }
//            }
//        } else {
//            for tempItem in self.articleColumnList.value {
//                if tempItem.categoryId == categoryCode {
//                    return tempItem.childNodes
//                }
//            }
//        }
//        return nil
//    }
}
