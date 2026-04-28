//
//  WinWillTagModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import UIKit


class WinWillTagModel: HandyJSON, Equatable {
    static func == (lhs: WinWillTagModel, rhs: WinWillTagModel) -> Bool {
        return lhs.tagCode == rhs.tagCode
    }
    ///编号
    var tagCode: String = ""
    ///名称
    var tagName: String = ""

    var goods: [GoodsResultModel]?
    var isUIRefresh: BehaviorRelay =   BehaviorRelay<Bool>(value: false)
    required init() {

    }
}
