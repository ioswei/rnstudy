//
//  MallCategroyModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class MallCategroyModel: HandyJSON {
    /// 内容分类Id integer
    var categoryContentId:String = ""
    /// 内容分类名称 string
    var categoryContentName:String =  ""
    
    required init() {}
}
