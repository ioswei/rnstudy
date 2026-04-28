//
//  WinWillLayoutModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

/// 1 门店找书 2 扫码查书 3 店铺动态 4 新书上架 5 本店畅销 6 儿童读物 7 不二文创 8 全部分类 9 热门主题
enum StoreKingKongType: Int, HandyJSONEnum {
    /// 1 门店找书
    case findBook  = 1
    /// 2 扫码查书
    case checkBook  = 2
    /// 3 店铺动态
    case dynamic  = 3
    /// 4 新书上架
    case new  = 4
    /// 5 本店畅销
    case good  = 5
    /// 6 儿童读物
    case childRead  = 6
    /// 7 不二文创
    case life  = 7
    /// 8 全部分类
    case all  = 8
    /// 9 热门主题
    case hot  = 9
}


class WinWillLayoutModel: HandyJSON {
    
    var stationCode = ""
    var operationText = ""
    /// 1.13.0之前用
    var kingKongItems = [WinWillLayoutItemModel]()
    var categoryItems = [WinWillLayoutItemModel]()
    /// 1.13.0之后用
    ///金刚区展示区V2 大图标
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 普通店小图标
    var kingKongItemsCommon = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsWenWen = [WinWillLayoutItemModel]()
    required init() {}
}



/**
 *  金刚区-type：1.新品上架；2.不二生活；3.热门主题
 */
class WinWillLayoutItemModel: HandyJSON {
    
    var title = ""
    var subTitle = ""
    var type = 0
    var refCode = ""
    var stationCode = ""
    var layoutType = 0
    var display = true
    /// 1 门店找书 2 扫码查书 3 店铺动态 4 新书上架 5 本店畅销 6 儿童读物 7 不二文创 8 全部分类 9 热门主题
    var jumpType = StoreKingKongType.findBook
    
    var imageName: String {
        
        if jumpType == StoreKingKongType.findBook {
            return "kingkong_find"
        } else if jumpType == StoreKingKongType.checkBook {
            return "kingkong_check"
        } else if jumpType == StoreKingKongType.dynamic {
            return "kingkong_dynamic"
        } else if jumpType == StoreKingKongType.new {
            return "kingkong_new"
        } else if jumpType == StoreKingKongType.good {
            return "kingkong_good"
        } else if jumpType == StoreKingKongType.childRead {
            return "kingkong_childRead"
        } else if jumpType == StoreKingKongType.life {
            return "kingkong_life"
        } else if jumpType == StoreKingKongType.all {
            return "kingkong_all"
        } else if jumpType == StoreKingKongType.hot {
            return "kingkong_hot"
        } else {
            return "kingkong_hot"
        }
        
    }
    
    func getlayoutItemModel() -> StoreInfoLayoutItemModel {
        let layoutItem = StoreInfoLayoutItemModel()
        layoutItem.title = title
        layoutItem.subTitle = subTitle
        layoutItem.type = type
        layoutItem.refCode = refCode
        layoutItem.stationCode = stationCode
        layoutItem.layoutType = layoutType
        return layoutItem
        
    }
    
    required init() {}
}
