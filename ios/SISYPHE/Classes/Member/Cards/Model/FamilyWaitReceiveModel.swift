//
//  FamilyWaitReceiveModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class FamilyWaitReceiveModel: HandyJSON {

/// 头像 string
    var avatarUrl:String =  ""
/// 过期时间 string
//    var expireTime:Double =  0
    /// 过期时间 string
    var expireTimeCountdown:Double =  0
/// 卡片正面图片 string
    var frontImgAddr:String =  ""
/// 邀请ID. 领卡要用 integer
    var inviteId:Int = 0
/// 昵称 string
    var nickName:String =  ""
/// 用户真实姓名脱敏 string
    var realName:String =  ""
    
    /// 失效时间戳 integer(本地)
    var expirationTime:Double = 0
    var displayName: String = ""
    func didFinishMapping() {
        var nickString = nickName
        if nickName.count > 5 {
            nickString = String(nickName.prefix(5))
            nickString = "\(nickString)..."
        }
        displayName = "\(nickString)（\(realName)）送你的亲情卡"
        let dateTime = NSDate().timeIntervalSince1970
        let stamp = expireTimeCountdown/1000.0
        expirationTime = dateTime+stamp
    }
    
    required init() {}

}
