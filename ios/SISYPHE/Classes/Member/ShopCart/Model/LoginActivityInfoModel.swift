//
//  LoginActivityInfoModel.swift
//  SISYPHE
//
//  Created by awl on 2022/12/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class LoginActivityInfoModel: HandyJSON {
    
    var betweenActivityTime = true // 是否在活动时间范围内
    var hadGet = false // 用户是否已经领取了活动优惠券
    var userCanGet = false // 用户是否可以领取
    
    var logoImage = "" // 新人券活动图片地址
    var activityText = "" // 新人活动文案（详情页）

    
    required init() {}
}
