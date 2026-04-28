//
//  CalendarLightModel.swift
//  SISYPHE
//
//  Created by awl on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class CalendarLightModel: HandyJSON {

/// 签到周期记录 array
    var checkCycleJson:[CheckCycleJsonModel] = [CheckCycleJsonModel]()
/// 签到周期记录-断签历史-端上判断如果这个字段有值，就触发3秒刷新新任务特效，首先展示checkCycleJsonSignOff的周期任务，然后3秒后展示checkCycleJson的周期任务 array
    var checkCycleJsonSignOff:[CheckCycleJsonModel] = [CheckCycleJsonModel]()
/// 签到周期状态（1：待完成  2:已成功 3：未成功） integer(int32)
    var checkCycleState:Int = 0
/// 连续点亮龙字n天 integer(int32)
    var day:Int = 0
/// 连续点亮活动id integer(int64)
    var id:String = ""
/// 生效结束时间 string(date-time)
    var takeEffectEndTime:String = ""
/// 生效开始时间 string(date-time)
    var takeEffectStartTime:String = ""
    /// 是否需要弹框提示奖励(1:是 0:否)
    var isNeedAlert = 0
    
    /// 后端弹窗积分值(该字段有值并且isNeedAlert为1则优先显示积分弹框提示样式)
    var popUpDisplayValue = ""
    
    //=============本地状态
    // 未成功是否点击了关闭按钮
    var unSucessClose = false

    required init() {}

}

class CheckCycleJsonModel: HandyJSON {

/// 周期内需点亮日期 string(date-time)
    var dateToBeIlluminated:String = ""
/// 签到周期id，从1开始，如果是配置的7天，则签到周期记录有7条，id从1到7 integer(int64)
    var id:String = ""
/// 点亮状态：1: 待点亮，2: 已点亮，3：未点亮 integer(int32)
    var isLitUp:Int = 0
/// 奖励是否已领取 1：已领取 2：未领取 integer(int32)
    var isRewardReceived:Int = 2
/// 是否为特殊节点（神秘大礼），1：是，0：不是 integer(int32)
    var isSpecialNodes:Int = 0
    ///积分数量
    var integral:String = ""
    
    ///未领取图片url
    var unclaimedImgUrl:String = ""
    ///已领取图片url
    var receivedImgUrl:String = ""
    ///未点亮图片url
    var notIlluminatedImgUrl:String = ""
    /// 神秘大礼文案
    var specialNodesText: String = ""

    required init() {}

}

class CalendarTotalModel: HandyJSON {

/// 累计点亮信息 array
    var accumulatedIlluminationInfoList:[CalendarTotalNoteModel] = [CalendarTotalNoteModel]()
/// 累计点亮活动id integer(int64)
    var id:String = ""
/// 累计点亮多少龙字 integer(int32)
    var number:Int = 0

    required init() {}

}

class CalendarTotalNoteModel: HandyJSON {

/// 当前累计点亮节点-完成需要的累计点亮龙字次数 integer(int32)
    var accumulatedLightingTimes:Int = 0
/// 自定义节点图片url string
    var customNodeImageUrl:String = ""
/// 当前累计点亮活动-id从1开始 integer(int64)
    var id:String = ""
/// 领取状态：0：无法领取，未达到龙字次数 1：待领取，已达到龙字次数 2：已领取 integer(int32)
    var isReceive:Int = 0
    
    ///未领取图片url
    var unclaimedImgUrl = ""
    ///已领取图片url
    var receivedImgUrl = ""
    
    //=========================本地字段
    //是否最后一个
    var isLast = false
    var isFirst = false 
    //第一个isReceive == 0 的前一个
    var prevNoReceive = false

    required init() {}

}



