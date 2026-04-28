//
//  FilterGoodsApi.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum FilterGoodsApi: SNetworkingProtocol {
    
    case filterGoodsApi

    var method: Moya.Method {
        switch self {
        case .filterGoodsApi:
            return .get
//        default:
//            return .post
        }
        
    }
    
    var path: String {
        switch self {
        case .filterGoodsApi:
            return "app-application-mall-api-v2/anonymous/recommend/get_goods_filter_enum"
        }
    }
    
    var task: Task {
        return .requestPlain
    }
    
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    var showLoading: Bool {
        switch self {
        case .filterGoodsApi:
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
