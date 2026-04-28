//
//  CardOperationRecordsModel.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
class CardOperationRecordsModel: HandyJSON {
    required init() {}
    ///凭证编码
    var certificateCode = ""
    ///操作类型
    var certificateOperationType = CardCertificateOperationType.SET_PASSWORD
    ///操作时间
    var createTime = ""
    
    var memo = ""
    /// 亲情卡用的字段
    var logContent = ""
}

enum CardCertificateOperationType: String, HandyJSONEnum {
    ///设置密码
    case SET_PASSWORD
    ///暂停激活
    case PAUSE_ACTIVE
    ///取消暂停激活
    case CANCEL_PAUSE_ACTIVE
    ///冻结
    case BLOCK
    ///解冻
    case CANCEL_BLOCK
    ///作废
    case INVALID
    ///创建
    case CREATE
    ///绑卡
    case BUNDLE
    ///解绑
    case UNBUNDLE
    ///激活
    case ACTIVE
    ///清空重置密码
    case RESET_PASSWORD
    ///修改密码
    case CHANGE_PASSWORD
    ///挂失
    case LOSS
    ///解除挂失
    case CANCEL_LOSS
    /// 锁定
    case LOCK
    ///解锁
    case CANCEL_LOCK
    ///换卡转出
    case EXCHANGE_OUT
    ///换卡转入
    case EXCHANGE_IN
    ///发送重置密码短信
    case SEND_SMS_RESET_PASSWORD
    
    /// 修改每日限额
    case MODIFY_SUB_ACCOUNT_LIMIT
    
    var dispalyName: String {
        
        switch self {
        case .SET_PASSWORD:
            return "设置密码"
        case .PAUSE_ACTIVE:
            return "暂停激活"
        case .CANCEL_PAUSE_ACTIVE:
            return "取消暂停激活"
        case .BLOCK:
            return "冻结"
        case .CANCEL_BLOCK:
            return "解冻"
        case .INVALID:
            return "作废"
        case .CREATE:
            return "创建"
        case .BUNDLE:
            return "绑卡"
        case .UNBUNDLE:
            return "解绑"
        case .ACTIVE:
            return "激活"
        case .RESET_PASSWORD:
            return "重置密码"
        case .CHANGE_PASSWORD:
            return "修改密码"
        case .LOSS:
            return "挂失"
        case .CANCEL_LOSS:
            return "解除挂失"
        case .LOCK:
            return "锁定"
        case .CANCEL_LOCK:
            return "解锁"
        case .EXCHANGE_OUT:
            return "换卡转出"
        case .EXCHANGE_IN:
            return "换卡转入"
        case .SEND_SMS_RESET_PASSWORD:
            return "发送重置密码短信"
        case .MODIFY_SUB_ACCOUNT_LIMIT:
            return "修改每日限额"
        }
    }
    
    
}
