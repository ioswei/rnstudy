 //
//  BookDetailApi.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/28.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import UIKit

enum BookDetailApi: SNetworkingProtocol {
    case bookHeatAdd(params: [String: Any])
    case addRate(params: [String: Any])
    /// 提醒补货/
    case remindToggle(params: [String: Any])
    /// 商品组合/
    case fetchGoodsDetailGroup(params: [String: Any])
    /// 新增图书和非书头部信息详情/
    case newLifeSpumaininfo(params: [String: Any])
    case bookCollect(params: [String: Any])
    case bookCancelCollect(params: [String: Any])
    /// 主客态-查询我的收藏(无权限查看返回200019状态码)/
    case personalBookCollect(params: [String: Any])
    /// 查询祝福语分页列表/
    case blessingPages(params: [String: Any])
    /// 获取活动详情
    case goodsActivityInfo(params: [String: Any])
    /// 商品活动搜索
    case goodsActivitySearch(params: [String: Any])
    /// 查询商品活动信息
    case fetchSkuSpuActivityInfo(params: [String: Any])
    /// 查询商品活动信息2.9.0
    case fetchSkuActivity(params: [String: Any])
    /// 查询组合商品活动信息
    case fetchCombineActivityInfo(params: [String: Any])
    /// 获取满赠/换购商品列表（购物车）
    case fetchActivityGiftsCart(params: [String: Any])
    /// 获取满赠/换购商品列表（购物车没有满足活动条件时）
    case fetchActivityGiftsCartNomal(params: [String: Any])
    /// 获取满赠/换购商品列表（立即购买）
    case fetchActivityGiftsBuy(params: [String: Any])
    /// 确认订单获取商品sku信息
    case skuDetails(parameters: [String])
    /// 批量收藏商品
    case multiGoodsCollect(parameters: [String])
    /// 获取商品预售详情
    case getGoodsPresale(parameters: [String: Any])
    /// 获取商品限制数量
    case getPresaleQuantity(parameters: [String: Any])
    /// 预售提醒
    case presaleRemind(parameters: [String: Any])
    /// 预售前置校验
    case presaleinspect(parameters: [String: Any])
    /// 组合立即购买校验
    case combosaleinspect(parameters: [String: Any])
    /// 查询优惠券
    case queryActivityCoupon(parameters: [String: Any])
    /// 查询扩展优惠券(新弹窗)
    case queryExtendCoupon(parameters: [String: Any])
    /// 领取优惠券
    case receiveActivitycoupon(parameters: [String: Any])
    case tipReceiveActivitycoupon(parameters: [String: Any])
    case getGoodsPromiseInfo(parameters: [String: Any])
    /// 附近店铺
    case nearStation(parameters: [String: Any])
    /// 获取商品在站点的落位信息
    case stationInfo(parameters: [String: Any])
    /// 商品简要信息 --- 用于店内找书，书籍信息展示
    case spuConciseInfo(parameters: [String: Any])
    /// 新人专区专用选择sku
    case newUserZoneSpuInfo(parameters: [String: Any])
    /// 规格选择器计算价格
    case skuComponetCalcPrice(parameters: [String: Any])
    /// 30周年 积分任务 文创分享成功后调用
    case yearsActivityShareTaskSucess(parameters: [String: Any])

    var method: Moya.Method {
        switch self {
        case .remindToggle,
             .bookHeatAdd,
             .bookCollect,
             .bookCancelCollect,
             .goodsActivityInfo,
             .getGoodsPromiseInfo,
             .getGoodsPresale:
            return .get
        default:
            return .post
        }
    }

