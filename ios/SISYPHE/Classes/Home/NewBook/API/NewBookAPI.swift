//
//  NewBookAPI.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

/// 新品速递
enum NewBookAPI: SNetworkingProtocol {
    /// 头部banner
    case queryTopBanner(parameters: [String: Any])
    /// 商品类型筛选
    case queryScreenType(parameters: [String: Any])
    /// 底部新品列表
    case queryBooksList(parameters: [String: Any])
    /// 商品列表
    case queryGoodsList(parameters: [String: Any])

    /// 请求方法
    var method: Moya.Method {
        switch self {
        case .queryScreenType(parameters: _),
             .queryTopBanner(parameters: _),
             .queryBooksList(parameters: _),
             .queryGoodsList(parameters: _):
            return .post
//        default:
//            return .get
        }
    }

    /// 缓存路径
    var cachedPath: String {
        switch self {
        case .queryScreenType:
            return path
        default:
            return ""
        }
    }

//    /// 缓存过期时长（秒）
//    var cacheExpireSeconds: TimeInterval {
//        switch self {
//        case .queryScreenType:
//            return 5 * 60
//        default:
//            return 0
//        }
//    }

    /// 请求地址
    var path: String {
        switch self {
        case .queryTopBanner:
            return "app-application-mall-api-v2/anonymous/new-goods/list-popularity-new"
        case .queryScreenType:
            return "app-application-mall-api-v2/anonymous/new-goods/list-front-category"
        case .queryBooksList:
            return "app-application-mall-api-v2/anonymous/new-goods/page-new"
        case .queryGoodsList:
            return "app-application-mall-api-v2/anonymous/new-goods/page-popularity-new"
        }
    }

    /// 请求任务
    var task: Task {
        switch self {
        case let .queryTopBanner(parameters),
             let .queryScreenType(parameters),
             let .queryBooksList(parameters),
             let .queryGoodsList(parameters):
            return .requestData(parameters.jsonData()!)
//        default:
//            return .requestPlain
        }
    }

    /// 参数编码方式
    var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(
                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    /// 是否显示HUD
    var showLoading: Bool {
        switch self {
        case .queryBooksList(let parameters):
            return parameters["showLoading"] as? Bool ?? false
        case .queryGoodsList:
            return true
        default:
            return false
        }
    }
}
