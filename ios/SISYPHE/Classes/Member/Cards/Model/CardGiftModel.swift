//
//  CardGiftModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

class CardGiftModel: HandyJSON {
    
    /// 失效时间戳 integer
    var expirationTimeStamp:Double = 0
    /// 分享链接 string
    var url:String =  ""
    /// 名字
    var name = ""
    var nickName = ""
    /// 失效时间戳 integer(本地)
    var expirationTime:Double = 0
    /// 待领取UI
    var frontImgAddr: String = ""
    
    func didFinishMapping() {
        let dateTime = NSDate().timeIntervalSince1970
        let stamp = expirationTimeStamp/1000.0
        expirationTime = dateTime+stamp
    }
    required init() {}
}

enum CardGiftRecordType: Int, HandyJSONEnum {
    case receive = 1
    case noReceive = 2
    case expired = 3
    case none
    
    func displayText() -> String {
        switch self {
        case .receive:
            return "已领取"
        case .noReceive:
            return "待领取"
        case .expired:
            return "过期未领取"
        case .none:
            return ""
        }
    }
}
class CardGiftRecordModel: HandyJSON {
    
    /// 每日消费限额 integer
    var dailyLimitAmount:Int = 0
    /// 失效时间戳 integer
    var expirationTimeStamp:Double = 0
    /// 过期时间 string
    var expireDateTime =  ""
    /// id integer
    var inviteId:Int = 0
    /// 脱敏后的手机号
    var encryptPhone:String =  ""
    /// 被赠送人手机区号
    var phoneAreaCode:String =  ""
    /// 被赠送人手机号
    var phone:String =  ""
    /// 领取时间 string
    var pickUpDateTime:String =  ""
    /// 领取状态 1 已领取 2 待领取 3 过期未领取 integer
    var status:CardGiftRecordType = .none
    /// 分享链接 string
    var url:String =  ""
    //用户脱敏实名
    var name = ""
    var nickName = ""
    ///关联的亲情卡号
    var certificateCode = ""
    /// 失效时间戳 integer(本地)
    var expirationTime:Double = 0
    var isWriteOff = false
    required init() {}
    
    func didFinishMapping() {
        let dateTime = NSDate().timeIntervalSince1970
        let stamp = expirationTimeStamp/1000.0
        expirationTime = dateTime+stamp
    }
    
}
