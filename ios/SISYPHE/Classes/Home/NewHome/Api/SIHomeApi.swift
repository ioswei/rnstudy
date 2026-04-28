//
//  SIHomeApi.swift
//  SISYPHE
//
//  Created by blank on 2024/5/6.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Moya
import UIKit

enum SIHomeApi: SNetworkingProtocol {
    case home
    case heavyPatch ///重磅瓦片
    case calendarRed ///首页阅历红点
    case cardId(params: [String: Any]?, path: String)
    case exquisiteCategoryList /// 精选新书顶部分类列表
    case soonUpCategoryList /// 即将上架顶部分类列表
    case exquisiteBigCard(params: [String: Any]) /// 精选新书大卡片
    case soonUpBigCard(params: [String: Any]) /// 即将上架大卡片
    case exquisiteSmallCard(params: [String: Any]) /// 精选新书小卡片
    case soonUpSmallCard(params: [String: Any]) /// 即将上架小卡片
    case releaseCalendarCategory /// 重磅分类列表
    case releaseCalendarPage(params: [String: Any]) /// 重磅分页列表
    case releaseCalendarCalendar(params: [String: Any]) ///重磅日历
    case highPopularitySmallCardPage(params: [String: Any]) ///超高人气 小卡片分页列表
    case exclusiveSmallCardPage(params: [String: Any]) ///独家专享 小卡片分页列表
    case exclusiveSmallCardCategoryList ///独家专享 小卡片顶部一级分类列表
    case exclusiveBigCardPage(params: [String: Any]) ///独家专享 大卡片
    case valuableCollectiblePage(params: [String: Any]) /// 高值珍藏

    var method: Moya.Method {
        switch self {
        case .home,
                .heavyPatch,
                .cardId,
                .exquisiteCategoryList,
                .soonUpCategoryList,
                .exquisiteBigCard,
                .soonUpBigCard,
                .exquisiteSmallCard,
                .soonUpSmallCard,
                .releaseCalendarCategory,
                .releaseCalendarPage,
                .releaseCalendarCalendar,
                .highPopularitySmallCardPage,
                .exclusiveSmallCardPage,
                .exclusiveSmallCardCategoryList,
                .exclusiveBigCardPage,
                .valuableCollectiblePage:
            return .post
        case .calendarRed:
            return .get
        }
    }
    
    var path: String {
        switch self {
        case .home:
            return "app-application-mall-api-v2/anonymous/index/cache/home/v2"
        case .heavyPatch:
            return "app-application-mall-api-v2/anonymous/home/heavy-selling-patch"
        case .cardId(_, let path):
            return "app-application-mall-api-v2/anonymous/home/card/\(path)"
        case .calendarRed:
            return "app-application-content-api-v2/anonymous/content/calendar/get-switch/remind"
        case .exquisiteCategoryList:
            return "app-application-mall-api-v2/anonymous/agg/exquisite/small-card-category-list"
        case .soonUpCategoryList:
            return "app-application-mall-api-v2/anonymous/agg/soon-up/small-card-category-list"
        case .exquisiteBigCard:
            return "app-application-mall-api-v2/anonymous/agg/exquisite/big-card-page"
        case .soonUpBigCard:
            return "app-application-mall-api-v2/anonymous/agg/soon-up/big-card-page"
        case .exquisiteSmallCard:
            return "app-application-mall-api-v2/anonymous/agg/exquisite/small-card-page"
        case .soonUpSmallCard:
            return "app-application-mall-api-v2/anonymous/agg/soon-up/small-card-page"
        case .releaseCalendarCategory:
            return "app-application-mall-api-v2/anonymous/agg/release-calendar/category-list"
        case .releaseCalendarPage:
            return "app-application-mall-api-v2/anonymous/agg/release-calendar/page"
        case .releaseCalendarCalendar:
            return "app-application-mall-api-v2/anonymous/agg/release-calendar/calendar"
        case .highPopularitySmallCardPage:
            return "app-application-mall-api-v2/anonymous/agg/high-popularity/small-card-page"
        case .exclusiveSmallCardPage:
            return "app-application-mall-api-v2/anonymous/agg/exclusive/small-card-page"
        case .exclusiveSmallCardCategoryList:
            return "app-application-mall-api-v2/anonymous/agg/exclusive/small-card-category-list"
        case .exclusiveBigCardPage:
            return "app-application-mall-api-v2/anonymous/agg/exclusive/big-card-page"
        case .valuableCollectiblePage:
            return "app-application-mall-api-v2/anonymous/agg/valuable-collectible/page"
        }
    }
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .releaseCalendarPage:
            return VerificationRule(path: true, parameters: false)
        case .releaseCalendarCalendar:
            return VerificationRule(path: true, parameters: true)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
    
    var task: Task {
        switch self {
        case .cardId(let params, _ ):
            if let params = params {
                return .requestData(params.jsonData()!)
            }
        case .exquisiteBigCard(let params),
                .exquisiteSmallCard(let params),
                .soonUpSmallCard(let params),
                .soonUpBigCard(let params),
                .releaseCalendarPage(let params),
                .releaseCalendarCalendar(let params),
                .highPopularitySmallCardPage(let params),
                .exclusiveSmallCardPage(let params),
                .exclusiveBigCardPage(let params),
                .valuableCollectiblePage(let params):
            return .requestData(params.jsonData()!)
        default:
            return .requestPlain
        }
        return .requestPlain
    }
}
