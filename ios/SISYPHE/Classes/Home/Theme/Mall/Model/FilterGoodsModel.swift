//
//  FilterGoodsModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class FilterGoodsModel: HandyJSON {
    var code = ""
    var label = ""
    var isSelect: Bool = false

    required init() {}
}
