//
//  Goods.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class GoodsTitleCategroy: HandyJSON, Equatable {
    static func == (lhs: GoodsTitleCategroy, rhs: GoodsTitleCategroy) -> Bool {
        return (lhs.code == rhs.code && lhs.name == rhs.name)
    }

    /// 标签Code
    var code = ""

    /// 标签名称
    var name = ""

    ///  标签类型 1结果查询queryAppLabelList 2结果查询listbycategory
    var tagType: GoodsSpecialQueryAppType = .normal

    required init() {}
}
