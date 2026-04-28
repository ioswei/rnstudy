//
//  IntegralDynamicModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

class IntegralDynamicModel: HandyJSON {
    /// 积分批次号
    var batchCode = ""
    /// 批次状态 1=获取、2=消耗、3=过期
    var batchState = 0
    /// 积分 根据batchState判断 1=加积分 其他是减积分
    var integral = "0"
    /// 积分明细状态 1=生效、0=待生效
    var integralDetailStatus = 0
    /// 是否存在售后 true=存在、false=不存在
    var isAfterSale = false
    /// 备注
    var remark = ""
    /// 动态时间 根据batchState生成 分别表示、获得时间、消耗时间、过期时间
    var time = ""
    /// 动态标题 如：购买活动积分、兑换消耗积分、4月过期积分
    var title = ""
    /// 交易时间
    var tradingHours = ""
    /**
     事件: BEHAVIOR_EVENT(1, 行为事件), CONSUME_EVENT(2, 消费事件), BEHAVIOR_COMBINATION(3, 行为组合),
     MANUAL_SUPPLEMENT(4, 手动补录), SYSTEM_SUPPLEMENT(5, 系统补录);
     */
    var integralDetailType = IntegralDetailType.BEHAVIOR_EVENT
    
    required init() {}
}

enum IntegralDetailType: String, HandyJSONEnum {
    case BEHAVIOR_EVENT, CONSUME_EVENT, BEHAVIOR_COMBINATION, MANUAL_SUPPLEMENT, SYSTEM_SUPPLEMENT
}
