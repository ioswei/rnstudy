//
//  MyAfterRefundtypeModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit
///  售后取消原因选择类别
class MyAfterRefundtypeModel: HandyJSON {
    var code: String = ""            //
    var content: String = ""       //
    /// 0表示不可编辑(0 不需要编辑 1 需要编辑)
    var editStatus: Int = 0
    /// 用户输入内容
    var customContent: String?
    required init() {}

    func mapping(mapper: HelpingMapper) {
        mapper <<<
        self.code <-- "id"
    }
}

