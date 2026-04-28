//
//  CartPromotionModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/19.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

/// 0-正常,1-预售未开始,2-预售已结束,3-无库存,可用值:0,1,2,3
enum PreSaleExpiredType: Int,HandyJSONEnum {
    case normal = 0
    case noStart = 1
    case end = 2
    case noStock = 3
    var description: String {
        switch self {
        case .normal:
            return "正常"
        case .noStart:
            return "预售未开始"
        case .end:
            return "预售已结束"
        case .noStock:
            return "缺货"
        }
    }
}

class CartModel: HandyJSON {
    /// 商品数量
    var productAmount: Int?
        /// 购物车活动列表
    var activities = [CartPromotionModel]()
    /// 售罄区的商品列表
    var soldOutGoods = [CartSku]()
    /// 下架区的商品列表
    var expiredGoods = [CartSku]()
    /// 计价结果
    var calculator = CartCalculatorModel()
    /// 锚点ID
    var position: String?
    var bastActivity = MostDiscountActivityModel()
    private(set) var activeList = [CartPromotionModel]()
    private(set) var soldOutList = [CartPromotionModel]()
    private(set) var expiredList = [CartPromotionModel]()
    
    /// 运费相关底栏通知文案
    var freightTips = ""
    /// 失效区域
    var invalidList: [CartPromotionModel] {
        return self.soldOutList + self.expiredList
    }
    
    required init() {}
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.activities <-- "skuCodeActivityGroupMobileDTOList"
        mapper <<< self.soldOutGoods <-- "soldOutGoodsList"
        mapper <<< self.expiredGoods <-- "invalidGoodsList"
        mapper <<< self.calculator <-- "cartCalculatorDTO"
        mapper <<< self.position <-- "id"
        mapper >>> self.soldOutList
        mapper >>> self.expiredList
    }
    
    func didFinishMapping() {
        self.activeList.removeAll()
        self.soldOutList.removeAll()
        self.expiredList.removeAll()
        self.activities.forEach { activity in
            activity.cartSkus.removeAll(where: {$0.isSoldOut == true}) //
            if activity.cartSkus.count > 0 {
                self.activeList.append(activity)
            }
            if activity.isComboGoods {
                activity.cartSkus.first?.comboDetail.forEach({ childSKu in
                    childSKu.goodsAggAvailable = false
                    childSKu.available = false
                })
            }
        }
        self.soldOutGoods.forEach {
            let soldOutCartPromotionModel = CartPromotionModel()
            $0.chooseStatus = 0
            soldOutCartPromotionModel.cartSkus = [$0]
            soldOutCartPromotionModel.didFinishMapping()
            if soldOutCartPromotionModel.isComboGoods {
                $0.isComboDisplayTips = true
                $0.available = false
                $0.goodsAggAvailable = false
                $0.comboDetail.forEach { childSku in
                    childSku.available = false
                    childSku.goodsAggAvailable = false
                    childSku.tempIsExpire =  childSku.isExpire
                }
            }
            $0.tempIsExpire =  $0.isExpire
            $0.isSoldOut = true
            self.soldOutList.append(soldOutCartPromotionModel)
        }
        self.expiredGoods.forEach {
            let expiredCartPromotionModel = CartPromotionModel()
            $0.chooseStatus = 0
            expiredCartPromotionModel.cartSkus = [$0]
            expiredCartPromotionModel.didFinishMapping()
            if expiredCartPromotionModel.isComboGoods {
                $0.isComboDisplayTips = true
                $0.available = false
                $0.goodsAggAvailable = false
                $0.comboDetail.forEach { childSku in
                    childSku.available = false
                    childSku.goodsAggAvailable = false
                    childSku.tempIsExpire =  childSku.isExpire
                }
            } else {
                $0.tempIsExpire =  $0.isExpire
                $0.isExpire = true
                $0.didFinishMapping()
            }
            self.expiredList.append(expiredCartPromotionModel)
        }
    }
    
    func assembleConfirmOrderInput() -> ConfirmOrderInput {
        let inputModel = ConfirmOrderInput()
        var orderGoodsDetailList = [ConfirmOrderGoodsModel]()
        var giftGoodsList = [ConfirmOrderGoodsModel]()
        var redeemGoodsList = [ConfirmOrderGoodsModel]()
        var skusList = [String]()
        self.activities.forEach { promotion in
            let primaryGoodsArray = promotion.cartSkus.filtered { sku in
                return !sku.isExpire && sku.stockAmount > 0 && sku.chooseStatus == 1
            } map: { sku -> ConfirmOrderGoodsModel in
                var isActivity = promotion.activityType == .CONDITION && promotion.activityStatus == .usable
                if promotion.activityCategory == .EXCHANGE_PURCHASE {
                    isActivity = !promotion.redeemCartSkus.isEmpty
                } else if promotion.activityCategory == .REACH_GIFT ||
                            promotion.activityCategory == .EACH_REACH_GIFT {
                    isActivity = !promotion.giftCartSkus.isEmpty
                }
                /// 购物车返回活动分组如果是activityType=COUPON，并且活动满足条件 在购物车结算的时候，要把activityCode放到商品的couponActivityInfoCode字段上
                return sku.assembleConfirmOrderPrimaryGoods(isActivity: isActivity, couponActivityInfoCode: promotion.activityType == .COUPON && promotion.activityStatus == .usable ? promotion.activityCode : nil)
            }
            orderGoodsDetailList.append(contentsOf: primaryGoodsArray)
            if primaryGoodsArray.count > 0 {
                if promotion.activityCategory == .REACH_GIFT ||
                    promotion.activityCategory == .EACH_REACH_GIFT {
                    let giftGoodsArray = promotion.giftCartSkus.filtered { sku in
                        return !sku.isExpire && sku.stockAmount > 0
                    } map: { sku in
                        return sku.assembleConfirmOrderActivityGoods()
                    }
                    giftGoodsList.append(contentsOf: giftGoodsArray)
                } else if promotion.activityCategory == .EXCHANGE_PURCHASE {
                    let redeemGoodsArray = promotion.redeemCartSkus.filtered { sku in
                        return !sku.isExpire && sku.stockAmount > 0
                    } map: { sku in
                        return sku.assembleConfirmOrderActivityGoods()
                    }
                    redeemGoodsList.append(contentsOf: redeemGoodsArray)
                }
            }
        }
        if !orderGoodsDetailList.isEmpty {
            inputModel.orderGoodsDetailList = orderGoodsDetailList
            orderGoodsDetailList.forEach { model in
                skusList.append(model.skuCode)
            }
        }
        if !giftGoodsList.isEmpty {
            inputModel.giftGoodsList = giftGoodsList
        }
        if !redeemGoodsList.isEmpty {
            inputModel.redeemGoodsList = redeemGoodsList
            redeemGoodsList.forEach { model in
                skusList.append(model.skuCode)
            }
        }
        
        inputModel.skusList = skusList
        
        return inputModel
    }
}

