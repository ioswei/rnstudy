//
//  ChildrenHotThemeModel.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/11/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ChildrenHotThemeModel: HandyJSON {
    var imgUrl = ""
    var linkType: QNewLinkType = .NONE
    /// 活动回顾图片url
    var eventCoverUrl = ""
    /// 运营位名称
    var operationPositionName = ""
    /// 运营位样式
    var operationPositionPatternUrl = ""
    var name = ""
    var skipName = ""
    var skipValue = ""
    var subSkipType = 0 //跳转子类型（1：文创，3：商品）
    var subSkipValue = ""
    required init() {}
}
