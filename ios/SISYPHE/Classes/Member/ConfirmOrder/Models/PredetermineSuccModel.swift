//
//  PredetermineSuccModel.swift
//  SISYPHE
//
//  Created by blank on 2023/7/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class PredetermineSuccModel: HandyJSON {
    /// 订单商品信息 array
    var goodsList: [GoodsListModel] = [GoodsListModel]()
    /// 订单编号 string
    var orderCode: String = " "
    /// 站点编码 string
    var stationCode: String = " "

    required init() {}
}

class GoodsListModel: HandyJSON {
    /// 商品图片地址 string
    var imgUrl: String = " "
    /// 商品名称 string
    var name: String = " "
    /// 数量 integer(int32)
    var num: Int = 0
    /// 商品定价 number
    var originalPrice: Double = 0.00

    required init() {}
}
