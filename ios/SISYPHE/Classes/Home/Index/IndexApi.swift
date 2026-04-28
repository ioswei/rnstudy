//
//  IndexApi.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/28.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum IndexApi: SNetworkingProtocol {
    ///获取阅历日期集合
    case getCalendarDateList(params: [String: Any])
    
    ///开启福利-返回当前活动下配置的福利 + 系统内部自动领取
    case activateBenefits(params: [String: Any])
    ///龙字玩法首页-累计点亮-宝箱领取和查询
    case gamesActivateBenefits(params: [String: Any])
    
    ///龙字玩法首页-连续点亮-神秘大礼领取和查询
    case continuGamesActivateBenefits(params: [String: Any])
    
    ///查看当前阅历龙字（未点亮也可查看）
    case findNoLitUpCalendarDragon(params: [String: Any])
    ///查看当前阅历龙字（已点亮才可查看
    case findCalendarDragon(params: [String: Any])
    
    ///查询当前阅历龙字是否点亮
    case findIsLitUp(params: [String: Any])
    
    ///龙字玩法首页-头部信息
    case findCalendarHead
    ///龙字玩法首页-连续点亮-当前月没有连续点亮活动则没有
    case findContinuousLighting
    ///龙字玩法首页-累计点亮-当前年没有累计点亮活动则没有
    case findTotalLighting
    
    ///龙字玩法首页-龙字点亮记录
    case findLightingUpRecords
    ///点亮当前阅历龙字
    case litUpDragon
    
    ///节假日
    case getCalendarSpecialDayDateList(params: [String: Any])
    ///商品搜索
    case goodsSearch(params: [String: Any])
    ///精确商品搜索
    case goodsAccurateSearch(params: [String: Any])
    ///搜索词过滤
    case searchFilter(params: [String: Any])
    ///搜索词过滤
    case blessFilter(params: [String: Any])
    ///配置
    case config
    ///热门搜索
    case hotRecommended(params: [String: Any])
    ///猜你喜欢
    case guessWhat(params: [String: Any])
    ///文章榜单位查询
    case queryHomeArticleRank(params: [String: Any])
    /// 独家定制banner
    case exclusiveBanners(params: [String: Any])
    /// 独家定制分类
    case exclusiveCategory(params: [String: Any])
    /// 独家定制商品
    case exclusiveGoods(params: [String: Any])
    /// 主题列表-树
    case querytopicTree
    /// 我的主题 -- 我的订阅&浏览历史
    case myTopicSubscribe(params: [String: Any])
    /// 获取当前启动广告
    case getCurrentAdvertisement
    /// 重磅想要
    case wantBlockbuster(params: [String: Any])
    /// 刷新单个重磅
    case singleBlockbuster(params: [String: Any])
    /// 阅历明天见的数据 日期过去了多少 百分比
    case seeYouTomorrow
    /// 阅历用户反馈
    case feedback(params: [String: Any])
    /// 阅历-领取记录
    case findClaimRecords(params: [String: Any])
    /// 活动前置校验：true-能够开启活动/false-不能开启活动
    case checkActivity
    /// 活动校验并获取配置(3合1接口)
    case preCheckAndQueryConfig
    /// 校验点击区域-点击时判断该区域是否能够获取福利
    case checkRegion(params: [String: Any])
    /// 查询赠送亲情卡
    case queryPickUpGuide
    /// 神策配置信息
    case saConfig
    var method: Moya.Method {
        switch self {
        case .config,
             .exclusiveCategory,
             .queryPickUpGuide,
             .saConfig:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .exclusiveBanners:
            return "app-application-mall-api-v2/anonymous/exclusive/customized/findBanners"
        case .exclusiveCategory:
            return "app-application-mall-api-v2/anonymous/exclusive/customized/v2/findFilterItems"
        case .exclusiveGoods:
            return "app-application-mall-api-v2/anonymous/exclusive/customized/v2/findGoodsPage"
        case .goodsSearch:
            return "app-application-common-api-v2/anonymous/search/goods"
        case .goodsAccurateSearch:
            return "app-application-common-api-v2/anonymous/search/goods/accurate"
        case .searchFilter:
            return "app-application-common-api-v2/anonymous/search/sensitive-filter"
        case .blessFilter:
            return "app-application-mall-api-v2/anonymous/blessing/sensitive-filter"
        case .config:
            return "app-application-common-api-v2/anonymous/common/sys/config"
        case .hotRecommended:
            return "app-application-mall-api-v2/anonymous/recommend/toprecommend-v1"  //不需要登录加入 anonymous
        case .guessWhat:
            return "app-application-mall-api-v2/anonymous/recommend/guess-what"
        case .queryHomeArticleRank:
            return "app-application-content-api-v2/anonymous/content/article/query/query-home-article-rank"
        case .getCalendarDateList:
            return "app-application-content-api-v2/anonymous/content/calendar/h5/get-calendar-by-date-list"
        case .getCalendarSpecialDayDateList:
            return "app-application-content-api-v2/anonymous/content/calendar/h5/get-calendar-special-day-list"
        case .activateBenefits:
            return "app-application-content-api-v2/anonymous/calendar/play/method/activateBenefits"
        case .gamesActivateBenefits:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/receiveAccumulatedIlluminationPrize"
            
        case .continuGamesActivateBenefits:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/receiveContinuousLightingMysteriousPrize"
            
        case .findContinuousLighting:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findContinuousLighting"
            
        case .findTotalLighting:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findAccumulatedIllumination"
            
        case .findNoLitUpCalendarDragon:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findNoLitUpCalendarDragon"
        case .findCalendarDragon:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findCalendarDragon"
        case .findIsLitUp:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findIsLitUp"
        case .findCalendarHead:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findHeadInfo"
        case .findLightingUpRecords:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/findLightingUpRecords"
        case .litUpDragon:
            return "app-application-content-api-v2/anonymous/calendar/dragon/character/litUp"
        case .querytopicTree:
            return "app-application-mall-api-v2/anonymous/topic/v2/topic-tree"
        case .myTopicSubscribe:
            return "app-application-mall-api-v2/anonymous/topic/mySubscribe"
        case .getCurrentAdvertisement:
            return "app-application-content-api-v2/anonymous/anniversary/findSpreadItsTail"
        case .wantBlockbuster:
            return "app-application-mall-api-v2/anonymous/release-calendar/agg/wanted"
        case .singleBlockbuster:
            return "app-application-mall-api-v2/anonymous/release-calendar/agg/wanted/info"
        case .seeYouTomorrow:
            return "app-application-content-api-v2/anonymous/content/calendar/see-you-tomorrow"
        case .feedback:
            return "app-application-content-api-v2/anonymous/content/calendar/feedback"
        case .findClaimRecords:
            return "app-application-content-api-v2/calendar/claim/findClaimPage"
        case .preCheckAndQueryConfig:
            return "app-application-content-api-v2/anonymous/calendar/play/method/preCheckAndQueryConfig"
        case .checkRegion:
            return "app-application-content-api-v2/anonymous/calendar/play/method/checkRegion"
        case .queryPickUpGuide:
            return "app-application-common-api-v2/familyCard/queryPickUpGuide"
        case .checkActivity:
            return "app-application-content-api-v2/anonymous/calendar/play/method/checkActivity"
        case .saConfig:
            return "app-application-common-api-v2/anonymous/common/sys/get-burying-point-config"
        }
    }
    var task: Task {
        switch self {
        case .goodsSearch(params: let parameter),
             .goodsAccurateSearch(params: let parameter),
             .searchFilter(params: let parameter),
             .blessFilter(params: let parameter),
             .hotRecommended(params: let parameter),
             .guessWhat(params: let parameter),
             .getCalendarDateList(params: let parameter),
             .getCalendarSpecialDayDateList(params: let parameter),
             .queryHomeArticleRank(params: let parameter),
             .myTopicSubscribe(params: let parameter),
             .exclusiveBanners(params: let parameter),
             .exclusiveGoods(params: let parameter),
             .wantBlockbuster(params: let parameter),
             .singleBlockbuster(params: let parameter),
             .activateBenefits(params: let parameter),
             .gamesActivateBenefits(params: let parameter),
             .continuGamesActivateBenefits(params: let parameter),
             .findNoLitUpCalendarDragon(params: let parameter),
             .findCalendarDragon(params: let parameter),
             .findIsLitUp(params: let parameter),
             .feedback(params: let parameter),
             .findClaimRecords(params: let parameter),
             .checkRegion(params: let parameter):
            return .requestData(parameter.jsonData()!)
        case .config,
             .exclusiveCategory,
             .getCurrentAdvertisement,
             .querytopicTree,
             .findCalendarHead,
             .findLightingUpRecords,
             .litUpDragon,
             .seeYouTomorrow,
             .findContinuousLighting,
             .findTotalLighting,
             .preCheckAndQueryConfig,
             .queryPickUpGuide,
             .checkActivity,
             .saConfig:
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
        case    .querytopicTree,
                .findCalendarDragon,
                .findNoLitUpCalendarDragon,
                .activateBenefits,
                .gamesActivateBenefits,
                .continuGamesActivateBenefits,
                .findContinuousLighting,
                .litUpDragon:
            return true
        case .goodsSearch(let parameters),
                .myTopicSubscribe(let parameters),
                .exclusiveGoods(let parameters):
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
        case .getCalendarDateList:
            return VerificationRule(path: true, parameters: true, cancle: false)
        case .findTotalLighting:
            return VerificationRule(path: true, parameters: false, cancle: true)
        case .findContinuousLighting:
            return VerificationRule(path: true, parameters: false, cancle: true)
        case .findClaimRecords:
            return VerificationRule(path: true, parameters: false, cancle: true)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
    
    var cachedPath: String {
        switch self {
        case .querytopicTree:
            return self.path
        default:
            return ""
        }
    }
    
    var cachedParameters: [String : Any]? {
        switch self {
        default:
            return nil
        }
    }
    
    var cacheExpireSeconds: TimeInterval {
        switch self {
        case .querytopicTree:
            //主题找书
            return 60 * 60
        default:
            return 0
        }
    }
}

