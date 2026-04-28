//
//  UserApi.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/13.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Moya

enum UserApi: SNetworkingProtocol {
    case couponsCount(params: [String: Any])
    case feadback(params: [String: Any])
    case robotCatList
    case cartExecuteCommand(params: [String: Any])
    case defaultAddress(params: [String: Any])
    case couponList(params: [String: Any])
    case shoppingCartSum
    case clientId
    case latestVersion
    case userAppProtocol
    case companyLicense
    /// 个人中心-基础信息
    case basicInfo
    /// 订单数量
    case orderAmount
    /// 修改个人简介
    case modifyBrief(parameters: [String: Any])
    /// 用户当前隐私设置
    case userPrivacies
    /// 设置用户隐私
    case setPrivacy(parameters: [String: Any])
    /// 查询用户行为屏蔽状态
    case authShield
    /// 分享用户列表
    case shareUserList(parameters: [String: Any])
    ///用户举报
    case impeach(parameters: [String: Any])
    ///获取活动商品小计
    case getActivitySubtotal(parameters: [String: Any])
    /// 用户积分统计
    case integralStatistics
    /// 积分动态
    case integralDynamic(parameters: [String: Any])
    /// 积分兑换商品列表
    case integralGoodsList(parameters: [String: Any])
    /// 兑换积分商品
    case exchangeGoods(parameters: [String: Any])
    /// 积分订单列表
    case exchangeRecordList(parameters: [String: Any])
    /// 积分商品详情
    case integralGoodsDetail(parameters: [String: Any])
    /// 用户挽留页信息
    case retainItems
    /// 获取用户中心信息,展示用户动态码
    case appDynamicQRCodeInfo
    /// 获取积分商品分类
    case fetchIntegralGoodsCategory
    /// 获取书摘书评列表
    case publicReviewPageList(parameters: [String: Any])
    /// 删除书摘书评
    case deleteReview(parameters: [String: Any])
    /// 点赞
    case thumbsReview(parameters: [String: Any])
    /// 获取423活动配置信息
    case getReadMonthConfig
    /// 我的勋章列表
    case badgePageList
    /// 获取初音未来活动配置信息
    case getChuYinConfig
    
    /// 兑换券
    case changeCoupon(parameters: [String: Any])

    /// 查询转赠记录
    case getGiftRecord(parameters: [String: Any])
    
    /// [转赠]取消转赠
    case couponsCancelGift(parameters: [String: Any])
    
    /// [转赠]生成分享链接
    case couponsGenerateShareLink(parameters: [String: Any])

    ///兑换袋-兑换商品分页查询
    case findIntegralProductPage(parameters: [String: Any])
    
    ///兑换袋-总数量
    case findCreditsAll
    
    ///兑换商品详情页-加入兑换袋
    case addIntegralProduct(parameters: [String: Any])
    
    ///兑换袋-全部清空
    case delAllIntegralProduct
    
    ///兑换袋-删除指定商品
    case delIntegralProduct(parameters: [String: Any])
    
    ///兑换袋-加减商品
    case exchangeIntegralProduct(parameters: [String: Any])
    
    ///兑换袋-检查积分兑换袋商品是否可以兑换
    case checkIntegralProduct(parameters: [String: Any])
    
    ///兑换袋-兑换记录
    case integralExchangeRecordsPage(parameters: [String: Any])
    
