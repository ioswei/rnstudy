//
//  StoreToolBarView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 店铺类型
enum StoreToolBarStyle: String, Codable {
    /// 常规店铺
    case conventional = "conventional"
    /// 概念店
    case concept = "concept"
    /// 旅行定制店
    case travelCustom = "travelCustom"
    /// 商店商品
    case store = "store"
}
