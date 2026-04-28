//
//  ArticleRefreshCountMgr.swift
//  SISYPHE
//
//  Created by Link on 2022/8/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCollectionCell
import class SiSYPHEBase.BaseCell
import UIKit

class ArticleRefreshCountMgr: NSObject {
    static let single = ArticleRefreshCountMgr()
    static let nullArticleModel = ArticleListModel()
    var articleCell: BaseCell?
    var articleCollectionCell: BaseCollectionCell?
    lazy var jumpArticleModel: ArticleListModel = ArticleRefreshCountMgr.nullArticleModel
    
    func nextArticleDetail(cell: Any, model: ArticleListModel, pageName: String) {
        jumpArticleModel = model
        if (cell as AnyObject).isKind(of: BaseCell.self) {
            articleCell = cell as? BaseCell
            articleCollectionCell = nil
        } else if (cell as AnyObject).isKind(of: BaseCollectionCell.self) {
            articleCell = nil
            articleCollectionCell = cell as? BaseCollectionCell
        }
        
        if model.style == .video {
            let vc = VideoDetailVC()
            vc.videoId = model.articleId
            QLink.link(vc)
        }else{
            let detailVC = ArticleDetailVC()
            detailVC.OriginPage_Pvar = pageName
            detailVC.articleId = model.articleId
            QLink.link(detailVC)
        }
        
    }

    func articleDataRefreshData() {
        if jumpArticleModel.articleId.count > 0 {
            let apiRequset = ArticleApi.queryArticleAppDetailHot(params: ["articleId": jumpArticleModel.articleId]).mapi
            if jumpArticleModel.style == .video { // 视频需要单独查询
                self.videoDataRefreshData()
                return
            }
            QNetworking.request(apiRequset) { model in
                if model.code == .success {
                    if let hotModel = model.transform(type: ArticleDetailHot.self) {
                        if hotModel.articleId == self.jumpArticleModel.articleId {
                            self.jumpArticleModel.viewNum = hotModel.viewNum
                            self.jumpArticleModel.thumbsUpNum = hotModel.thumbsUpNum
                            self.jumpArticleModel.collectionNum = hotModel.collectionNum
                            self.articleCell?.model = self.jumpArticleModel
                            self.articleCollectionCell?.model = self.jumpArticleModel
                            self.jumpArticleModel = ArticleRefreshCountMgr.nullArticleModel
                        }
                    }
                }
            }
        }
    }
    
    func videoDataRefreshData() {
        let apiRequset = ArticleApi.queryVideoAppDetailHot(params: ["videoId": [jumpArticleModel.articleId]]).mapi
        QNetworking.request(apiRequset) { model in
            if model.code == .success {
                if let array = model.transform(type: ArticleListModel.self, data: model.data as? [Any]) {
                    let hotModel = array.first ?? ArticleListModel()
                    if hotModel.videoId == self.jumpArticleModel.articleId {
                        self.jumpArticleModel.viewNum = hotModel.viewNum
                        self.jumpArticleModel.thumbsUpNum = hotModel.thumbsUpNum
                        self.jumpArticleModel.collectionNum = hotModel.collectionNum
                        self.articleCell?.model = self.jumpArticleModel
                        self.articleCollectionCell?.model = self.jumpArticleModel
                        self.jumpArticleModel = ArticleRefreshCountMgr.nullArticleModel
                    }
                }
            }
        }
    }
}
