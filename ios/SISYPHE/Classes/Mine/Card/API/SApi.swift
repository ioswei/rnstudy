//
//  SApi.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import UIKit
import Moya

enum SApi: SNetworkingProtocol {
   
    ///  上报点击储值卡
    case upReportClick(params: [String: Any])
    /// 获取储值卡功能点飘红
    case findCardRed
    
    var method: Moya.Method {
        switch self {
        case .findCardRed:
            return .get
        default:
            return .post
        }
        
    }
    
    var path: String {
        switch self {
        case .findCardRed:
            return "app-application-common-api-v2/floating/guide/query"
        case .upReportClick:
            return "app-application-common-api-v2/floating/guide/confirm"
        }
    }
    
    var task: Task {
        switch self {
        case .upReportClick(let parameters):
            return .requestData(parameters.jsonData()!)
        case .findCardRed:
            return .requestPlain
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
        default:
            return false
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
