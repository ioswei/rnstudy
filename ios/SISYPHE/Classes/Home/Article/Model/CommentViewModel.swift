//
//  CommentViewModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/12/3.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import RxSwift
import RxRelay
import Foundation

class CommentViewModel: QViewModel {
    var booklistId: String?
    var commentId: String?

    let dataVariable = Variable<CommentData>(CommentData())
    let dataChildVariable = Variable<CommentData>(CommentData())

    /// - Parameter firstPage: 是否是第一页
    /// - Parameter type: 1:一级评论列表 2 二级评论列表
    func commentList(firstPage: Bool = true, type: Int = 1) {
//        guard booklistId != nil else {
//            return
//        }
        let offet = type == 1 ? self.dataVariable.value.pageNum : self.dataChildVariable.value.pageNum
        let pageNum = firstPage ? 1 : offet + 1
        let pageSize = 10
        let taget: QApiTarget = (type == 1) ? ThemeApi.booklistComment(params: ["bookId": booklistId ?? "", "pageNum": pageNum, "pageSize": pageSize]).mapi : ThemeApi.booklistChildComment(params: ["commentId": commentId ?? "", "pageNum": pageNum, "pageSize": pageSize]).mapi

        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: CommentData.self) {
                  if !tempModel.isFirstPage {
                    let data = type == 1 ? self.dataVariable.value : self.dataChildVariable.value
                      data.list = data.list! + tempModel.list!
                      data.pageNum = tempModel.pageNum
                    if  type == 1 {
                        self.dataVariable.value = data
                    } else {
                        self.dataChildVariable.value = data
                    }
                  } else {
                    if  type == 1 {
                       self.dataVariable.value = tempModel
                    } else {
                       self.dataChildVariable.value = tempModel
                    }
                  }

                  if tempModel.isLastPage {
                      self.refreshStatus.value = .endFooterRefresh
                      self.refreshStatus.value = .endHeaderRefresh
                      self.refreshStatus.value = .noMoreData
                   } else if tempModel.isFirstPage {
                      self.refreshStatus.value = .endHeaderRefresh
                  } else {
                      self.refreshStatus.value = .endFooterRefresh
                  }
                }
            }
          }
      }

    func addComment(_ content: String) {
        guard booklistId != nil else {
            return
        }

        QNetworking.request(ThemeApi.addComment(params: ["bookId": booklistId!, "content": content]).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                self.commentList(firstPage: true, type: 1)
            } else {
                QToast(message: model.message ?? "评论失败")
            }
        }
    }

    func relpayComment(_ content: String, _ commentId: String?) {
        guard  commentId != nil else {
            return
        }
        QNetworking.request(ThemeApi.replyComment(params: ["repliedCommentId": commentId!, "content": content]).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                self.commentList(firstPage: true, type: 2)
            } else {
                QToast(message: model.message ?? "回复失败")
            }
        }
    }

    ///  点赞 取消点赞
    /// - Parameter id: 评论id
    /// - Parameter type: 1 : 一级评论中点赞, 2 : 二级评论点赞 3:评论详情头部点赞

    func like(_ commentModel: CommentModel, completed: ((_ m: CommentModel) -> Void)?) {
        QNetworking.request(ThemeApi.addBookListCommentThumbs(params: ["booklistCommentId": commentModel.commentID!]).mapi) { (model) in
              if model.code == .success {
//                if type == 3 {
//                    self.fetchCommentDetail(id)
//                }
//                else {
//                   self.commentList(firstPage: true, type:type)
//                }

                commentModel.isThumb = !commentModel.isThumb
                if  commentModel.isThumb {
                    commentModel.thumbCount += 1
                } else {
                    commentModel.thumbCount -= 1
                }

                //
                let dict = model.data as? NSDictionary
                guard dict?.allValues.count ?? 0 > 0 else {
                    completed?(commentModel)
                    return
                }
                let count = dict?.object(forKey: "count")
                commentModel.thumbCount = count as? Int ?? 0
                completed?(commentModel)
            }
        }
    }

    let deleteResultReplay = BehaviorRelay<Bool>(value: false)
    func deleteComment(_ commentId: String?, _ type: Int = 1) {
        guard commentId != nil else {
            return
        }
         QNetworking.request(ThemeApi.deleteComment(params: ["commentId": commentId!]).mapi) { (model) in
               if model.code == .success {
                 self.deleteResultReplay.accept(true)
                 self.commentList(firstPage: true, type: type)
             }
         }
     }

    let detailVariable = Variable<CommentModel>(CommentModel())

    func fetchCommentDetail(_ commentId: String?) {
        guard commentId != nil else {
            return
        }
        QNetworking.request(ThemeApi.fetchCommentDetail(params: ["commentId": commentId!])
            .mapi) { (model) in
              if model.code == .success {
                if let tempModel = model.transform(type: CommentModel.self) {
                    self.detailVariable.value = tempModel
                }
            }
        }
    }
}
