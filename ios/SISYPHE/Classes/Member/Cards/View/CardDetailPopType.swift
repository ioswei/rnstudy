//
//  CardDetailPopView.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

enum CardDetailPopType: String {
    case changePwd = "修改密码" // 修改密码
    case forgetPwd = "忘记密码" // 忘记密码
    case unlock = "解除锁定" // 解除锁定
    case loss = "挂失" // 挂失
    case unloss = "解除挂失" // 解除挂失
    case unbound = "解除绑定" // 解除绑定
    case record = "操作记录查询" // 操作记录查询
    case checkNumber = "查看完整卡号"  // 查看完成卡号
    case openFamily = "赠送亲情卡"
    case changeLimit = "修改每日消费限额"
    case reSign = "注销"
    
    var alertTitle: String{
        switch self {
        case .forgetPwd, .changePwd:
            return "设置新密码"
        default:
            return self.rawValue
        }
    }
}
