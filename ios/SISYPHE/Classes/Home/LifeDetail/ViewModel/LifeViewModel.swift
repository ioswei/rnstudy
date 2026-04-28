//
//  LifeViewModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/12/5.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QNotification
import SiSYPHEUIKit
import RxCocoa
import UIKit

class LifeViewModel: QViewModel {
    // 来源：1 本地服务数据，2 中台服务数据
    var source: Int = 1

    let lifeSpuMainRelay = BehaviorRelay<LifeModel>(value: LifeModel())
    /// 获取商品基础信息完成
    let loadProductInfoCompletedRelay = BehaviorRelay<LifeModel>(value: LifeModel())
    
    let goodsActivityDetailRelay = BehaviorRelay<ProductActivityModel>(value: ProductActivityModel())
    let goodsActivityGiftsListVariable: BehaviorRelay = BehaviorRelay<ActivityGiftsListModel>(value: ActivityGiftsListModel())
    
    /// 单品赠送活动的赠品列表
    let goodsSingleActivityGiftsListVariable: BehaviorRelay = BehaviorRelay<ActivityGiftsListModel>(value: ActivityGiftsListModel())
    
    let goodsDetailGroupRelay = BehaviorRelay<[GroupGoodsModel]>(value: [])
    let goodsDetailHasCouponRelay = BehaviorRelay<Int>(value: 1)
    let goodsGuardRelay = BehaviorRelay<[LifeGuardModel]>(value: []) // 保障文案

    // MARK: - Netorking

    func fetchRemindToggle(spuCode: String?, skuCode: String?) {
        guard let spuCode = spuCode else { return }
        var pram = ["spuCode": spuCode]
        if let sku = skuCode {
            pram.updateValue(sku, forKey: "skuCode")
        }
        QNetworking.request(BookDetailApi.remindToggle(params: pram).mapi) { model in
            if model.code == .success {
                SIToast.makeToast("已订阅到货提醒", .success, false, .viewController, 1.5)
            } else {
                SIToast.makeToast("订阅失败！", .failure)
            }
        }
    }

    /// 读取spumaininfo缓存和postageInfo缓存
    @discardableResult
    func readSumainCache(spuCode: String, displaySkuCode: String) -> String {
        // 读取spumain主信息数据
        if spuCode.count == 0 {
            return ""
        }
        let spuString = GoodsDetailData.string(forKey: spuCode)
        if let tempModel = LifeModel.deserialize(from: spuString) {
            /// 邮费数据只和用户有关系
            let code = (SiSYPHEAuth.userModel?.accountResponse?.phone ?? "").withoutSpacesAndNewLines
            // 读取spumain缓存
            tempModel.isCache = true
            self.lifeSpuMainRelay.accept(tempModel)

            /// 返回displaySkuCode
            let dispalyCode = (displaySkuCode.count > 0 ? displaySkuCode : tempModel.displaySkuCode)
            return dispalyCode
        } else {
            return ""
        }
    }

