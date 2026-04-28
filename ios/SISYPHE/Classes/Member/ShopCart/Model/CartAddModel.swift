//
//  CartAddModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

/// 购物车操作类型
enum CartOperationType: String, HandyJSONEnum {
    case REFRESH_SHOPPING_CART_LIST_COMMAND
    case CHANGE_SKU_CODE_COMMAND
    case CHANGE_MARKETING_ACTIVITY_COMMAND
    case ADD_GOODS_COMMAND
    case CHANGE_GOODS_QUANTITY_COMMAND
    case DELETE_GOODS_COMMAND
    case SELECTED_COMMAND
    case CHANGE_GIFT_COMMAND
    var description: String {
        switch self {
        case .REFRESH_SHOPPING_CART_LIST_COMMAND:
            return "获取购物车列表"
        case .CHANGE_SKU_CODE_COMMAND:
            return "变更商品规格"
        case .CHANGE_MARKETING_ACTIVITY_COMMAND:
            return "变更营销活动"
        case .ADD_GOODS_COMMAND:
            return "新增商品（包括凑单）"
        case .CHANGE_GOODS_QUANTITY_COMMAND:
            return "改变商品数量"
        case .DELETE_GOODS_COMMAND:
            return "删除商品"
        case .SELECTED_COMMAND:
            return "选中或者取消选中"
        case .CHANGE_GIFT_COMMAND:
            return "变更赠品"
        }
    }
}

/// 加入购物车商品类型
enum SKUGoodsType: String, HandyJSONEnum {
    case NORMAL_GOODS
    case REDEMPTION_GOODS
    case GIFT_GOODS
    case EXCITATION_GIFT
    case COMBO_GOODS
    var description: String {
        switch self {
        case .NORMAL_GOODS:
            return "正常商品"
        case .REDEMPTION_GOODS:
            return "换购商品"
        case .GIFT_GOODS:
            return "满赠商品"
        case .EXCITATION_GIFT:
            return "赠品激励"
        case .COMBO_GOODS:
            return "商品组合"
        }
    }
}

/// 商品删除状态
enum SKUGoodsStatus: String, HandyJSONEnum {
    case NORMAL
    case DELETED
    var description: String {
        switch self {
        case .NORMAL:
            return "未删除"
        case .DELETED:
            return "已删除"
        }
    }
}


class CartAddGiftListInfoModel: NSObject, HandyJSON {
    var quantity: String?
    var skuCode = ""
    required override init() {}
}

class CartAddGiftModel: NSObject, HandyJSON {
    var activityCode = ""
    var giftProductInfoList: [CartAddGiftListInfoModel] = []
    required override init() {}
}

class CartAddModel: NSObject, HandyJSON {
    required override init() {}
    /// spuCode
    var spuCode: String? = nil
    ///状态:0=取消勾选、1=勾选
    var chooseStatus: String? = nil
    /// 商品数量
    var quantity: String? = nil
    /// skuCode
    var skuCode = ""
    /// 活动编码
    var activityCode: String? = nil
    /// 商品类型
    var skuActivityTypeEnum: SKUGoodsType = .NORMAL_GOODS
    /// 商品删除状态
    var status: SKUGoodsStatus = .NORMAL
    /// 购物车主键id
    var cartId: String? = nil
    /// 换购价
    var redeemPrice: String? = nil
    /// 商品组合
    var comboDetail: [CartAddComboDetailModel]? = nil
    /// 赠品
    var giftInfo: CartAddGiftModel?
    var giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT
    
    init(spuId: String? = nil,
         skuId: String,
         quantity: Int = 0,
         activityCode: String? = nil,
         skuActivityTypeEnum: SKUGoodsType = .NORMAL_GOODS,
         cartId: String? = nil,
         status: SKUGoodsStatus = .NORMAL,
         chooseStatus: String? = nil,
         redeemPrice: String? = nil,
         comboDetail: [CartAddComboDetailModel]? = nil,
         giftTypeEnum: GiftGoodsEnumType = .REAL_GIFT) {
        self.spuCode = spuId
        self.skuCode = skuId
        self.quantity = max(1, quantity).string
        self.activityCode = activityCode
        self.skuActivityTypeEnum = skuActivityTypeEnum
        self.cartId = cartId
        self.status = status
        self.chooseStatus = chooseStatus
        self.redeemPrice = redeemPrice
        self.comboDetail = comboDetail
        self.giftTypeEnum =  giftTypeEnum
    }
    
    func assembleBuyGiftModel() -> ConfirmOrderGoodsModel {
        let buyGiftModel = ConfirmOrderGoodsModel()
        buyGiftModel.activityInfoCode = self.activityCode ?? ""
        buyGiftModel.skuCode = self.skuCode
        buyGiftModel.quantity = self.quantity?.int ?? 1
        buyGiftModel.userChooseAmount = buyGiftModel.quantity
        buyGiftModel.giftTypeEnum = self.giftTypeEnum
        return buyGiftModel
    }
}


/// 购物车执行操作模型
class CartOperationParamModel: HandyJSON {
    required init() {}
    /// 购物车执行操作类型
    var buggyExecuteCommandEnum: CartOperationType = .REFRESH_SHOPPING_CART_LIST_COMMAND {
        didSet {
            self.responseResult = !(self.buggyExecuteCommandEnum == .ADD_GOODS_COMMAND)
            self.showsLoading = !(self.buggyExecuteCommandEnum == .REFRESH_SHOPPING_CART_LIST_COMMAND)
        }
    }
    /// 商品列表
    var goodsList: [CartAddModel]? = nil
    /// 是否返回购物车列表、true=需要、false=不需要
    var responseResult: Bool = true
    /// 活动指示器
    var showsLoading: Bool = true
    /// 活动Code
    var giftActivityCode: String?
}


class CartAddComboDetailModel: NSObject, HandyJSON {
    required override init() {}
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
    /// 商品sku编码
    var skuCode = ""
    /// 商品spu编码
    var spuCode = ""
    var lifeModel: LifeModel?
    var primaryProperty = ""
}
