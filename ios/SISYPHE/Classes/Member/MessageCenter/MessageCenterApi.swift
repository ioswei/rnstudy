//
//  MessageCenterApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum MessageCenterApi: SNetworkingProtocol {
    /// 删除消息
    case deleteMessage(params: [String: Any])
    ///获取别人评论我的消息列表
    case getCommentList(params: [String: Any])
    ///通知消息列表
    case getNoticeList(params: [String: Any])
    ///获取别人点我的的消息列表
    case getThumbupList(params: [String: Any])
    ///未读消息数量
    case queryMsgCount(params: [String: Any])
    ///APP 读消息（单条
    case readMsg(params: [String: Any])
    ///APP 读消息 根据类型，设置全部已读
    case readMsgByTag(params: [String: Any])

    var method: Moya.Method {
        switch self {
        case .deleteMessage(_),
             .readMsg(_):
            return .get

        default:
            return .post
        }
    }

    var path: String {
        switch self {
        case .deleteMessage(_):
            return "app-application-common-api-v2/common/message-internal/new/delete-msg"
        case .getCommentList(_):
            return "app-application-common-api-v2/common/message-internal/new/get-comment-list"
        case .getNoticeList(_):
            return "app-application-common-api-v2/common/message-internal/new/get-notice-list"
        case .getThumbupList(_):
            return "app-application-common-api-v2/common/message-internal/new/get-thumb-up-list"
        case .queryMsgCount(_):
            return "app-application-common-api-v2/common/message-internal/new/query-msg-count"
        case .readMsg(_):
            return "app-application-common-api-v2/common/message-internal/new/read-msg"
        case .readMsgByTag(_):
            return "app-application-common-api-v2/common/message-internal/new/read-msg-by-tag"
        }
    }

    var task: Task {
        switch self {
        case .deleteMessage(let parameters),
             .readMsg(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)

        case .getCommentList(let parameters),
             .getNoticeList(let parameters),
             .getThumbupList(let parameters),
             .queryMsgCount(let parameters),
             .readMsgByTag(let parameters):
            return .requestData(parameters.jsonData()!)
        }
    }

    //请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    ///显示loading
    var showLoading: Bool {
        switch self {
        default:
            return false
        }
    }
}
