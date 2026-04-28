//
//  AIChatApi.swift
//  SISYPHE
//
//  Created by blank on 2024/11/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Foundation
import UIKit
import Moya

enum AIChatApi: SNetworkingProtocol {
    
    ///获取用户信息
    case getUserInfo
    ///根据用户定位查询门店
    case queryStationByLocation(params: [String: Any])
//    /// 用户引导信息
//    case userGuide
    ///获取商品搜索结果
    case chatSearchByKey(params: [String: Any])
    /// 动态问题
    case dynamicProblem(params: [String: Any])
//    /// 获取会话详情
//    case historyDetail(params: [String: Any])
    /// 删除历史
    case historyDelete(params: [String: Any])
    /// 历史列表
    case historyPage(params: [String: Any])
    /// 商品维度AI动态问题(逛店)
    case storeVisitProductAiDynamicProblem(params: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .queryStationByLocation,
                .chatSearchByKey,
                .historyDelete,
                .historyPage,
                .storeVisitProductAiDynamicProblem:
            return .post
        default:
            return .get
        }
    }
    
    var path: String {
        switch self {
        case .getUserInfo:
            return "app-application-common-api-v2/mine/statistics"
        case .queryStationByLocation:
            return "app-application-common-api-v2/anonymous/ai/station/by-user-location/query"
//        case .userGuide:
//            return "app-application-common-api-v2/anonymous/common/chat/userGuide"
        case .chatSearchByKey:
            return "app-application-common-api-v2/anonymous/common/chat/fetch"
        case .dynamicProblem:
            return "app-application-common-api-v2/anonymous/common/chat/dynamicProblem"
//        case .historyDetail:
//            return "app-application-common-api-v2/anonymous/common/chat/history/detail"
        case .historyDelete:
            return "app-application-common-api-v2/anonymous/common/chat/history/delete"
        case .historyPage:
            return "app-application-common-api-v2/anonymous/common/chat/history/page"
        case .storeVisitProductAiDynamicProblem:
            return "app-application-content-api-v2/anonymous/store-visit/product-ai-dynamic-problem/query"
        }
    }
    
    var task: Task {
        switch self {
        case .queryStationByLocation(let parameters),
                .historyDelete(let parameters),
                .chatSearchByKey(let parameters),
                .historyPage(let parameters),
                .storeVisitProductAiDynamicProblem(let parameters):
            return .requestParameters(parameters: parameters, encoding: JSONEncoding.default)
        case .dynamicProblem(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        default:
            return .requestPlain
        }
        
    }
    
    //请求参数类型
    private var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .queryStationByLocation:
            return VerificationRule(path: true, parameters: false)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
    
}
