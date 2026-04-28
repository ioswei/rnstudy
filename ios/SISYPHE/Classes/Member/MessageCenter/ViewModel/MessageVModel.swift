//
//  MessageVModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QNotification
import UIKit

enum MessageUIType: Int {
    ///无
    case none = -1
    ///官方消息
    case official = 0
    ///私信消息
    case privacy = 1
}

enum MessageCenterResponNextEventType: Int, HandyJSONEnum {
    ///无
    case none = 0
    ///删除消息
    case deleteMessage = 1
    ///刷新消息
    case refreshMessage = 2
    ///标为已读
    case readMessage = 3
}


/// MessageVModel
class MessageVModel: QViewModel {

    var dataModels = [MessageModel]()
    ///评论消息列表
    var commentDataModels = [MessageModel]()
    ///点赞消息列表
    var thumbsUpDataModels = [MessageModel]()
    ///消息数量
    var tagCounts = [MessageNumberModel]()
    var pageNum: Int = 1
    var pageSize = 10

    
    override init() {
        super.init()
    }

    /// 全部标为已读
    /// - Parameter tagList: tagList
    func fetchQueryAllReadMsgByTag(tagList: [Int] = []) {

        if !SiSYPHEAuth.isSignIn {
            return
        }

        QNetworking.request(MessageCenterApi.readMsgByTag(params: ["tagList": tagList]).mapi) { (model) in
            if model.code == .success {
                self.resultObject.onNext(.next(MessageCenterResponNextEventType.readMessage))
            } else {
                QToast(message: model.message ?? "设置全部消息已读失败")
            }
        }
    }
    
    /// 全部标记已读,通过block方式返回
    func fetchBlockAllReadMsgByTag(tagList: [Int] = [], callBlock:((Bool) -> Void)? = nil) {

        if !SiSYPHEAuth.isSignIn {
            return
        }

        QNetworking.request(MessageCenterApi.readMsgByTag(params: ["tagList": tagList]).mapi) { (model) in
            if model.code == .success {
                callBlock?(true)
            } else {
                callBlock?(false)
            }
        }
    }

    /// 单条标为已读
    /// - Parameter tagList: tagList
    func  fetchQuerySingleReadMsgByTag(msgModel: MessageModel, index: Int, messageType: MessageType) {
        if msgModel.status == 1 || msgModel.messageId.isEmpty == true {
            return
        }
        QNetworking.request(MessageCenterApi.readMsg(params: ["id": msgModel.messageId]).mapi) { (model) in
            if model.code == .success {
                switch messageType {
                case .official,
                     .member,
                     .order,
                     .system:
                    if index <= self.dataModels.count - 1 {
                        let messsageModel = self.dataModels[index]
                        if msgModel.messageId == messsageModel.messageId {
                            messsageModel.status = 1
                            self.dataModels[index] = messsageModel
                        }
                    }
                case .commentMy:
                    if index <= self.commentDataModels.count - 1 {
                        let messsageModel = self.commentDataModels[index]
                        if messsageModel.tag == messageType && msgModel.messageId == messsageModel.messageId {
                            messsageModel.status = 1
                            self.commentDataModels[index] = messsageModel
                        }
                    }
                case .thubmsUpMy:
                    if index <= self.thumbsUpDataModels.count - 1 {
                        let messsageModel = self.thumbsUpDataModels[index]
                        if messsageModel.tag == messageType && msgModel.messageId == messsageModel.messageId {
                            messsageModel.status = 1
                            self.thumbsUpDataModels[index] = messsageModel
                        }
                    }
                default:
                    break
                }
                self.resultObject.onNext(.refresh(MessageCenterResponNextEventType.readMessage))
            } else {
                QToast(message: model.message ?? "设置全部消息已读失败")
            }
        }
    }

    /// 查询消息数
    /// - Parameter tagList: tagList
    /// - Returns: 数量
    func fetchQueryMessageCuont(tagList: [MessageType] = []) -> Int {
        if tagList.count == 1 {
            if let messageNumberModel = self.tagCounts.first(where: {$0.tag == tagList.first}) {
                return messageNumberModel.num
            }
        } else if tagList.count > 1{
            var messageCount: Int = 0
            for typeTag in tagList {
                if let messageNumberModel = self.tagCounts.first(where: {$0.tag == typeTag}) {
                    messageCount += messageNumberModel.num
                }
            }
            return messageCount
        }
        return 0
    }

