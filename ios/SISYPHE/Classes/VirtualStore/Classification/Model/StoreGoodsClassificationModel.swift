//
//  StoreGoodsClassificationModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit
//旅行专区
class TravelGoodsListData: HandyJSON {

    required init() {}
    //主题数据
    var data: [GoodsResultModel]?
    //旅行主题编码
    var topicCode: String = ""
    //旅行主题名称
    var topicName: String = ""

}
