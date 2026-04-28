//
//  CommentListViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification

import UIKit


/// 评论列表展示规则
enum CommentShowRule: Int {
    ///规则1.1
    case all = 10
    ///规则1.2
    case showFive = 5
    ///规则2
    case showTwo = 2
    ///规则3
    case showZero = 0
}

enum CommentListNetType: Int, HandyJSONEnum {
    /// 默认
    case normal = 1
    ///最新
    case new = 2
    ///分享
    case share = 3
}

enum CommentActionType: Int, HandyJSONEnum {
    /// 添加评论
    case add = 0
    /// 删除评论
    case delete = 1
    /// 举报
    case report = 2
    /// 点赞
    case like = 3
    /// 请求数据
    case request = 4
    /// 没有更多数据
    case noData = 5
}

struct CommentActionModel {
    var type: CommentActionType = .add
    var insetIndex: Int?
    init() {

    }
}
class CommentListViewModel: CommentListBaseViewModal {

    var mainInfoVariable = BehaviorRelay<CommentSubjectModel>(value: CommentSubjectModel())//顶部主信息
    var totalVariable = BehaviorRelay<Int>(value: 0)//热门

//    var displayHotMore: Bool = false //是否展示热门加载更多

//    let maxHotPage = 55 //热门评论最多55条,一页5条
//    var addParentCode = ""//添加评论时,热门和最新联动

    override init() {
        super.init()
    }
    
    //refType (integer, optional): 关联类型 1文章2阅历3商品4千闻千问
    func getAppCommentMainInfo(_ refId: String, _ refType: Int ,_ type: CommentListNetType, _ verification: Bool = false) {
        var params = [String: Any]()
        params["refId"] = refId
        params["refType"] = refType
        QNetworking.request(QCommentApi.getAppCommentMainInfo(params: params, isVerificationRule: verification).mapi) {[weak self] (model) in
            guard let self = self else { return }
            if model.code == .netLost {
                self.isLoadNoData = false
                self.resultObject.onNext(.lost)//去掉上拉或下拉动画
                return
            }
            if model.code == .success {
                if let model = model.transform(type: CommentSubjectModel.self) {
                    self.mainInfoVariable.accept(model)
                } else {
                    let model = CommentSubjectModel()
                    model.refId = "-1"
                    model.refType = CommentRefType(rawValue: refType) ?? .article
                    self.mainInfoVariable.accept(model)
                }
            } else if model.code == .cancle {
                self.isLoadNoData = false
                self.resultObject.onNext(.failed)
            } else {
                self.isLoadNoData = false
                self.resultObject.onNext(.toast(model.message ?? "请求失败"))
                self.resultObject.onNext(.failed)
            }
        }
    }

    //oprType 操作类型 1点赞 2取消点赞
    func commentThumbup(_ commentCode: String, _ oprType: Int) {//点赞
        var params = [String: Any]()
        params["commentCode"] = commentCode
        params["oprType"] = oprType
        QNetworking.request(QCommentApi.commentThumbup(params: params).mapi) { (model) in

            if model.code == .netLost { return }
            if model.code == .success {
//                let listModel = self.commentList
//                for model in listModel where model.commentCode == commentCode {
//                        if oprType == 1 {//点赞
//                            model.hasThumbsUp = 0
//                            model.thumbsUp += 1
//                        } else {//取消点赞
//                            model.hasThumbsUp = 1
//                            model.thumbsUp -= 1
//                        }
//                }
//                self.commentListVariable.value = listModel
            } else {
                self.resultObject.onNext(.toast(model.message ?? "操作失败"))
            }
        }
    }