    /// 获取评论我的列表
    /// - Parameters:
    ///   - isRefresh: isRefresh
    ///   - isComment: isComment
    func getCommentOrThumbsUpList(_ isRefresh: Bool = false, _ isComment: Bool = true) {
        if isRefresh {
            self.pageNum = 1
        }
        let params = ["pageNum": self.pageNum, "pageSize": pageSize] as [String : Any]
        var target = MessageCenterApi.getCommentList(params: params).mapi
        if !isComment {
            target = MessageCenterApi.getThumbupList(params: params).mapi
        }
        QNetworking.request(target) { (model) in
            if model.code == .success {
                var resultList = [Any]()
                if isComment {
                    if self.pageNum == 1 {
                        self.commentDataModels.removeAll()
                    }
                    if let dataList = model.data?["records"] as? [Any],
                       let array = model.transform(type: MessageModel.self, data: dataList) {
                        let filterArray = array.filter({ $0.appComment.refType != .bookDigest && $0.appComment.refType != .bookComment })
                        self.commentDataModels.append(contentsOf: filterArray)
                        resultList = filterArray
                    }
                } else {
                    if self.pageNum == 1 {
                        self.thumbsUpDataModels.removeAll()
                    }
                    if let dataList = model.data?["records"] as? [Any],
                       let array = model.transform(type: MessageModel.self, data: dataList) {
                        let filterArray = array.filter({ $0.linkType != QNewLinkType.REVIEW_RESOURCES })
                        self.thumbsUpDataModels.append(contentsOf: filterArray)
                        resultList = filterArray
                    }
                }

                if resultList.count <= 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.pageNum += 1
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.toast(model.message ?? "消息获取失败"))
            }
        }
    }
    /// 删除消息
    /// - Parameter messageId: 消息ID
    func deleteMessage(_ messageId: String = "") {
        if messageId.isEmpty == true {
            QToast(message: "消息ID为空")
            return
        }
        QNetworking.request(MessageCenterApi.deleteMessage(params: ["id": messageId]).mapi) { (model) in
            if model.code == .success {
                self.resultObject.onNext(.next(MessageCenterResponNextEventType.deleteMessage))
                QToast(message: model.message ?? "删除消息成功")
            } else {
                QToast(message: model.message ?? "删除消息失败")
            }
        }
    }


    /// 未读消息数量
    /// - Parameter tagList: 类型
    func queryMsgCount(_ tagList: [Int] = [Int]()) {
        
        if !SiSYPHEAuth.isSignIn {
            return
        }
        
        let params = ["tagList": tagList]
        QNetworking.request(MessageCenterApi.queryMsgCount(params: params).mapi) { (model) in
            if model.code == .success {
                if tagList.count > 0 {
                    if let tagCounts = model.data?["tagCounts"] as? [Any],
                       let array = model.transform(type: MessageNumberModel.self, data: tagCounts) {
                        self.tagCounts.removeAll()
                        self.tagCounts.append(contentsOf: array)
                        self.resultObject.onNext(.next(MessageCenterResponNextEventType.refreshMessage))
                    }
                }
            }
        }
    }

    /// 获取通知消息列表
    /// - Parameters:
    ///   - isRefresh: 是否是刷新
    ///   - tagList: 类型
    func getNoticeList(_ isRefresh: Bool = false, _ tagList: [Int] = [Int](), _ isEmptyViewRefresh: Bool = true) {
        if isRefresh {
            self.pageNum = 1
        }
        let params = ["pageNum": self.pageNum, "pageSize": pageSize, "tagList": tagList, "isEmptyViewRefresh": isEmptyViewRefresh] as [String : Any]
        QNetworking.request(MessageCenterApi.getNoticeList(params: params).mapi) { (model) in
            if model.code == .success {
                if self.pageNum == 1 {
                    self.dataModels.removeAll()
                }
                var resultList = [Any]()
                if let dataList = model.data?["records"] as? [Any],
                   let array = model.transform(type: MessageModel.self, data: dataList) {
                    self.dataModels.append(contentsOf: array)
                    resultList = array
                }

                if resultList.count <= 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.pageNum += 1
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
//                self.resultObject.onNext(.toast(model.message ?? "消息获取失败"))
            }
        }
    }
    
}

