//
//  UGCSquareViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel
import let SiSYPHEBase.QNotification


import Foundation

class UGCSquareViewModel: QViewModel {
    
    // 书评/书摘 点赞
    func bookThumbUp(reviewId: String, _ showErrToast: Bool = false, actionBlock: ((Bool) -> Void)?) {
        let params = ["reviewId": reviewId] as [String: Any]
        QNetworking.request(UGCApi.thumbsReviewAndDigest(params: params).mapi) { model in
            if model.code == .success {                
                actionBlock?(true)
            } else {
                actionBlock?(false)
                if showErrToast {
                    QToast(message: model.message ?? "点赞失败")
                }
            }
        }
    }
    
    // 书评/书摘 收藏
    func bookCollection(reviewId: String, actionBlock: ((Bool) -> Void)?) {
        let params = ["reviewId": reviewId] as [String: Any]
        QNetworking.request(UGCApi.collectReviewAndDigest(params: params).mapi) { model in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }
    
    // 视频收藏 ===  oprType 1收藏 2取消收藏
    func videoCollection(videoId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        let params = ["videoId": videoId, "oprType": oprType] as [String: Any]
        QNetworking.request(VideoDetailApi.refreshVideoCollectionNum(parameters: params).mapi) { model in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }
    
    //视频点赞
    func videoThumbUp(videoId: String, oprType: Int = 1, actionBlock: ((Bool) -> Void)?) {
        let params = ["videoId": videoId, "oprType": oprType] as [String: Any]
        QNetworking.request(VideoDetailApi.refreshVideoThumbUpNum(parameters: params).mapi) { model in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
            }
        }
    }
    
}