    // 新版书本详情页面请求 sku弹窗使用
    func fetchNewGoodsDetail(_ spuCode: String, stationCode: String, displaySkuCode: String = "") {
        QNetworking.request(BookDetailApi.newLifeSpumaininfo(params: ["spuCode": spuCode, "stationCode": stationCode]).mapi) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: LifeModel.self) {
                    tempModel.tempStationCode = stationCode
                    tempModel.groupGoodsList = self.goodsDetailGroupRelay.value
                    tempModel.couponHadGet = self.goodsDetailHasCouponRelay.value
                    self.lifeSpuMainRelay.accept(tempModel)
                    if tempModel.spuAdvanceSale != 0 {
                        // 拉取预售信息 lifeSpuMainRelay 赋值！！！
                        self.fetchGoodsPresale(spuCode: tempModel.spuCode)
                    } else {
                        self.loadProductInfoCompletedRelay.accept(tempModel)
                    }
                    // 组合商品 lifeSpuMainRelay
                    let dispalyCode = (displaySkuCode.count > 0 ? displaySkuCode : tempModel.displaySkuCode)
                    self.fetchGoodsDetailGroup(tempModel.spuCode, dispalyCode) { _ in }
                } else { // 返回result数据为空
                    let model = LifeModel()
                    model.appShowName = ""
                    model.spuStatus = 3
                    self.lifeSpuMainRelay.accept(model)
                    self.loadProductInfoCompletedRelay.accept(model)
                }
            } else {
                let model = LifeModel()
                self.lifeSpuMainRelay.accept(model)
                self.loadProductInfoCompletedRelay.accept(model)
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    // 请求非书和书的头部详情页面
    func blessFetchLifeDetail(_ spuCode: String, stationCode: String) {
        QNetworking.request(BookDetailApi.newLifeSpumaininfo(params: ["spuCode": spuCode, "stationCode": stationCode]).mapi) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: LifeModel.self) {
                    tempModel.tempStationCode = stationCode
                    self.lifeSpuMainRelay.accept(tempModel)
                }
            }
        }
    }

    /// 获取商品预售信息
    /// - Parameter skuCode: skuCode
    func fetchGoodsPresale(spuCode: String?) {
        guard let spuCode = spuCode, !spuCode.isEmpty else { return }
        QNetworking.request(BookDetailApi.getGoodsPresale(parameters: ["spuCode": spuCode]).mapi) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: PreSalesDetailModel.self) {
                    let mainInfoModel = self.lifeSpuMainRelay.value
                    if tempModel.advanceStatus == 3 || tempModel.advanceStatus == 4 {
                        // 拉取预售详情活动结束或者取消，重新刷新商品详情页面
                        // 方案一: 可能会出现循环，活动已结束，后端商品同步会有时间差
                        //                        self.fetchLifeDetail(mainInfoModel.spuCode, stationCode: mainInfoModel.tempStationCode)
                        //                        return//兜底
                        // 方案二： 本地设置设置为非预售
                        mainInfoModel.spuAdvanceSale = 0
                    } else {
                        mainInfoModel.spuAdvanceSale = 1
                    }
                    tempModel.systemTime = model.cacheDate
                    mainInfoModel.salesDetailModel = tempModel
                    self.lifeSpuMainRelay.accept(mainInfoModel)
                    self.loadProductInfoCompletedRelay.accept(mainInfoModel)
                    return
                }
            }
            // 返回请求失败
            let model = LifeModel()
            model.spuAdvanceSale = -1
            self.lifeSpuMainRelay.accept(model)
            self.loadProductInfoCompletedRelay.accept(model)
            self.resultObject.onNext(.failed)
        }
    }

    /// 商品热度 UV PV 1.卡片，2.书单，3商品
    func uploadBookHeadAdd(bookId: String?, type: String?) {
        guard let bookId = bookId else { return }
        let parameters = ["id": bookId, "type": type ?? "1"]
        QNetworking.request(BookDetailApi.bookHeatAdd(params: parameters).mapi) { _ in }
    }

    /// 商品热度 UV PV 1.卡片，2.书单，3商品(废弃)，4阅历浏览数，5阅历分享，6阅历商品点击
    func uploadRate(refId: String?, type: String?) {
        let parameters = ["refId": refId ?? "", "type": type ?? "1"]
        QNetworking.request(BookDetailApi.addRate(params: parameters).mapi) { _ in }
    }

    /// 获取活动详情
    /// - Parameter couponCode: couponCode
    /// - Parameter activityCode: activityCode
    func fetchGoodsActivityInfo(activityCode: String,
                                couponCode: String? = nil,
                                activityDetailBlock: ((ProductActivityModel) -> Void)? = nil) {
        QNetworking.request(BookDetailApi.goodsActivityInfo(params: ["activityCode": activityCode,
                                                                     "couponCode": couponCode ?? ""])
            .mapi) { model in
                if model.code == .success {
                    if let tempModel = model.transform(type: ProductActivityModel.self) {
                        if activityDetailBlock != nil {
                            activityDetailBlock?(tempModel)
                        } else {
                            self.goodsActivityDetailRelay.accept(tempModel)
                        }
                    }
                }
            }
    }

    /// 获取活动券列表
    /// - Parameter skuCodes: skuCodes
    func queryActivityCoupon(skuCodes: [String], activityCouponBlock: (([ProductCouponActivityModel]) -> Void)?) {
        var params = [Any]()
        skuCodes.forEach { skuCode in
            params.append(["skuCode": skuCode, "amount": 1])
        }
        QNetworking.request(BookDetailApi.queryActivityCoupon(parameters: ["queryBody": params, "filterCouponType": "1"])
            .mapi) { model in
                if model.code == .success {
                    if let couponActivityModels = model.transform(type: ProductCouponActivityModel.self, data: model.data as? [Any]) {
                        activityCouponBlock?(couponActivityModels)
                    }
                }
            }
    }

    /// 最优解获取活动券列表
    /// - Parameter skuCodes: skuCodes
    func queryMostDiscountCoupon(cardModels: [CartSku], activityCouponBlock: (([MostDiscuontCouponModel]) -> Void)?, errorBlock: ((QModel) -> Void)?) {
        var params = [Any]()
        cardModels.forEach { model in
            params.append(["skuCode": model.skuCode, "amount": model.quantity])
        }
        QNetworking.request(BookDetailApi.queryExtendCoupon(parameters: ["queryBody": params, "filterCouponType": "1"])
            .mapi) { model in
                if model.code == .success, let couponActivityModels = model.transform(type: MostDiscuontCouponModel.self, data: model.data as? [Any]) {
                    activityCouponBlock?(couponActivityModels)
                } else {
                    errorBlock?(model)
                }
            }
    }

    /// 领取活动券
    /// - Parameter activityCodes: activityCodes
    func receiveActivityCoupon(activityCode: String, activityCouponBlock: ((ProductCouponActivityModel) -> Void)?) {
        QNetworking.request(BookDetailApi.receiveActivitycoupon(parameters: ["activityCode": [activityCode]])
            .mapi) { model in
                if model.code == .success {
                    if let couponActivityModel = model.transform(type: ProductCouponActivityModel.self, data: model.data as? [Any])?.first {
                        activityCouponBlock?(couponActivityModel)
                    }
                } else {
                    QToast(message: model.message ?? "领取优惠券失败")
                }
            }
    }

    /// 查询换购/满赠商品列表
    /// - Parameters:
    ///   - source:  ConfirmOrderSource
    ///   - activityCode:  activityCode
    ///   - showLoading:  否为单品赠送活动
    func fetchActivityGifts(activityCode: String,
                            source: ConfirmOrderSource = .cart,
                            skuCode: String = "",
                            amount: Int = 1,
                            cancelAll: Int = 0,
                            selectGifts: [CartAddModel]? = nil,
                            showLoading: Bool = false,
                            isChoseComb: Bool = false,
                            isSingle: Bool = false) {
        var gifts = [Dictionary<String, Any>]()
        selectGifts?.forEach({ gifts.append(["skuCode": $0.skuCode]) })
        var bookDetailApi: BookDetailApi = .fetchActivityGiftsCart(params: ["activityCode": activityCode])
        switch source {
        case .buy:

            var param = ["activityCode": activityCode,
                         "gifts": gifts,
                         "cancelAll": cancelAll,
                         "productInfoList": [["productCode": skuCode, "amount": amount]]] as [String: Any]
            if isChoseComb {
                param.updateValue([["productCode": skuCode, "amount": amount, "productType": "MEAL_PACKAGE"]], forKey: "productInfoList")
            }

            bookDetailApi = .fetchActivityGiftsBuy(params: param)
        case .nomal:
            bookDetailApi = .fetchActivityGiftsCartNomal(params: ["activityCode": activityCode])
        default:
            break
        }
        QNetworking.request(bookDetailApi.mapi) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: ActivityGiftsListModel.self) {
                    if !isSingle {
                        self.goodsActivityGiftsListVariable.accept(tempModel)
                    } else {
                        self.goodsSingleActivityGiftsListVariable.accept(tempModel)
                    }
                    
                }
            }
        }
    }

    /// 获取商品组合
    /// - Parameter spuCode: spuCode
    /// - Parameter skuCode: skuCode
    func fetchGoodsDetailGroup(_ spuCode: String, _ skuCode: String? = nil, resultBlock: (([GroupGoodsModel]) -> Void)? = nil) {
        QNetworking.request(BookDetailApi.fetchGoodsDetailGroup(params: ["spuCode": spuCode, "skuCode": skuCode ?? ""]).mapi) { model in
            var tempGoodsGroupList = [GroupGoodsModel]()
            if model.code == .success {
                if let goodsGroupList = model.transform(type: GroupGoodsModel.self, data: model.data as? [Any]) {
                    tempGoodsGroupList = goodsGroupList
                }
            }

            tempGoodsGroupList = GroupGoodsModel.calculateFrame(tempGoodsGroupList: tempGoodsGroupList)
            self.goodsDetailGroupRelay.accept(tempGoodsGroupList)
            self.insetGroupGoodsList()

            resultBlock?(tempGoodsGroupList)
        }
    }

    /// 插入商品组合数据
    func insetGroupGoodsList() {
        let mainInfo = self.lifeSpuMainRelay.value
        if mainInfo.spuCode.count > 0 {
            // 指针传递.mainInfo->self.lifeSpuMainRelay.value->dataModel->sku.lifeModel
            mainInfo.groupGoodsList = self.goodsDetailGroupRelay.value
            //            debugPrint("mainInfoValue = \(mainInfoValue)")
        }
    }

    /// 获取商品活动信息
    /// - Parameters:
    ///   - skuCode: skuCode  注: skuCode
    ///   - quantity: 数量
    ///   - activityModelsBlock:  back [ProductActivityModel]
    func fetchLifeActivityInfo(skuCode: String = "",
                               quantity: Int = 1,
                               showsLoading: Bool = false,
                               isFilterCoupon: Bool = true, responseBlock: (() -> Void)? = nil) {
        let parameters: [String: Any] = ["skuCode": skuCode, "quantity": max(1, quantity), "showsLoading": showsLoading, "filterCoupon": isFilterCoupon == true ? 1 : 2]
        let requestAPI = BookDetailApi.fetchSkuSpuActivityInfo(params: parameters).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                if let model = response.transform(type: GoodsActivityModel.self) {
                    let mainInfo = self.lifeSpuMainRelay.value
                    if mainInfo.spuCode.count > 0 {
                        mainInfo.couponHadGet = model.couponHadGet
                        //                        self.lifeSpuMainRelay.accept(mainInfo)
                        self.goodsDetailHasCouponRelay.accept(model.couponHadGet)
                    }
                }
            }
            responseBlock?()
        }
    }

    /// 获取保障文案、承诺文案
    /// - Parameter spuCode: spuCode
    func fetchGuardList(spuCode: String = "") {
        QNetworking.request(BookDetailApi.getGoodsPromiseInfo(parameters: ["spuCode": spuCode]).mapi) { model in

            if model.code == .success {
                if let goodsGroupList = model.transform(type: LifeGuardModel.self, data: model.data as? [Any]) {
                    self.goodsGuardRelay.accept(goodsGroupList)
                }
            }
        }
    }

    /// 组合商品加入购物车
    func comboAddToCart(combSku: GoodsResultModel, activityCode: String) {
        let code = combSku.comboGroupList.first?.comboCode ?? ""
        let cardAddModel = CartAddModel(spuId: code,
                                        skuId: code,
                                        quantity: 1,
                                        activityCode: activityCode,
                                        skuActivityTypeEnum: .COMBO_GOODS,
                                        comboDetail: combSku.conversionCartAddComboDetailModels())
        self.addPrimaryGoodsToCart([cardAddModel])
    }
}
