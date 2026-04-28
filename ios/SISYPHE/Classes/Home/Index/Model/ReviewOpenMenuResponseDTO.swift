//
//  ReviewOpenMenuResponseDTO.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import HandyJSON
import Foundation
/// 开放入口
enum MenuType: String, HandyJSONEnum {
    case focus
    case books
    case review
    case cultural
    
    var description: String {
        switch self {
        case .focus:
            return "发现"
        case .books:
            return "书单"
        case .review:
            return "广场"
        case .cultural:
            return "文化活动"
        }
    }
}

class ReviewOpenMenuResponseDTO: HandyJSON {
    
    /// 书单
    var books = false
    /// 广场
    var review = false
    /// 文化活动
    var cultural = false

    required init() {

    }
}
