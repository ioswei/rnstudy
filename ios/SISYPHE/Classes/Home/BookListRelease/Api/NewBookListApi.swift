//
//  NewBookListApi.swift
//  SISYPHE
//
//  Created by blank on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum NewBookListApi: SNetworkingProtocol {
    /// 主题列表-列表
    case save(parameters: [String: Any])
    var method: Moya.Method {
        switch self {
        case .save:
            return .post
//        default:
//            return .get
        }
        
    }
    
    var path: String {
        switch self {
        case .save:
            return "app-application-content-api-v2/anonymous/review/publisher/addBookList"
        }
    }
    
    var task: Task {
        switch self {
        case .save(let parameters):
            return .requestData(parameters.jsonData()!)
//        default:
//            return .requestPlain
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
//        default:
//            return false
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
