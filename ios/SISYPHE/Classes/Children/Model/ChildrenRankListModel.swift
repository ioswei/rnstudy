//
//  ChildrenRankListModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/10.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

enum ChildrenRankType: String, SysAnalytics, HandyJSONEnum {
    
    case TOP_100 = "TOP_100"
    case ANNUAL = "ANNUAL"
    case ZERO_THREE = "ZERO_THREE"
    case THREE_SIX = "THREE_SIX"
    case SIX_EIGHT = "SIX_EIGHT"
    case EIGHT_TWELVE = "EIGHT_TWELVE"
}

class ChildrenRankListModel: HandyJSON {
    
    var goodsInfos = [GoodsInfos]()
    
    var title = ""
    
    var rankTypeEnum = ""
    
    required init() {}
}

class GoodsInfos: HandyJSON {
    
    var imgUrl = ""
    
    var name = ""
    
    required init() {}
}
