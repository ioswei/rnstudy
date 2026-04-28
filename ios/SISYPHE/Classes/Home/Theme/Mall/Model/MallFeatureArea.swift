//
//  MallFeatureArea.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
//  特色专区

import Foundation
import protocol HandyJSON.HandyJSON

class MallFeatureArea: HandyJSON {
    /// 封面图链接地址
    var featuresAreaImg = ""
    /// 跳转页面名称
    var skipName = ""
    var linkType: QNewLinkType = .NONE
    /// 跳转值 skip_type=5时为url，其他为id
    var skipValue = ""
    /// 排序序号
    var sort = 0
    /// 跳转子类型
    var subSkipType = 0
    /// 副标题
    var subtitle = ""
    /// 标题
    var title = ""

    required init() {}
}

class ConfigNameModel: HandyJSON {
    var id = ""
    var titleName = ""

    required init() {}
}