class CartPromotionModel: HandyJSON {
    ///条件活动类型
    var activityCategory = ActivityCategory.UNKOWN
    ///活动类型
    var activityType: ActivityType = .UNKOWN
    /// 活动编码
    var activityCode = ""
    /// 活动状态
    var activityStatus = CartPromotionStatus.unknown
    /// 满赠商品信息
    var giftCartSkus = [CartSku]()
    /// 是否有活动
    var isActivity = false
    /// 换购商品信息
    var redeemCartSkus = [CartSku]()
    /// 可见的活动名称
    var visibleName = ""
    /// 主商品信息
    var cartSkus = [CartSku]()
    /// 活动规则编码
    var activityRuleCode = 0
    /// 购物车分组显示标签
    var cartGroupDispayActionTitle = ""
    /// 赠品状态 0未领取赠品 1更换赠品 2赠品已领完
    var giftStatus = 0
    /// 活动详情是否可弹窗
    var isGoodspoPop: Bool = false
    /// 是否组合商品
    var isComboGoods: Bool = false
//    /// 商品赠品
//    var giftInfo: CartSkuGiftInfo?
    
    /// 购物车分组活动名称
    var displayActivityName: String {
        var name = self.visibleName
        if self.activityStatus != .selectable {
            name = "已享：" + name
        }
        return name
    }
    required init() {}
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.giftCartSkus <-- "giftGoods"
        mapper <<< self.redeemCartSkus <-- "redeemCartSkuDTOS"
        mapper <<< self.cartSkus <-- "cartSkuDTOS"
        mapper <<< self.activityCategory <-- "conditionActivityType"
    }
    
    func didFinishMapping() {
        if (self.cartSkus.first?.comboDetail.count ?? 0) > 0 {
            ///2.4.0组合也有活动
//            self.isActivity = false
            self.isComboGoods = true
        }
        //映射赠品activityCode
        self.giftCartSkus.forEach{$0.activityCode = self.activityCode}
        switch self.activityCategory {
        case .REACH_GIFT,
                .EACH_REACH_GIFT:
            if self.activityStatus == .selectable {
                self.cartGroupDispayActionTitle = "去凑单"
            } else {
                if self.giftStatus == 0 {
                    self.cartGroupDispayActionTitle = "领取赠品"
                } else if self.giftStatus == 1 {
                    self.cartGroupDispayActionTitle = self.activityCategory == .EACH_REACH_GIFT ? "查看赠品" : "更换赠品"
                } else if self.giftStatus == 2 {
                    self.cartGroupDispayActionTitle = "赠品已领完"
                }
            }
            self.isGoodspoPop = true
        case .EXCHANGE_PURCHASE:
            if self.activityStatus == .selectable {
                self.cartGroupDispayActionTitle = "去凑单"
            } else {
                self.isGoodspoPop = true
                if self.redeemCartSkus.count > 0 {
                    self.cartGroupDispayActionTitle = "重选换购"
                } else {
                    self.cartGroupDispayActionTitle = "去换购"
                }
            }
        case .REACH_MINUS_REACH_DISCOUNT:
            if self.activityStatus == .selectable {
                self.cartGroupDispayActionTitle = "去凑单"
            } else {
                self.cartGroupDispayActionTitle = "再逛逛"
            }
        default:
            if self.activityStatus == .selectable {
                self.cartGroupDispayActionTitle = "去凑单"
            } else {
                self.cartGroupDispayActionTitle = "再逛逛"
            }
        }
    }
    
    func productActivityModel() -> ProductActivityModel {
        let model = ProductActivityModel()
        model.activityCode = self.activityCode
        model.activityCategory = self.activityCategory
        model.visibleName = self.visibleName
        return model
    }
}

