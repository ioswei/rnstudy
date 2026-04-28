//
//  CartViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import class RxRelay.BehaviorRelay
import struct RxSwift.Disposables
import class RxSwift.Observable
import class RxSwift.PublishSubject
import class SiSYPHEBase.BaseListResponseModel

class CartViewModel: QViewModel {
    var cartModel = CartModel()
    var selectedList = [GoodsResultModel]()
    var systemList = [GoodsResultModel]()

    /// 选中当前的地址
    var selAddressModel = QAddressModel()

    var recommendList: [GoodsResultModel] {
        let sumRecommedList = self.selectedList + self.systemList
        GoodsResultModel.checkGoodsGroupIsActivity(sumRecommedList)
        return sumRecommedList
    }

    /// 购物车列表显示状态
    var showNetworkState: QResp = .none

    /// 购物车商品数量是否请求状态
    var cartGoodsServerState: QResp = .success

    var currentPage = 0
    private let pageSize = 12
    var numberOfPages = 1

    /// 地址
    lazy var addressRelay = BehaviorRelay<QAddressModel>(value: QAddressModel())
    lazy var anchorRelay = BehaviorRelay<String>(value: "-1")
    lazy var mostDiscountRelay = BehaviorRelay<Bool>(value: true)
    let loadDataCompletedSubject = PublishSubject<Any?>()

    /// 进入页面首次
    func firstRequest() {
        /// 预加载
        /// 获取缓存中 运营推荐商品
        let recommendListJson = QData.cache.string(forKey: QKeys.cartRecommendGoodsList.rawValue)
        let recommendList = ([GoodsResultModel].deserialize(from: recommendListJson) as?
            [GoodsResultModel]) ?? [GoodsResultModel]()
        selectedList.append(contentsOf: recommendList)

        if let model = ShareData.instance.cartModel {
            /// 购物车
            /// 列表判断了这个值
            showNetworkState = .success
            updateCartListView(model: model, mostDiscountRefresh: false)
        }

        let zipOb = Observable.zip(
            loadDefaultAddress(),
            reloadCartGoodsData(),
            loadSelectedRecommendGoods(),
            loadSystemRecommendGoods(refresh: true)).share(replay: 1)

        zipOb.subscribe(onNext: { [weak self]
            _, _, _, _ in
                guard let self = self else { return }
                /// 如果请求失败
                if self.showNetworkState != .success {
                    self.updateCartListView(model: CartModel(), mostDiscountRefresh: false)
                }
                self.resultObject.onNext(.refresh(1))
                self.refreshStatus.accept(.endHeaderRefresh)
                self.loadDataCompletedSubject.onNext(nil)
        }).disposed(by: rx.disposeBag)
    }

    /// 刷新数据
    func refreshData() {
        let zipOb = Observable.zip(
            loadDefaultAddress(),
            reloadCartGoodsData()).share(replay: 1)

        zipOb.subscribe(onNext: { [weak self]
            _, _ in
                guard let self = self else { return }
                /// 如果请求失败
                if self.showNetworkState != .success {
                    self.updateCartListView(model: CartModel(), mostDiscountRefresh: false)
                }
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                self.loadDataCompletedSubject.onNext(nil)
        }).disposed(by: rx.disposeBag)
    }

    /// 刷新购物车商品数据
    @discardableResult
    func reloadCartGoodsData(mostDiscountRefresh: Bool = true) -> Observable<QModel> {
        return Observable.create { observer in
            let cartOperationParamModel = CartOperationParamModel()
            cartOperationParamModel.buggyExecuteCommandEnum = .REFRESH_SHOPPING_CART_LIST_COMMAND
            cartOperationParamModel.showsLoading = false
            var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
            if self.selAddressModel.addressId != 0 {
                parameters["addressId"] = self.selAddressModel.addressId
            }
            self.cartExecuteCommand(parameters) { response in
                self.cartGoodsServerState = response.code
                if response.code == .success, let model = response.transform(type: CartModel.self) {
                    ShareData.instance.cartModel = model
                    self.updateCartListView(model: model, mostDiscountRefresh: mostDiscountRefresh)
                    self.showNetworkState = response.code
                } else {
                    self.resultObject.onNext(.refresh(0))
                    // 判断当前的购物车数量是否为空 查看是否已经获到取购物商品，已经获取到了商品，不再更新状态
                    let cartCount = self.cartModel.activities.count + self.cartModel.invalidList.count
                    if cartCount == 0 {
                        self.showNetworkState = response.code
                    }
                    QToast(message: response.message ?? "获取购物车列表失败")
                }
                observer.on(.next(response))
                observer.onCompleted()
            }

            return Disposables.create {
            }
        }
    }

