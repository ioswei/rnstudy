//
//  UGCDetailViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class UGCDetailViewModel: QViewModel {
    var refType: CommentRefType = .article
    
    var mainInfoVariable = BehaviorRelay<ReviewExcerptListModel>(value: ReviewExcerptListModel())
    
    /// 推荐更多 书摘书评
    var recommendMoreInfo = BehaviorRelay<UGCRecomMoreModel>(value: UGCRecomMoreModel())
    
    func fetchPublicReviewInfo(reviewId: String, showHud:Bool = false) {
        
        if self.refType == .readMonth || self.refType == .bookList {
            ///阅读月 书单 动态详情
            self.fetchReadMonthDetailInfo(reviewId: reviewId, showHud: showHud)
            return
        }
        
        let parameters = ["reviewId": reviewId,"showsLoading":showHud] as [String : Any]
        QNetworking.request(UGCApi.publicReviewInfo(params: parameters).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: ReviewExcerptListModel.self) {
                    self.mainInfoVariable.accept(model)
                }
            } else if response.code == .deleteUGC || response.code == .shieldUGC {
                let model = ReviewExcerptListModel()
                model.responseType = response.code
                self.mainInfoVariable.accept(model)
            }  else {
                QToast(message: response.message ?? "获取数据失败")
            }
        }
    }
    
    //MARK: - v1.13.0 推荐更多
    func getMoreRecommendReviewInfo(reviewId: String) {
        let parameters = ["reviewId": reviewId] as [String : Any]
        QNetworking.request(UGCApi.getMoreRecommendReviewInfo(params: parameters).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: UGCRecomMoreModel.self) {
                    self.recommendMoreInfo.accept(model)
                }
            } else {
                QToast(message: response.message ?? "获取数据失败")
            }
        }
    }
    
    //MARK: - 阅读月活动获取详情
    func fetchReadMonthDetailInfo(reviewId: String, showHud:Bool = false,responseBlock: (() -> Void)? = nil) {
        let parameters = ["reviewId": reviewId,"showsLoading":showHud] as [String : Any]
        QNetworking.request(UGCApi.publicReadMonthReviewInfo(params: parameters).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: ReviewExcerptListModel.self) {
                    self.mainInfoVariable.accept(model)
                }
            } else if response.code == .deleteUGC || response.code == .shieldUGC {
                let model = ReviewExcerptListModel()
                model.responseType = response.code
                self.mainInfoVariable.accept(model)
            }  else {
                QToast(message: response.message ?? "获取数据失败")
            }
        }
    }
    
}
