//
//  FoucsConfigApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum FoucsConfigApi: SNetworkingProtocol {
    // 获取所有分类
    case allCategory
    // 获取所有分类(榜单分类)
    case allRankListCategory
    case findInfo(params: [String: Any])
    var method: Moya.Method {
        switch self {
        case
            .allRankListCategory,
            .findInfo:
            return .post

        default:
            return .get
        }
    }

    /// 域名选择，当多域名时使用
    var domainType: DomainType {
        switch self {
        case .allCategory:
            return .fts
        default:
            return .main
        }
    }

    var path: String {
        switch self {
        case .allCategory:
            return "app/uploadOriginal/custom/app-mall-front-category.json"
        case .allRankListCategory:
            return "app-application-mall-api-v2/anonymous/category/front-classified-category-list"
        case .findInfo:
            return "app-application-common-api-v2/anonymous/reminder/findInfo"
        }
    }

    var task: Task {
        switch self {
        case let .findInfo(params: params):
            return .requestData(params.jsonData()!)
        case .allCategory,
             .allRankListCategory:
            return .requestPlain
        }
    }

    // 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    var cachedPath: String {
        switch self {
        case .allRankListCategory:
            return path
        default:
            return ""
        }
    }

    var cachedParameters: [String: Any]? {
        switch self {
        default:
            return nil
        }
    }

    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .allRankListCategory:
            // 获取所有分类(榜单分类) 1d
            return 60 * 60 * 24
        default:
            return 0
        }
    }
}
