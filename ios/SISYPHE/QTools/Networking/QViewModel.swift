//
//  QViewModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/27.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import let SiSYPHEBase.QNotification
import enum SiSYPHEUIKit.SIToastState
import UIKit
import SiSYPHEUIKit

protocol ViewModelType {
    associatedtype Input
    associatedtype Output
    
    func transform(input: Input) -> Output
}

// 分页刷新状态
enum QZHRefreshStatus {
    case none
    case beingHeaderRefresh
    case endHeaderRefresh
    case beingFooterRefresh
    case endFooterRefresh
    case noMoreData
}

enum QResultAction {
    /// 显示toast
    case toast(_ message: String)
    /// 返回上一页
    case back
    /// 刷新数据
    case refresh(_ resp: Any?)
    /// 进入下一页
    case next(_ resp: Any?)
    /// 请求失败
    case failed
    /// 无网络
    case lost
}

class QViewModel: NSObject {
    static let instanceViewModel: QViewModel = QViewModel()
    /// 通知view显示toast
    let toastObject = PublishSubject<String>()
    /// 通知view显示toast，带有状态
    let toastStateObject = PublishSubject<(String, SIToastState)>()
    /// 通知view刷新
    let refreshObject = PublishSubject<Any?>()
    /// 通知view返回上一页
    let backObject = PublishSubject<Any?>()
    /// 分页刷新状态
    let refreshStatus = BehaviorRelay<QZHRefreshStatus>(value: .none)
    /// 接口返回后页面对应操作
    let resultObject = PublishSubject<QResultAction>()
    /// 营销活动Code
    var globalActivityCode: String?
}

extension QViewModel {
    func cartExecuteCommand(_ parameters: [String: Any], responseHandler: @escaping (_ response: QModel) -> Void) {
        //        var dic = parameters
        //        dic.removeValue(forKey: "redeemPrice")
        //        dic.removeValue(forKey: "giftTypeEnum")
        //        QNetworking.request(UserApi.cartExecuteCommand(params: dic).mapi) { response in
        QNetworking.request(UserApi.cartExecuteCommand(params: parameters).mapi) { response in
            if response.code == .success, let model = response.transform(type: CartModel.self) {
                if let productAmount = model.productAmount {
                    QNotification.post(name: QNotificationKey.cartFresh.name, object: productAmount)
                }
            }
            responseHandler(response)
            QNotification.post(name: QNotificationKey.activityAddCartHomeResultKey.name, object: response.code == .success)
        }
    }
    
