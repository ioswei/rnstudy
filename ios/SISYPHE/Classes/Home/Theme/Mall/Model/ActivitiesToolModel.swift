//
//  ActivitiesToolModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/10/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

/// 添加日历事件。数据model
class PhoneCalendarModel: HandyJSON {
    /// 活动
    var id = ""
    /// 日历事件标题
    var title = ""
    /// 开始时间的 unix 时间戳
    var startTime = 0
    /// 是否全天事件，默认 false
    var allDay = false
    /// 事件说明
    var description = ""
    /// 结束时间的 unix 时间戳，默认与开始时间相同
    var endTime = 0
    /// 是否提醒，默认 true
    var alarm = true
    /// 提醒提前量，单位秒，默认 0 表示开始时提醒
    var alarmOffset = 0
    required init() {}
}
