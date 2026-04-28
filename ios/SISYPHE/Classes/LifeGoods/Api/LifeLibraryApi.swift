//
//  LifeLibraryApi.swift
//  SISYPHE
//
//  Created by blank on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum LifeLibraryApi: SNetworkingProtocol {
    /// 文创首页搜索底纹文字
    case searchShadingApi(params: [String: Any])
    /// 文创首页金刚区分类
    case classificationApi
    /// 文创首页广告 banner
    case bannerApi(params: [String: Any])
    /// 文创首页重点推荐 商品组
    case featrecApi
    /// 文创首页广告 底部
    case adverApi
    /// 文创畅销榜 底图片
    case culturalCreativeRankImage
    /// 获取展示中的文创馆营销楼层配置列表
    case culturalCreativeFloorList
    /// 获取更多推荐配置tab
    case moreRecommendTab
    /// 获取更多推荐配置商品列表
    case moreRecommendList(params: [String: Any])
    /// 重点推荐分页列表
    case highlyRecommendList(params: [String: Any])
    /// 查询文创畅销总榜分享配置
    case rankShareconfig
    /// 榜单排行分页查询
    case lifeRankList(params: [String: Any])
    /// 重点推荐获取商品 PV
    case goodsPvFetch(params: [String: Any])
    /// 顶部文案
    case rankTopPost
    var method: Moya.Method {
        switch self {
        case    .classificationApi,
                .bannerApi,
                .featrecApi,
                .adverApi,
                .culturalCreativeRankImage,
//                .culturalCreativeRankGoods,
//                .culturalCreativeFloorList,
                .moreRecommendTab,
                .rankShareconfig,
                .rankTopPost:
            return .get
        default:
            return .post
        }
    }

    var path: String {
        switch self {
        case .searchShadingApi:
            return "app-application-common-api-v2/anonymous/searchOptimization/selectShadingByChannel"
        case .classificationApi:
            return "app-application-mall-api-v2/anonymous/culturalcreative/kingkongarea/query"
        case .bannerApi:
            return "app-application-mall-api-v2/anonymous/culturalcreative/banner/query"
        case .featrecApi:
            return "app-application-mall-api-v2/anonymous/culturalcreative/featrec/list"
        case .adverApi:
            return "app-application-mall-api-v2/anonymous/culturalcreative/adconfig/list"
        case .culturalCreativeRankImage:
            return "app-application-mall-api-v2/anonymous/culturalcreative/rank/image"
        case .culturalCreativeFloorList:
            return "app-application-mall-api-v2/anonymous/culturalcreative/floor/list"
        case .moreRecommendTab:
            return "app-application-mall-api-v2/anonymous/culturalcreative/morerecommend/query-tab"
        case .moreRecommendList:
            return "app-application-mall-api-v2/anonymous/culturalcreative/morerecommend/page-choiceness"
        case .highlyRecommendList:
            return "app-application-mall-api-v2/anonymous/culturalcreative/featrec/page"
        case .rankShareconfig:
            return "app-application-mall-api-v2/anonymous/culturalcreative/rank/shareconfig"
        case .lifeRankList:
            return "app-application-mall-api-v2/anonymous/culturalcreative/rank/page"
        case .goodsPvFetch:
            return "app-application-mall-api-v2/anonymous/culturalcreative/featrec/pv"
        case .rankTopPost:
            return "app-application-mall-api-v2/anonymous/culturalcreative/rank/top-post"
        }
    }

    var task: Task {
        switch self {
        case  let .searchShadingApi(parameters),
//            let .bannerApi(parameters),
            let .moreRecommendList(parameters),
            let .highlyRecommendList(parameters),
             let .lifeRankList(parameters),
            let .goodsPvFetch(parameters):
            return .requestData(parameters.jsonData()!)
        case  .bannerApi(params: let parameter):
            return .requestParameters(parameters: parameter, encoding: parameterEncoding)
        default:
            return .requestPlain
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
        case let .lifeRankList(parameters), let
            .highlyRecommendList(parameters):
            if let showsLoading = parameters["showsLoading"] as? Bool {
                return showsLoading
            }
            return false
        default:
            return false
        }
    }

    var cachedPath: String {
        switch self {
        case .classificationApi:
            return path
        default:
            return ""
        }
    }

    var cachedParameters: [String: Any]? {
        return nil
    }

    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .classificationApi:
            return 60 * 10
        default:
            return 0
        }
    }
}
