//
//  NewThemeSubscribeModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/5/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation


class NewThemeSubscribeList: HandyJSON {
    var mySub = [NewThemeSubscribeModel]()
    var myHistory = [NewThemeSubscribeModel]()
    /// 我的订阅总数
    var subCount: Int = 0
    required init() { }
}


/// 我的订阅主题Model / 浏览历史Model
class NewThemeSubscribeModel: HandyJSON {

    /// 商品数量 integer
    var goodsCount: Int = 0

    /// 主题code string
    var topicCode: String = ""

    /// 书封 array
    var topicImage = [String]()

    /// 主题名称 string
    var topicName: String = ""

    /// 主题路径 string
    var topicPath: String = ""

    /// 更新数量 integer
    var updateCount: Int = 0
    
    required init() { }
}