enum CartPromotionStatus: String, HandyJSONEnum {
    case unknown
    case selected = "SELECTED" //未用到
    case usable = "USABLE" //已满足
    case selectable = "SELECTABLE" //未满足条件
}

/// 对应赠品
class CartSkuGiftInfo: HandyJSON {
    var activityCode = ""
    var quantity = 0
    var showText = ""
    // 赠品状态  1更换赠品 2赠品已领完 3不满足条件
    var status = 2
    var conditionActivityType: ActivityCategory = .UNKOWN
    /// 还差x件可获得赠品"
    var needSkuQuantity: Int = 0
    required init() {}
}

class CartSku: HandyJSON {
    /// 商品组合明细
    var comboDetail: [CartSku] = [CartSku]()
    /// 已选择的SKU属性
    var skuProperty = ""
    /// app展示名称
    var appShowName = ""
    /// 划线价
    var standardPrice = "0"
    /// 是否用户选择活动
    var userChoose = 1
    /// 作者信息
    var author: [AuthorModel]?
    /// 作者展示信息
    var displayAuthorText: String {
        guard let authors = self.author, !authors.isEmpty else { return "" }
        return AuthorModel.joinedAuthorName(at: AuthorModel.filterAuthors(at: authors))
    }
    /// 库存数量
    var stockAmount = 0
    /// sku编码(购物车)
    var skuId = ""
    /// sku编码(赠品)
    var skuCode = ""
    /// 活动编码
    var activityCode = ""
    /// sku名称
    var skuName = ""
    /// spu编码
    var spuCode = ""
    /// 是否售罄(缺货)
    var isSoldOut = false
    /// spu名称
    var spuName = ""
    /// 出版社信息
    var pressInfo: PressInfoModel?
    /// 出版社展示信息
    var displayPressName: String {
        return self.pressInfo?.pressName ?? ""
    }
    /// 所有活动信息数量
    var goodsActivityCount = 0
    /// 购物车id
    var cartId = ""
    /// 商品数量
    var quantity = 0
    /// 换购价
    var redeemPrice = "0"
    /// sku是否失效(是否下架)
    var isExpire = false
    /// sku是否失效(临时变量是否下架,区分停售和下架标识)
    var tempIsExpire = false
    /// 商品组合商品是否已变更
    var isComboUpdate: Bool = false
    /// 是否展示提示
    var isComboDisplayTips: Bool = false
    /// 当前活动信息
    var currentActivity: ProductActivityModel?
    ///关联的商品
    var goodsAggList: [LifeSkuModel]?
    ///是否有关联SPU
    var isAssociatedSPU: Bool {
        return !self.goodsAggList.isNilOrEmpty
    }
    /// 添加到购物车时间
    var cartTime = ""
    /// 商品图片地址
    var imgUrl = ""
    /// 是否预售商品
    var isAdvanceSale = false
    /// 商品开售状态：0.未开售；1.已开售（默认已开售）；2.停售
    var onSale: Int = 1
    /// 限购数量（0.不限购；>0.限购数量）
    var quantityLimit: Int = 0
    /// sku价格
    var price = "0"
    /// 商品类型：1.正常商品；2.换购商品；3.满赠商品
    var goodsType = 0
    /// 勾选状态：0.未选中；1.选中
    var chooseStatus = 0
    /// 是否有可用sku
    var available = false
    /// 聚合商品是否有可用SKU
    var goodsAggAvailable = false
    /// 商品类型：1.图书；3.文创
    var spuType = 0
    /// 购物车更改sku选择数据
    var lifeModel: LifeModel?
    /// 是否只送不卖 0否 1是
    var unSale: Int = 0
    /// 赠品商品类型
    var giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT
    /// 推荐数量
    var recommendAmount: Int = 0
    /// 商品组合编码
    var comboCode = ""
    /// 组件编码
    var comboGroupCode = ""
    /// 组件名称
    var comboGroupName = ""
    /// 商品组合名称
    var comboName = ""
    /// 组件可选数量
    var optionalNum = ""
    ///  0-正常,1-预售未开始,2-预售已结束,3-无库存,可用值:0,1,2,3
    var cartAdvanceSaleState:PreSaleExpiredType = .normal
    /// 单件包邮. true：是；false：否
    var isSingletonFreeShipping = false
    
