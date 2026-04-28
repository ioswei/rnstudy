//
//  SIWSApi.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya

enum SIWSApi: SNetworkingProtocol {
    
    ///  首页
    case home(parameters: [String: Any])
    
    ///  重磅推荐
    case heavyRecommendPage(parameters: [String: Any])
    
    /// 商品详情
    case productDetail(parameters: [String: Any])
    
    /// 独家专享列表
    case exclusiveRecommendPage(parameters: [String: Any])
    
    /// 主推商品列表
    case mainPromotedPage(parameters: [String: Any])
    
    /// 独家推荐分类tab列表
    case exclusiveRecommendCategory(parameters: [String: Any])
    
    /// 主推商品分类tab列表
    case mainPromotedCategory(parameters: [String: Any])
    
    /// 根据定位获取逛店模式
    case locationMode(parameters: [String: Any], verificationCustom: String?)
    
    /// 根据定位查询附近门店
    case nearbyStationList(parameters: [String: Any])
    
    /// 保存分类顺序
    case categorySortSave(parameters: [String: Any])
    
    /// 商品收藏-逛店
    case goodsCollectFromStore(parameters: [String: Any])
    
    /// 商品取消收藏-逛店
    case goodsCancelCollectFromStore(parameters: [String: Any])
    
    /// 门店优惠分类列表
    case storeMarketingCategory(parameters: [String: Any])
    
    /// 门店优惠活动分页
    case storeActivityPage(parameters: [String: Any])
    
    /// 活动商品范围分页
    case marketingActivityProductPage(parameters: [String: Any])
    
    /// 可用优惠券分页
    case storeAvailableCouponPage(parameters: [String: Any])
    
    /// 充值优惠查询
    case rechargeDiscountQuery(parameters: [String: Any])
    
    /// 商品详情页AI推荐评价
    case aiRecommendTextReview(parameters: [String: Any])
    
    /// 查询AI荐书标签及用户数据
    case aiRecommendBookTag
    
    /// 保存用户选择的AI荐书标签
    case aiRecommendBookTagSave(parameters: [String: Any])

    /// AI荐书
    case aiRecommendBookRecommend(parameters: [String: Any])
    
    /// 不感兴趣（可取消）
    case aiRecommendBookUninterested(parameters: [String: Any])
    
    /// 查询用户是否已选择AI荐书标签
    case aiRecommendBookTagIsSelected
    
    var method: Moya.Method {
        switch self {
        case .home,
                .heavyRecommendPage,
                .productDetail,
                .exclusiveRecommendPage,
                .mainPromotedPage,
                .exclusiveRecommendCategory,
                .mainPromotedCategory,
                .locationMode,
                .nearbyStationList,
                .categorySortSave,
                .goodsCollectFromStore,
                .goodsCancelCollectFromStore,
                .storeMarketingCategory,
                .storeActivityPage,
                .marketingActivityProductPage,
                .storeAvailableCouponPage,
                .rechargeDiscountQuery,
                .aiRecommendTextReview,
                .aiRecommendBookTag,
                .aiRecommendBookTagSave,
                .aiRecommendBookRecommend,
                .aiRecommendBookUninterested,
                .aiRecommendBookTagIsSelected:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .home:
            return "app-application-content-api-v2/anonymous/store-visit/home"
        case .heavyRecommendPage:
            return "app-application-content-api-v2/anonymous/store-visit/heavy-recommend/page"
        case .productDetail:
            return "app-application-content-api-v2/anonymous/store-visit/product-detail/query"
        case .exclusiveRecommendPage:
            return "app-application-content-api-v2/anonymous/store-visit/exclusive-recommend/page"
        case .mainPromotedPage:
            return "app-application-content-api-v2/anonymous/store-visit/main-promoted/page"
        case .exclusiveRecommendCategory:
            return "app-application-content-api-v2/anonymous/store-visit/exclusive-recommend-category/list"
        case .mainPromotedCategory:
            return "app-application-content-api-v2/anonymous/store-visit/main-promoted-category/list"
        case .locationMode:
            return "app-application-content-api-v2/anonymous/store-visit/location/mode"
        case .nearbyStationList:
            return "app-application-content-api-v2/anonymous/store-visit/location/nearby-station/list"
        case .categorySortSave:
            return "app-application-content-api-v2/store-visit/category-sort/save"
        case .goodsCollectFromStore:
            return "app-application-mall-api-v2/ope/goods/collect-from-store"
        case .goodsCancelCollectFromStore:
            return "app-application-mall-api-v2/ope/goods/cancel-collect-from-store"
        case .storeMarketingCategory:
            return "app-application-content-api-v2/anonymous/store-visit/marketing/store-marketing-category/list"
        case .storeActivityPage:
            return "app-application-content-api-v2/anonymous/store-visit/marketing/store-activity/page"
        case .marketingActivityProductPage:
            return "app-application-content-api-v2/anonymous/store-visit/marketing/activity-product/page"
        case .storeAvailableCouponPage:
            return "app-application-content-api-v2/store-visit/store-available-coupon/page"
        case .rechargeDiscountQuery:
            return "app-application-content-api-v2/anonymous/store-visit/marketing/recharge_discount/query"
        case .aiRecommendTextReview:
            return "app-application-content-api-v2/store-visit/ai-recommend-text/review"
        case .aiRecommendBookTag:
            return "app-application-content-api-v2/anonymous/store-visit/ai-recommend-book-tag/query"
        case .aiRecommendBookTagSave:
            return "app-application-content-api-v2/store-visit/ai-recommend-book-tag/save"
        case .aiRecommendBookRecommend:
            return "app-application-content-api-v2/store-visit/ai-recommend-book/recommend"
        case .aiRecommendBookUninterested:
            return "app-application-content-api-v2/store-visit/ai-recommend-book/uninterested"
        case .aiRecommendBookTagIsSelected:
            return "app-application-content-api-v2/store-visit/ai-recommend-book-tag/is-selected"
        }
    }
    
    var task: Task {
        switch self {
        case .home(let parameters),
                .heavyRecommendPage(let parameters),
                .productDetail(let parameters),
                .exclusiveRecommendPage(let parameters),
                .mainPromotedPage(let parameters),
                .exclusiveRecommendCategory(let parameters),
                .mainPromotedCategory(let parameters),
                .nearbyStationList(let parameters),
                .storeMarketingCategory(let parameters),
                .storeActivityPage(let parameters),
                .marketingActivityProductPage(let parameters),
                .rechargeDiscountQuery(let parameters):
            return .requestParameters(parameters: parameters, encoding: JSONEncoding.default)
        case .locationMode(let parameters, _):
            return .requestParameters(parameters: parameters, encoding: JSONEncoding.default)
        case .categorySortSave(parameters: let parameters),
                .goodsCancelCollectFromStore(let parameters),
                .goodsCollectFromStore(let parameters),
                .storeAvailableCouponPage(let parameters),
                .aiRecommendTextReview(let parameters),
                .aiRecommendBookTagSave(let parameters),
                .aiRecommendBookRecommend(let parameters),
                .aiRecommendBookUninterested(let parameters):
            return .requestData(parameters.jsonData()!)
        default :
            return .requestPlain
        }
    }
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .locationMode( _, let verificationCustom):
            if let verificationCustom = verificationCustom {
                return VerificationRule.init(custom: verificationCustom)
            } else {
                return VerificationRule(path: true, parameters: false)
            }
        case .aiRecommendBookTagIsSelected:
            return VerificationRule(path: true, parameters: false)
        case .aiRecommendBookRecommend:
            return VerificationRule(path: true, parameters: true, cancle: false)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    }
}
