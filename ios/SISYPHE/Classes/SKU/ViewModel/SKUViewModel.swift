//
//  SISkuViewModel.swift
//  SISYPHE
//
//  Created by blank on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class RxSwift.PublishSubject
import UIKit

/// 使用场景
public enum SkuUsageChannel: String, Codable {
    /// 立即购买
    case BUY_NOW
    /// 加入购物车
    case CART
    /// 商品详情
    case PRODUCT_DETAIL
    /// 购物车切换规格
    case CART_CHANGE_SPEC
    /// 商品兑换
    case EXCHANGE
}

/// 商品类型
public enum SkuGoodsType: String, Codable {
    /// 组合
    case COMBO
    /// SKU
    case SKU
}

public enum SkuShowType: Int {
    /// 销售属性
    case sku
    /// 组合
    case combo
    /// 购买数量
    case counter
    /// 优惠活动
    case promotion
}

enum SkuActionType {
    /// 加入购物车
    case addToCart(addModel: CartAddModel)
    /// 立即购买
    case buy(input: ConfirmOrderInput)
    /// 去兑换
    case exchange(input: ConfirmOrderInput)
    /// 关闭弹窗
    case dismissSheet
}

class SKUViewModel: QViewModel {
    
    // MARK: - Property
    
    /// 使用场景,可用值:BUY_NOW,CART,PRODUCT_DETAIL  ===== 外部传入，不会修改
    var usageChannel: SkuUsageChannel = .BUY_NOW
    
    /// spu编码 ===== 外部传入
    var spuCode: String = ""
    
    /// sku编码 ===== 外部传入
    var skuCode: String = ""
    
    /// 数量 ===== 外部传入，根据用户操作会修改
    var quantity: Int = 0
    
    /// 商品类型,可用值:COMBO,SKU ===== 外部传入
    var goodsType: SkuGoodsType = .SKU
    
    /// 兑换使用，兑换的活动数据 ===== 外部传入，不会修改
    var externalExchangeModel: ProductActivityModel?
    
    /// 活动编码  ===== 外部传入，不会修改
    var externalActivityCode: String?
    
    /// 数量 ===== 外部传入，不会修改
    var externaQuantity: Int = 0
    
    /// 基本信息（信息 sku集合，销售属性，组合集合）
    let mianRelay = BehaviorRelay<SKUModel?>(value: nil)
    
    /// 动态信息
    let dynamicsRelay = BehaviorRelay<SKUDynInfoModel?>(value: nil)
    
    /// hud消失
    let dismissHudObject = PublishSubject<Any?>()
    
    /// 当前选中sku
    var currentSkuCodeModel: SKUInfoModel? {
        didSet{
            
            ///当前是否有组合
            aquireCurrentCombos(mianRelay.value?.comboInfoList ?? [])
            getDynamics()
        }
    }
    
    /// 当前展示的组合商品sku
    var currentCombos: [SKUComModel] = []
    
    /// 当前选择的组合商品Sku
    var selectCombSku: SKUComModel? {
        didSet{
            getDynamics()
        }
    }
    
    /// 当前选择的活动
    var selectActivity: SKUActivityDetailModel?
    
    /// 当前选择的单品满赠活动
    var selectSingleReachGiftActivity: SKUActivityDetailModel?
    
    /// 当前选择的单品满赠商品信息
    var selectedSingleGiftModels: [CartAddModel]?
    
    /// 当前选择的赠品
    var selectedGiftModels: [CartAddModel]?
    
    /// 当前选中的规格列表
    var currentSelectedSku: [String] = []
    
    // MARK: - 请求数据
    
