//
//  SIYiBaoModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/5/14.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class SIYiBaoModel: HandyJSON {
    /// 小程序id
    var miniProgramOrgId = ""
    /// 小程序路径
    var prePayTn = ""
    required init() {}
}