    func addComment(_ content: String, _ parentCode: String, _ refId: String, _ refType: Int) {//点赞
        var params = [String: Any]()
        params["content"] = content
        params["parentCode"] = parentCode
        params["refId"] = refId
        params["refType"] = refType

        QNetworking.request(QCommentApi.addComment(params: params).mapi) { (model) in

            if model.code == .netLost { return }

            if model.code == .success {
                // 通过父级评论id查找当前评论，判断当前评论是1级还是2级，然后再插入数据，处理数据后渲染
                let total = self.totalVariable.value
                self.totalVariable.accept(total + 1)
                var insetIndex: Int?
                if let tempModel = model.transform(type: CommentListModel.self) { // 将评论插入响应数据
                    var commentList: [CommentListModel] = []
                    commentList.append(contentsOf: self.commentListVariable.value)
                    if parentCode.int == 0 { // 顶级评论
                        if self.commentList.count == 0 {
                            self.commentList.insert(tempModel, at: 0)
                            commentList.insert(tempModel, at: 0)
                        } else {
                            for index in 0 ..< self.commentList.count {
                                let commentModel = self.commentList[index]
                                // 插入置顶之后
                                if !commentModel.top {
                                    insetIndex = index
                                    break
                                }
                            }
                            self.commentList.insert(tempModel, at: insetIndex ?? 0)
                            commentList.insert(tempModel, at: insetIndex ?? 0)
                        }
                    }else{
                        let codes = parentCode.split(separator: "-")
                        let parentCodeNew = "\(codes[0])"
                        
                        for index in 0..<self.commentList.count {
                            let item = self.commentList[index]
                            if item.commentCode == parentCodeNew {
                                if item.showMore == true {
                                    item.showMore = false
                                    tempModel.showMore = true
                                }
                                break
                            }
                        }
                        
                        self.handleAddCommentData(tempModel: tempModel, commentCode: parentCodeNew)
                    }
                    /// 刷新页 面数据
                    self.commentListVariable.accept(commentList)
                }
                var actionItem = CommentActionModel()
                actionItem.type = .add
                actionItem.insetIndex = insetIndex
                self.resultObject.onNext(.next(actionItem))
                self.resultObject.onNext(.toast(model.message ?? "发布评论成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "发布评论失败"))
            }
        }
    }
    
    
    func delComment(_ commentCode: String, _ parentCode: String, showMore: Bool, refId: String, refType: Int) {
        var params = [String: Any]()
        params["commentCode"] = commentCode
        QNetworking.request(QCommentApi.delComment(params: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                // 刷新评论条数
                self.getCommentTotalCount(refId: refId, refType: refType)
                
                if parentCode == "0" {
                    self.commentList = self.commentList.filter {$0.commentCode != commentCode && $0.parentCode != commentCode}
                }else{
                    for index in 0..<self.commentList.count {
                        let item = self.commentList[index]
                        if item.commentCode == commentCode {
                            if index > 0 && showMore{ // 当前删除模型有加载更多
                                let preItem = self.commentList[index-1]
                                preItem.showMore = true
                            }
                            item.parentOneLevelItem?.allReply -= 1
                            self.commentList.remove(at: index)
                            break
                        }
                    }
                }
                
                self.commentListVariable.accept(self.commentList)
                self.resultObject.onNext(.toast(model.message ?? "删除评论成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "删除评论失败"))
            }
        }

    }
    
    /// 递归找到并插入对应数据
    func handleAddCommentData(tempModel: CommentListModel,commentCode :String) {
        for index in 0..<self.commentList.count {
            let comentItem = self.commentList[index]
            if comentItem.commentCode == commentCode {
                if comentItem.parentCode == "0" { // 1级评论
                    comentItem.allReply += 1
                    tempModel.parentOneLevelItem = comentItem /// 给子value
                    self.commentList.insert(tempModel, at: index+1)
                }else{// 子评论，取出父评论，然后再插入
                    self.handleAddCommentData(tempModel: tempModel, commentCode: comentItem.parentCode)
                }
                break
            }
        }
    }

    func reportComment(_ commentCode: String, _ tipoffCode: String, _ tipoffReason: String) {//点赞
        var params = [String: Any]()
        params["commentCode"] = commentCode
        params["tipoffCode"] = tipoffCode
        params["tipoffReason"] = tipoffReason
        QNetworking.request(QCommentApi.tipoffComment(params: params).mapi) { (model) in

            if model.code == .netLost { return }

            if model.code == .success {
                self.resultObject.onNext(.toast(model.message ?? "感谢您的举报"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "举报失败"))
            }
        }
    }
    
    // 评论数量更新
    func getCommentTotalCount(refId: String, refType: Int, _ verification: Bool = false) {
        QNetworking.request(QCommentApi.getAppMainCommentCount(params: ["refId": refId, "refType": refType], isVerificationRule: verification).mapi) { (model) in
            if model.code == .success {
                if let count = model.data as? Int {
                    self.totalVariable.accept(count)
                }
            }
        }
    }

}
