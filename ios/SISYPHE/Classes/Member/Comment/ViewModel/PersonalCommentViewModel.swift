//
//  PersonalCommentViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import Foundation
import UIKit

class PersonalCommentViewModel: QViewModel {
    var commentList = [CommentListModel]()

    var userCode: String?

    func loadCommentList(refresh: Bool = false, showsLoading: Bool = false) {
        let beginNum = refresh ? 0 : commentList.count
        var parameters: [String: Any] = ["beginNum": beginNum,
                                         "pageSize": 20,
                                         "type": "1",
                                         "showsLoading": showsLoading]
        if let code = userCode, code != (SiSYPHEAuth.userModel?.userCode ?? "") {
            parameters.updateValue(code, forKey: "userCode")
        }
        QNetworking.request(QCommentApi.myComment(params: parameters).mapi) { response in
            if response.code == .success {
                let model = response.transform(type: BaseListResponseModel.self)
                let responseArray = [CommentListModel].deserialize(from: model?.list)
                    as? [CommentListModel] ?? [CommentListModel]()
                if refresh {
                    self.commentList.removeAll()
                }

                /// 处理我的评论数据
                for commentItem in responseArray {
                    commentItem.calculateCommentCellHeight()
                }

                self.commentList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 20 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.commentList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取评论列表失败"))
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }

    func commentThumbUp(at index: Int) {
        let model = commentList[index]
        let operation = model.hasThumbsUp == 0 ? 1 : 2
        let parameters: [String: Any] = ["commentCode": model.commentCode,
                                         "oprType": operation]
        QNetworking.request(QCommentApi.commentThumbup(params: parameters).mapi) { response in
            if response.code == .success {
//                if operation == 2 {
//                    model.thumbsUp -= 1
//                    model.hasThumbsUp = 1
//                } else {
//                    model.thumbsUp += 1
//                    model.hasThumbsUp = 0
//                }
//                self.commentList[index] = model
//                self.refreshObject.onNext(index)
//                if operation == 1 {
//                    // QToast(message: "点赞成功")
//                } else {
////                    QToast(message: "取消点赞成功")
//                }
            } else {
                if operation == 1 {
                    // QToast(message: "点赞失败")
                }
            }
        }
    }

    func reportComment(code: String, tipoffCode: String, reason: String) {
        let parameters = ["commentCode": code, "tipoffCode": tipoffCode, "tipoffReason": reason]
        QNetworking.request(QCommentApi.tipoffComment(params: parameters).mapi) { response in
            if response.code == .success {
                QToast(message: response.message ?? "感谢您的举报")
            } else {
                QToast(message: response.message ?? "举报失败")
            }
        }
    }

    func deleteComment(code: String, at index: Int) {
        QNetworking.request(QCommentApi.delComment(params: ["commentCode": code]).mapi) { response in
            if response.code == .success {
                self.commentList.remove(at: index)
                self.resultObject.onNext(.refresh(index))
                QToast(message: response.message ?? "删除评论成功")
            } else {
                QToast(message: response.message ?? "删除评论失败")
            }
        }
    }
}
