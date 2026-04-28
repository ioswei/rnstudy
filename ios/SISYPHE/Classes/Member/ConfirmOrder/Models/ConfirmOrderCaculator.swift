//
//  ConfirmOrderCaculator.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QWidthScreen
import Foundation
import UIKit


enum ConfirmOrderPriceType:String  {
    
    case discountDetails = "优惠明细"
    case totalAmount = "商品总价"
    case tradeFreightAmount = "运费原价"
    case tradeFreightDiscountAmount = "运费优惠"
    case productDiscountAmount = "活动优惠"
    case couponUse = "优惠券"
    case group = "组合优惠"
    case tradeAmount = "合计："

    var titleFont:UIFont {
        get {
            return (self == .tradeAmount || self == .totalAmount || self == .tradeFreightAmount) ? UIFont.xRegular(14) : UIFont.xRegular(13)
        }
    }
    
    var titleColor:UIColor {
        get {
            return (self == .tradeAmount || self == .totalAmount || self == .tradeFreightAmount) ? .black : UIColor.adapterColor("#1A1F1C")
        }
    }
    
    //问号
    var isShowIcon: Bool {
        get {
            return false
        }
    }
    
    //渐变层
    var isShowGradualView:Bool {
        get {
            return (self == .productDiscountAmount || self == .couponUse || self == .group || self == .tradeFreightDiscountAmount) ? true : false
        }
    }
    //右箭头
    var isShowArrow:Bool {
        get {
            return (self == .productDiscountAmount || self == .couponUse || self == .group || self == .tradeFreightDiscountAmount) ? true : false
        }
    }
    //左边的红色标注文字
    var isShowReceiveButton:Bool {
        get {
            return self == .couponUse ? true : false
        }
    }
    //是否几张优惠券
    var isShowCouponsLabel:Bool {
        get {
            return false
        }
    }
    var isShowCouponsPriceLabel:Bool {
        get {
            return false
        }
    }
    //左边图标
    var typeImageView:UIImage? {
        get {
            if self == .group {
                return R.image.confirm_order_group()
            } else if self == .couponUse {
                return R.image.confirm_order_coupon_use()
            } else if self == .productDiscountAmount {
                return R.image.confirm_order_productDiscoun()
            } else if self == .tradeFreightDiscountAmount {
                return R.image.confirm_order_freight()
            }
            return nil
        }
    }
    
    var isShowTypeImageView:Bool {
        get {
            return self == .couponUse || self == .productDiscountAmount || self == .group || self == .tradeFreightDiscountAmount ? true : false
        }
    }
}

class ConfirmOrderPriceModel {
    var type = ConfirmOrderPriceType.totalAmount
    //是否显示积分
    var isShowIntegral:Bool = false
    init(type: ConfirmOrderPriceType) {
        self.type = type
    }
}

enum ConfirmOrderSectionType:String  {
    case address = "地址"
    case goods = "商品"
    case gifts = "赠品"
    case redemption = "顺手买"
    case invoice = "发票"
    case remark = "备注"
    case price = "价格"
    case modeOfPayment = "支付方式"
}

enum ConfirmOrderGoodsType: String, HandyJSONEnum {
    case SKU,COMBO
}

class ConfirmOrderPurchasingGoodsModel: HandyJSON {
    /// 购买数量超限商品列表
    var quantityOutOfLimitList = [ConfirmOrderPurchasingGoodsListModel]()
    /// 库存超限商品列表
    var stockOutOfLimitList = [ConfirmOrderPurchasingGoodsListModel]()
    required init() {}
}

class ConfirmOrderPurchasingGoodsListModel: HandyJSON {
    var amount = 1
    var skuCode = ""
    var appShowName = ""
    var spuName = ""
    var imgUrl = ""
    var spuCode = ""
    var spuType = 1
    var presaleId: String?//purchase-inspect接口用
    var baseGoods = true // true - 主商品 false - 赠品
    var aggregateName = ""
    var advanceSale: Int = 0
    required init() {}
}

class ConfirmOrderPurchasingComboListModel: HandyJSON {
    var amount = 1
    var comboCode = ""
    required init() {}
}

class ConfirmOrderGiftGoodsModel: HandyJSON {
    var activityCode = ""
    var giftProductList: [ConfirmOrderGoodsModel] = []
    required init() {}
}

class ConfirmOrderGoodsModel: HandyJSON {
    
