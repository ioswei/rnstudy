//
//  AuthShield.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/2/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

enum UserBehavior: String, HandyJSONEnum {
    case comment = "BEHAVIOR_COMMENT"
    case im = "BEHAVIOR_IM"
    case order = "BEHAVIOR_ORDER"
}

class AuthShield {
    static var behaviors = [UserBehavior]()

    class func setBehaviors(_ behaviors: [UserBehavior]) {
        self.behaviors.removeAll()
        self.behaviors.append(contentsOf: behaviors)
    }
}
