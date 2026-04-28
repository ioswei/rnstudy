//
//  ThemeAPI.swift
//  SISYPHE
//
//  Created by Link on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import SwiftUI
import UIKit

enum ThemeAPI: SNetworkingProtocol {
    /// 主题列表-列表
    case topicList(parameters: [String: Any])
    /// 主题搜索
    case topicSearch(parameters: [String: Any])
    ///主题详情页
    case topicDetail(params: [String: Any])
    ///主题详情页-列表
    case topicDetailPage(params: [String: Any])
    ///主题主页-最近浏览
    case topicHistory(params: [String: Any])
    ///订阅主题
    case subscribeTheme(params: [String: Any])
    ///取消订阅主题
    case unSubscribeTheme(params: [String: Any])
    
    var method: Moya.Method {
        switch self {
        default:
            return .post
        }
    }

    var path: String {
        switch self {
        case .topicDetailPage:
            return "app-application-mall-api-v2/anonymous/topic/topic-detail-page-v2"
        case .topicDetail:
            return "app-application-mall-api-v2/anonymous/topic/topic-detail"
        case .topicList:
            return "app-application-mall-api-v2/anonymous/topic/topic-list"
        case .topicSearch:
            return "app-application-mall-api-v2/anonymous/topic/search"
        case .topicHistory:
            return "app-application-mall-api-v2/topic/topic-history"
        case .subscribeTheme:
            return "app-application-mall-api-v2/anonymous/topic/subscribe"
        case .unSubscribeTheme:
            return "app-application-mall-api-v2/anonymous/topic/unSubscribe"
        }
    }

    var task: Task {
        switch self {
        case .topicList(let parameters),
                .topicSearch(let parameters),
                .topicDetail(let parameters),
                .topicHistory(let parameters),
                .topicDetailPage(let parameters),
                .subscribeTheme(let parameters),
                .unSubscribeTheme(let parameters):
            return .requestData(parameters.jsonData()!)
//        case    :
//            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        default:
            return .requestPlain
        }
    }

    // 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    /// 显示loading
    var showLoading: Bool {
        switch self {
        case .topicList,
             .topicHistory,
             .topicDetail,
             .subscribeTheme,
             .unSubscribeTheme:
            return false
        default:
            return true
        }
    }

}
