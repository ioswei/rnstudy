//
//  GoodsHistroyModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/16.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class GoodsHistroyModel: HandyJSON {
    var totalNumber = 0
    var timeList = [String]()
    required init() {}
}

class GoodsCalendarGroupModel: HandyJSON {
    var createDay = ""
    var goods: [GoodsResultModel] = []
    required init() {}
}
