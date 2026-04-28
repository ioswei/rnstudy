//
//  PersonalLikeDynamicViewModel.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import UIKit

class PersonalLikeDynamicViewModel: QViewModel {
    var reviewList = [ReviewExcerptListModel]()
    var userCode: String?
    func loadPraisedDynamicList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.reviewList.count - 1) / 10 + 1
        let parameters: [String: Any] = ["pageNum": currentPage + 1,
                                         "pageSize": 10,
                                         "thumbs": true,
                                         "getBookInfo": true,
                                         "getThumbsInfo": true,
                                         "getUserInfo": true,
                                         "userCode": userCode ?? "",
                                         "reviewOrder": "1",
                                         "orderDirection": "DESC"]
        QNetworking.request(UserApi.publicReviewPageList(parameters: parameters).mapi) { (response) in
            if response.code == .success {
                let model = response.transform(type: BaseListResponseModel.self)
                let responseArray = [ReviewExcerptListModel].deserialize(from: model?.list)
                as? [ReviewExcerptListModel] ?? [ReviewExcerptListModel]()
                if refresh {
                    self.reviewList.removeAll()
                }
                
                self.reviewList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))
                
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 10 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.reviewList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取动态点赞列表失败"))
            }
        }
    }
    
    func reportReview(code: String, tipoffCode: String, reason: String) {
        let parameters = ["reviewId": code, "tipoffCode": tipoffCode, "tipoffReason": reason]
        QNetworking.request(QCommentApi.tipoffReview(params: parameters).mapi) { response in
            if response.code == .success {
                QToast(message: response.message ?? "感谢您的举报")
            } else {
                QToast(message: response.message ?? "举报失败")
            }
        }
    }
    
    func removeReview(code: String, at index: Int) {
        QNetworking.request(UserApi.deleteReview(parameters: ["reviewId": code]).mapi) { response in
            if response.code == .success {
                self.reviewList.remove(at: index)
                self.resultObject.onNext(.refresh(index))
                QToast(message: response.message ?? "删除成功")
            } else {
                QToast(message: response.message ?? "删除失败")
            }
        }
    }
    
    func commentThumbUp(at index: Int) {
        let model = self.reviewList[index]
        if model.reviewType == .video {
            //取消视频点赞
            self.deleteVideo(at: index)
            return
        }
        let reviewId = model.reviewType == .excerpt ? model.reviewAbstract.reviewId : model.reviewComment.reviewId
        let parameters: [String: Any] = ["reviewId": reviewId]
        QNetworking.request(UserApi.thumbsReview(parameters: parameters).mapi) { response in
            if response.code == .success {
            } else {
            }
        }
    }
    
    //取消视频点赞
    func deleteVideo(at index: Int, selected: Bool = false) {
        let videoId = self.reviewList[index].reviewVideo.videoId
        QNetworking.request(VideoDetailApi.refreshVideoThumbUpNum(parameters:  ["videoId": videoId, "oprType": selected ? "1" : "2"]).mapi) { model in
            if model.code == .success {
                
            } else {
                
            }
        }
    }
    
}
