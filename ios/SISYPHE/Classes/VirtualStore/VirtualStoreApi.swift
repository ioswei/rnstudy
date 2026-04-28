//
//  VirtualStoreApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum VirtualStoreApi: SNetworkingProtocol {
    /// [App]新 获取门店列表-门店找书
    case queryHomeStationListNew(params: [String: Any])
    /// [App]新 获取门店-当前最近门店
    case queryNearByStoreNew(params: [String: Any])
    /// 记录商品加购数量
    case storeAddGoodsRecord(params: [String: Any])
    /// 查询镜像店分类列表
    case storeAllCategoryList(params: [String: Any])
    /// 获取门店地图信息
    case getStationMap(params: [String: Any])
    /// 获取商品落位信息
    case getGoodsStationZone(params: [String: Any])
    /// 查询镜像店商品列表
    case storeGoodsList(params: [String: Any])
    /// 旅行专区
    case travelGoodsList(params: [String: Any])
    /// 旅行分页列表
    case travelPageGoodsList(params: [String: Any])
    /// 查询镜像店全部商品
    case getMirrorAllGoods(params: [String: Any])
    /// 获取镜像店首页模块布局
    case storeDetailHomeLayout(params: [String: Any])
    /// 获取门店信息
    case storeInfo(params: [String: Any])
    /// 搜索门店
    case searchStoreList(params: [String: Any])
    /// [App]新 获取门店列表
    case queryStationListNew(params: [String: Any])
    /// 问闻书店热门标签
    case queryWinwillHotTag
    /// 通过Code获取天地千问
    case getAppWorldQuestion(params: [String: Any])
    /// 获取天地千问List
    case getAppWorldQuestionList
    /// 查询店铺动态
    case queryMirrorStoreNews(params: [String: Any])
    /// 查询店铺动态详情
    case queryMirrorStoreNewsDetail(params: [String: Any])
    /// 特色专区商品列表
    case featureGoodsList(params: [String: Any])
    ///新品上架区（门面）
    case queryNewGoodsPage(params: [String: Any])
    ///畅销区（门面）
    case querySellWellPage(params: [String: Any])
    ///获取单个门店距离
    case queryStoreDistance(params: [String: Any])
    ///查询镜像店店内单个商品详情
    case queryStoreGoodsInfo(params: [String: Any])
    ///查询可售卖门店
    case queryPickedUpStationList(params: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .getStationMap,
             .getGoodsStationZone,
             .storeDetailHomeLayout,
             .storeInfo,
             .getAppWorldQuestion,
             .getAppWorldQuestionList,
             .queryWinwillHotTag,
             .queryNewGoodsPage,
             .querySellWellPage:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .queryHomeStationListNew:
            return "app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-info"
        case .queryNearByStoreNew:
            return "app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-nearest"
        case .storeAddGoodsRecord:
            return "app-application-content-api-v2/anonymous/mirror/station/record-add-car-num"
        case .storeAllCategoryList:
            return "app-application-content-api-v2/anonymous/mirror/station/categories"
        case .getStationMap:
            return "app-application-content-api-v2/anonymous/mirror/station/maps"
        case .getGoodsStationZone:
            return "app-application-mall-api-v2/anonymous/goods/getGoodsStationZone"
        case .storeGoodsList:
            return "app-application-content-api-v2/anonymous/mirror/station/goods"
        case .travelPageGoodsList:
            return "app-application-content-api-v2/anonymous/mirror/station/travel-page"
        case .travelGoodsList:
            return "app-application-content-api-v2/anonymous/mirror/station/travel"
        case .getMirrorAllGoods:
            return "app-application-content-api-v2/anonymous/mirror/station/all-goods"
        case .storeDetailHomeLayout:
            return "app-application-content-api-v2/anonymous/mirror/station/layout/home"
        case .storeInfo:
            return "app-application-content-api-v2/anonymous/mirror/station/detail"
        case .searchStoreList:
            return "app-application-content-api-v2/anonymous/mirror/station/list-search"
        case .queryStationListNew:
            return "app-application-content-api-v2/anonymous/mirror/station/list"
        case .queryWinwillHotTag:
            return "app-application-content-api-v2/anonymous/mirror/station/win-will/hot-tag"
        case .getAppWorldQuestion:
            return "app-application-content-api-v2/anonymous/mirror/station/win-will/world-question"
        case .queryMirrorStoreNews:
            return "app-application-content-api-v2/anonymous/mirror/station/dynamic"
        case .queryMirrorStoreNewsDetail:
            return "app-application-content-api-v2/anonymous/mirror/station/dynamic/detail"
        case .getAppWorldQuestionList:
            return "app-application-content-api-v2/anonymous/mirror/station/win-will/world-question-list"
        case .featureGoodsList:
            return "app-application-content-api-v2/anonymous/mirror/station/win-will/featured-zone-goods"
        case .queryNewGoodsPage:
            return "app-application-content-api-v2/anonymous/mirror/station/new-goods"
        case .querySellWellPage:
            return "app-application-content-api-v2/anonymous/mirror/station/sell-well-goods"
        case .queryStoreDistance:
            return "app-application-content-api-v2/anonymous/mirror/station/distance"
        case .queryStoreGoodsInfo:
            return "app-application-content-api-v2/anonymous/mirror/station/findGoodsDetail"
        case .queryPickedUpStationList:
            return "app-application-content-api-v2/anonymous/mirror/station/saleable-store"
        }
    }

    var task: Task {
        switch self {
        /// post
        case .storeAddGoodsRecord(let params),
             .queryStationListNew(let params),
             .queryHomeStationListNew(let params),
             .storeGoodsList(let params),
             .travelPageGoodsList(let params),
             .travelGoodsList(let params),
             .getMirrorAllGoods(let params),
             .queryMirrorStoreNews(let params),
             .queryMirrorStoreNewsDetail(let params),
             .searchStoreList(let params),
             .storeAllCategoryList(let params),
             .queryStoreDistance(let params),
             .queryStoreGoodsInfo(let params),
             .queryNearByStoreNew(let params),
             .featureGoodsList(let params),
             .queryPickedUpStationList(let params):
            return .requestData(params.jsonData()!)
        /// get
        case .getStationMap(let params),
             .getGoodsStationZone(let params),
             .storeDetailHomeLayout(let params),
             .getAppWorldQuestion(let params),
             .storeInfo(let params),
             .querySellWellPage(let params),
             .queryNewGoodsPage(let params):
            return .requestParameters(parameters: params, encoding: self.parameterEncoding)
        /// get无参数
        case .getAppWorldQuestionList,
             .queryWinwillHotTag:
            return .requestPlain
        }
    }

    /// 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(
                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }

    /// 显示loading
    var showLoading: Bool {
        switch self {
        case  .storeInfo,.getStationMap:
            return true
        case .queryNearByStoreNew:
            return true
        case .featureGoodsList(let parameters):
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
        case    .queryWinwillHotTag,
                .travelGoodsList,
                .storeAllCategoryList,
                .getStationMap,
                .getGoodsStationZone,
                .getAppWorldQuestionList,
                .getAppWorldQuestion:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case    .travelGoodsList(let parameter),
                .storeAllCategoryList(let parameter),
                .getGoodsStationZone(let parameter),
                .getStationMap(let parameter),
                .getAppWorldQuestion(let parameter):
            return parameter
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case    .travelPageGoodsList:
            return 5 * 60
        case    .storeAllCategoryList,
                .getAppWorldQuestionList,
                .getAppWorldQuestion,
                .getStationMap,
                .queryWinwillHotTag:
            return 30 * 60
        case    .getGoodsStationZone:
            return 1 * 60
        default:
            return 0
        }
    }
}
