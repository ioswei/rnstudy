//
//  CulturalActivityApi.swift
//  SISYPHE
//
//  Created by Link on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import Moya

enum CulturalActivityApi: SNetworkingProtocol {
    /// 文化活动详情
    case culturaActivityDetail(params: [String: Any])
//    /// 文化活动作者嘉宾相关作品信息
//    case culturalActivityGuestWorks(params: [String: Any])
    /// 巡回活动详情列表数据
    case sessionList(params: [String: Any])
    /// 获取当前登录用户是否已收藏单场文化活动
    case judgeUserCollection(params: [String: Any])
    /// 获取当前登录用户是否已报名成功
    case judgeUserIsApplied(params: [String: Any])
    /// 加入收藏
    case addCollection(params: [String: Any])
    /// 取消收藏
    case cancelCollection(params: [String: Any])
    /// 订阅活动通知
    case subscribeActivityNotification(params: [String: Any])
    /// 获取活动预填报名确认信息
    case preApplyComfirmInfo(params: [String: Any])
    /// 报名前置获取答题信息
    case preApplyQuestions(params: [String: Any])
    /// 报名前置获取答题信息
    case submitPreApplyQuestions(params: [String: Any])
    /// 获取活动报名确认信息
    case applyComfirmInfo(params: [String: Any])
    /// 获取我的报名人列表
    case applierManagerList(params: [String: Any])
    /// 新增我的报名人
    case addApplier(params: [String: Any])
    /// 删除我的报名人
    case deleteApplier(params: [String: Any])
    /// 获取单场文化活动地址扩展信息
    case activityLocationInfo(params: [String: Any])
    /// 文化活动分享信息
    case activityShareInfo(params: [String: Any])
    /// 提交报名信息
    case commitApplyInfo(params: [String: Any])
    /// 预提交报名信息
    case submitPreApplyInfo(params: [String: Any])
    /// 获取报名成功信息
    case applySuccessInfo(params: [String: Any])
    /// 刷新报名成功二维码
    case refreshQrCode(params: [String: Any])
    /// 文化活动 获取二维码对应信息核销状态 1- 未核销 2-已取消 3-已核销
    case loadVerifyQrCodeStatus(params: [String: Any])
    /// 取消报名
    case cancelApplied(params: [String: Any])
    /// 获取我的活动分页列表
    case myActivityList(params: [String: Any])
    ///文化活动渠道页
    case queryCulturalActivitiesChannelPage(params: [String: Any])
    
    
    ///文化活动日历
    case queryCulturalActivitiesCalendar(params: [String: Any])
    /// 我的文化活动收藏
    case myCollectionActivities(params: [String: Any])
    
    /// 查询活动回顾详情
    case getrReviewRecordDetail(params: [String: Any])
    
    /// 获取单场文化活动相关动态信息
    case getCulturalActivitiesDetailDynInfo(params: [String: Any])

    var method: Moya.Method {
        switch self {
        case .culturaActivityDetail,
                .sessionList,
                .judgeUserCollection,
                .judgeUserIsApplied,
                .applyComfirmInfo,
                .applierManagerList,
                .activityLocationInfo,
                .activityShareInfo,
                .applySuccessInfo,
                .myActivityList,
                .loadVerifyQrCodeStatus,
                .queryCulturalActivitiesCalendar,
                .getrReviewRecordDetail:
//                .culturalActivityGuestWorks:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .culturaActivityDetail:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/v2/detail-info"
//            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/detail-info"
        case .sessionList:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/tour-info"
        case .judgeUserCollection:
            return "app-application-cultural-activity-api-v2/cultural/activities/collection/user-whether"
        case .judgeUserIsApplied:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/user-whether"
        case .addCollection:
            return "app-application-cultural-activity-api-v2/cultural/activities/collection/add"
        case .cancelCollection:
            return "app-application-cultural-activity-api-v2/cultural/activities/collection/cancel"
        case .applyComfirmInfo:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/confirm-info"
        case .applierManagerList:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/list"
        case .addApplier:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/add"
        case .activityLocationInfo:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/detail-address-ream"
        case .deleteApplier:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/remove"
        case .activityShareInfo:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/share-info"
        case .commitApplyInfo:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/submit"
        case .applySuccessInfo:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/latest-apply-info"
        case .refreshQrCode:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/success/refresh-code"
        case .loadVerifyQrCodeStatus:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/loadVerifyStatus"
        case .cancelApplied:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/cancel"
        case .myActivityList:
            return "app-application-cultural-activity-api-v2/cultural/activities/apply/success/list"
        case .queryCulturalActivitiesCalendar:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/calendar"
        case .queryCulturalActivitiesChannelPage:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/channel-home"
        case .myCollectionActivities:
            ///v1.12.0 3月27 测试提出 赵鹏告知 全局替换 为不登录接口
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/collection/list"
        case .getrReviewRecordDetail:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/get-review-record-detail"
        case .preApplyComfirmInfo:
            return "app-application-cultural-activity-api-v2/cultural/activities/pre-apply-info/get"
        case .preApplyQuestions:
            return "app-application-cultural-activity-api-v2/cultural/activities/answer-questions/get"
        case .submitPreApplyQuestions:
            return "app-application-cultural-activity-api-v2/cultural/activities/answer-questions/submit"
        case .submitPreApplyInfo:
            return "app-application-cultural-activity-api-v2/cultural/activities/pre-apply-info/update"
        case .subscribeActivityNotification:
            return "app-application-cultural-activity-api-v2/cultural/activities/subscribe-or-cancel"
        case .getCulturalActivitiesDetailDynInfo:
            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/v2/detail-dyn-info"
//        case .culturalActivityGuestWorks(params: _):
//            return "app-application-cultural-activity-api-v2/anonymous/cultural/activities/get-guest-works"
        }
    }
    
