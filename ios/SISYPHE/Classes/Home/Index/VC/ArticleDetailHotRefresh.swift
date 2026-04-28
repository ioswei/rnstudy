//
//  ArticleDetailHotRefresh.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import RxSwift
import Foundation
import NSObject_Rx

protocol ArticleHotDataUpdateProtocol: NSObjectProtocol {
    func dataHotUpdate(bolck: (()->Void)?)
}

protocol ArticelCardCellUpdateProtocol: NSObjectProtocol {
    var model: ArticleListModel? {get set}
}

class ArticleDetailHotRefresh: NSObject {
    static let single = ArticleDetailHotRefresh()
    private var tableView: UITableView?
    private var collectionView: UICollectionView?
    var apiSortType: ArticleSortType = .timeDesc
    
    func articleDataHotUpdateCollectionView(by collectionView: UICollectionView?) {
        self.collectionView = nil
        self.collectionView = collectionView
        if let collectionView = self.collectionView {
            let visibleCells = collectionView.visibleCells
            visibleCells.forEach { (itemCell) in
                if let cardCell = itemCell as? ArticelCardCellUpdateProtocol,
                   let articelModel = cardCell.model, articelModel.articleId.count > 0 {
                    QNetworking.request(ArticleApi.queryArticleAppDetailHot(params: ["articleId": articelModel.articleId]).mapi) { (model) in
                        if model.code == .success {
                            if let hotModel = model.transform(type: ArticleDetailHot.self) {
                                if hotModel.articleId == articelModel.articleId {
                                    articelModel.commentNum = hotModel.commentNum
                                    articelModel.collectionNum = hotModel.collectionNum
                                    articelModel.thumbsUpNum = hotModel.thumbsUpNum
                                    cardCell.model = articelModel
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    func articleDataHotUpdateTableView(by tableView: UITableView?) {
        self.tableView = nil
        self.tableView = tableView
        if let tableView = self.tableView {
            let visibleCells = tableView.visibleCells
            visibleCells.forEach { (itemCell) in
                if let cardCell = itemCell as? ArticelCardCellUpdateProtocol,
                   let articelModel = cardCell.model, articelModel.articleId.count > 0 {
                    QNetworking.request(ArticleApi.queryArticleAppDetailHot(params: ["articleId": articelModel.articleId]).mapi) { (model) in
                        if model.code == .success {
                            if let hotModel = model.transform(type: ArticleDetailHot.self) {
                                if hotModel.articleId == articelModel.articleId {
                                    articelModel.commentNum = hotModel.commentNum
                                    articelModel.collectionNum = hotModel.collectionNum
                                    articelModel.thumbsUpNum = hotModel.thumbsUpNum
                                    cardCell.model = articelModel
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    required override init() {

    }
}
