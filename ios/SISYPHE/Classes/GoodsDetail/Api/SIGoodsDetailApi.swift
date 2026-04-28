//
//  SIGoodsDetailApi.swift
//  SISYPHE
//
//  Created by blank on 2024/10/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum SIGoodsDetailApi: SNetworkingProtocol {
    /// 获取商品详情
    case info(params: [String: Any])
    /// 商品详情页-发现-分类区域
    case belongToCategory(params: [String: Any])
    /// 登录之后刷新
    case loginSucessDataRefresh(params: [String: Any])
    /// 活动标签
    case labelList(params: [String: Any])

    var method: Moya.Method {
        switch self {
        case .info,
             .belongToCategory,
             .loginSucessDataRefresh,
             .labelList:
            return .post
        }
    }

    var path: String {
        switch self {
        case .info:
            return "app-application-mall-api-v2/anonymous/product/detail-card/get"
        case .belongToCategory:
            return "app-application-mall-api-v2/anonymous/recommend/list-by-category"
        case .loginSucessDataRefresh:
            return "app-application-mall-api-v2/product/detail-card/user-refresh"
        case .labelList:
            return "app-application-mall-api-v2/anonymous/product/detail-card/activity-info/get"
        }
    }

    var task: Task {
        switch self {
        case let .info(parameters),
             let .belongToCategory(parameters),
             let .loginSucessDataRefresh(parameters),
             let .labelList(parameters):
            return .requestData(parameters.jsonData()!)
        }
    }
}
