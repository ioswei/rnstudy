//
//  VirtualStoreNewsModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class VirtualStoreNewsModel: HandyJSON {

    ///到店商品列表
    var goodsList = [GoodsResultModel]()
    ///计算时间
    var arrivalTime: String = ""

    var monthStr = ""
    var dayStr = ""

    func didFinishMapping() {
        let date = arrivalTime.date(withFormat: "yyyy-MM-dd")
        if let date = date {
            monthStr = getChinaMonth(month: date.month)
            dayStr = "\(date.day)"
            if dayStr.count <= 1 {
                dayStr = "0\(dayStr)"
            }
        }

    }

    func getChinaMonth(month: Int) -> String {
        switch month {
            case 1:
                return "一月"
            case 2:
                return "二月"
            case 3:
                return "三月"
            case 4:
                return "四月"
            case 5:
                return "五月"
            case 6:
                return "六月"
            case 7:
                return "七月"
            case 8:
                return "八月"
            case 9:
                return "九月"
            case 10:
                return "十月"
            case 11:
                return "十一月"
            case 12:
                return "十二月"
            default:
                return ""
        }
    }

    required init() {}

}
