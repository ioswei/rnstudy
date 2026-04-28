//
//  MessageNumberModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class MessageNumberModel: HandyJSON {
    ///消息数量
    var num: Int = 0
    ///消息类型
    var tag = MessageType.none
    required init() {

    }
}

