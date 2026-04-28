//
//  ChildrenApi.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/9.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum ChildrenApi: SNetworkingProtocol {
    /// 少儿馆排行榜列表一级页面
    case childRankList
    /// 少儿馆排行榜列表二级页面
    case childRankDetail(parameters: [String: Any])
    /// 年龄分类
    case ageTag
    /// 少儿主题标签查询（根据一级分类和年龄标签）
    case childrenTopicTag(parameters: [String: Any])
    /// 获取商品列表
    case childrenTopicGoodList(parameters: [String: Any])
    /// 一级分类
    case childrenCategory
    
    var method: Moya.Method {
        switch self {
        case .childRankList,
                .ageTag,
                .childrenCategory:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .childRankList:
            return "app-application-mall-api-v2/anonymous/child/rank/list"
        case .childRankDetail:
            return "app-application-mall-api-v2/anonymous/child/rank/detail"
        case .ageTag:
            return "app-application-mall-api-v2/anonymous/child/category/list-age-tag"
        case .childrenTopicTag:
            return "app-application-mall-api-v2/anonymous/child/category/list-child-topic-tag"
        case .childrenTopicGoodList:
            return "app-application-mall-api-v2/anonymous/child/category/list-goods-by-child-tag"
        case .childrenCategory:
            return "app-application-mall-api-v2/anonymous/child/category/list-child-topic-category"
        }
    }
    
    var task: Task {
        switch self {
        case .childRankDetail(let parameters),
                .childrenTopicTag(let parameters),
                .childrenTopicGoodList(let parameters):
            return .requestData(parameters.jsonData()!)
        default:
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
        case .childrenTopicTag:
            return true
        default:
            return false
        }
    }
    
    var cachedPath: String {
        switch self {
        case .childrenCategory,
                .ageTag,
                .childrenTopicTag:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case .childrenTopicTag(let parameters):
            return parameters
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .ageTag,
                .childrenTopicTag:
            return 60*10
        default:
            return 0
        }
    }
}