    ///兑换袋-批量-设置商品数量
    case integralBatchSetProductNum(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .couponsCount,
                .shoppingCartSum,
                .clientId,
                .userAppProtocol,
                .companyLicense,
                .defaultAddress,
                .latestVersion,
                .basicInfo,
                .orderAmount,
                .userPrivacies,
                .authShield,
                .getActivitySubtotal,
                .robotCatList,
                .integralStatistics,
                .appDynamicQRCodeInfo,
                .retainItems:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .couponsCount:
            return "app-application-common-api-v2/mine/coupons/count"
        case .feadback:
            return "app-application-common-api-v2/common/feedback/add"
        case .cartExecuteCommand:
            return "app-application-cart-api/cart/cart-command"
        case .defaultAddress:
            return "app-application-mall-api-v2/order/query/user-address-default"
        case .couponList:
            return "app-application-common-api-v2/mine/coupons/list"
        case .shoppingCartSum:
            return "app-application-cart-api/cart/get-product-amount"
        case .clientId:
            return "app-application-common-api-v2/anonymous/user/cid"
        case .latestVersion:
            return "app-application-common-api-v2/anonymous/common/app-version/latest-version"
        case .userAppProtocol:
            return "app-application-common-api-v2/anonymous/common/agreement/latest-user-protocol-version"
        case .companyLicense:
            return "app-application-common-api-v2/anonymous/common/license/select-license-list"
        case .basicInfo:
            return "app-application-common-api-v2/anonymous/user/user-info"
        case .orderAmount:
            return "app-application-mall-api-v2/order/query/user-order-amount"
        case .modifyBrief:
            return "app-application-common-api-v2/user/modify-display-message"
        case .userPrivacies:
            return "app-application-common-api-v2/user/get-privacies"
        case .setPrivacy:
            return "app-application-common-api-v2/user/set-privacies"
        case .authShield:
            return "app-application-common-api-v2/user/query-user-behavior-auth-shield"
        case .shareUserList:
            return "app-application-common-api-v2/user/get-share-focus-list"
        case .impeach:
            return "app-application-common-api-v2/user/impeach"
        case .getActivitySubtotal:
            return "app-application-cart-api/calculator/insufficient-price"
        case .robotCatList:
            return "app-application-cart-api/cart/robot-get-cart-list"
        case .integralStatistics:
            return "app-application-common-api-v2/mine/integral/get-user-integral-statistics"
        case .integralDynamic:
            return "app-application-common-api-v2/mine/integral/get-user-integral-dynamic"
        case .integralGoodsList:
            return "app-application-mall-api-v2/integral/search-integral-product"
        case .exchangeGoods:
            return "app-application-cart-api/order/integral-create-order"
        case .exchangeRecordList:
            return "app-application-common-api-v2/mine/integral/query-user-integral-order-record"
        case .integralGoodsDetail:
            return "app-application-mall-api-v2/integral/get-integral-product-detail"
        case .retainItems:
            return "app-application-common-api-v2/user/logout/get-user-marketing-info"
        case .appDynamicQRCodeInfo:
            return "app-application-common-api-v2/user/app-dynamic-qrcode-info"
        case  .fetchIntegralGoodsCategory:
            return "app-application-mall-api-v2/integral/find-integral-product-category-list"
        case .publicReviewPageList:
            return "app-application-content-api-v2/anonymous/review/data/v2/publicReviewPageList"
        case .deleteReview:
            return "app-application-content-api-v2/anonymous/review/publisher/removeReview"
        case .thumbsReview:
            return "app-application-content-api-v2/anonymous/review/tool/thumbsReviewTool"
        case .getReadMonthConfig:
            return "app-application-content-api-v2/anonymous/read/book/getActivityConfig"
        case .badgePageList:
            return "app-application-content-api-v2/anonymous/badge/data/publicReviewBadgePageList"
        case .getChuYinConfig:
            return "app-application-content-api-v2/anonymous/store/activity/findShopTourOperate"
        case .changeCoupon:
            return "app-application-common-api-v2/mine/coupons/redeem-code-collect-coupon"
        case .getGiftRecord:
            return "app-application-common-api-v2/mine/coupons/get-gift-record"
        case .couponsCancelGift:
            return "app-application-common-api-v2/mine/coupons/cancel-gift"
        case .couponsGenerateShareLink:
            return "app-application-common-api-v2/mine/coupons/generate-share-link"
        case .findIntegralProductPage:
            return "app-application-mall-api-v2/integral/action/find-integral-product-page"
        case .findCreditsAll:
            return "app-application-mall-api-v2/integral/action/find-all"
        case .addIntegralProduct:
            return "app-application-mall-api-v2/integral/action/add-integral-product"
        case .delAllIntegralProduct:
            return "app-application-mall-api-v2/integral/action/del-all-integral-product"
        case .delIntegralProduct:
            return "app-application-mall-api-v2/integral/action/del-integral-product"
        case .exchangeIntegralProduct:
            return "app-application-mall-api-v2/integral/action/integral-bag/set-product-num"
        case .checkIntegralProduct:
            return "app-application-mall-api-v2/integral/action/check-integral-bag-product"
        case .integralExchangeRecordsPage:
            return "app-application-mall-api-v2/integral/action/integral-exchange-records-page"
        case .integralBatchSetProductNum:
            return "app-application-mall-api-v2/integral/action/integral-bag/batch-set-product-num"
        }
    }
    
    var task: Task {
        switch self {
        case .feadback(let parameters),
                .couponList(let parameters),
                .shareUserList(let parameters),
                .impeach(let parameters),
                .integralGoodsList(let parameters),
                .exchangeGoods(let parameters),
                .exchangeRecordList(let parameters),
                .integralGoodsDetail(let parameters),
                .cartExecuteCommand(let parameters),
                .modifyBrief(let parameters),
                .setPrivacy(let parameters),
                .integralDynamic(let parameters),
                .publicReviewPageList(let parameters),
                .deleteReview(let parameters),
                .thumbsReview(let parameters),
                .changeCoupon(let parameters),
                .couponsGenerateShareLink(let parameters),
                .findIntegralProductPage(let parameters),
                .addIntegralProduct(let parameters),
                .delIntegralProduct(let parameters),
                .exchangeIntegralProduct(let parameters),
                .checkIntegralProduct(let parameters),
                .integralExchangeRecordsPage(let parameters),
                .integralBatchSetProductNum(let parameters):
            return .requestData(parameters.jsonData()!)
        case .getActivitySubtotal(let parameters),
                .getGiftRecord(let parameters),
                .couponsCancelGift(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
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
        case .couponsCount,
                .shoppingCartSum,
                .clientId,
                .couponList,
                .latestVersion,
                .basicInfo,
                .orderAmount,
                .setPrivacy,
                .authShield,
                .shareUserList,
                .userAppProtocol,
                .impeach,
                .getActivitySubtotal,
                .integralStatistics,
                .integralGoodsList,
                .appDynamicQRCodeInfo,
                .integralGoodsDetail,
                .getReadMonthConfig,
                .getChuYinConfig,
                .getGiftRecord,
                .findIntegralProductPage:
            return false
        case .integralDynamic(let parameters),
                .exchangeRecordList(let parameters),
                .cartExecuteCommand(let parameters),
                .publicReviewPageList(let parameters),
                .defaultAddress(let parameters):
            if let show = parameters["showsLoading"] as? Bool {
                return show
            }
            return false
        default:
            return true
        }
    }
    
    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case .appDynamicQRCodeInfo:
            return VerificationRule(path: true, parameters: false)
        default:
            return VerificationRule(path: false, parameters: false)
        }
    } 
}
