//
//  CardBindResultModel.swift
//  SISYPHE
//
//  Created by Link on 2022/4/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class CardBindResultModel: HandyJSON {
    ///是否是弱密码，true为弱密码、false=不是弱密码
    var badPassword:Bool = false
    var badPasswordReason = ""
    ///是否绑定卡片失败，true为失败、false成功
    var badValueCard = true
    var badValueCardReason = ""
    ///剩余可检查次数
    var leftVerifyTimes = 0
    ///密码校验是否通过
    var verifyPassed = true
    
    
    /// 修改密码是否成功
    var isModifyPassword = false
    
    required init() {}
}

class ExchangeCodeValidModel: HandyJSON {
    /// false为无效,true为有效
    var isValid = false
    /// 无效:无效原因,成功:提示文案
    var reason = "请输入正确的兑换码"
    
    required init() {}
}