    /// 获取基本信息和动态数据（并行 现在改为串行）
    func getAllData() {
        getSelectorInfo().subscribe(onNext: { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                self.getDynamics().subscribe(onNext: { [weak self] response in
                    guard let self = self else { return }
                    if response.code == .success {
                        self.resultObject.onNext(.refresh(nil))
                    } else {
                        self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                    }
                    self.dismissHudObject.onNext(nil)
                }).disposed(by: rx.disposeBag)
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.dismissHudObject.onNext(nil)
            }
        }).disposed(by: rx.disposeBag)

//        let zipOb = Observable.zip(
//            getSelectorInfo(),
//            getDynamics())
//        
//        zipOb.subscribe(onNext: { [weak self]
//            a, b in
//            guard let self = self else { return }
//            if a.code != .success {
//                if a.code == .netLost {
//                    self.resultObject.onNext(.lost)
//                } else {
//                    self.resultObject.onNext(.failed)
//                }
//            } else {
//                self.resultObject.onNext(.refresh(nil))
//            }
//            self.dismissHudObject.onNext(nil)
//        }).disposed(by: rx.disposeBag)
    }
    
    /// - Parameters:加入购物车场景获取数据，串行（需要先调取基本信息接口，获取销售属性个数，如果说销售属性只有一个的时候，不会显示规格器选择弹窗，就不必请求动态信息）
    ///   - getSelectorInfoHandler: 获取商品基本信息成功回调
    ///   - addCartHandler: 加入购物车回调
    ///   - failHandler: 失败回调
    func shoppingCartSceneGetData(getSelectorInfoHandler: ((SKUModel, Bool) -> Void)? = nil,
                                  addCartHandler: ((CartAddModel?) -> Void)? = nil,
                                  failHandler: ((QModel) -> Void)? = nil) {
        getSelectorInfo().subscribe(onNext: { [weak self]
            response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SKUModel>().parseDic(response.data as? [String: Any]) {
                    let show = self.determineWhetherToDisplay(responseModel)
                    if !show  {
                        /// 不弹出规格选择器，直接加入购物车
                        self.addToCart(addCartHandler)
                    }
                    getSelectorInfoHandler?(responseModel, show)
                } else {
                    failHandler?(response)
                }
            } else {
                failHandler?(response)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    @discardableResult
    /// 基本信息获取
    /// - Returns: 返回信号量
    func getSelectorInfo() -> Observable<QModel> {
        var params = ["spuCode": spuCode,
                      "usageChannel": usageChannel.rawValue]
        if !skuCode.isEmpty {
            params["skuCode"] = skuCode
        }
        return QNetworking.requestObserable(SKUApi.selectorInfo(params: params).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SKUModel>().parseDic(response.data as? [String: Any]) {
                    
                    self.getCurrentDefaultSkuCode(model: responseModel)
                    
                    ///如果是多销售属性 需要限制其他规格的isEnabel
                    if responseModel.salePropertyList.count > 1 {
                        
                        var primarySkus: [String] = []
                        currentSkuCodeModel?.salePropertyGroup.forEach({ current in
                            responseModel.skuInfoList.forEach({
                                if $0.salePropertyGroup.contains(current) {
                                    ///包含当前选中部分属性
                                    primarySkus.append(contentsOf: $0.salePropertyGroup)
                                }
                            })
                        })
                        
                        ///包含其中的sku
                        responseModel.salePropertyList.forEach { infoModel in
                            infoModel.propertyValues.forEach({
                                $0.isEnabel = $0.defaultChecked
                                if primarySkus.contains($0.showText) {
                                    $0.isEnabel = true
                                }
                            })
                        }
                        
                    }
                    
                    self.mianRelay.accept(responseModel)
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "获取数据失败", .failure))
            }
        }
    }
    
    @discardableResult
    /// 动态信息获取
    /// - Returns: 返回信号量
    func getDynamics() -> Observable<QModel> {
        var skuCode = skuCode
        var spuCode = spuCode
        if let selectCombSku = selectCombSku, goodsType == .COMBO {
            spuCode = ""
            skuCode = selectCombSku.comboCode
        } else if let currentSkuCodeModel = currentSkuCodeModel, goodsType == .SKU {
            spuCode = currentSkuCodeModel.spuCode
            skuCode = currentSkuCodeModel.skuCode
        }
        
        var params = ["spuCode": spuCode,
                      "skuCode": skuCode,
                      "goodsType": goodsType.rawValue,
                      "quantity": quantity > 0 ? quantity : 1,
                      "usageChannel": usageChannel.rawValue] as [String : Any]
        
        if let selectActivity = self.selectActivity {
            params.updateValue(selectActivity.activityCode, forKey: "activityCode")
        } else {
            if let externalActivityCode = externalActivityCode, !externalActivityCode.isEmpty {
                params["activityCode"] = externalActivityCode
            }
        }
        
        return QNetworking.requestObserable(SKUApi.selectorDynInfo(params: params).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SKUDynInfoModel>().parseDic(response.data as? [String: Any]) {
                    self.getCurrentSelectedActivity(responseModel)
                    self.dynamicsRelay.accept(responseModel)
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "获取数据失败", .failure))
            }
        }
    }
    
    /// 到货订阅
    func fetchRemindToggle() {
        var skuCode = skuCode
        var spuCode = spuCode
        if let selectCombSku = selectCombSku, goodsType == .COMBO {
            spuCode = ""
            skuCode = selectCombSku.comboCode
        } else if let currentSkuCodeModel = currentSkuCodeModel, goodsType == .SKU {
            spuCode = currentSkuCodeModel.spuCode
            skuCode = currentSkuCodeModel.skuCode
        }
        QNetworking.request(BookDetailApi.remindToggle(params: ["spuCode": spuCode, "skuCode": skuCode]).mapi) { response in
            if response.code == .success {
                guard let isRemind = response.data as? Bool else { return }
                if isRemind {
                    self.toastStateObject.onNext(("已订阅到货提醒", .success))
                } else {
                    self.toastStateObject.onNext(("已取消订阅到货提醒", .success))
                }
                self.resultObject.onNext(.next(SkuActionType.dismissSheet))
            } else {
                self.toastStateObject.onNext((response.message ?? "操作到货提醒失败", .failure))
            }
        }
    }
    
    // MARK: - Method
    
    /// 获取当前选中的优惠活动 赠品列表
    /// - Parameter infoModel: 动态信息模型
    func getCurrentSelectedActivity(_ infoModel: SKUDynInfoModel) {
        
        /// 数量
        if let limit = infoModel.purchaseLimitInfo {
            let isPreSales = limit.limit > 0
            if isPreSales {
                if SiSYPHEAuth.isSignIn {
                    ///最大数量限制
                    let max = limit.limit - limit.purchased
                    if max > limit.stock {
                        quantity = limit.stock > 0 ? (quantity < 1 ? 1 : quantity) : 0
                    } else {
                        quantity = max > 0 ? (quantity < 1 ? 1 : quantity) : 0
                    }
                } else {
                    ///最大数量限制
                    if limit.limit > limit.stock {
                        quantity = limit.stock > 0 ? (quantity < 1 ? 1 : quantity) : 0
                    } else {
                        quantity = limit.limit > 0 ? (quantity < 1 ? 1 : quantity) : 0
                    }
                }
                
            } else {
                ///最大数量限制
                quantity = limit.stock > 0 ? (quantity < 1 ? 1 : quantity) : 0
            }
        }
        
        
        /// 单品
        selectedSingleGiftModels = infoModel.activityInfo.singleReachGiftActivityList.first?.toggleGiftModelToCartAddModel()
        
        /// 优惠列表
        let activities = infoModel.activityInfo.activityList
        if activities.count == 0 {
            selectActivity = nil
            selectedGiftModels = nil
            return
        }
        activities.forEach({
            if $0.activityJoinStatus == .SELECTED {
                selectedGiftModels = $0.toggleGiftModelToCartAddModel()
                selectActivity = $0
            }
        })
        
    }
    
    /// 获取当前默认选中的sku
    /// - Parameter model: model
    func getCurrentDefaultSkuCode(model: SKUModel) {
        var skuCodes = [String]()
        model.salePropertyList.forEach { saleModel in
            let checkes = saleModel.propertyValues.filter({ $0.defaultChecked })
            skuCodes.append(contentsOf: checkes.map({ $0.showText }))
        }
        let skuNames = skuCodes.joined(separator: "-")
        currentSkuCodeModel = model.skuInfoList.filter({ $0.saleProperty == skuNames }).first
        
        /// 当前展示的组合商品
        aquireCurrentCombos(model.comboInfoList)
        
    }
    
    /// 获取当前选中的规格 是否有优惠组合
    /// - Parameter model: 主模型
    func aquireCurrentCombos(_ models: [SKUComModel]) {
        
        currentCombos.removeAll()
        if let skuModel = currentSkuCodeModel, !skuModel.comboCodeList.isEmpty {
            
            for comboCode in skuModel.comboCodeList {
                currentCombos.append(contentsOf: models.filter({ $0.comboCode == comboCode }))
            }
        }
        
        currentCombos = SKUModel.calculateFrame(tempGoodsGroupList: currentCombos)
        
    }
    
    // MARK: - 获取当前sku禁用
    /// 切换 选中
    /// - Parameters:
    ///   - skuShowText: sku
    ///   - propertyName: 属性
    func setupSkusStaute(_ skuShowText: String, _ propertyName: String) {
        guard let mainInfo = mianRelay.value else { return }
        if let currentSku = currentSkuCodeModel,
           currentSku.salePropertyGroup.contains(skuShowText),
           goodsType == .SKU {
            /// 二次点击 - 取消
            currentSkuCodeModel = nil
            resetAllSkuProperty(skuShowText, propertyName)
            
            return
        }
        
        ///当前sku选中
        if let propertyList = mainInfo.salePropertyList.filter({ $0.propertyName == propertyName }).first,
           let propertyValue = propertyList.propertyValues.filter({ $0.showText == skuShowText }).first,
           propertyValue.defaultChecked,
           goodsType == .SKU {
            /// 二次点击 - 取消
            currentSkuCodeModel = nil
            resetAllSkuProperty(skuShowText, propertyName)
            return
        }
        
        ///取消当前 优惠组合
        if let _ = selectCombSku {
            goodsType = .SKU
            selectCombSku = nil
        }
        
        ///多销售属性 - 包含当前
        let primarySkus = mainInfo.skuInfoList.filter({ $0.salePropertyGroup.contains(skuShowText) })
        var primarySkuPropertys: [String] = [String]()
        primarySkus.forEach({
            $0.salePropertyGroup.forEach { pro in
                primarySkuPropertys.append(pro)
            }
        })
        
        var currentProperties: [String] = []
        mainInfo.salePropertyList.forEach { info in
            if info.propertyName == propertyName {
                info.propertyValues.forEach({
                    $0.defaultChecked = $0.showText == skuShowText
                    //                    $0.isEnabel = true
                    if $0.defaultChecked {
                        currentProperties.append($0.showText)
                    }
                })
            } else {
                info.propertyValues.forEach({
                    if !primarySkuPropertys.contains($0.showText) {
                        $0.defaultChecked = false
                        $0.isEnabel = false
                    } else {
                        $0.isEnabel = true
                    }
                    if $0.defaultChecked {
                        currentProperties.append($0.showText)
                    }
                })
            }
        }
        
        /// 获取当前所有选中
        let currentProperString = currentProperties.joined(separator: "-")
        if let current = mainInfo.skuInfoList.filter({ $0.saleProperty == currentProperString }).first {
            currentSkuCodeModel = current
        }
        
        currentSelectedSku = currentProperties
        
        mianRelay.accept(mainInfo)
        resultObject.onNext(.refresh(nil))
        
    }
    
    /// 取消某个选中
    /// - Parameters:
    ///   - skuShowText: 取消的属性显示
    ///   - propertyName: 属性
    func resetAllSkuProperty(_ skuShowText: String, _ propertyName: String) {
        guard let mainInfo = mianRelay.value else { return }
        
        var currentProperties: [String] = []
        ///获取当前其余选中的sku
        mainInfo.salePropertyList.forEach { item in
            if item.propertyName != propertyName {
                item.propertyValues.forEach({
                    if $0.defaultChecked {
                        currentProperties.append($0.showText)
                    }
                })
            } else {
                item.propertyValues.forEach({
                    $0.defaultChecked = false
                })
            }
        }
        
        currentSelectedSku = currentProperties
        
        if mainInfo.salePropertyList.count == 1 {
            /// 单个销售属性
            ///设置可选中属性
            mainInfo.salePropertyList.forEach { item in
                item.propertyValues.forEach({
                    $0.isEnabel = true
                })
            }
            
        } else {
            ///获取sku列表里面包含当前已选中sku属性的 sku
            var canProperties: [String] = []
            mainInfo.skuInfoList.forEach { item in
                let contains = currentProperties.allSatisfy { sale in
                    item.salePropertyGroup.contains(sale)
                }
                if contains {
                    canProperties.append(contentsOf: item.salePropertyGroup)
                }
            }
            
            ///设置可选中属性
            mainInfo.salePropertyList.forEach { item in
                item.propertyValues.forEach({
                    $0.isEnabel = canProperties.contains($0.showText)
                })
                
                ///只有单选中时，该销售属性全部可选
                if currentProperties.count <= 1,
                   let onlyProperty = currentProperties.first,
                   item.propertyValues.contains(where: { $0.showText == onlyProperty }) {
                    item.propertyValues.forEach({
                        $0.isEnabel = true
                    })
                }
            }
        }
        
        mianRelay.accept(mainInfo)
        resultObject.onNext(.refresh(nil))
    }
    
    
    // MARK: - 计价
    
    /// 活动计价
    func getCalcActivePrice() {
        if !SiSYPHEAuth.isSignIn {
            dismissHudObject.onNext(nil)
            return
        }
        let sku = goodsType == .COMBO ? selectCombSku?.comboCode : currentSkuCodeModel?.skuCode
        if let activityCode = selectActivity?.activityCode, let skuCode = sku, let activityType = selectActivity?.activityType {
            fecthSkuCompontClacPrice(activityCode: activityCode, skuCode: skuCode, goodsTypeEnum: goodsType == .COMBO ? "COMBO" : "SKU", activityType: activityType.typeRaw, amount: quantity)
        } else if let skuCode = sku {
            fecthSkuCompontClacPrice(activityCode: "", skuCode: skuCode, goodsTypeEnum: goodsType == .COMBO ? "COMBO" : "SKU", activityType: "", amount: quantity)
        }
        
    }
    
    /// 规格弹窗 sku计价
    /// - Parameters:
    ///   - activityCode: 活动
    ///   - skuCode: sku
    ///   - amount: 数量
    func fecthSkuCompontClacPrice(activityCode: String, skuCode: String, goodsTypeEnum: String, activityType: String, amount: Int = 1) {
        var parameters = ["skuCode": skuCode,
                          "goodsTypeEnum": goodsTypeEnum,
                          "quantity": amount] as [String: Any]
        if !activityCode.isEmpty {
            parameters.updateValue(activityCode, forKey: "activityCode")
        }
        
        if !activityType.isEmpty {
            parameters.updateValue(activityType, forKey: "activityType")
        }
        
        QNetworking.request(BookDetailApi.skuComponetCalcPrice(parameters: parameters)
            .mapi) { [weak self] (model) in
                let dynamic = self?.dynamicsRelay.value
                if model.code == .success, let amount = model.data?["amount"] as? String {
                    dynamic?.bottomInfo?.discountedPrice = amount
                    //                    self.calcPrice.accept(amount)
                } else {
                    dynamic?.bottomInfo?.discountedPrice = ""
                    //                    self.calcPrice.accept("")
                }
                self?.dynamicsRelay.accept(dynamic)
                self?.dismissHudObject.onNext(nil)
                self?.resultObject.onNext(.refresh(nil))
            }
    }
    
    
    // MARK: - 加入购物车
    
    /// 加入购物车
    func addToCart(_ responseHandler: ((CartAddModel?) -> Void)? = nil) {
        if QLink.hasJumpLogin() {
            let activityCode = externalActivityCode != nil ? externalActivityCode : (selectActivity?.giftClaimedOut ?? false ? nil : selectActivity?.activityCode)
            var giftModel: CartAddGiftModel?
            if let singleActivity = selectSingleReachGiftActivity {
                /// 单品满赠
                var giftProductInfoList = [CartAddGiftListInfoModel]()
                self.selectedSingleGiftModels?.forEach({
                    let giftModel = CartAddGiftListInfoModel()
                    giftModel.quantity = $0.quantity
                    giftModel.skuCode = $0.skuCode
                    giftProductInfoList.append(giftModel)
                })
                let addGiftModel = CartAddGiftModel()
                addGiftModel.activityCode = singleActivity.activityCode
                addGiftModel.giftProductInfoList = giftProductInfoList
                giftModel = addGiftModel
            }
            // 商品组合
            if goodsType == .COMBO {
                guard let selectCombSku = selectCombSku else {
                    toastStateObject.onNext(("请选择规格", .failure))
                    dismissHudObject.onNext(nil)
                    return
                }
                if selectCombSku.salePropertyStatus == .NORMAL {
                    addToCart(spuCode: selectCombSku.comboCode,
                              skuCode: selectCombSku.comboCode,
                              quantity: quantity,
                              activityCode: activityCode,
                              goodsType: .COMBO_GOODS,
                              giftModel: giftModel,
                              comboDetail: assembelCombo(),
                              responseHandler: responseHandler)
                    
                }
            } else {
                guard let currentSkuCodeModel = currentSkuCodeModel else {
                    toastStateObject.onNext(("请选择规格", .failure))
                    dismissHudObject.onNext(nil)
                    return
                }
                addToCart(spuCode: currentSkuCodeModel.spuCode,
                          skuCode: currentSkuCodeModel.skuCode,
                          quantity: quantity,
                          activityCode: activityCode,
                          giftModel: giftModel,
                          responseHandler: responseHandler)
            }
        } else {
            responseHandler?(nil)
            dismissHudObject.onNext(nil)
        }
    }
    
    /// 加入购物车
    /// - Parameters:
    ///   - spuCode: spuCode
    ///   - skuCode: skuCode
    ///   - quantity: 数量
    ///   - activityCode: 活动编码
    ///   - goodsType: 商品类型
    ///   - giftModel: 赠品
    ///   - comboDetail: 组合商品信息
    ///   - responseHandler: 回调
    private func addToCart(spuCode: String,
                           skuCode: String,
                           quantity: Int = 1,
                           activityCode: String? = nil,
                           goodsType: SKUGoodsType = .NORMAL_GOODS,
                           giftModel: CartAddGiftModel? = nil,
                           comboDetail: [CartAddComboDetailModel]? = nil,
                           responseHandler: ((CartAddModel?) -> Void)? = nil) {
        let cartAddModel = CartAddModel(spuId: spuCode,
                                        skuId: skuCode,
                                        quantity: quantity,
                                        activityCode: activityCode,
                                        skuActivityTypeEnum: goodsType,
                                        comboDetail: comboDetail)
        if let gift = giftModel {
            cartAddModel.giftInfo = gift
        }
        
        addPrimaryGoodsToCart([cartAddModel], false) { [weak self] response in
            guard let self = self else { return }
            self.dismissHudObject.onNext(nil)
            if response.code == .success {
                self.resultObject.onNext(.next(SkuActionType.addToCart(addModel: cartAddModel)))
                responseHandler?(cartAddModel)
            } else {
                responseHandler?(nil)
            }
        }
    }
    
    // MARK: - 跳转到确认订单页面操作 立即购买\或者去兑换
    
    func jumpToConfirmOrder() {
        if currentSkuCodeModel == nil && selectCombSku == nil {
            toastStateObject.onNext(("请选择规格", .failure))
            dismissHudObject.onNext(nil)
            return
        }
        
        /// 已达到限购最大数量
        if let dynamicsValue = dynamicsRelay.value, let limitModel = dynamicsValue.purchaseLimitInfo {
            if limitModel.limit > 0 && (limitModel.limit <= limitModel.purchased) {
                toastStateObject.onNext(("该商品已达购买上限，无法继续购买哦", .failure))
                dismissHudObject.onNext(nil)
                return
            }
        }
        
        if !QLink.hasJumpLogin() {
            dismissHudObject.onNext(nil)
            return
        }
        
        /// 查询管控
        checkSkuGoods {[weak self] success in
            guard let self = self else { return }
            if success {
                /// 活动编码
                var activityCode: String? = nil
                var couponActivityInfoCode: String? = nil
                
                if usageChannel != .EXCHANGE {
                    activityCode = (selectActivity?.activityType == .COUPON || selectActivity?.giftClaimedOut ?? false) ? nil : selectActivity?.activityCode
                    couponActivityInfoCode = selectActivity?.activityType == .COUPON ? selectActivity?.activityCode : nil
                }
                
                /// 单品赠送
                var singleModel: ConfirmOrderGiftGoodsModel?
                if let selectSingleReachGiftActivity = selectSingleReachGiftActivity {
                    var singleGiftModels = [ConfirmOrderGoodsModel]()
                    self.selectedSingleGiftModels?.forEach({ singleGiftModels.append( $0.assembleBuyGiftModel()) })
                    singleModel = ConfirmOrderGiftGoodsModel()
                    singleModel?.activityCode = selectSingleReachGiftActivity.activityCode
                    singleModel?.giftProductList = singleGiftModels
                }
                
                /// 赠品列表
                var giftModels: [ConfirmOrderGoodsModel]?
                if let selectedGiftModels = selectedGiftModels {
                    giftModels = [ConfirmOrderGoodsModel]()
                    selectedGiftModels.forEach({ giftModels?.append( $0.assembleBuyGiftModel()) })
                }
                
                /// 商品组合
                if goodsType == .COMBO {
                    guard let selectedComboSku = selectCombSku else { return }
                    let confirmOrderInputModel =  assembleConfirmOrderInput(quantity: quantity,
                                                                            skuCode: selectedComboSku.comboCode,
                                                                            skuName: selectedComboSku.comboName,
                                                                            imgUrl: selectedComboSku.imgUrl,
                                                                            couponActivityInfoCode: couponActivityInfoCode,
                                                                            activityCode: activityCode,
                                                                            comboDetail: assembelCombo(),
                                                                            singleModel: singleModel,
                                                                            giftGoodsList: giftModels)
                    
                    self.queryPurchasingAmountGoods(input: confirmOrderInputModel)
                } else {
                    guard let currentSkuCodeModel = currentSkuCodeModel else { return }
                    //TODO: ???? skuName!!!!
                    let confirmOrderInputModel =  assembleConfirmOrderInput(quantity: quantity,
                                                                            skuCode: currentSkuCodeModel.skuCode,
                                                                            skuName: currentSkuCodeModel.spuName,
                                                                            imgUrl: currentSkuCodeModel.imgUrl,
                                                                            couponActivityInfoCode: couponActivityInfoCode,
                                                                            activityCode: activityCode,
                                                                            comboDetail: assembelCombo(),
                                                                            singleModel: singleModel,
                                                                            giftGoodsList: giftModels)
                    self.queryPurchasingAmountGoods(input: confirmOrderInputModel)
                }
            } else {
                self.dismissHudObject.onNext(nil)
            }
        }
        
    }
    
    /// 查询商品是否被管控
    private func checkSkuGoods(successHandler: ((Bool) -> Void)? = nil) {
        var skuCode = ""
        /// 商品组合
        if goodsType == .COMBO {
            if let selectCombSku = selectCombSku {
                skuCode = selectCombSku.comboCode
            }
            QNetworking.request(BookDetailApi.combosaleinspect(parameters: ["amount": quantity, "goodsTypeEnum": "COMBO", "skuCode": skuCode]).mapi) { (model) in
                if model.code == .success {
                    successHandler?(true)
                } else {
                    self.toastStateObject.onNext((model.message ?? "请求失败", .failure))
                    successHandler?(false)
                }
            }
        } else {
            if let currentSkuCodeModel = currentSkuCodeModel {
                skuCode = currentSkuCodeModel.skuCode
            }
            queryControlsGoods(goodsSkuList: [skuCode], showsLoading: false) {[weak self] message in
                guard let self = self else { return }
                if message.count <= 0 {
                    let clickParams = ["skuCodes": skuCode]
                    Tracker.track(event: SysAnalyticsCartEventName.clickCartBuyNow.rawValue, properties: clickParams)
                    successHandler?(true)
                } else {
                    self.toastStateObject.onNext((message, .failure))
                    successHandler?(false)
                }
            }
        }
    }
    
    /// 最后一步查询超限购数量的商品
    private func queryPurchasingAmountGoods(input: ConfirmOrderInput) {
        var queryStockAmountGoods = [ConfirmOrderPurchasingGoodsListModel]()
        var queryStockComAmountGoods = [ConfirmOrderPurchasingComboListModel]()
        input.orderGoodsDetailList?.forEach({
            if $0.comboDetail != nil {
                queryStockComAmountGoods.append($0.conversionPurchasingComboListModel())
            }
            queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: true))
        })
        input.giftGoodsList?.forEach({
            if $0.giftTypeEnum == .REAL_GIFT {
                queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: false))
            }
        })
        
        //查询超限购数量的商品
        let requestAPI = QOrderApi.queryPurchasingAmountGoods(parameters: ["orderGoodsDetailList": queryStockComAmountGoods.count > 0 ? [] : queryStockAmountGoods.toJSON(), "comboDetailDTOS": queryStockComAmountGoods.toJSON()]).mapi
        QNetworking.request(requestAPI) { response in
            if response.code == .success {
                if let orderPurchasingGoodsModel = response.transform(type: ConfirmOrderPurchasingGoodsModel.self) {
                    if orderPurchasingGoodsModel.stockOutOfLimitList.count <= 0 && orderPurchasingGoodsModel.quantityOutOfLimitList.count <= 0 {
                        // 处理活动次数
                        let activityCode = self.selectActivity?.activityCode
                        let activityArray: [SKUDynJoinActivityInfoModel]? = self.dynamicsRelay.value?.activityInfo.joinActivityInfoCheckList.filter({ $0.activityCode == activityCode })
                        if let activityArray = activityArray, activityArray.count > 0  {
                            var array: [GoodsCheckModel] = []
                            activityArray.forEach { item in
                                let model = GoodsCheckModel()
                                model.activityCode = item.activityCode
                                model.visibleName = item.visibleName
                                model.userCanJoinAmount = item.userCanJoinAmount
                                array.append(model)
                            }
                            ActivityNumberAlertView().show(modelList: array) {
                                //点击确认后处理。，，，，，。，，。。。，，。，
                                next()
                            }
                        } else {
                            next()
                        }
                        func next() {
                            if self.usageChannel == .EXCHANGE {
                                input.coupon = self.externalExchangeModel
                                self.resultObject.onNext(.next(SkuActionType.exchange(input: input)))
                            } else {
                                self.resultObject.onNext(.next(SkuActionType.buy(input: input)))
                            }
                        }
                        self.dismissHudObject.onNext(nil)
                    } else if orderPurchasingGoodsModel.quantityOutOfLimitList.count > 0 {
                        // 重新刷新所有数据
                        self.getAllData()
                        self.toastStateObject.onNext(("已超过限购数量", .failure))
                        self.dismissHudObject.onNext(nil)
                    } else  {
                        // 重新刷新所有数据
                        self.getAllData()
                        self.toastStateObject.onNext(("数量超过库存范围", .failure))
                        self.dismissHudObject.onNext(nil)
                    }
                }
            } else {
                if response.code == .preSalesBuyLimit ||
                    response.code == .preSalesBuyStock {
                    // 重新刷新所有数据
                    self.toastStateObject.onNext((response.message ?? "商品管控", .failure))
                    self.getAllData()
                } else if response.code == .preSalesSalesEnd {
                    // 需要关闭弹窗
                    self.toastStateObject.onNext((response.message ?? "预售活动已结束", .failure))
                    self.dismissHudObject.onNext(nil)
                    self.resultObject.onNext(.next(SkuActionType.dismissSheet))
                } else {
                    self.toastStateObject.onNext((response.message ?? "查询超限购数量失败", .failure))
                    self.dismissHudObject.onNext(nil)
                }
            }
        }
    }
    
    // MARK: - 数据转换
    
    /// 转换为确认订单的数据
    /// - Parameters:
    ///   - quantity: 数量
    ///   - skuCode: skuCode
    ///   - skuName: skuName
    ///   - imgUrl: 图片
    ///   - couponActivityInfoCode: 券活动
    ///   - activityCode: 活动
    ///   - comboDetail: 组合
    ///   - singleModel: 单品满赠
    ///   - advanceId: 下单使用  以前使用过
    ///   - giftGoodsList: 赠品列表
    /// - Returns: 转换为确认订单的数据
    private func assembleConfirmOrderInput(quantity: Int = 1,
                                           skuCode: String = "",
                                           skuName: String = "",
                                           imgUrl: String = "",
                                           couponActivityInfoCode: String? = nil,
                                           activityCode: String? = nil,
                                           comboDetail: [CartAddComboDetailModel]? = nil,
                                           singleModel: ConfirmOrderGiftGoodsModel? = nil,
                                           advanceId: String? = nil,
                                           giftGoodsList: [ConfirmOrderGoodsModel]? = nil)
    -> ConfirmOrderInput {
        let input = ConfirmOrderInput()
        let goods = ConfirmOrderGoodsModel()
        goods.skuCode = skuCode
        goods.skuName = skuName
        goods.imgUrl = imgUrl
        goods.quantity = quantity
        if let couponActivityInfoCode = couponActivityInfoCode {
            goods.couponActivityInfoCode = couponActivityInfoCode
        }
        if let activityCode = activityCode {
            goods.activityInfoCode = activityCode
        }
        goods.userChooseAmount = quantity
        goods.presaleId = advanceId
        goods.comboDetail = assembelCombo()
        goods.singleReachGiftProductInfo = singleModel
        input.advanceId = advanceId
        input.orderGoodsDetailList = [goods]
        input.giftGoodsList = giftGoodsList
        return input
    }
    
    /// 转换组合数据
    private func assembelCombo()-> [CartAddComboDetailModel]?{
        if let comboModel = selectCombSku {
            var comboModels = [CartAddComboDetailModel]()
            comboModel.comboGroupList.forEach { model in
                let addCartComboModel = CartAddComboDetailModel()
                /// 商品组合编码
                addCartComboModel.comboCode = comboModel.comboCode
                /// 商品组合名称
                addCartComboModel.comboName = comboModel.comboName
                /// 组件编码
                addCartComboModel.comboGroupCode = model.comboGroupCode
                /// 组件名称
                addCartComboModel.comboGroupName = model.comboGroupName
                /// 组件可选数量
                addCartComboModel.optionalNum = "\(model.optionalNum)"
                /// 商品sku编码
                addCartComboModel.skuCode = model.currentCom?.skuCode ?? ""
                /// 商品spu编码
                addCartComboModel.spuCode = model.currentCom?.spuCode ?? ""
                
                comboModels.append(addCartComboModel)
            }
            return comboModels
        }
        return nil
    }
    
    /// 根据数据，判断弹窗是否显示
    /// - Parameter model: 基础信息数据
    /// - Returns: 是否可以弹出显示
    func determineWhetherToDisplay(_ model: SKUModel) ->Bool{
        if model.comboInfoList.count > 0  || model.skuInfoList.count > 1 {
            return true
        }
        return false
    }
}
