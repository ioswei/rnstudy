//
//  CommentListBaseViewModal.swift
//  SISYPHE
//
//  Created by Link on 2022/1/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit

/// 分享模型和评论列表模型基类
class CommentListBaseViewModal: QViewModel {
    var commentListVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]())//评论列表
    var commentList = [CommentListModel]() // 评论列表1.4.6
    
    var pageNum: Int = 1
    var pageSize: Int = 10
    
    var isLoadNoData = false
    
    /// 是否为分享
    var isShare: Bool = false
    

    //
    
    /// 获取评论列表一级
    /// - Parameters:
    ///   - refId: 关联ID
    ///   - refType: 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频 13（活动，西西弗30周年活动） 15（重磅商品详情页）
    ///   - type: 类型 1默认 2最新 3热门
    ///   - isLoadMore: 是否加载更多
    ///   - isTop: 精选是否置顶（1：置顶 不传或者0为不置顶）
    ///   - isCalender: 是否为阅历评论
    func getCommentList(_ refId: String, _ refType: Int, _ type: CommentListNetType, _ isLoadMore: Bool, _ isTop: Bool = false, _ isCalender: Bool =  false) {
        if isLoadMore {
            self.pageNum += 1
        }else{
            self.pageNum = 1
        }
        var params = [String: Any]()
        params["type"] = type.rawValue
        params["pageNum"] = pageNum
        params["pageSize"] = pageSize
        params["refId"] = refId
        params["refType"] = refType
        if isTop == true {
            params["top"] = 1
        }
        let api: QApiTarget?
        if isCalender {
            api = QCommentApi.getCalenderAppAllComment(params: params).mapi
        } else {
            api = QCommentApi.getAppAllComment(params: params).mapi
        }
        guard let api = api else { return }
        QNetworking.request(api) { (model) in
            if model.code == .netLost {
                self.resultObject.onNext(.lost)//去掉上拉或下拉动画
                return
            }
            if model.code == .success {
                self.isLoadNoData = true
                guard var array = model.transform(type: CommentListModel.self, data: model.data?["records"] as? [Any]) else { return  }
                
                //如果是阅历分享，需要对 未审核通过的评论 进行筛除
                if refType == 2 && self.isShare {
                    array = array.filter({ $0.auditStatus == .success })
                }
                
                if isLoadMore {//加载更多
                    for comment in array {
                        comment.showRule = .showZero
                        self.commentList.append(comment)
                        if comment.allReply > 0 {// 最后一个子集评论
                            comment.showMore = true
                        }
                    }
                    
                    var list = self.commentListVariable.value
                    list.append(contentsOf: array)
                    self.commentListVariable.accept(list)
                } else {
                    //如果是阅历分享，需要对 未审核通过的评论 进行筛除
                    if refType == 2 && self.isShare {
                        for comment in array {
                            comment.childComments = comment.childComments.filter({ $0.auditStatus == .success })
                        }
                    }
                    self.handleDealCommentList(modal: model, array: array)
                    self.commentListVariable.accept(array)
                }
                
                if self.commentListVariable.value.count >= model.total {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                }
            } else if model.code == .cancle {
                self.resultObject.onNext(.refresh(true))//隐藏下拉加载
            } else {
                self.resultObject.onNext(.refresh(true))//隐藏下拉加载
                self.resultObject.onNext(.toast(model.message ?? "评论获取失败"))
            }
        }
    }
    
    /// 将数据通过不同规则包装成对应数据
    func handleDealCommentList(modal: QModel, array:[CommentListModel]){
        /**
         规则一：若二级评论数≤10时，则一次性加载全部二级评论，并将目标评论锚点至屏幕中间位置+高亮2秒；
         规则二：若二级评论数>10，且目标评论在第1-5时，则一次性加载1-10条二级评论，并将目标评论锚点至屏幕中间位置+高亮2秒；
         规则三：若二级评论数>10，且目标评论在第5之后，则加载前两条二级评论，再取目标评论的前面5条和后面5条评论，前面仍有评论时进行折叠，并将目标评论锚点至屏幕中间位置+高亮2秒；（往前展开，每次5条）*/
        self.commentList.removeAll()
        if modal.total <= 5 {
            var totalCount = modal.total
            for commentItem in array {
                totalCount += commentItem.allReply
            }
            
            if totalCount <= 10 { // 规则1.1
                for comment in array {
                    self.commentList.append(comment) // 插入1级评论
                    if comment.childComments.count != 0 {
                        for index in 0..<comment.childComments.count {
                            let subComment = comment.childComments[index]
                            subComment.parentOneLevelItem = comment// 给子value
                            self.commentList.append(subComment)// 插入子集评论
                        }
                    }
                }
            }else{ // 规则1.2
                for comment in array {
                    comment.showRule = .showFive
                    self.commentList.append(comment)
                    if comment.childComments.count != 0 {
                        for index in 0..<comment.childComments.count {
                            let subComment = comment.childComments[index]
                            subComment.showRule = .showFive
                            subComment.parentOneLevelItem = comment /// 给子value
                            self.commentList.append(subComment)
                            
                            if index == CommentShowRule.showFive.rawValue-1 {// 最后一个子集评论
                                subComment.showMore = comment.allReply > CommentShowRule.showFive.rawValue
                                break
                            }
                        }
                    }
                }
            }
        }else if modal.total <= 10 { // 规则二
            for comment in array {
                comment.showRule = .showTwo
                self.commentList.append(comment)
                if comment.childComments.count != 0 {
                    for index in 0..<comment.childComments.count {
                        let subComment = comment.childComments[index]
                        subComment.showRule = .showTwo
                        subComment.parentOneLevelItem = comment /// 给子value
                        self.commentList.append(subComment)
                        
                        if index == CommentShowRule.showTwo.rawValue-1 {// 最后一个子集评论
                            subComment.showMore = comment.allReply > CommentShowRule.showTwo.rawValue
                            break
                        }
                    }
                }
            }
        }else{ // 规则三
            for comment in array {
                comment.showRule = .showZero
                self.commentList.append(comment)
                if comment.allReply > 0 {// 最后一个子集评论
                    comment.showMore = true
                }
            }
        }
    }
}
