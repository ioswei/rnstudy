//
//  StoreAPI.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum StoreAPI: SNetworkingProtocol {
    /// 城市列表
    case cityList
    case newCityList
    /// 可销售的城市列表
    case saleableCityList(params: [String: Any])

    var method: Moya.Method {
        switch self {
        case .cityList,
             .newCityList:
            return .get
        case .saleableCityList:
            return .post
        }
    }

    var path: String {
        switch self {
        case .cityList:
            return "app-application-content-api-v2/anonymous/mirror/station/cities"
        case .newCityList:
            return "app-application-content-api-v2/anonymous/mirror/station/cities-v2"
        case .saleableCityList:
            return "app-application-content-api-v2/anonymous/mirror/station/saleable-city"
        }
    }

    var task: Task {
        switch self {
        case .cityList,
             .newCityList:
            return .requestPlain
        case .saleableCityList(params: let parameter):
            return .requestData(parameter.jsonData()!)
        }
    }

    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    var showLoading: Bool {
        return true
    }

    var cachedPath: String {
        switch self {
        case .cityList,
             .newCityList:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        return nil
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .cityList,
             .newCityList:
            return 30 * 60
        default:
            return 0
        }
    }
}