    func addPrimaryGoodsToCart(_ models: [CartAddModel], _ showsLoading: Bool = true, responseHandler: ((QModel) -> Void)? = nil) {
        if !ShareData.instance.stationCode.isEmpty, let model = models.first {
            self.addStoreGoodsRecord(quantity: model.quantity?.int ?? 1,
                                     spuCode: model.spuCode,
                                     stationCode: ShareData.instance.stationCode)
        }
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .ADD_GOODS_COMMAND
        cartOperationParamModel.goodsList = models
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        parameters["showsLoading"] = showsLoading
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                SIToast.makeToast("已加入购物车", .success)
                CartVC.cartFlag = true
                self.fetchActivitySubtotal()
            } else {
                SIToast.makeToast(response.message ?? "加入购物车失败", .failure)
            }
            responseHandler?(response)
        }
    }
    
    /// 换购，满赠商品加入购物车 实际为变更赠品！！！！！
    /// - Parameters:
    ///   - models: [CartAddModel]
    ///   - type: 商品类型 1正常商品 2换购商品 3满赠商品
    ///   - activityCode: activityCode
    ///   - giftMainSkuCode: 单品满赠更换赠品时，主商品skuCode
    func changeGiftsCommand(_ models: [CartAddModel],
                            type: Int = 1,
                            activityCode: String,
                            giftMainSkuCode: String? = nil,
                            successfulBlock: ((Bool) -> Void)? = nil) {
        if !ShareData.instance.stationCode.isEmpty, let model = models.first {
            self.addStoreGoodsRecord(quantity: model.quantity?.int ?? 1,
                                     spuCode: model.spuCode,
                                     stationCode: ShareData.instance.stationCode)
        }
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .CHANGE_GIFT_COMMAND
        cartOperationParamModel.goodsList = models
        cartOperationParamModel.giftActivityCode = activityCode
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if let giftMainSkuCode = giftMainSkuCode {
            parameters["giftMainSkuCode"] = giftMainSkuCode
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                if !models.isEmpty {
                    SIToast.makeToast("更换赠品成功", .success)
                }
                self.fetchActivitySubtotal()
                successfulBlock?(true)
            } else {
                SIToast.makeToast("更换赠品失败", .failure)
            }
            QNotification.post(name: QNotificationKey.activityAddCartHomeResultKey.name, object: response.code == .success)
        }
    }
    
    /// 记录店铺商品购买数量
    /// - Parameters:
    ///   - quantity:  数量
    ///   - spuCode: 商品编码
    ///   - stationCode: 站点编码
    func addStoreGoodsRecord(quantity: Int = 1, spuCode: String?, stationCode: String?) {
        if spuCode == nil || stationCode == nil {
            QToast(message: "参数异常，请检查参数")
            return
        }
        let parameters: [String: Any] = ["quantity": quantity,
                                         "spuCode": spuCode!,
                                         "stationCode": stationCode!]
        let target: QApiTarget = VirtualStoreApi.storeAddGoodsRecord(params: parameters).mapi
        QNetworking.request(target) { _ in }
    }
    
    /// 获取活动详情小计
    func fetchActivitySubtotal() {
        if let activityCode = QViewModel.instanceViewModel.globalActivityCode, activityCode.count > 0 {
            QNetworking.request(UserApi.getActivitySubtotal(parameters: ["activityCode": activityCode]).mapi) { model in
                if model.code == .success {
                    self.resultObject.onNext(.refresh(model.data))
                    QNotification.post(name: QNotificationKey.addCartActivityPriceTotalRefresh.name, object: model.data)
                } else {
                    self.resultObject.onNext(.failed)
                }
            }
        }
    }
    
    /// 活动榜单页面-进入商品详情收藏和订单提交上报数据
    /// - Parameters:
    ///   - type: 2=收藏，3=订单提交，4=分享
    ///   - spuCode: spuCode
    ///   - orderCode: orderCode
    ///   - channel: 1.微信 2.微博 3.朋友圈"
    ///   - shareId: 分享的ID
    func uploadRankingListPv(type: Int = 2,
                             spuCode: String = "",
                             orderCode: String = "",
                             _ channel: Int = 1) {
        if SILuanchGetConfiguration.instance.activityRank == false {
            return
        }
        if type != 2 && type != 3 && type != 4 {
            return
        }
        if SILuanchGetConfiguration.instance.activityShareId.isEmpty == true && type == 4 {
            return
        }
        // 收藏提交
        var parameters: [String: Any] = ["type": 2, "spuCode": spuCode]
        if type == 3 {
            // 订单提交
            parameters = ["type": 3, "orderCode": orderCode]
        } else if type == 4 {
            // 分享提交
            parameters = ["type": 4, "channel": channel, "userUuid": SILuanchGetConfiguration.instance.activityShareId]
        }
        QNetworking.request(ChoicenessAPI.rankingListAddBuriedPoint(parameters).mapi) { model in
            if model.code == .success {
                SILuanchGetConfiguration.instance.activityShareId = ""
            }
        }
    }
    
    /// 个推cid
    func fetchClientId() {
        QNetworking.request(UserApi.clientId.mapi) { model in
            if model.code == .success {
                self.resultObject.onNext(.refresh(model.data))
            }
        }
    }
    
    /// 获取商品活动信息
    /// - Parameters:
    ///   - skuCode: skuCode  注: skuCode
    ///   - quantity: 数量
    ///   - activityModelsBlock:  back [ProductActivityModel]
    func fetchSkuSpuActivityInfo(skuCode: String = "",
                                 quantity: Int = 1,
                                 showsLoading: Bool = false,
                                 isFilterCoupon: Bool = true,
                                 isCombine: Bool = false,
                                 activityModelsBlock: ((GoodsActivityModel) -> Void)?) {
        var parameters: [String: Any] = ["skuCode": skuCode, "quantity": max(1, quantity), "showsLoading": showsLoading, "filterCoupon": isFilterCoupon == true ? 1 : 2]
        var requestAPI = BookDetailApi.fetchSkuSpuActivityInfo(params: parameters).mapi
        if isCombine {
            parameters.removeValue(forKey: "skuCode")
            parameters["comboCode"] = skuCode
            requestAPI = BookDetailApi.fetchCombineActivityInfo(params: parameters).mapi
        }
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                let model = response.transform(type: GoodsActivityModel.self)
                // 映射购买的数量和skuCode
                model?.activity.forEach({
                    $0.buyAmount = quantity
                    $0.buySkuCode = skuCode })
                activityModelsBlock?(model ?? GoodsActivityModel())
            } else {
                QToast(message: response.message ?? "获取商品活动信息失败")
            }
        }
    }
    
    /// 获取商品活动信息 2.9.0
    /// - Parameters:
    ///   - skuCode: skuCode  注: skuCode
    ///   - quantity: 数量
    ///   - activityModelsBlock:  back [ProductActivityModel]
    ///   - isCombine: 商品类型,可用值:COMBO,SKU
    ///
    func fetchSkuSpuActivityInfoV2(skuCode: String = "",
                                   quantity: Int = 1,
                                   isCombine: Bool = false,
                                   activityModelsBlock: ((GoodsActivityModel) -> Void)?,
                                   failedCallback: ((QModel) -> Void)? ) {
        let parameters: [String: Any] = ["skuCode": skuCode, "quantity": max(1, quantity), "goodsTypeEnum": isCombine ? "COMBO" : "SKU"]
        let requestAPI = BookDetailApi.fetchSkuActivity(params: parameters).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                let model = response.transform(type: GoodsActivityModel.self)
                // 映射购买的数量和skuCode
                model?.activity.forEach({
                    $0.buyAmount = quantity
                    $0.buySkuCode = skuCode })
                model?.singleReachGiftActivityList.forEach({
                    $0.buyAmount = quantity
                    $0.buySkuCode = skuCode })
                activityModelsBlock?(model ?? GoodsActivityModel())
            } else {
                failedCallback?(response)
                SIToast.makeToast(response.message ?? "获取商品活动信息失败")
            }
        }
    }
    
    /// 获取内容管控
    /// - Parameter type: 1 评论
    func fetchContentLimit(type: Int = 1, limitBlock: ((CommentLimitModel) -> Void)? = nil) {
        let requestAPI = QCommentApi.contentLimit(params: ["type": type]).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                if let limitModel = response.transform(type: CommentLimitModel.self) {
                    limitBlock?(limitModel)
                }
            } else {
                QToast(message: response.message ?? "获取内容管控失败")
            }
        }
    }
    
    /// 查询商品是否管控
    /// - Parameter goodsSkuList: 商品sku集合
    func queryControlsGoods(goodsSkuList: [String], showsLoading: Bool = true, limitBlock: ((String) -> Void)? = nil) {
        let requestAPI = QOrderApi.queryControlsGoods(parameters: ["goodsSkuList": goodsSkuList, "showsLoading": showsLoading]).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .skuCommodityControls {
                limitBlock?(response.message ?? "当前商品可能被人为限制，暂不可购买")
            } else {
                limitBlock?("")
            }
        }
    }
    
    /// 查询商品是否限购
    /// - Parameter goodsSkuList: 商品sku集合
    func queryPurchasingAmountGoods(goodsSkuList: [ConfirmOrderPurchasingGoodsListModel], comboDetailDTOS: [ConfirmOrderPurchasingComboListModel], isNewUser: Bool = false,
                                    limitBlock: ((ConfirmOrderPurchasingGoodsModel) -> Void)? = nil) {
        let requestAPI = QOrderApi.queryPurchasingAmountGoods(parameters: ["orderGoodsDetailList": goodsSkuList.toJSON(), "comboDetailDTOS": comboDetailDTOS.toJSON()]).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                if let limitModel = response.transform(type: ConfirmOrderPurchasingGoodsModel.self) {
                    limitBlock?(limitModel)
                }
            } else {
                limitBlock?(ConfirmOrderPurchasingGoodsModel())
            }
        }
    }
    
    /// 获取预售确定购买(兜底)
    /// - Parameter preSalesId: 预售ID
    /// - Parameter amount: 预售ID
    /// - Parameter goodsTypeEnum : 商品 和组合商品
    ///   - successBlock: 0 成功 非0失败， 1.超过限购 2.超库存 ，3 预售结束
    func fetchPreSalesInspect(skuCode: String, preSalesId: String, amount: Int = 0, isCombo: Bool = false, successBlock: ((PreSalesInspectType) -> Void)?) {
        if preSalesId.count <= 0 {
            QToast(message: "预售ID为空")
            return
        }
        var goodsTypeEnum = "SKU"
        if isCombo {
            goodsTypeEnum = "COMBO"
        }
        QNetworking.request(BookDetailApi.presaleinspect(parameters: ["id": preSalesId, "amount": amount, "goodsTypeEnum": goodsTypeEnum, "skuCode": skuCode]).mapi) { model in
            if model.code == .success {
                successBlock?(.success)
            } else if model.code == .preSalesSalesEnd {
                QToast(message: model.message ?? "预售已结束")
                successBlock?(.salesEnd)
            } else if model.code == .preSalesBuyStock {
                QToast(message: model.message ?? "数量超过库存范围")
                successBlock?(.buyStock)
            } else if model.code == .preSalesBuyLimit {
                QToast(message: model.message ?? "已超过限购数量")
                successBlock?(.buyLimit)
            } else {
                successBlock?(.failure)
                QToast(message: model.message ?? "请求失败")
            }
        }
    }
}
