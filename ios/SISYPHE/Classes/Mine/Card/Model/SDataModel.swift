//
//  SDataModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/10/25.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

class SDataModel: HandyJSON, Equatable {
    static func == (lhs: SDataModel, rhs: SDataModel) -> Bool {
        return lhs.functionTypeCode == rhs.functionTypeCode
    }
    
    var floatingSetting = ""/// 飘红设置内容
    var functionTypeCode = ""/// 功能类型编码(10:我的卷包)
    var functionTypeName = ""/// 功能类型名称
    required init() {}
    
}

enum SCardRedType: Int, HandyJSONEnum {
    case family = 1
    case receive = 2
    case firstAdd = 3
}

class SCardDataModel: HandyJSON {
    /// 飘红文案 string
    var text:String =  ""
    /// 用户飘红类型 1 亲情卡 2 待领取 integer 3 第一次添加
    var type:SCardRedType = .family
    required init() {}
}
