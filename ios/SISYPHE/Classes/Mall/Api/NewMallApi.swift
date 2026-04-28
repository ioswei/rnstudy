//
//  NewMallApi.swift
//  SISYPHE
//
//  Created by blank on 2023/11/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum NewMallApi: SNetworkingProtocol {
    
    /// 金刚区
    case findKingkong
    /// 营销楼层
    case findPromotionFloorAll
    /// 热搜词
    case findHotSearchWords
    /// 分类楼层
    case floorList
    /// 分类楼层详情
    case floorInfo(params: [String: Any])
    /// 分类楼层详情含有tab
    case floorTabInfo(params: [String: Any])
    /// 楼层的tab显示
    case categoryFloorTabShow(params: [String: Any])
    /// 热销策划
    case hotPlan
    /// 新人用户
    case newUser
    /// 活动楼层
    case activityFloor
    
    /// 查询详情页内容分类名称
    case categoryContentNames(params: [String: Any])
    /// 详情页内容分类列表
    case categoryFloorList(params: [String: Any])

    var path: String {
        switch self {
        case .findKingkong:
            return "app-application-mall-api-v2/anonymous/kingkong/v2/2.1/get-kingkong-area-category-list"
        case .findHotSearchWords:
            return "app-application-mall-api-v2/anonymous/hot-search-words/select"
        case .findPromotionFloorAll:
            return "app-application-mall-api-v2/anonymous/promotion/floor/findPromotionFloorAll"
        case .hotPlan:
            return "app-application-mall-api-v2/anonymous/hot-plan-config/select"
        case .newUser:
            return "app-application-mall-api-v2/anonymous/new-user-zone/query-img-config"
        case .floorList:
            return "app-application-mall-api-v2/anonymous/category/floor/list"
        case .floorInfo:
            return "app-application-mall-api-v2/anonymous/category/floor/info"
        case .activityFloor:
            return "app-application-mall-api-v2/anonymous/activity-floor-config/select"
        case .categoryContentNames:
            return "app-application-mall-api-v2/anonymous/category/floor/categoryContentNames"
        case .categoryFloorList:
            return "app-application-mall-api-v2/anonymous/category/floor/page"
        case .categoryFloorTabShow:
            return "app-application-mall-api-v2/anonymous/category/floor/tabShow"
        case .floorTabInfo:
            return "app-application-mall-api-v2/anonymous/category/floor/tabPage"
        }
    }

    var task: Task {
        switch self {
        case .categoryContentNames(let parameters),
             .categoryFloorList(let parameters),
             .floorInfo(let parameters),
             .categoryFloorTabShow(let parameters),
             .floorTabInfo(let parameters):
            return .requestData(parameters.jsonData()!)
        default:
            return .requestPlain
        }
    }

    var method: Moya.Method {
        switch self {
        case .findHotSearchWords,
             .hotPlan,
             .findKingkong,
             .newUser,
             .activityFloor,
             .floorList:
            return .get
        default:
            return .post
        }
    }

    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .floorTabInfo:
            return VerificationRule(path: true, parameters: true, cancle: true)
        default:
            return VerificationRule(path: false, parameters: false)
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
        case .categoryContentNames(let params):
            if let show = params["showsLoading"] as? Bool {
                return show
            }
        default:
            return false
        }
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

extension NewMallApi {
 
}