    var path: String {
        switch self {
        case .bookHeatAdd:
            return "app-application-content-api-v2/anonymous/content/bookList/page-views-add"
        case .addRate:
            return "app-application-common-api-v2/anonymous/common/rate/add-rate"
        case .remindToggle:
            return "app-application-mall-api-v2/ope/goods/remind/toggle"
        case .newLifeSpumaininfo:
            return "app-application-mall-api-v2/anonymous/goods/spu-main-info"
        case .bookCollect:
            return "app-application-mall-api-v2/ope/goods/collect"
        case .getGoodsPromiseInfo:
            return "app-application-mall-api-v2/anonymous/goods/get-goods-promise-info"
        case .bookCancelCollect:
            return "app-application-mall-api-v2/ope/goods/cancel-collect"
        case .personalBookCollect:
            return "app-application-common-api-v2/anonymous/interaction/query-collection-goods-list/v2"
        case .goodsActivityInfo:
            return "app-application-mall-api-v2/anonymous/activity/query-activity-info"
        case .goodsActivitySearch:
            return "app-application-mall-api-v2/anonymous/activity/search"
        case .fetchSkuSpuActivityInfo:
            return "app-application-mall-api-v2/anonymous/activity/query-goods-activity"
        case .fetchCombineActivityInfo:
            return "app-application-mall-api-v2/anonymous/activity/query-combo-activity"
        case .fetchActivityGiftsCart:
            return "app-application-mall-api-v2/anonymous/activity/query-cart-gift"
        case .fetchActivityGiftsCartNomal:
            return "app-application-mall-api-v2/anonymous/activity/query-activity-gift"
        case .fetchActivityGiftsBuy:
            return "app-application-mall-api-v2/anonymous/activity/query-buy-now-gift"
        case .skuDetails:
            return "app-application-mall-api-v2/anonymous/goods/spu-main-info-sku-list"
        case .multiGoodsCollect:
            return "app-application-mall-api-v2/ope/goods/batch-collect"
        case .getGoodsPresale:
            return "app-application-mall-api-v2/anonymous/presale/get-goods-presale-spu-info"
        case .blessingPages:
            return "app-application-mall-api-v2/anonymous/blessing/query-goods-blessing-pages"
        case .getPresaleQuantity:
            return "app-application-mall-api-v2/anonymous/goods/query-purchase-limit-by-sku"
        case .presaleRemind:
            return "app-application-mall-api-v2/anonymous/presale/remind-by-spu-code"
        case .presaleinspect:
            return "app-application-mall-api-v2/anonymous/presale/purchase-inspect"
        case .queryActivityCoupon:
            return "app-application-mall-api-v2/coupon/query-apply-coupon"
        case .queryExtendCoupon:
            return "app-application-mall-api-v2/coupon/query-apply-coupon-extend"
        case .receiveActivitycoupon:
            return "app-application-mall-api-v2/coupon/receive-coupon"
        case .tipReceiveActivitycoupon:
            return "app-application-mall-api-v2/coupon/bast-receive-coupon"
        case .fetchGoodsDetailGroup:
            return "app-application-mall-api-v2/anonymous/goods/combo-by-spu"
        case .combosaleinspect:
            return "app-application-mall-api-v2/anonymous/goods/purchase-inspect"
        case .nearStation:
            return "app-application-mall-api-v2/anonymous/goods/v2/list-near-station"
        case .stationInfo:
            return "app-application-mall-api-v2/anonymous/goods/v2/get-sku-in-station-info"
        case .spuConciseInfo:
            return "app-application-mall-api-v2/anonymous/goods/spu-concise-info"
        case .newUserZoneSpuInfo:
            return "app-application-mall-api-v2/new-user-zone/select-sku"
        case .fetchSkuActivity:
            return "app-application-mall-api-v2/anonymous/activity/query-sku-activity"
        case .skuComponetCalcPrice:
            return "app-application-cart-api/calculator/sale-prop-selector/calc-price"
        case .yearsActivityShareTaskSucess:
            return "app-application-content-api-v2/anniversary/integral/executeIntegralsTask"
        }
    }

    var task: Task {
        switch self {
        case let .remindToggle(params),
             let .bookHeatAdd(params),
             let .newLifeSpumaininfo(params),
             let .bookCollect(params),
             let .bookCancelCollect(params),
             let .goodsActivityInfo(params),
             let .getGoodsPromiseInfo(params),
             let .getGoodsPresale(params):
            return .requestParameters(parameters: params, encoding: parameterEncoding)
        case let .personalBookCollect(params),
             let .addRate(params),
             let .goodsActivitySearch(params),
             let .blessingPages(params),
             let .fetchActivityGiftsCart(params),
             let .fetchActivityGiftsCartNomal(params),
             let .fetchActivityGiftsBuy(params),
             let .presaleRemind(params),
             let .presaleinspect(params),
             let .fetchSkuSpuActivityInfo(params),
             let .fetchCombineActivityInfo(params),
             let .queryActivityCoupon(parameters: params),
             let .queryExtendCoupon(parameters: params),
             let .receiveActivitycoupon(parameters: params),
             let .tipReceiveActivitycoupon(parameters: params),
             let .getPresaleQuantity(params),
             let .fetchGoodsDetailGroup(params),
             let .combosaleinspect(params),
             let .nearStation(params),
             let .stationInfo(params),
             let .spuConciseInfo(params),
             let .newUserZoneSpuInfo(params),
             let .fetchSkuActivity(params),
             let .yearsActivityShareTaskSucess(params),
             let .skuComponetCalcPrice(params):
            return .requestData(params.jsonData()!)
        case let .skuDetails(parameters),
             let .multiGoodsCollect(parameters):
            let data = try! JSONSerialization.data(withJSONObject: parameters, options: .init(rawValue: 0))
            return .requestData(data)
        }
    }

    /// 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }

        return JSONEncoding.default
    }

    /// 显示loading
    var showLoading: Bool {
        switch self {
        case .remindToggle,
             .skuDetails,
             .multiGoodsCollect,
             .presaleRemind,
             .queryActivityCoupon,
             .getPresaleQuantity,
             .spuConciseInfo,
             .yearsActivityShareTaskSucess,
             .stationInfo:
            return true
        case let .fetchActivityGiftsBuy(parameters),
             let .newLifeSpumaininfo(parameters),
             let .personalBookCollect(parameters),
             let .fetchSkuSpuActivityInfo(parameters),
             let .fetchGoodsDetailGroup(parameters),
             let .fetchCombineActivityInfo(parameters),
             let .newUserZoneSpuInfo(parameters):
            if let show = parameters["showsLoading"] as? Bool {
                return show
            }
            return false
        default:
            return false
        }
    }
}