    // PP售卖渠道 0-未开启 1-开启
    var appChannelOpen: Int = 1
    
    // 小程序售卖渠道 0-未开启 1-开启
    var miniChannelOpen: Int = 1
    
    // 企采售卖渠道 0-未开启 1-开启
    var enterpriseChannelOpen: Int = 0
    
    var openSearch = 0
    
    /// 商品赠品
    var giftInfo: CartSkuGiftInfo?
    
    required init() {}
    
    func didFinishMapping() {
        if self.skuCode.isEmpty {
            self.skuCode = self.skuId
        }
        if self.isAdvanceSale  {
            if self.cartAdvanceSaleState != .normal {
                self.stockAmount = 0
            }
        }
        if self.isAssociatedSPU {
            if let skuAssociatedModel = self.goodsAggList?.first(where: {$0.skuCode == self.skuCode}) {
                self.skuProperty = skuAssociatedModel.aggregateName
            }
            self.available = false
            if self.isExpire || self.isSoldOut || self.isAdvanceSale {
                self.available = self.goodsAggAvailable
            }
        }
    }
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.author <-- "authorAdapter"
        mapper <<< self.cartId <-- "id"
        mapper <<< self.currentActivity <-- "currentGoodsActivityDTO"
    }
    
    func assembleConfirmOrderPrimaryGoods(isActivity: Bool, couponActivityInfoCode: String? = nil) -> ConfirmOrderGoodsModel {
        let model = ConfirmOrderGoodsModel()
        if isActivity {
            model.activityInfoCode = self.activityCode
        }
        model.userChooseAmount = self.quantity
        model.quantity = min(self.quantity, self.stockAmount)
        model.skuCode = self.skuId
        model.cartId = self.cartId
        model.imgUrl = self.imgUrl
        model.skuName = self.appShowName
        model.skuType = self.spuType
        model.advanceSale = self.isAdvanceSale.int
        model.greaterStockAmount = self.quantity > self.stockAmount
        if let couponActivityInfoCode = couponActivityInfoCode {
            model.couponActivityInfoCode = couponActivityInfoCode
        }
        var addCartComboModels = [CartAddComboDetailModel]()
        self.comboDetail.forEach {
            let addCartComboModel = CartAddComboDetailModel()
            /// 商品组合编码
            addCartComboModel.comboCode = $0.comboCode
            /// 商品组合名称
            addCartComboModel.comboName = $0.comboName
            /// 组件编码
            addCartComboModel.comboGroupCode = $0.comboGroupCode
            /// 组件名称
            addCartComboModel.comboGroupName = $0.comboGroupName
            /// 组件可选数量
            addCartComboModel.optionalNum = $0.optionalNum
            /// 商品sku编码
            addCartComboModel.skuCode = $0.skuCode
            /// 商品spu编码
            addCartComboModel.spuCode =  $0.spuCode
        
            addCartComboModels.append(addCartComboModel)
        }
        model.comboDetail = addCartComboModels
        return model
    }
    
    func assembleConfirmOrderActivityGoods() -> ConfirmOrderGoodsModel {
        let model = ConfirmOrderGoodsModel()
        model.activityInfoCode = self.activityCode
        model.userChooseAmount = self.recommendAmount
        model.quantity = min(self.recommendAmount, self.stockAmount)
        model.skuCode = self.skuCode
        model.cartId = self.cartId
        model.skuName = self.appShowName
        model.imgUrl = self.imgUrl
        model.skuType = self.spuType
        model.advanceSale = self.isAdvanceSale.int
        model.giftTypeEnum = self.giftTypeEnum
        model.greaterStockAmount = self.recommendAmount > self.stockAmount
        if self.currentActivity?.activityCategory == .REACH_GIFT ||
            self.currentActivity?.activityCategory == .EACH_REACH_GIFT {
            model.redeemPrice = "0.00"
        } else {
            model.redeemPrice = self.redeemPrice
        }
        model.standardPrice = self.standardPrice
        return model
    }
    
    func getCombineHeight() -> CGFloat {

        return CartSku.getCombineHeight(array: comboDetail)
        
    }
    
    static func getCombineHeight(array: [CartSku]) -> CGFloat {
        var cHeight:CGFloat = 0
        for item in array {
            cHeight += PrimaryGoodsCell.getCellHeight(item.spuType, item.giftInfo != nil)
        }
        return cHeight
    }

}