    var task: Task {
        switch self {
        case  .queryCulturalActivitiesChannelPage(params: let parameter),
                .myCollectionActivities(params: let parameter),
                .preApplyComfirmInfo(params: let parameter),
                .submitPreApplyInfo(params: let parameter),
                .getCulturalActivitiesDetailDynInfo(params: let parameter):
            return .requestData(parameter.jsonData()!)
        case  .addCollection(params: let parameter),
                .cancelCollection(params: let parameter),
                .deleteApplier(params: let parameter),
                .refreshQrCode(params: let parameter),
                .cancelApplied(params: let parameter):
            return .requestParameters(parameters: parameter, encoding: URLEncoding(destination: .httpBody, arrayEncoding: .brackets, boolEncoding: .numeric))
            
        case  .culturaActivityDetail(params: let parameter),
                .sessionList(params: let parameter),
                .judgeUserCollection(params: let parameter),
                .judgeUserIsApplied(params: let parameter),
                .applyComfirmInfo(params: let parameter),
                .preApplyQuestions(params: let parameter),
                .submitPreApplyQuestions(params: let parameter),
                .applierManagerList(params: let parameter),
                .addApplier(params: let parameter),
                .activityLocationInfo(params: let parameter),
                .activityShareInfo(params: let parameter),
                .applySuccessInfo(params: let parameter),
                .myActivityList(params: let parameter),
                .loadVerifyQrCodeStatus(params: let parameter),
                .queryCulturalActivitiesCalendar(params: let parameter),
                .getrReviewRecordDetail(params: let parameter),
                .subscribeActivityNotification(params: let parameter):
//                .culturalActivityGuestWorks(params: let parameter):
            return .requestParameters(parameters: parameter, encoding: parameterEncoding)
        case  .commitApplyInfo(params: let parameter):
                return .requestData(parameter.jsonData()!)
        default:
            return .requestPlain
        }
    }
    
    // 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    /// 显示loading
    var showLoading: Bool {
        switch self {
        case  .culturaActivityDetail(let parameters),
                .sessionList(let parameters),
                .judgeUserCollection(let parameters),
                .judgeUserIsApplied(let parameters),
                .addCollection(let parameters),
                .cancelCollection(let parameters),
                .applyComfirmInfo(let parameters),
                .applierManagerList(let parameters),
                .addApplier(let parameters),
                .deleteApplier(let parameters),
                .activityLocationInfo(let parameters),
                .activityShareInfo(let parameters),
                .commitApplyInfo(let parameters),
                .applySuccessInfo(let parameters),
                .cancelApplied(let parameters),
                .myActivityList(let parameters),
                .myCollectionActivities(let parameters):
            if let showsLoading = parameters["showsLoading"] as? Bool {
                return showsLoading
            }
            return false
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
            case .addCollection(params: _),
                    .cancelCollection(params: _),
                    .deleteApplier(params: _),
                    .refreshQrCode(params: _),
                    .cancelApplied(params: _):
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
        case .addCollection(params: _),
                .cancelCollection(params: _),
                .deleteApplier(params: _),
                .refreshQrCode(params: _),
                .cancelApplied(params: _):
            return ["Content-Type": "application/x-www-form-urlencoded"]
        default:
            return nil
        }
    }
}
