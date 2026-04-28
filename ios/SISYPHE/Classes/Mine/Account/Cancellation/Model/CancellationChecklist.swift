//
//  CancellationChecklist.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/1/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON

struct CancellationChecklist: HandyJSON {
    
    var accountIsSafe = false
    var disputeIsPass = false
    var orderIsClear = false
    var storedValueCardIsClear = false
    
    var passed: Bool {
        return self.accountIsSafe && self.disputeIsPass && self.orderIsClear && self.storedValueCardIsClear
    }
}
