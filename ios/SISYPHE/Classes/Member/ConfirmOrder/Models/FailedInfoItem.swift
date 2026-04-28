//
//  FailedInfoItem.swift
//  SISYPHE
//
//  Created by Link on 2023/4/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class FailedInfoItem: HandyJSON {
    /// 文案
    var copywriting = ""
    /// 高亮文案
    var highlight = ""
    /// 子文案
    var subCopywriting = ""
    /// 取消订单温馨提示
    var quickTips = ""
    /// 默认隐藏加入购物车按钮
    var showRestoreCart: Bool = false
    required init() {}
}
