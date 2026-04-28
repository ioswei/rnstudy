//
//  SIChildrenApi.swift
//  SISYPHE
//
//  Created by blank on 2025/1/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Moya

/// 童书馆
enum SIChildrenApi: SNetworkingProtocol {
    case home
    /// 底部瀑布流
    case goodsFeeds(params: [String: Any])

    var method: Moya.Method {
        switch self {
        case .goodsFeeds:
            return .post
        case .home:
            return .get
        }
    }

    var path: String {
        switch self {
        case .home:
            return "app-application-mall-api-v2/anonymous/child/v2/home"
        case .goodsFeeds:
            return "app-application-mall-api-v2/anonymous/child/v2/goodsPage"
        }
    }

    var task: Task {
        switch self {
        case .goodsFeeds(let parameters):
            return .requestData(parameters.jsonData()!)
        case .home:
            return .requestPlain
        }
    }
}
