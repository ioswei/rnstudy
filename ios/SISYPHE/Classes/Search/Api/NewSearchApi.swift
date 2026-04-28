//
//  NewSearchApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum NewSearchApi: SNetworkingProtocol {
    /// 获取底纹词 --- 通过渠道标识,未获取到底纹词时将返回 '搜索'
    case getShadingWord(parameters: [String: Any])
    /// 获取联想词
    case getAssociateWord(parameters: [String: Any])
    /// 获取搜索页展示基础信息
    case getSearchPageBaseInfo(parameters: [String: Any])
    /// 获取搜索结果
    case getSearchResult(parameters: [String: Any])
    /// 新 - 获取搜索结果 通用搜索
    case getNewSearchGoodsResult(parameters: [String: Any])
    /// 新 - 搜索最佳匹配 通用搜索
    case getNewBestMatch(parameters: [String: Any])
    /// 用户登录后上传本地搜索记录
    case uploadLocalSearchRecord(parameters: [String: Any])
    /// 用户删除搜索记录
    case deleteLocalSearchHistory(parameters: [String: Any])
    /// 搜索最佳匹配
    case bestMatch(parameters: [String: Any])

    ///发布器页面商品搜索界面加载信息
    case addPageSearchDetail
    /// 出版社结果页
    case pressInfoGoodsList(parameters: [String: Any])
    /// 获取搜索结果,返回作者商品结果
    case searchByAuthorCode(parameters: [String: Any])
    var method: Moya.Method {
        switch self {
        case    .getShadingWord,
                .getAssociateWord,
                .getSearchPageBaseInfo,
                .getSearchResult,
                .uploadLocalSearchRecord,
                .addPageSearchDetail,
                .deleteLocalSearchHistory,
                .pressInfoGoodsList,
                .searchByAuthorCode,
                .bestMatch,
                .getNewSearchGoodsResult,
                .getNewBestMatch:
            return .post
        }
    }

    var path: String {
        switch self {
        case .getShadingWord:
            return "app-application-common-api-v2/anonymous/searchOptimization/selectShadingByChannel"
        case .getAssociateWord:
            return "app-application-common-api-v2/anonymous/searchOptimization/selectAssociationalWord"
        case .getSearchPageBaseInfo:
            return "app-application-common-api-v2/anonymous/searchOptimization/selectSearchPageInfo"
        case .addPageSearchDetail:
            return "app-application-content-api-v2/anonymous/review/publisher/addPageSearchDetail"
        case .getSearchResult:
            return "app-application-common-api-v2/anonymous/searchOptimization/searchByKey"
        case .bestMatch:
            return "app-application-common-api-v2/anonymous/searchOptimization/best-match-v2"
        case .uploadLocalSearchRecord:
            return "app-application-common-api-v2/anonymous/searchOptimization/uploadUserLocalSearchHistory"
        case .deleteLocalSearchHistory:
            return "app-application-common-api-v2/anonymous/searchOptimization/removeUserLocalSearchHistory"
        case .pressInfoGoodsList:
            return "app-application-mall-api-v2/anonymous/recommend/get-goods-by-press-info"
        case .searchByAuthorCode:
            return "app-application-common-api-v2/anonymous/searchOptimization/searchByAuthorCode"
        case .getNewSearchGoodsResult:
            return "app-application-common-api-v2/anonymous/search/v2/searchByKey"
        case .getNewBestMatch:
            return "app-application-common-api-v2/anonymous/search/v2/bestMatch"
        }
    }
    
    var task: Task {
        switch self {
        case    .getShadingWord(let parameters),
                .getAssociateWord(let parameters),
                .getSearchPageBaseInfo(let parameters),
                .getSearchResult(let parameters),
                .bestMatch(let parameters),
                .uploadLocalSearchRecord(let parameters),
                .deleteLocalSearchHistory(let parameters),
                .pressInfoGoodsList(let parameters),
                .searchByAuthorCode(let parameters),
                .getNewSearchGoodsResult(let parameters),
                .getNewBestMatch(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        case .addPageSearchDetail:
            return .requestPlain
        }
    }
    
    //请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    ///显示loading
    var showLoading: Bool {
        switch self {
        case .getShadingWord,
                .getAssociateWord,
                .getSearchPageBaseInfo,
                .addPageSearchDetail,
                .bestMatch,
                .uploadLocalSearchRecord,
                .deleteLocalSearchHistory,
                .searchByAuthorCode,
                .getNewSearchGoodsResult,
                .getNewBestMatch:
            return false
        case .pressInfoGoodsList(let parameters),
             .getSearchResult(let parameters):
            if let show = parameters["showsLoading"] as? Bool {
                return show
            }
            return false
        }
    }
    
    var cachedPath: String {
        switch self {
        case .getShadingWord:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        case .getShadingWord(let parameters):
            return parameters
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .getShadingWord:
            // 获取底纹  0.5h
            return 60 * 30
        default:
            return 0
        }
    }
}
