//
//  PersonalLikeCommentViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel

import Foundation


class PersonalLikeCommentViewModel: PersonalCommentViewModel {

    func loadPraisedCommentList(refresh: Bool = false, showsLoading: Bool = false) {
        let beginNum = refresh ? 0 : self.commentList.count
        var parameters: [String: Any] = ["beginNum": beginNum,
                                         "pageSize": 20,
                                         "type": "2",
                                         "showsLoading": showsLoading]
        if let code = self.userCode, code != (SiSYPHEAuth.userModel?.userCode ?? "") {
            parameters.updateValue(code, forKey: "userCode")
        }
        QNetworking.request(QCommentApi.personalComment(params: parameters).mapi) { (response) in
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
}
