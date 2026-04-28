//
//  ArticleGoodsModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/4/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class ArticleGoodsModel: HandyJSON, TagPropertyProtocol {//SPUModel

    required init() {}

    var pressName: String = ""  // 出版社

    var spuCode: String = ""  //
    var exts: [LifeSkuModel]?          //skuModel
    var selectSKUModel: LifeSkuModel?  //选中skuModel
    var skuPrimaryProperty = [LifeSkuPrimaryModel]()
    var authorAdapter: [AuthorModel]?

    var pressInfo: PressInfoModel?
    var appImgUrl: String = ""
    // spuType == 1 书类商品。 spuType != 1 非书类商品
    var spuType: Int = 1
    var appShowName: String = ""
    var ifSoldOut: Bool = false  //是否售罄
    var ifExpired: Bool = false  //是否下架
    var advanceSale: Int = 0
    var maxSalePrice: Double = 0.0//最高售价
    var minSalePrice: Double = 0.0//最低售价
    var salePrice: Double = 0.0//售价
    var number: Int = 1
    var stockAmount: Int = 1
    var spuAdvanceSale = 0 //0非预售 1预售
    ///商品开售状态：0.未开售；1.全部SKU开售；2.部分SkU开售"
    var onSaleStatus: Int = 1
    
    /// 默认文字，购买弹窗入口
    var buyViewType: BuyViewType = .article
    
    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
        return ""
    }

    private var _selected: Bool?
    var selected: Bool {
        get {
            return _selected ?? self.defaultChecked
        }
        set {
            _selected = newValue
        }
    }

    var defaultChecked: Bool {
        if ifExpired || (ifSoldOut && buyViewType == .article) || onSaleStatus == 0 ||
            (self.selectSKUModel?.advanceSale == 1 && self.selectSKUModel?.advanceStatus == 0) || self.selectSKUModel?.appChannelOpen == 0 {
            return false
        } else {
            return true
        }
    }
    var skuAttributeDisPlay: Bool {
        if ifExpired || (ifSoldOut && buyViewType == .article) || onSaleStatus == 0 || self.selectSKUModel?.appChannelOpen == 0 {
            return false
        } else {
            return true
        }
    }
    var lifeModel: LifeModel?
    ///商品活动
    var goodsActivityDTOS: [ProductActivityModel]?
    /// 商品打标 - 1.15.0
    var spuSubjectTag: GoodsTagModel = GoodsTagModel()
//    /// 运营标签 - 1.15.0
//    var operationType: GoodsOperationType = .none
//    /// 特色标签 - 1.15.0
//    var featureType: GoodsFeatureType = .none

    func didFinishMapping() {
//        /// 运营标签
//        if spuSubjectTag.hasPopularity {
//            operationType = .hot
//        } else if spuSubjectTag.hasNew {
//            operationType = .new
//        } else {
//            operationType = .none
//        }
//
//        /// 特色标签
//        if spuSubjectTag.hasSisypheMade {
//            featureType = .sisyphe
//        } else if spuSubjectTag.hasExclusiveCultural {
//            featureType = .life
//        } else if spuSubjectTag.hasExclusiveChannel {
//            featureType = .channel
//        } else {
//            featureType = .none
//        }
        exts?.forEach({$0.spuCode = self.spuCode})
        if skuPrimaryProperty.count == 0 {
            selectSKUModel = exts?.first
        }
    }
}
