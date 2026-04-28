//
//  BooksDetailCommentViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/1/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel
import typealias SiSYPHEBase.Function


import UIKit

enum ReviewOrderType: Int {
    case newSort = -1
    case zanTime = 1
    case collectionTime = 2
    case zanCount = 3
    case colletionCount = 4
}
/// reviewType 0-全部,1-书评,2-书摘,可用值:0,1,2
class BooksDetailCommentViewModel: QViewModel {
    var bookDigestList = [ReviewExcerptListModel]()
    var bookCommentList = [ReviewExcerptListModel]()
    
    var totalDigestVariable = BehaviorRelay<Int>(value: 0)
    var totalCommentVariable = BehaviorRelay<Int>(value: 0)
    var noDataBlock:Function?
    var totalDigestListVariable = BehaviorRelay<[ReviewExcerptListModel]>(value: [ReviewExcerptListModel]())
    private let workingGroup = DispatchGroup()
    var loadDigestAndPublicReviewDataAccomplish = false
    
    func addLoadDigestAndPublicReviewDataGroup() {
        self.workingGroup.notify(queue: DispatchQueue.main, execute: { [weak self] in
            self?.loadDigestAndPublicReviewDataAccomplish = true
            self?.noDataBlock?()
        })
    }
    
    func fetchDigestList(spuCode: String) {
        let parameters: [String: Any] = ["pageNum": 1, "pageSize": 5,"reviewType":2, "spuCode":spuCode]
        self.workingGroup.enter() // 开始
        QNetworking.request(UserApi.publicReviewPageList(parameters: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [ReviewExcerptListModel].deserialize(from: listModel?.list)
                as? [ReviewExcerptListModel] ?? [ReviewExcerptListModel]()
                self.bookDigestList = responseArray
                self.totalDigestVariable.accept(listModel?.total ?? 0)
                self.resultObject.onNext(.next(true))
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据列表失败"))
            }
            self.workingGroup.leave() // 结束
        }
    }
    
    // 获取书摘列表 0-全部,1-书评,2-书摘,可用值:0,1,2
    func fetchAllDigestList(spuCode: String, reviewOrder: ReviewOrderType,refresh: Bool = false, showsLoading: Bool = false){
        let currentPage = refresh ? 0 : (self.totalDigestListVariable.value.count - 1) / 10 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "reviewType":2, "pageSize": 10, "spuCode":spuCode]
        if reviewOrder != .newSort {
            parameters["reviewOrder"] = reviewOrder.rawValue
            parameters["orderDirection"] = "DESC"
        }
        
        QNetworking.request(UserApi.publicReviewPageList(parameters: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [ReviewExcerptListModel].deserialize(from: listModel?.list)
                as? [ReviewExcerptListModel] ?? [ReviewExcerptListModel]()
                
                if refresh {
                    self.totalDigestListVariable.accept(responseArray)
                }else{
                    var tempArray = self.totalDigestListVariable.value
                    tempArray.append(contentsOf: responseArray)
                    self.totalDigestListVariable.accept(tempArray)
                }
                
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(listModel?.hasNextPage == false ? .noMoreData : .endFooterRefresh)
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
            }
        }
    }
    
    // 获取书评列表 0-全部,1-书评,2-书摘,可用值:0,1,2
    func fetchPublicReviewPageList(spuCode: String, reviewOrder: ReviewOrderType,refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.bookCommentList.count - 1) / 10 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "reviewType":1, "pageSize": 10, "spuCode":spuCode]
        if reviewOrder != .newSort {
            parameters["reviewOrder"] = reviewOrder.rawValue
            parameters["orderDirection"] = "DESC"
        }
        self.workingGroup.enter() // 开始
        QNetworking.request(UserApi.publicReviewPageList(parameters: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [ReviewExcerptListModel].deserialize(from: listModel?.list)
                as? [ReviewExcerptListModel] ?? [ReviewExcerptListModel]()
                if refresh {
                    self.bookCommentList.removeAll()
                }
                self.bookCommentList.append(contentsOf: responseArray)
                self.totalCommentVariable.accept(listModel?.total ?? 0)
                
                self.resultObject.onNext(.next(true))
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(listModel?.hasNextPage == false ? .noMoreData : .endFooterRefresh)
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据列表失败"))
            }
            self.workingGroup.leave()
        }
    }
    
    // 商品详情页-评论-作者信息区域
    let authorInfoRelay = BehaviorRelay<[AuthorModel]>(value: [AuthorModel]())
    func queryAuthorInfo(spuCode: String) {
        let parameters = ["spuCode": spuCode]
        QNetworking.request(DiscoveryApi.authorInfo(params: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: AuthorModel.self, data: response.data as? [Any]) {
                    self.authorInfoRelay.accept(dataList)
                } else {
                    QToast(message: response.message ?? "获取作者信息区域失败")
                }
            }
        }
    }
    
    func fetchPublicReviewInfo(reviewId: String,refreshBlock: ((ReviewExcerptListModel?) -> Void)?) {
        let parameters = ["reviewId": reviewId,"showsLoading":false] as [String : Any]
        QNetworking.request(UGCApi.publicReviewInfo(params: parameters).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: ReviewExcerptListModel.self) {
                    refreshBlock?(model)
                }else{
                    refreshBlock?(nil)
                }
            }else{
                refreshBlock?(nil)
            }
        }
    }
}
