//
//  UGCApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya

enum UGCApi: SNetworkingProtocol {
    /// 点赞、取消点赞书评书摘
    case thumbsReviewAndDigest(params: [String: Any])
    /// 收藏、取消收藏书评书摘
    case collectReviewAndDigest(params: [String: Any])
    /// 书评书摘动态详情
    case publicReviewInfo(params: [String: Any])
    /// 阅读月-书评书摘动态详情
    case publicReadMonthReviewInfo(params: [String: Any])
    /// 举报 书评书摘
    case tipOffReviewAndDigest(params: [String: Any])
    /// 推荐更多 - 书评书摘动态详情
    case getMoreRecommendReviewInfo(params: [String: Any])
    
    var method: Moya.Method {
//        switch self {
//        case :
//            return .get:
//        default:
//            return .post
//        }
        // 默认post
        return .post
    }
    
    var path: String {
        switch self {
        case .thumbsReviewAndDigest:
            return "app-application-content-api-v2/anonymous/review/tool/thumbsReviewTool"
        case .collectReviewAndDigest:
            return "app-application-content-api-v2/anonymous/review/tool/collectReviewTool"
        case .publicReviewInfo:
            return "app-application-content-api-v2/anonymous/review/data/publicReviewInfo"
        case .publicReadMonthReviewInfo:
            return "app-application-content-api-v2/anonymous/review/data/v2/publicReviewActivityInfo"
        case .tipOffReviewAndDigest:
            return "app-application-content-api-v2/anonymous/review/tool/tipoff-review"
        case .getMoreRecommendReviewInfo:
            return "app-application-content-api-v2/anonymous/review/data/activityReviewRecommend"
        }
    }
    
    var task: Task {
        switch self {
        case    .thumbsReviewAndDigest(let parameters),
                .collectReviewAndDigest(let parameters),
                .publicReviewInfo(let parameters),
                .publicReadMonthReviewInfo(let parameters),
                .tipOffReviewAndDigest(let parameters),
                .getMoreRecommendReviewInfo(let parameters):
            return .requestData(parameters.jsonData()!)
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
        case   .thumbsReviewAndDigest(let parameters),
                .collectReviewAndDigest(let parameters),
                .tipOffReviewAndDigest(let parameters),
                .publicReviewInfo(let parameters),
                .publicReadMonthReviewInfo(let parameters):
            if let show = parameters["showsLoading"] as? Bool {
                return show
            }
            return false

        default:
            return false
        }
    }
}


