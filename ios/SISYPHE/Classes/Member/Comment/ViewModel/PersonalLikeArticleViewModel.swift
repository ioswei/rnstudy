//
//  PersonalLikeArticleViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import Foundation

class PersonalLikeArticleViewModel: QViewModel {

    var articleList = [ArticleListModel]()

    var userCode: String?

    func loadArticleList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.articleList.count - 1) / 20 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1,
                                         "pageSize": 20,
                                         "showsLoading": showsLoading ,
                                         "releaseChannel": 0,
                                         "onlyRelease": false]

        if let code = self.userCode, code != (SiSYPHEAuth.userModel?.userCode ?? "") {
            parameters.updateValue(code, forKey: "userCode")
            parameters.updateValue(true, forKey: "onlyRelease")
        }
        QNetworking.request(ArticleApi.getThumbArticleList(params: parameters).mapi) { (response) in
            if response.code == .success {
               let model = response.transform(type: BaseListResponseModel.self)
               let responseArray = [ArticleListModel].deserialize(from: model?.list)
                as? [ArticleListModel] ?? [ArticleListModel]()
                if refresh {
                    self.articleList.removeAll()
                }
                self.articleList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))

                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 20 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.articleList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取文章列表失败"))
            }
        }
    }

    func deleteArticle(at index: Int) {
        let model = self.articleList[index]
        QNetworking.request(ArticleApi.addBookListThumbs(params: ["articleId": model.articleId, "oprType": "2"]).mapi) { (response) in
            if response.code == .success {
                self.resultObject.onNext(.refresh(index))
            } else {
                self.resultObject.onNext(.toast(response.message ?? "取消点赞失败"))
            }
        }
    }
    
}
