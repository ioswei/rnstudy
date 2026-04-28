//
//  CartItemModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class CartItemModel: HandyJSON {

    required init() {}

    /// 商品购物车id
    var id:
    String = ""
    /// 商品数量
    var quantity = 0
    /// 出版信息
    var pressInfo: PressInfoModel?
    /// 作家信息
//    var authorDTO: [AuthorModel]?
    var authorAdapter: [AuthorModel]?
    /// 是否售罄(是否缺货)
    var isSoldOut = false
    /// 商品图片
    var imgUrl = ""
    /// sku名称
    var skuProperty = ""
    /// 商品类型：1.图书；其他：非书
    var spuType = 1
    /// skuId
    var skuId = ""
    /// 价格
    var price = 0.00
    /// 换购价
    var redeemPrice = 0.00
    /// 商品id
    var spuCode = ""
    /// 商品划线价
    var standardPrice = 0.00
    /// 商品名称
    var appShowName = ""
    /// 商品sku名称
//    var skuName = ""
    /// 是否过期(是否下架)
    var isExpire = false
    /// 商品库存量
    var stockAmount = Int.max
    ///是否预售
    var isAdvanceSale = false
    ///是否有可用SKU
    var available = false

    ///出版社
    var pressName: String = ""
    ///作者
//    var authorName: String = ""
    /// 选中状态（0.未选中；1.选中）
    var chooseStatus = 0

    var lifeModel: LifeModel?
    ///商品类型 1正常商品 2换购商品 3满赠商品
    var goodsType: Int = 1
    ///商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    var pressDisplayText: String {
//        if self.pressName.count > 0 {
//            return self.pressName
//        }
        return self.pressInfo?.pressName ?? ""
    }

    var authorDisplayText: String {
//        if self.authorName.count > 0  {
//            return self.authorName
//        }
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
        return ""
    }

    class func generateFrom(lifeModel: LifeModel, sku: LifeSkuModel, quanity: Int) -> CartItemModel {
        let item = CartItemModel()
        item.spuCode = lifeModel.spuCode
        item.appShowName = lifeModel.appShowName ?? ""
        item.spuType = lifeModel.spuType
        item.isSoldOut = sku.soldOut == 1
        item.isExpire = false
        item.skuId = sku.skuCode
        item.skuProperty = sku.primaryProperty
        item.quantity = quanity
        item.imgUrl = sku.imgUrl ?? ""
        item.price = sku.salePrice
        item.standardPrice = sku.standardPrice
        item.stockAmount = sku.stockAmount
        item.isAdvanceSale = sku.advanceSale == 1
        if lifeModel.spuType == 1 || lifeModel.spuType == 4{
            // 书类商品
            item.pressInfo = lifeModel.pressInfo
            item.authorAdapter = lifeModel.authorAdapter
        }
        return item
    }
}
