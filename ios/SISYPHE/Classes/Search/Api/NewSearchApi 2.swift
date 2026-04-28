//
//  NewSearchApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum NewSearchApi {
    /// 获取底纹词 --- 通过渠道标识,未获取到底纹词时将返回 '搜索'
    case getShadingWord(parameters: [String: Any])
    /// 获取联想词
    case getAssociateWord(parameters: [String: Any])
    /// 获取搜索页展示基础信息
    case getSearchPageBaseInfo(parameters: [String: Any])
    /// 获取搜索结果
    case getSearchResult(parameters: [String: Any])
    /// 用户登录后上传本地搜索记录
    case uploadLocalSearchRecord(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case    .getShadingWord,
                .getAssociateWord,
                .getSearchPageBaseInfo,
                .getSearchResult,
                .uploadLocalSearchRecord:
            return .post
        }
    }
    
    //(UIScrollView空页面站位图刷新)
    var isEmptyViewRefresh: Bool {
        switch self {
        case .getSearchPageBaseInfo,
             .getSearchResult:
            return false
        default:
            return true
        }
    }
    
    var path: String {
        switch self {
        case .getShadingWord:
            return "app-application-search-api/anonymous/searchOptimization/selectShadingByChannel"
        case .getAssociateWord:
            return "app-application-search-api/anonymous/searchOptimization/selectAssociationalWord"
        case .getSearchPageBaseInfo:
            return "app-application-search-api/anonymous/searchOptimization/selectSearchPageDetail"
        case .getSearchResult:
            return "app-application-search-api/anonymous/searchOptimization/searchByKey"
        case .uploadLocalSearchRecord:
            return "app-application-search-api/anonymous/searchOptimization/uploadUserLocalSearchHistory"
        }
    }
    
    var task: Task {
        switch self {
        case    .getShadingWord(let parameters),
                .getAssociateWord(let parameters),
                .getSearchPageBaseInfo(let parameters),
                .getSearchResult(let parameters),
                .uploadLocalSearchRecord(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
//            //
//            //        case .integralActivitySureAddress(let parameters):
//            //            return .requestData(parameters.jsonData()!)
//        default:
//            return .requestPlain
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
                .getSearchResult,
                .uploadLocalSearchRecord:
            return false
//        case .focusList(let parameters),
//                .modifyBackgroundImg(let parameters),
//                .integralDynamic(let parameters),
//                .exchangeRecordList(let parameters):
//            if let show = parameters["showsLoading"] as? Bool {
//                return show
//            }
//            return false
//        default:
//            return true
        }
    }
    
    var mapi: QApiTarget {
        return .api(QApi(searchApi: self))
    }
    
}


