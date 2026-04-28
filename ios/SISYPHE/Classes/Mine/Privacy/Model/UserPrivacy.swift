//
//  UserPrivacy.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

class UserPrivacy: HandyJSON {
    
    public enum SettingType: Int, HandyJSONEnum {
        case privacy = 1
        case recommend = 4
    }
    
    var able = true
    var name = ""
    var optionType = ""
    var privacyId = 0
    var type = SettingType.privacy
    var description = ""
    
    required init() {}
}