class CartCalculatorModel: HandyJSON {
    /// 优惠后金额
    var afterDiscountPrice = "0"
    /// 优惠金额
//    var discountPrice = "0"
    /// 商品总价额
    var totalPrice = "0"
    /// 商品总价额
    var totalDiscountPrice = "0"
    /// 优惠券
//    var couponDiscountPrice = "0"
    
    var discountDetails = [GoodsDiscountItem]()
    var activityInfoCheckResponses = [GoodsCheckModel]() // 营销活动验证,不为空表示有参与次数不足的活动
    required init() {}
}

class GoodsDiscountItem: HandyJSON {
    var discountAmount = "0"
    var discountItem = ""
    required init() {}
}

class MostDiscountActivityModel: HandyJSON {
    var hasBastActivity = false //是否有更优解
    var bastInfo = [MostDiscountInfoModel]()//更优解 商品与活动对应
    var baseConditionDiscount: Double = 0.0 //最优解活动折扣 , 可能为null
    var bastCouponCodes = [String]() //最优券
    var couponHadGet = 1 // 1-已领取 2-未领取/部分未领取 3-无最优
    
    required init() {}
}

class MostDiscountInfoModel: HandyJSON {
    var activityCode = "" // 活动code
    var sku = "" // skucode
    
    required init() {}
}

/// 购物车营销活动小计
class CartActivityDetailSubtotal: HandyJSON {
    required init() {}
    /// 活动参加状态,可用值:SELECTED,USABLE,SELECTABLE
    var activityJoinStatus: CartPromotionStatus = CartPromotionStatus.unknown
    /// 优惠后金额
    var afterDiscountPrice = 0.0
    /// 当前活动组下购物车选中数量
    var choseAmount = 0
    /// 已优惠金额
    var discountPrice = 0.0
    /// 已领件数
    var giftDiscount = 0
    /// 享受优惠还差的数量
    var insufficientAmount: Int32 = 0
    /// 享受优惠还差的金额
    var insufficientPrice = 0.0
    /// 赠品状态 0领取赠品 1更换赠品
    var giftStatus: Int = 0
    /// 不足类型 1差钱 2差件数 3差种类
    var deficiencyType: Int = 1
    /// 享受优惠还差的品种数
    var insufficientCategory: Int = 0
   
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.choseAmount <-- "currentActivityGroupGoodsChoseAmount"
        mapper <<< self.giftDiscount <-- "discountAmount"
    }
}