    /// 拉取默认地址
    /// - Parameters:
    /// - Returns: response
    @discardableResult
    func loadDefaultAddress() -> Observable<QModel> {
        return QNetworking.requestObserable(UserApi.defaultAddress(params: ["showsLoading": false]).mapi) { response in
            var address: QAddressModel?
            if response.code == .success {
                address = response.transform(type: QAddressModel.self)
            }
            self.addressRelay.accept(address ?? QAddressModel())
        }
    }

    /// 获取运营推荐商品
    @discardableResult
    func loadSelectedRecommendGoods() -> Observable<QModel> {
        return QNetworking.requestObserable(ChoicenessAPI.recommendSelectSeatList(["id": 1]).mapi) { response in
            if response.code == .success {
                let baseListModel = BaseListResponseModel.deserialize(from: response.data as? [String: Any])
                let responseList = ([GoodsResultModel].deserialize(from: baseListModel?.list) as?
                    [GoodsResultModel]) ?? [GoodsResultModel]()
                self.selectedList.removeAll()
                self.selectedList.append(contentsOf: responseList)
                /// 保存本地
                QData.cache.set(string: responseList.toJSONString() ?? "", forKey: QKeys.cartRecommendGoodsList.rawValue)
            } else {
                QToast(message: response.message ?? "获取推荐商品失败")
            }
        }
    }

    /// 获取系统推荐商品
    @discardableResult
    func loadSystemRecommendGoods(refresh: Bool = false) -> Observable<QModel> {
        if refresh {
            self.currentPage = Int.random(in: 1 ... 30)
            self.numberOfPages = 1
        }
        let parameters = ["pageNum": currentPage, "pageSize": pageSize]
        return QNetworking.requestObserable(ChoicenessAPI.recommendUserGoods(parameters).mapi) { response in
            if response.code == .success {
                let baseListModel = BaseListResponseModel.deserialize(from: response.data as? [String: Any])
                let responseList = ([GoodsResultModel].deserialize(from: baseListModel?.list) as?
                    [GoodsResultModel]) ?? [GoodsResultModel]()
                if refresh {
                    self.systemList.removeAll()
                }
                self.systemList.append(contentsOf: responseList)
                self.currentPage += 1
                self.numberOfPages += 1
                let noMoreData = self.numberOfPages > (baseListModel?.pages ?? 0)
                self.refreshStatus.accept(.none)
                self.refreshStatus.accept(noMoreData ? .noMoreData : .endFooterRefresh)
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                QToast(message: response.message ?? "获取推荐商品失败")
            }
        }
    }

