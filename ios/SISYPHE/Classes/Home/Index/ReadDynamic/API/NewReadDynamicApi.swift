//
//  NewReadDynamicApi.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya


/// 新建阅读状态API
enum NewReadDynamicApi: SNetworkingProtocol {
    case save(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .save:
            return .post
        }
        
    }
    
    var path: String {
        switch self {
        case .save:
            return "app-application-content-api-v2/anonymous/review/publisher/addTrends"
        }
    }
    
    var task: Task {
        switch self {
        case .save(let parameters):
            return .requestData(parameters.jsonData()!)
        }
    }
    
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    var showLoading: Bool {
        switch self {
        case .save:
            return true
        }
    }

    var cachedPath: String {
        return ""
    }
    
    var cachedParameters: [String : Any]? {
        return nil
    }
    
    var cacheExpireSeconds: TimeInterval {
        return 0
    }
}
