//
//  CommentDetailViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import UIKit

/// 请求方向
enum FetchListDirection: String {
    case up = "UP"
    case down = "DOWN"
}

/// 请求列表类型
enum FetchListType: Int {
    case top = 0 // 头部前10条
    case anchorUp = 1 // 锚点向上
    case anchorDown = 2 // 锚点向下
}

class CommentDetailViewModel: QViewModel {
    var mainInfoVariable = BehaviorRelay<CommentSubjectModel>(value: CommentSubjectModel()) // 顶部主信息
    var detailVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]()) // 详情
    var allListVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]()) // 全部评论列表

    var fristListVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]()) // 前两个评论列表
    var anchorUpVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]()) // 锚点上方评论列表
    var anchorDownVariable = BehaviorRelay<[CommentListModel]>(value: [CommentListModel]()) // 锚点下方评论列表

    var addCommentVariable = BehaviorRelay<CommentListModel>(value: CommentListModel()) // 新增评论实体

    var totalVariable = BehaviorRelay<Int>(value: 0) // 全部回复

    var pageSize = 10
    var isLoadNoData = false

    override init() {
        super.init()
    }

    func getAppCommentDetail(_ commentCode: String) {
        var params = [String: Any]()
        params["commentCode"] = commentCode
        QNetworking.request(QCommentApi.getAppCommentDetail(params: params).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .netLost {
                self.isLoadNoData = false
                self.resultObject.onNext(.lost) // 去掉上拉或下拉动画
                return
            }
            if model.code == .success {
                if let model = model.transform(type: CommentListModel.self) {
                    if model.appCommentMainDTO.refId == nil {
                        let subjectModel = CommentSubjectModel()
                        subjectModel.refId = "-1"
                        subjectModel.refType = model.refType
                        self.mainInfoVariable.accept(subjectModel)
                    } else {
                        self.mainInfoVariable.accept(model.appCommentMainDTO)
                    }

                    self.detailVariable.accept([model])
                    self.totalVariable.accept(model.allReply)
                }
//                self.getListComment(commentCode, false)

            } else {
                self.isLoadNoData = false
                self.resultObject.onNext(.toast(model.message ?? "请求失败"))
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 获取一级评论下的评论列表
    /// - Parameters:
    ///   - id: 当前所取评论id
    ///   - ids: 排除的id数组
    ///   - parentCommentCode: 一级评论
    ///   - contains: 是否包含当前评论
    ///   - stepLength: 步长
    ///   - direction: 方向
    func getListComment(commentCode: String, ids: [Int], parentCommentCode: String, contains: Bool = false, stepLength: Int, type: FetchListType = .top, _ isLoadMore: Bool, _ isAdd: Bool = false) {
        var params = [String: Any]()
        params["contains"] = contains
        if commentCode.count != 0 {
            params["commentCode"] = commentCode
        }
        if ids.count != 0 {
            params["ids"] = ids
        }
        params["parentCommentCode"] = parentCommentCode
        params["stepLength"] = stepLength
        switch type {
        case .anchorUp:
            params["direction"] = "UP"
        default:
            params["direction"] = "DOWN"
        }

        QNetworking.request(QCommentApi.getSingleCommentList(params: params).mapi) { model in

            if model.code == .netLost {
                self.resultObject.onNext(.lost) // 去掉上拉或下拉动画
                return
            }

            if model.code == .success {
                self.isLoadNoData = true
                guard let array = model.transform(type: CommentListModel.self, data: model.data as? [Any]) else { return }
                switch type {
                case .top:
                    if isLoadMore { // 加载更多
                        var allList = self.allListVariable.value
                        allList.append(contentsOf: array)
                        self.allListVariable.accept(allList)
                        if array.count < stepLength {
                            self.resultObject.onNext(.refresh(true))
                        } else {
                            self.resultObject.onNext(.refresh(false))
                        }
                    } else {
                        self.allListVariable.accept(array)
                        if array.count < stepLength {
                            self.resultObject.onNext(.refresh(true))
                        } else {
                            self.resultObject.onNext(.refresh(false))
                        }
                    }

                case .anchorUp:
                    self.anchorUpVariable.accept(array)
                    if array.count < stepLength {
                        var model = CommentActionModel()
                        model.type = .noData
                        self.resultObject.onNext(.next(model))
                    }
                case .anchorDown:
                    self.anchorDownVariable.accept(array)
                    if array.count < stepLength {
                        self.resultObject.onNext(.refresh(true))
                    } else {
                        self.resultObject.onNext(.refresh(false))
                    }
                }

//                if isAdd {
//                    var model = CommentActionModel()
//                    model.type = .add
//                    self.resultObject.onNext(.next(model))
//                }

            } else {
                self.resultObject.onNext(.refresh(true)) // 隐藏下拉加载
                self.resultObject.onNext(.toast(model.message ?? "最新评论获取失败"))
            }
        }
    }

//    func getListComment(_ parentCommentCode: String, _ isLoadMore: Bool, _ isAdd: Bool = false) {
//
//        var params = [String: Any]()
//        params["beginNum"] = isLoadMore ? self.allListVariable.value.count : 0
//        params["pageSize"] = pageSize
//        params["parentCommentCode"] = parentCommentCode
//        QNetworking.request(QCommentApi.getAppSingleComment(params: params).mapi) { (model) in
//
//            if model.code == .netLost {
//                self.resultObject.onNext(.lost)//去掉上拉或下拉动画
//                return
//            }
//
//            if model.code == .success {
//                self.isLoadNoData = true
//                guard let array = model.transform(type: CommentListModel.self, data: model.data?["list"] as? [Any]) else { return  }
//                if isLoadMore {//加载更多
//                    self.allListVariable.value.append(contentsOf: array)
//                } else {
//                    self.allListVariable.value = array
//                }
//
//                if self.allListVariable.value.count >= model.total {
//                    self.resultObject.onNext(.refresh(true))
//                } else {
//                    self.resultObject.onNext(.refresh(false))
//                }
//                if isAdd {
//                    var model = CommentActionModel()
//                    model.type = .add
//                    self.resultObject.onNext(.next(model))
//                }
//
//            } else {
//                self.resultObject.onNext(.refresh(true))//隐藏下拉加载
//                self.resultObject.onNext(.toast(model.message ?? "最新评论获取失败"))
//            }
//        }
//    }

    func delComment(_ commentCode: String, _ isTopCell: Bool, isUnfold: Bool) {
        var params = [String: Any]()
        params["commentCode"] = commentCode
        QNetworking.request(QCommentApi.delComment(params: params).mapi) { model in

            if model.code == .netLost { return }

            if model.code == .success {
                if isTopCell {
                    self.getAppCommentDetail(commentCode)
                } else {
                    if isUnfold == false {
                        let newArray = self.allListVariable.value.filter { $0.commentCode != commentCode }
                        self.allListVariable.accept(newArray)
                    }
                }
                self.totalVariable.accept(self.totalVariable.value - 1)
                self.resultObject.onNext(.toast(model.message ?? "删除评论成功"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "删除评论失败"))
            }
        }
    }

    // oprType 操作类型 1点赞 2取消点赞
    func commentThumbup(_ commentCode: String, _ oprType: Int) { // 点赞
        var params = [String: Any]()
        params["commentCode"] = commentCode
        params["oprType"] = oprType
        QNetworking.request(QCommentApi.commentThumbup(params: params).mapi) { model in

            if model.code == .netLost { return }
            if model.code == .success {
            } else {
                self.resultObject.onNext(.toast(model.message ?? "操作失败"))
            }
        }
    }

    func addComment(_ content: String, _ parentCode: String, _ refId: String, _ refType: Int) { // 点赞
        var params = [String: Any]()
        params["content"] = content
        params["parentCode"] = parentCode
        params["refId"] = refId
        params["refType"] = refType
        QNetworking.request(QCommentApi.addComment(params: params).mapi) { model in

            if model.code == .netLost { return }

            if model.code == .success {
                if let tempModel = model.transform(type: CommentListModel.self) { // 将评论插入响应数据
                    // 刷新页 面数据
                    self.addCommentVariable.accept(tempModel)
                }
                var actionItem = CommentActionModel()
                actionItem.type = .add
                self.resultObject.onNext(.next(actionItem))
                self.resultObject.onNext(.toast(model.message ?? "发布评论成功"))
                self.totalVariable.accept(self.totalVariable.value + 1)
            } else {
                self.resultObject.onNext(.toast(model.message ?? "发布评论失败"))
            }
        }
    }

    func reportComment(_ commentCode: String, _ tipoffCode: String, _ tipoffReason: String) { // 点赞
        var params = [String: Any]()
        params["commentCode"] = commentCode
        params["tipoffCode"] = tipoffCode
        params["tipoffReason"] = tipoffReason
        QNetworking.request(QCommentApi.tipoffComment(params: params).mapi) { model in

            if model.code == .netLost { return }

            if model.code == .success {
                self.resultObject.onNext(.toast(model.message ?? "感谢您的举报"))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "举报失败"))
            }
        }
    }
}
