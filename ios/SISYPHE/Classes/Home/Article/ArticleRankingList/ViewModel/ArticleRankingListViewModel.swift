//
//  ChoicenessAllBookListViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/1/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import Foundation
enum ArticleSortType: NSString {
    //时间降序
    case timeDesc
    //时间升序
    case timeAsc
    //热度降序
    case heatDesc
    //热度升序
    case heatAsc
}

class ArticleRankingListViewModel: QViewModel {
    let articleList: BehaviorRelay = BehaviorRelay<[ArticleListModel]>(value: [])
    var pageNum: Int = 1
    let pageSize: Int = 10

    /// 根据类目获取文章列表
    /// - Parameters:
    ///   - isRefresh: true
    ///   - categoryId: categoryId 分类链路没有时传
    ///   - categoryPath: categoryPath 分类链路，-分隔，优先传 ,
    ///   - style: ArticleCategoryStyle
    ///   - releaseChannel: 文章发布渠道 0其他 1聚焦首页 2商品详情页 3搜索 4频道页 ,
    ///   - sort: 排序 TIME时间倒序 HEAT热度倒序 = ['TIME', 'HEAT'],
    func fetchArticleList(isRefresh: Bool = false,
                          categoryId: String,
                          categoryPath: String,
                          style: ArticleCategoryStyle = .book,
                          releaseChannel: Int = 0,
                          sort: ArticleSortType = .timeDesc) {
        self.pageNum = (isRefresh ? 1 :  self.pageNum )
        var params = ["pageNum": self.pageNum,
                      "pageSize": self.pageSize,
                      "releaseChannel": releaseChannel,
                      "style": style.rawValue,
                      "categoryId": categoryId,
                      "categoryPath": categoryPath,
                      "onlyRelease": true] as [String : Any]
        switch sort {
        case .timeDesc:
            params.updateValue([["sortEnum" : "TIME", "sortType" : "DESC"]], forKey: "sort")
        case .timeAsc:
            params.updateValue([["sortEnum" : "TIME", "sortType" : "ASC"]], forKey: "sort")
        case .heatDesc:
            params.updateValue([["sortEnum" : "HEAT", "sortType" : "DESC"]], forKey: "sort")
        case .heatAsc:
            params.updateValue([["sortEnum" : "HEAT", "sortType" : "ASC"]], forKey: "sort")
        }
        QNetworking.request(ArticleApi.getArticleList(params: params).mapi) { (model) in
            if model.code == .success {
                if  let dict = model.data as? NSDictionary,
                    let list =  dict["records"],
                    let hasNextPage = dict["hasNextPage"] as? Bool {
                    let isLastPage = !hasNextPage
                    if let tempModel = model.transform(type: ArticleListModel.self, data: list as? [Any]) {
                        if !isRefresh {
                            var data = self.articleList.value
                            data.append(contentsOf: tempModel)
                            self.articleList.accept(data)
                        } else {
                            self.articleList.accept(tempModel)
                        }

                        if self.pageNum == 1 {
                            self.refreshStatus.accept(.endHeaderRefresh)
                        } else {
                            self.refreshStatus.accept(.endFooterRefresh)
                        }
                        if isLastPage {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    }
                    self.pageNum += 1
                }
            } else {
                if self.pageNum == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
}

