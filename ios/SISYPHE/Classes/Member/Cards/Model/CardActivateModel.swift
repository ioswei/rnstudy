//
//  CardActivateModel.swift
//  SISYPHE
//
//  Created by Link on 2022/4/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum CardActivateType: String, HandyJSONEnum {
    case waitActive = "WAIT_ACTIVE"
    case normal = "NORMAL"
    case invalid = "INVALID"
}

class CardActivateModel: HandyJSON {
    var certificateStatusEnum: CardActivateType?
    var valueCardErrorEnum: CardErrorModel?
    required init() {}
}

class CardErrorModel: HandyJSON {
    var code = ""
    var desc = ""
    var errorMsg = ""
    required init() {}
}
