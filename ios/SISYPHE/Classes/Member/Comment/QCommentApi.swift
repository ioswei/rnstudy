//
//  QCommentApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum QCommentApi: SNetworkingProtocol {

    // 查询评论主体信息
    case getAppCommentMainInfo(params: [String: Any], isVerificationRule: Bool)
    /// 举报评论
    case tipoffComment(params: [String: Any])
    /// 举报动态
    case tipoffReview(params: [String: Any])
    /// 删除评论
    case delComment(params: [String: Any])
    // 点赞评论
    case commentThumbup(params: [String: Any])
    // 添加评论
    case addComment(params: [String: Any])
    // 查询单条评论详情
    case getAppCommentDetail(params: [String: Any])
    // 阅历查询全部评论页列表
    case getCalenderAppAllComment(params: [String: Any])
    // 查询全部评论页列表  1.4.6评论组件改版
    case getAppAllComment(params: [String: Any])
    // 主客态-评论点赞页列表(无权限查看返回200019状态码)
    case personalComment(params: [String: Any])
    // 我的-评论点赞页列表(无权限查看返回200019状态码)
    case myComment(params: [String: Any])
    // 获取评论总评论数
    case getAppMainCommentCount(params: [String: Any], isVerificationRule: Bool)
    
    // 查询单条评论页列表
    case getSingleCommentList(params: [String: Any]) //1.4.6
    // 内容管控限制
    case contentLimit(params: [String: Any])
    var method: Moya.Method {
        switch self {
        case .getAppCommentMainInfo,
             .getAppCommentDetail,
             .getAppMainCommentCount,
             .contentLimit:
            return .get
        default :
            return .post
        }
    }

    var path: String {
        switch self {
        case .getAppCommentMainInfo:
            return "app-application-mall-api-v2/anonymous/comment/get-app-comment-main-info"
        case .tipoffComment:
            return "app-application-mall-api-v2/comment/tipoff-comment"
        case .delComment:
            return "app-application-mall-api-v2/comment/del-comment"
        case .commentThumbup:
            return "app-application-mall-api-v2/comment/comment-thumbup"
        case .addComment:
            return "app-application-mall-api-v2/comment/add-comment"
        case .getAppCommentDetail:
            return "app-application-mall-api-v2/anonymous/comment/get-app-comment-detail"
        case .getAppAllComment:
            return "app-application-mall-api-v2/anonymous/comment/get-one-level-comment-page"
        case .getCalenderAppAllComment:
            return "app-application-content-api-v2/anonymous/comment/get-one-level-comment-page"
        case .personalComment:
            return "app-application-common-api-v2/anonymous/interaction/get-home-away-app-user-comment"
        case .myComment:
            return "app-application-common-api-v2/anonymous/interaction/get-home-away-app-user-comment-v2"
        case .getAppMainCommentCount:
            return "app-application-mall-api-v2/anonymous/comment/get-app-effective-main-comment-count"
        case .getSingleCommentList:
            return "app-application-mall-api-v2/anonymous/comment/get-two-level-comment-by-parent-code"
        case .contentLimit:
            return "app-application-content-api-v2/anonymous/content/content-control/get"
        case .tipoffReview:
            return "app-application-content-api-v2/anonymous/review/tool/tipoff-review"
        }
    }

    var task: Task {
        switch self {
        case .tipoffComment(params: let params),
             .delComment(params: let params),
             .commentThumbup(params: let params),
             .addComment(params: let params),
             .getAppAllComment(params: let params),
             .getCalenderAppAllComment(params: let params),
             .personalComment(params: let params),
             .myComment(params: let params),
             .getSingleCommentList(params: let params),
             .tipoffReview(params: let params):
            return .requestData(params.jsonData()!)
        case .getAppCommentMainInfo(params: let params, _),
             .getAppCommentDetail(params: let params),
             .getAppMainCommentCount(params: let params, _),
             .contentLimit(params: let params):
            return  .requestParameters(parameters: params, encoding: self.parameterEncoding)
        }
    }
    
    //请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if self.method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }

        return JSONEncoding.default
    }

    /// 是否显示Loading
    var showLoading: Bool {
        switch self {
        case .personalComment(let parameters),
                .myComment(let parameters):
             if let showsLoading = parameters["showsLoading"] as? Bool {
                 return showsLoading
             }
             return false
        default:
             return false
        }
    }

    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .getAppCommentMainInfo(_, let verification):
            if verification {
                return VerificationRule(path: true, parameters: false)
            }
            return VerificationRule(path: false, parameters: false)
        case .getCalenderAppAllComment:
            return VerificationRule(path: true, parameters: false)
        case .getAppMainCommentCount(_, let verification):
            if verification {
                return VerificationRule(path: true, parameters: false)
            }
            return VerificationRule(path: false, parameters: false)
        default:
             return VerificationRule(path: false, parameters: false)
        }
    }
}

