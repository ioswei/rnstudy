//
//  MallAPI.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum MallAPI: SNetworkingProtocol {
    case banner(parameters: [String: Any])
    /// 店铺-活动Banner
    case findStoreBannerList(params: [String: Any])
    case subCategoryGoods(parameters: [String: Any])
    
    case configName(parameters: [String: Any])
    
    case goodsLabelList(parameters: [String: Any])
    case goodsSpecialCategroy(parameters: [String: Any]) // 获取商品分类
    case historyQuery(parameters: [String: Any]) /// 查询足迹
    case queryMyFootprintTime
    /// 获取banner
    case focusImages
    /// 商品组商品列表
    case groupGoodsList(parameters: [String: Any])
    /// 品管推荐
    case gmRecommend(parameters: [String: Any])
    /// 年度榜单详情商品列表
    case queryYearDetailGoods(parameters: [String: Any])
    /// 年度榜单详情头部
    case queryYearDetailTop(parameters: [String: Any])
    /// 主题榜单详情头部
    case querySubjectDetailTop(parameters: [String: Any])
    /// 主题榜单详情商品列表
    case querySubjectDetailGoods(parameters: [String: Any])
    /// 新书榜单详情头部
    case queryNewBookDetailTop(parameters: [String: Any])
    /// 新书榜单详情商品列表
    case queryNewBookDetailGoods(parameters: [String: Any])
    /// 热门榜单详情头部
    case queryHotFocusDetailTop(parameters: [String: Any])
    /// 热门榜单详情商品列表
    case queryHotFocuskDetailGoods(parameters: [String: Any])
    /// 分类榜单详情头部
    case queryCategoryDetailTop(parameters: [String: Any])
    /// 分类榜单详情商品列表
    case queryCategoryDetailGoods(parameters: [String: Any])
    /// 榜单位配置
    case queryRankConfig
    /// 查询榜单首页banner
    case rankBanner
    /// 查询热门关注分类
    case queryHotFocusGoodsEnums
    /// 查询热门关注榜列表
    case queryHotFocusGoods(parameters: [String: Any])
    /// 查询新品畅销榜分类
    case queryCategoryByNewbook
    /// 查询新书榜单列表
    case queryNewbookGoods(parameters: [String: Any])
    /// 查询分类畅销榜分类
    case queryCategoryByCategory
    /// 查询主题畅销榜分类
    case querySubjectBySubject
    /// 查询主题榜单列表
    case querySubjectGoods(parameters: [String: Any])
    /// 查询分类榜单列表
    case queryCategoryGoods(parameters: [String: Any])

    /// 榜单首页分享
    case queryHomerankShareconfig

    /// 请求方法
    var method: Moya.Method {
        switch self {
        case .subCategoryGoods(parameters: _),
             .goodsLabelList(parameters: _),
             .goodsSpecialCategroy(parameters: _),
             .configName(parameters: _),
             .historyQuery,
             .groupGoodsList,
             .gmRecommend,
             .findStoreBannerList,
             .queryYearDetailGoods,
             .queryYearDetailTop,
             .querySubjectDetailTop,
             .querySubjectDetailGoods,
             .queryNewBookDetailTop,
             .queryNewBookDetailGoods,
             .queryHotFocusDetailTop,
             .queryHotFocuskDetailGoods,
             .queryCategoryDetailTop,
             .queryCategoryDetailGoods,
             .queryHotFocusGoods,
             .queryNewbookGoods,
             .queryCategoryGoods,
             .querySubjectGoods:
            return .post
        default:
            return .get
        }
    }
    
    /// 缓存路径
    var cachedPath: String {
        switch self {
        case .goodsLabelList:
            return path
        default:
            return ""
        }
    }

    /// 缓存过期时长（秒）
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case let .goodsLabelList(parameters):
            if let type = parameters["type"] as? Int, type == 2 || type == 3 {
                return 0
            }
            return 5 * 60
        default:
            return 0
        }
    }

    /// 缓存参数
    var cachedParameters: [String: Any]? {
        switch self {
        case
            let .goodsLabelList(parameters),
            let .goodsSpecialCategroy(parameters):
            return parameters
        default:
            return nil
        }
    }

    /// 请求地址
    var path: String {
        switch self {
        case .banner:
            return "app-application-common-api-v2/anonymous/common/banner/get-banner-list"
        case .findStoreBannerList:
            return "app-application-content-api-v2/anonymous/store/activity/findStoreBannerList"
        case .subCategoryGoods:
            return "app-application-mall-api-v2/anonymous/recommend/list-by-category"
            
        case .configName:
            return "app-application-common-api-v2/anonymous/floor/title/config/select"
            
        case .goodsLabelList:
            return "app-application-mall-api-v2/anonymous/recommend/query-app-label-goods-list"
        case .goodsSpecialCategroy:
            return "app-application-mall-api-v2/anonymous/recommend/query-app-label-tag-list"
        case .focusImages:
            return "app-application-mall-api-v2/anonymous/recommend/focus/get-focus-list"
        case .groupGoodsList:
            return "app-application-mall-api-v2/anonymous/recommend/goods-group/query-detail-by-goods-groupId"
        case .historyQuery:
            return "app-application-common-api-v2/anonymous/myfootprint/query"
        case .queryMyFootprintTime:
            return "app-application-common-api-v2/anonymous/myfootprint/query-myfootprint-time"
        case .gmRecommend:
            return "app-application-mall-api-v2/anonymous/recommend/query-gm-goods"
        case .queryYearDetailGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-year-detail-goods"
        case .queryYearDetailTop:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-year-simple"
        case .querySubjectDetailTop:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-subject-simple"
        case .querySubjectDetailGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-subject-detail-goods"
        case .queryNewBookDetailTop:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-newbook-simple"
        case .queryNewBookDetailGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-newbook-detail-goods"
        case .queryHotFocusDetailTop:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-simple"
        case .queryHotFocuskDetailGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-detail-goods"
        case .queryCategoryDetailTop:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-category-simple"
        case .queryCategoryDetailGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-category-detail-goods"
        case .queryRankConfig:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-rank-config"
        case .rankBanner:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-rank-banner"
        case .queryHotFocusGoodsEnums:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-goods-enums"
        case .queryHotFocusGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-goods"
        case .queryCategoryByNewbook:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-category-by-newbook"
        case .queryNewbookGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-newbook-goods"
        case .queryCategoryByCategory:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-category-by-category"
        case .querySubjectBySubject:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-subject-by-subject"
        case .queryCategoryGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-category-goods"
        case .querySubjectGoods:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-subject-goods"
        case .queryHomerankShareconfig:
            return "app-application-mall-api-v2/anonymous/rank/v2/query-homerank-shareconfig"
        }
    }

    /// 请求任务
    var task: Task {
        switch self {
        case let .banner(parameters),
             let .subCategoryGoods(parameters):
            return .requestParameters(parameters: parameters, encoding: parameterEncoding)

        case let .findStoreBannerList(parameter),
             let .goodsLabelList(parameter),
             let .goodsSpecialCategroy(parameter),
             let .configName(parameter),
             let .historyQuery(parameter),
             let .groupGoodsList(parameter),
             let .gmRecommend(parameter),
             let .queryYearDetailTop(parameter),
             let .queryYearDetailGoods(parameter),
             let .querySubjectDetailTop(parameter),
             let .querySubjectDetailGoods(parameter),
             let .queryNewBookDetailTop(parameter),
             let .queryNewBookDetailGoods(parameter),
             let .queryHotFocusDetailTop(parameter),
             let .queryHotFocuskDetailGoods(parameter),
             let .queryCategoryDetailTop(parameter),
             let .queryHotFocusGoods(parameter),
             let .queryNewbookGoods(parameter),
             let .queryCategoryGoods(parameter),
             let .querySubjectGoods(parameter),
             let .queryCategoryDetailGoods(parameter):
            guard let data = parameter.jsonData() else {
                return .requestData(.empty)
            }
            return .requestData(data)
        default:
            return .requestPlain
        }
    }

    /// 参数编码方式
    var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(
                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    /// 是否显示HUD
    var showLoading: Bool {
        switch self {
        case .subCategoryGoods,
             .banner:
            return false
        case let .historyQuery(parameters),
             let .queryNewbookGoods(parameters):
            if let showsLoading = parameters["showsLoading"] as? Bool {
                return showsLoading
            }
            return false
        default:
            return false
        }
    }
}
