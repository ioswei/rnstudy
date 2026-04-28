//
//  ReceiveFamilyCardModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ReceiveFamilyCardModel: HandyJSON {
/// 失效时间戳 integer
    var expirationTimeStamp: Double = 0
/// 待领取的亲情卡数量 integer
    var num = 0
    /// 失效时间戳 integer(本地)
    var expirationTime:Double = 0
    required init() {}
    
    func didFinishMapping() {
        let dateTime = NSDate().timeIntervalSince1970
        let stamp = expirationTimeStamp/1000.0
        expirationTime = dateTime+stamp
    }

}