    /// 删除购物车商品
    func delete(by cartIds: [String], whithSkus skuIds: [String]) {
        var cardAddModels = [CartAddModel]()
        guard cartIds.count == skuIds.count else { return QToast(message: "删除购物车参数异常") }
        for index in 0 ..< cartIds.count {
            let cardAddModel = CartAddModel(skuId: skuIds[index],
                                            cartId: cartIds[index],
                                            status: .DELETED)
            cardAddModels.append(cardAddModel)
        }
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .DELETE_GOODS_COMMAND
        cartOperationParamModel.goodsList = cardAddModels
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if self.selAddressModel.addressId != 0 {
            parameters["addressId"] = self.selAddressModel.addressId
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                self.fetchActivitySubtotal()
                if let model = response.transform(type: CartModel.self) {
                    self.updateCartListView(model: model)
                }
            } else {
                QToast(message: response.message ?? "删除购物车商品失败")
            }
        }
    }

    // 活动最优解 (回填)
    func updateMostDiscountActivity() {
        let activityArray = self.cartModel.bastActivity.bastInfo
        let allSkusArray = self.cartModel.activeList.map { model in
            model.cartSkus
        }.flatMap { $0 } // 数组拍平
        let goodsList = activityArray.compactMap { model -> CartAddModel? in // 返回非空数组
            let firstSku = allSkusArray.first(where: {
                $0.skuCode == model.sku
            })
            guard let sku = firstSku else {
                return nil
            }
            let cardAddModel = CartAddModel(spuId: sku.spuCode,
                                            skuId: sku.skuId,
                                            quantity: sku.quantity,
                                            activityCode: model.activityCode,
                                            cartId: sku.cartId)
            return cardAddModel
        }

        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .CHANGE_MARKETING_ACTIVITY_COMMAND
        cartOperationParamModel.goodsList = goodsList
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if self.selAddressModel.addressId != 0 {
            parameters["addressId"] = self.selAddressModel.addressId
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                self.fetchActivitySubtotal()
                if let model = response.transform(type: CartModel.self) {
                    self.updateCartListView(model: model)
                }
            } else {
                QToast(message: response.message ?? "更换活动失败")
            }
        }
    }

    /// 更换活动
    func updateActivity(by sku: CartSku, activityCode: String) {
        let cardAddModel = CartAddModel(spuId: sku.spuCode,
                                        skuId: sku.skuId,
                                        quantity: sku.quantity,
                                        activityCode: activityCode,
                                        cartId: sku.cartId)
        if sku.comboDetail.count > 0 {
            cardAddModel.skuActivityTypeEnum = .COMBO_GOODS
        }
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .CHANGE_MARKETING_ACTIVITY_COMMAND
        cartOperationParamModel.goodsList = [cardAddModel]
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if self.selAddressModel.addressId != 0 {
            parameters["addressId"] = self.selAddressModel.addressId
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                self.fetchActivitySubtotal()
                if let model = response.transform(type: CartModel.self) {
                    self.updateCartListView(model: model)
                }
            } else {
                QToast(message: response.message ?? "更换活动失败")
            }
        }
    }

    /// 更新购物车商品数量/skuCode
    func update(sku: CartSku, executeCommand: CartOperationType = .CHANGE_SKU_CODE_COMMAND) {
        let cardAddModel = CartAddModel(spuId: sku.spuCode,
                                        skuId: sku.skuId,
                                        quantity: sku.quantity,
                                        activityCode: sku.activityCode,
                                        cartId: sku.cartId)
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = executeCommand
        cartOperationParamModel.goodsList = [cardAddModel]
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if self.selAddressModel.addressId != 0 {
            parameters["addressId"] = self.selAddressModel.addressId
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                self.fetchActivitySubtotal()
                if let model = response.transform(type: CartModel.self) {
                    self.updateCartListView(model: model)
                }
            } else {
                QToast(message: response.message ?? "购物车更新失败")
            }
        }
    }

    /// 更新购物车商品选中状态
    func updateCheckBox(for skus: [CartSku], selected: Bool) {
        var cardAddModels = [CartAddModel]()
        skus.forEach { cartSku in
            let cardAddModel = CartAddModel(spuId: cartSku.spuCode,
                                            skuId: cartSku.skuId,
                                            cartId: cartSku.cartId,
                                            chooseStatus: selected ? "1" : "0")
            cardAddModels.append(cardAddModel)
        }
        let cartOperationParamModel = CartOperationParamModel()
        cartOperationParamModel.buggyExecuteCommandEnum = .SELECTED_COMMAND
        cartOperationParamModel.goodsList = cardAddModels
        var parameters = cartOperationParamModel.toJSON() ?? [String: Any]()
        if self.selAddressModel.addressId != 0 {
            parameters["addressId"] = self.selAddressModel.addressId
        }
        self.cartExecuteCommand(parameters) { response in
            if response.code == .success {
                if let model = response.transform(type: CartModel.self) {
                    self.updateCartListView(model: model)
                }
            } else {
                let defaultMessage = selected ? "勾选商品失败" : "取消勾选失败"
                QToast(message: response.message ?? defaultMessage)
            }
        }
    }

    func moveToCollection(skus: [CartSku], cartIds: [String]) {
        if skus.isEmpty { return }
        var spuCodes = [String]()
        skus.forEach { childSku in
            if childSku.comboDetail.count <= 0 { // 过滤到组合商品
                spuCodes.append(childSku.spuCode)
            }
        }
        if spuCodes.count <= 0 { return }
        QNetworking.request(BookDetailApi.multiGoodsCollect(parameters: spuCodes).mapi) { response in
            if response.code == .success {
                QToast(message: "收藏成功")
                self.delete(by: cartIds, whithSkus: skus.map({ $0.skuId }))
            } else {
                QToast(message: "商品收藏失败")
            }
        }
    }

    /// 更新购物车列表
    /// - Parameter model: CartModel
    func updateCartListView(model: CartModel, mostDiscountRefresh: Bool = true) {
        self.cartModel = model
        self.resultObject.onNext(.refresh(0))
        if let cartId = model.position {
            self.anchorRelay.accept(cartId)
        }
        self.mostDiscountRelay.accept(mostDiscountRefresh)
    }
}
