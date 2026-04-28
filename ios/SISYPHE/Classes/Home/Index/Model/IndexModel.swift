//
//  IndexModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/28.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation



///新的卡片展示类型
enum CardIndexDisplayStyle: Int, HandyJSONEnum {
    ///未知
    case unknown = -2
    ///聚焦
    case focus = -1
    ///日期分割
    case date = 0
    ///话题
    case topic = 1
    ///主题
    case subject = 2
    ///重磅
    case blockbuster = 3
    ///趣谈
    case interest = 4
    ///榜单
    case bestSeller = 5
    ///世相
    case society = 6
    ///banner
    case indexBanner = 8888
    ///更多类型
    case findType = 9999
}
