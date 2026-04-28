//
//  IntegralApi.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum IntegralApi: SNetworkingProtocol {
    /// 查询积分抽奖活动详细信息
    case queryIntegralActivityInfo(parameters: [String: Any])
    /// 抽奖
    case lotteryDraw(parameters: [String: Any])
    /// 查询当前积分抽奖活动的中奖记录轮播列表
    case queryWinRecordCarouselList(parameters: [String: Any])
    /// 查询当前积分抽奖活动的我的中奖记录列表
    case queryMyWinRecordList(parameters: [String: Any])
    /// 查询已上架的积分抽奖活动列表
    case queryGroundedActivityList
    /// 积分抽奖活动页 - 分享
    case integralActivityShare(parameters: [String: Any])
    /// 积分抽奖活动页弹窗 - 确认收货信息
    case integralActivitySureAddress(parameters: [String: Any])
    /// 积分抽奖活动页弹窗 - 放弃再抽一次
    case integralActivityAbandonLuckDrawAgain(parameters: [String: Any])
    /// 查询单条中奖记录
    case findRecord(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case    .queryIntegralActivityInfo,
                .queryWinRecordCarouselList,
                .queryGroundedActivityList,
                .integralActivityShare:
            return .get
        case    .lotteryDraw,
                .integralActivityAbandonLuckDrawAgain,
                .findRecord,
                .queryMyWinRecordList,
                .integralActivitySureAddress:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .queryIntegralActivityInfo:
            return "app-application-lottery-api/lotteries/activity-detail"
        case .findRecord:
            return "app-application-lottery-api/lotteries/findRecord"
        case .lotteryDraw:
            return "app-application-lottery-api/lotteries/drawAction"
        case .queryWinRecordCarouselList:
            return "app-application-lottery-api/lotteries/hit-records"
        case .queryMyWinRecordList:
            return "app-application-lottery-api/lotteries/findRecordsPage"
        case .queryGroundedActivityList:
            return "app-application-lottery-api/lotteries/published-activities"
        case .integralActivityShare:
            return "app-application-lottery-api/lotteries/share"
        case .integralActivitySureAddress:
            return "app-application-lottery-api/lotteries/submit-contact-info-v2"
        case .integralActivityAbandonLuckDrawAgain:
            return "app-application-lottery-api/lotteries/draw/cancel-again"
        }
    }
    
    var task: Task {
        switch self {
        case .queryIntegralActivityInfo(let parameters),
                .lotteryDraw(let parameters),
                .queryWinRecordCarouselList(let parameters),
                .queryMyWinRecordList(let parameters),
                .integralActivityShare(let parameters),
                .findRecord(let parameters),
                .integralActivitySureAddress(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        case  .integralActivityAbandonLuckDrawAgain(let parameters):
            return .requestParameters(parameters: parameters, encoding: URLEncoding(destination: .httpBody, arrayEncoding: .brackets, boolEncoding: .numeric))
        default:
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
        case .queryIntegralActivityInfo,
                .queryWinRecordCarouselList,
                .queryMyWinRecordList,
                .queryGroundedActivityList,
                .integralActivityShare,
                .findRecord,
                .integralActivitySureAddress,
                .integralActivityAbandonLuckDrawAgain:
            return false
            
        case .lotteryDraw:
            return true
        }
    }
    
    var signString: String {
        switch task {
        case let .requestData(data):
            return String(data: data, encoding: .utf8) ?? ""
        case let .requestParameters(parameters, _):
            switch self {
            case .integralActivityAbandonLuckDrawAgain(parameters: _):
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
        case .integralActivityAbandonLuckDrawAgain(parameters: _):
            return ["Content-Type": "application/x-www-form-urlencoded"]
        default:
            return nil
        }
    } 
}