    var cartId = ""
    /// 适用于条件活动 - 活动编码
    var activityInfoCode = ""
    var quantity = 0
    var skuCode = ""
    var redeemPrice = "0"
    var skuName = ""
    var standardPrice = "0"
    var imgUrl = ""
    var greaterStockAmount = false
    var skuType = 1
    var lifeModel: LifeModel?
    var advanceSale: Int = 0
    /// 优惠券活动编码
    var couponActivityInfoCode: String?
    /// 优惠券实例编码
    var couponActivityInstanceCode: String?
    var userChooseAmount = 0
    var presaleId: String?//purchase-inspect接口用
    var goodsTypeEnum: ConfirmOrderGoodsType = .SKU
    var giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT
    var isComboGoods: Bool = false
    var comboName: String?
    var comboPrice: String?
    var spuCode = ""
    var comboDetail: [CartAddComboDetailModel]? {
        didSet {
            self.isComboGoods = self.comboDetail?.count ?? 0 > 0
            self.goodsTypeEnum = self.isComboGoods == true ? .COMBO : .SKU
        }
    }
    /// 单品满赠/每满赠的赠品信息
    var singleReachGiftProductInfo: ConfirmOrderGiftGoodsModel?
    
    required init() {}
    
    func didFinishMapping() {
        self.isComboGoods = self.comboDetail?.count ?? 0 > 0
    }
    
    func conversionPurchasingGoodsListModel(baseGoods: Bool = true) -> ConfirmOrderPurchasingGoodsListModel {
        let purchasingGoods = ConfirmOrderPurchasingGoodsListModel()
        purchasingGoods.skuCode = self.skuCode
        purchasingGoods.amount = self.userChooseAmount
        purchasingGoods.presaleId = self.presaleId
        purchasingGoods.baseGoods = baseGoods
        purchasingGoods.spuName = self.skuName
        return purchasingGoods
    }
    
    func conversionPurchasingComboListModel() -> ConfirmOrderPurchasingComboListModel {
        let purchasingGoods = ConfirmOrderPurchasingComboListModel()
        purchasingGoods.amount = self.userChooseAmount
        purchasingGoods.comboCode = self.skuCode
        return purchasingGoods
    }
    
    func mapping(mapper: HelpingMapper) {
        mapper >>> self.lifeModel
    }
}

class ConfirmOrderInput: HandyJSON {

    var orderInvoiceApplyDTO: InvoiceModel?
    /// 收货人信息
    var orderConsigneeInfo: OrderConfirmAdressModel?
    /// 订单商品明细
    var orderGoodsDetailList: [ConfirmOrderGoodsModel]?
    /// 满赠商品List
    var giftGoodsList: [ConfirmOrderGoodsModel]?
    /// 换购商品List
    var redeemGoodsList: [ConfirmOrderGoodsModel]?
    var skusList: [String] = [String]()
    var advanceId: String?//下单用
    var giveOrderDTO: BlessRequestModel? //赠送好友
    /// 营销换购 选择商品
    var replacementChoiceGood: [ReplacementChoiceGoodModel]?
    /// 阅读计划唯一编码 少儿计划
    var readingPlanCode = ""
    /// 优惠券 兑换券使用
    var coupon: ProductActivityModel?
    required init() {}
}

class ConfirmOrderCalculateResult: HandyJSON {
    /// 优惠券
    var couponDetail = [ProductCouponActivityModel]()
    /// 用户确认点击的后优惠券
    var userCoupons = [ProductCouponActivityModel]()
    /// 优惠券优惠金额
    var couponDiscountAmount = "0"
    /// 是否使用优惠券
    var couponUse = false
    /// 优惠明细
    var discountGoodsDetailList = [ConfirmOrderDiscountItem]()
    /// 商品组合明细
    var comboDiscountInfos = [ConfirmOrderDiscountItem]()
    /// 运费优惠明细
    var freightDiscountDetailList = [ConfirmOrderDiscountItem]()
//    /// 免邮金额
//    var freeFreightThreshold = "0"
    /// 运费
    var freightAmount = "0"
    /// 运费优惠金额
    var freightDiscountAmount = "0"
    /// 满赠商品List
    var giftGoodsList = [ConfirmOrderGoodsModel]()
    /// 积分-没有生成订单号-为预计积分
    var integral = 0.0
    /// 正常商品List
    var normalGoodsList = [ConfirmOrderGoodsModel]()
    /// 商品优惠金额
    var productDiscountAmount = "0"
    /// 换购商品List
    var redeemGoodsList = [ConfirmOrderGoodsModel]()
    /// 单品满赠/每满赠的赠品信息 本地使用
    var singleReachGiftProductList = [ConfirmOrderGoodsModel]()
    /// 换购商品List 1.10.0版本
    var replacementGoods: [ReplacementGoodsModel]?
    /// 换购数量变更提示(如果数量超过库存时会有值，前端用来判断是否需要弹出提示,其他不影响)
    var replaceMessage = ""
    /// 订单总金额
    var totalAmount = "0"
    /// 应付金额
    var tradeAmount = "0"
    /// 应付运费
    var tradeFreightAmount = "0"
    /// 活动是否失效 true=选择了活动，但是现在失效了、 false=无活动
    var activityIsInvalid = false
    /// 是否为最优优惠券选择，如果没有适用优惠券，当前字段为null
    var bastCoupon = false
    /// 套餐优惠总金额
    var comboTotalDiscountAmount = "0"
    /// 优惠总金额：条件活动优惠+券优惠+套餐优惠
    var totalDiscountAmount = "0"
    /// 活动优惠总金额
    var activityTotalDiscountAmount = "0"
    
