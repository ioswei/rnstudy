//
//  BlessGreetModel.swift
//  SISYPHE
//
//  Created by awl on 2022/7/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QWidthScreen
import UIKit

class BlessGreetModel: HandyJSON {
    
    var greetings = "" //祝福语
    var id = 0 // 祝福语ID
    var cellHeight: CGFloat = 40
    
    func didFinishMapping() {
        cellHeight = greetings.si.heightForComment(font: .sBold(14), width: QWidthScreen-24-38-14)
    }
    
    required init() {}
}


class BlessRequestModel: HandyJSON {
    
    var greetingId = 0 // 祝福语ID,-1 自己写的, -2 默认没写,默认祝福语
    var isPresent = true // 是否为赠送订单
    var selfGreeting = "" // 自定义祝福语
    
    required init() {}
}
