//
//  SICartoonApi.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Moya

/// 动漫馆
enum SICartoonApi: SNetworkingProtocol {
    case animeHome
    /// 底部瀑布流
    case goodsFeeds(params: [String: Any])
    
    case activityList(params: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .goodsFeeds,
             .activityList:
            return .post
        case .animeHome:
            return .get
        }
    }

    var path: String {
        switch self {
        case .goodsFeeds:
            return "app-application-mall-api-v2/anonymous/anime/feeds"
        case .animeHome:
            return "app-application-mall-api-v2/anonymous/anime/home"
        case .activityList:
            return "app-application-mall-api-v2/anonymous/anime/activity"
        }
    }

    var task: Task {
        switch self {
        case .goodsFeeds(let parameters),
             .activityList(let parameters):
            return .requestData(parameters.jsonData()!)
        case .animeHome:
            return .requestPlain
        }
    }
}
