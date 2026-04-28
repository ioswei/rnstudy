//
//  CardDetailListModel.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

class CardDetailListModel: HandyJSON {
    required init() {}
    ///金额
    var amount = 0.0
    ///余额
    var balance = 0.0
    ///凭证编码
    var certificateCode = ""
    ///创建时间
    var createTime = ""
    ///流水方向
    var flowDirection = CardFlowDirectionType.FLOW_IN
    ///标题名称
    var titleName = ""
    ///交易流水编码
    var tradeFlowCode = ""
    
    ///创建时间 (调账： 充值调整增加 充值调整减少 消费调整增加 消费调整减少
    var externalReasonStr = ""
    var jobOperationType = OperationType.RECHARGE
}

enum CardFlowDirectionType: String, HandyJSONEnum {
    ///
    case FLOW_IN
    ///
    case FLOW_OUT
}

enum OperationType: String, HandyJSONEnum {
    ///
    case RECHARGE
    ///
    case CANCEL_RECHARGE
    case CANCEL_BACK_RECHARGE
    case CONSUME
    case CANCEL_CONSUME
    case CONSUMER_REFUND
    case RETURN_CARD_BALANCE
    case RECHARGE_ADJUSTMENT_INCREASED
    case RECHARGE_ADJUSTMENT_REDUCED
    case CONSUME_ADJUSTMENT_INCREASED
    case CONSUME_ADJUSTMENT_REDUCED
    case DUPLICATE_CARD_BALANCE_IN
    
    var dispalyName: String {
        
        switch self {
        case .RECHARGE:
            return "充值"
        case .CANCEL_RECHARGE:
            return "取消充值"
        case .CANCEL_BACK_RECHARGE:
            return "取消充值撤单"
        case .CONSUME:
            return "消费"
        case .CANCEL_CONSUME:
            return "取消消费|全部退款"
        case .CONSUMER_REFUND:
            return "消费退款|部分退款"
        case .RETURN_CARD_BALANCE:
            return "退卡余额"
        case .RECHARGE_ADJUSTMENT_INCREASED:
            return "充值调整增加"
        case .RECHARGE_ADJUSTMENT_REDUCED:
            return "充值调整减少"
        case .CONSUME_ADJUSTMENT_INCREASED:
            return "消费调整增加"
        case .CONSUME_ADJUSTMENT_REDUCED:
            return "消费调整减少"
        case .DUPLICATE_CARD_BALANCE_IN:
            return "重复卡余额转入"
        }
    }
}

class CardAmountModel: HandyJSON {
    required init() {}
    var giftCardTotalAmount = ""
    var prepaidTotalBalance = ""
    var totalBalance = ""
}


