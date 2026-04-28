//
//  SobotApi.swift
//  SISYPHE
//
//  Created by blank on 2024/1/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Moya
import UIKit

enum SobotApi: SNetworkingProtocol {
    /// 记录会话日志
    case customerServiceSessionWriteLog(params: [String: Any])

    var path: String {
        switch self {
        case .customerServiceSessionWriteLog:
            return "app-application-mall-api-v2/customerservice/session/write-log"
        }
    }

    var task: Task {
        switch self {
        case .customerServiceSessionWriteLog(let parameters):
            return .requestData(parameters.jsonData()!)
        }
    }

    var method: Moya.Method {
        return .post
    }

    
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    var showLoading: Bool {
        return false
    }
    
    var cachedPath: String {
        return ""
    }

    var cachedParameters: [String: Any]? {
        return nil
    }

    var cacheExpireSeconds: TimeInterval {
        return 0
    }
}