    //商品数量不包含赠品  用于界面显示
    var totalCount:Int {
        get {
            var totalCount = 0
            self.normalGoodsList.forEach { goods in
                if goods.isComboGoods {
                    goods.comboDetail?.forEach({ comboGoods in
                        totalCount += (comboGoods.optionalNum.int ?? 1) * goods.quantity
                    })
                } else {
                    totalCount += goods.quantity
                }
            }
            self.redeemGoodsList.forEach({ totalCount += $0.quantity })
            self.giftGoodsList.forEach({ totalCount += $0.quantity })
            self.replacementGoods?.forEach({ totalCount += $0.quantity })
            return totalCount
        }
    }
    
    //商品数量包含单商品赠品  用于界面显示
    var totalCountContainSingleReachGift:Int {
        get {
            var totalCount = totalCount
            self.singleReachGiftProductList.forEach({ totalCount += $0.quantity })
            return totalCount
        }
    }

    func didFinishMapping() {
        self.comboDiscountInfos.forEach {
            $0.isComboGoods = true
            $0.didFinishMapping()
        }
        
        normalGoodsList.forEach { model in
            if let singleReachGiftProductInfo = model.singleReachGiftProductInfo {
                singleReachGiftProductList.append(contentsOf: singleReachGiftProductInfo.giftProductList)
            }
        }
//        if self.comboDiscountInfos.count > 0 {
//            self.discountGoodsDetailList.append(contentsOf: self.comboDiscountInfos)
//        }

    }
    required init() {}
}

class ConfirmOrderDiscountItem: HandyJSON {
    /// 条件活动优惠明细
    var activityCode = ""
    var activityName = ""
    var discountPrice = "0"
    var rowHight: CGFloat = 36.0
    var rowAmountWidth: CGFloat = 60.0
    /// 商品组合优惠明细
    var comboCode = ""
    var comboName = ""
    var totalDiscountAmount = "0"
    var isComboGoods: Bool = false
    func didFinishMapping() {
        if self.isComboGoods {
            self.activityCode = self.comboCode
            self.activityName = self.comboName
            self.discountPrice = self.totalDiscountAmount
        }
        let amount = "- ¥ " + (self.discountPrice.double() ?? 0).priceString
        let amountLabelWidth = amount.si.size(for:  UIFont.xMedium(12), size: CGSize.init(width: 120, height: 30)).width
        self.rowAmountWidth = amountLabelWidth

        let activityNameLableHeight = self.activityName.si.heightForComment(font: UIFont.xRegular(14), width: QWidthScreen-amountLabelWidth-32-16)
        self.rowHight = max(activityNameLableHeight + 16, 36)
    }
    required init() {}
}


class ReplacementGoodsModel: HandyJSON {
    /// 活动编码
    var activityCode = ""
    /// 是否可以继续添加
    var addCommand: Bool = true
    /// 差价
    var difference = 0.00
    /// 优惠后的价格
    var discount = 0.00
    /// 背景图片url
    var imgUrl = ""
    /// 价格
    var price = 0.00
    /// 已选数量
    var quantity: Int = 0
    /// sku编码
    var skuCode = ""
    /// sku名称
    var skuName = ""
    /// 库存数量
    var stock: Int = 0
    /// spuCode编码
    var spuCode = ""
    var spuType: Int = 0
    
    required init() {}
}

class ReplacementChoiceGoodModel: HandyJSON {
    /// 活动编码
    var activityCode = ""
    /// 已选数量
    var quantity: Int = 0
    /// sku编码
    var skuCode = ""
    required init() {}
}

