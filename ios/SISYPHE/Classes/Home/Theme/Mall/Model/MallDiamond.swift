//
//  MallDiamond.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

enum MallKingKongType: String, HandyJSONEnum {
    case CATEGORY
    case CHANNEL
    case FIXED_TYPE
    case NONE
}

class MallDiamond: HandyJSON, Equatable {
    static func == (lhs: MallDiamond, rhs: MallDiamond) -> Bool {
        return lhs.name == rhs.name && lhs.skipPageCode == rhs.skipPageCode
    }
    /// 图片链接地址
    var imgUrl = ""
    /// 名称
    var name = ""
    /// 跳转页面编码
    var skipPageCode = ""
    /// 跳转页面名称
    var skipPageName = ""
    /// 跳转对象类型
    var linkType: MallKingKongType = .NONE
    
    /// 通用跳转类型
    var jumpType: QNewLinkType = .NONE
    
    func didFinishMapping() {
        if linkType != .CATEGORY {
            jumpType = QNewLinkType.init(rawValue: skipPageCode) ?? .NONE
        }
    }
    
    required init() {}
    
}
