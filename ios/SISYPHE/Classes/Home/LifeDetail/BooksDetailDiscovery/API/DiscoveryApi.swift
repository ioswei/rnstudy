//
//  DiscoveryApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2023/1/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum DiscoveryApi: SNetworkingProtocol {
    /// 商品详情页-发现-作者信息区域
    case authorInfo(params: [String: Any])
    /// 商品详情页-发现-多版本区域
    case multiVersion(params: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .authorInfo,
                .multiVersion:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .authorInfo:
            return "app-application-mall-api-v2/anonymous/goods/v2/list-author-info-by-spu"
        case .multiVersion:
            return "app-application-mall-api-v2/anonymous/goods/v2/page-multi-version-by-spu"
        }
    }
    
    var task: Task {
        switch self {
        case let .authorInfo(parameters),
            let .multiVersion(parameters):
            return .requestData(parameters.jsonData()!)
        }
    }
    
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    var showLoading: Bool {
        switch self {
        case .authorInfo,
                .multiVersion:
            return false
        }
    }
}
