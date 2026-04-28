//
//  ThemeViewModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QNotification


import Foundation

class ArticleViewModel: QViewModel {

    /// 详情WebView是否已经加载成功
    var webViewLoaded = false

    let detailRelay: BehaviorRelay = BehaviorRelay<ArticleDetailModel>(value: ArticleDetailModel())
    let detailHotRelay: BehaviorRelay = BehaviorRelay<ArticleDetailHot>(value: ArticleDetailHot())
    /// 书单详情
    func getBookDetail(articleId: String) {
        QNetworking.request(ArticleApi.queryArticleAppDetail(params: ["articleId": articleId]).mapi) { [weak self] (model) in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleDetailModel.self) {
                    self.detailRelay.accept(tempModel)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 文章分享成功后计次
    func getaddBookArticleListShare(bookId: String) {
        QNetworking.request(ArticleApi.getbooklistnewShare(["bookListId": bookId]).mapi) { (model) in
            if model.code == .success {
                DebugLogTool.sprint("分享计数上报成功")
            }
        }
    }

    /// 卡片分享成功后计次
    func getaddBookCardListShare(bookId: String) {
        QNetworking.request(ArticleApi.getbooklistCardShare(params: ["bookListId": bookId]).mapi) { (model) in
            if model.code == .success {
                DebugLogTool.sprint("分享计数上报成功")
            }
        }
    }

    /// 文章点赞
    func articleThumbs(articleId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        QNetworking.request(ArticleApi.addBookListThumbs(params: ["articleId": articleId, "oprType": oprType]).mapi) { (model) in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }

    ///文章收藏
    func articleCollection(articleId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        let params = ["articleId": articleId, "oprType": oprType] as [String : Any]
        QNetworking.request(ArticleApi.addBookListCollection(params: params).mapi) {(model) in
            if model.code == .success {
                if oprType == 2 {
                    NotificationCenter.default.post(name: QNotificationKey.collectionEvent.name, object: ["articleId": articleId, "isCollection":false] as [String : Any])
                } else {
                    NotificationCenter.default.post(name: QNotificationKey.collectionEvent.name, object: ["articleId": articleId, "isCollection":true] as [String : Any])
                }
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }

    ///一键购买商品列表
    let bookList: BehaviorRelay = BehaviorRelay<[ArticleGoodsModel]>(value: [])
    func getBookList(ids: [String]) {
        if bookList.value.count > 0 { return }
        QNetworking.request(ArticleApi.getBookList(params: ["spuList": ids]).mapi) { (model) in
          if model.code == .success {
            if let tempModel = model.transform(type: ArticleGoodsModel.self, data: model.data as? [Any]) {
                self.bookList.accept(tempModel)
            }
          } else {
              self.bookList.accept([])
          }
        }
    }
}
