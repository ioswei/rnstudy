//
//  MapApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya

enum MapApi: SNetworkingProtocol {
    /// 获取首页门店信息列表
    case getStoreList(params: [String: Any])
    /// 获取首页地图门店数量信息
    case getMapStoreCount
    /// 获取最近浏览列表
    case getRecentBrowseList(params: [String: Any])
    /// 记录用户浏览镜像店最后一次记录
    case saveLastBrowseRecord(params: [String: Any])
    /// 附近无门店时，“换一换”显示其他门店
    case noStoreThenRecommendOtherStore(params: [String: Any])
    ///  逛店-本地活动
    case findStoreActivity(param: [String: Any])
    ///  逛店-活动详情
    case findStoreActivityDetail(param: [String: Any])
    
    var method: Moya.Method {
        return .post
    }
    
    var path: String {
        switch self {
        case .getStoreList:
            return "app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-info"
        case .getMapStoreCount:
            return "app-application-content-api-v2/anonymous/mirror/station/get-home-map-storeCount-info"
        case .getRecentBrowseList:
            return "app-application-content-api-v2/anonymous/mirror/station/visit-top"
        case .saveLastBrowseRecord:
            return "app-application-content-api-v2/anonymous/mirror/station/save-mirror-last-record"
        case .noStoreThenRecommendOtherStore:
            return "app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-recommend-list"
        case .findStoreActivity:
            return "app-application-content-api-v2/anonymous/store/activity/findStoreActivity"
        case .findStoreActivityDetail:
            return "app-application-content-api-v2/anonymous/store/activity/findStoreActivityDetail"
        }
    }
    
    var task: Task {
        switch self {
        case    .getStoreList(let parameters),
                .getRecentBrowseList(params: let parameters),
                .noStoreThenRecommendOtherStore(let parameters),
                .findStoreActivity(let parameters),
                .findStoreActivityDetail(let parameters):
            return .requestData(parameters.jsonData()!)
        case  .saveLastBrowseRecord(params: let parameter):
            return .requestParameters(parameters: parameter, encoding: URLEncoding(destination: .httpBody, arrayEncoding: .brackets, boolEncoding: .numeric))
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
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .findStoreActivity:
            return VerificationRule(path: true, parameters: false)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
    
    var showLoading: Bool {
        switch self {
//        case    .getStoreList(let parameters),
//                .getRecentBrowseList(let parameters),
//                .saveLastBrowseRecord(let parameters):
//            if let show = parameters["showsLoading"] as? Bool {
//                return show
//            }
//            return false
//        default:
//            return true
        default:
            return false
        }
    }
    
    var signString: String {
        switch task {
        case let .requestData(data):
            return String(data: data, encoding: .utf8) ?? ""
        case let .requestParameters(parameters, _):
            switch self {
            case .saveLastBrowseRecord(params: _):
                return URLEncoding(
                    destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                ).getEncodeString(parameters: parameters)
            default:
                return ""
            }
        default:
            return ""
        }
    }
    
    var addHeaders: [String: String]? {
        switch self {
        case .saveLastBrowseRecord(params: _):
            return ["Content-Type": "application/x-www-form-urlencoded"]
        default:
            return nil
        }
    }
}
