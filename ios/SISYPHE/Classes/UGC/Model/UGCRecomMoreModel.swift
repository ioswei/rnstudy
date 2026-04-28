//
//  UGCRecomMoreModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/4/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class UGCRecomMoreModel: HandyJSON {
    
    /// 推荐内容
    var recommendResponse = [ReviewExcerptListModel]()
    /// 是否展示
    var show: Bool = false
    /// 标题
    var title: String = ""
    
    required init() {}
}
