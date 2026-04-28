//
//  BlockbusterDateModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class BlockbusterDateModel: HandyJSON, Equatable {
    static func == (lhs: BlockbusterDateModel, rhs: BlockbusterDateModel) -> Bool {
        return lhs.releaseDate == rhs.releaseDate && lhs.highlight == rhs.highlight
    }
    
    var goods:[BlockbusterModel] = [BlockbusterModel]()
    var highlight = false /// 当前日期是否高亮
    var releaseDate = ""/// 发售日期
    var releaseTag = ""/// 发售标签
    var showDate = ""/// 展示日期
    required init() {}
}
