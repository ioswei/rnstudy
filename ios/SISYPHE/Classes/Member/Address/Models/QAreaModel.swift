//
//  QAreaModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class QAreaModel: HandyJSON, Codable, Equatable {
    /// 子节点
    var child: [QAreaModel]?
    /// 节点编码
    var code = ""
    /// 节点id
    var id = 0
    /// 节点名称
    var name = ""
    /// 父节点code
    var parent = "0"
    /// 本地使用
    var isSelected = false
    
    static func == (lhs: QAreaModel, rhs: QAreaModel) -> Bool {
        return lhs.name == rhs.name
    }
    
    required init() {}
}
