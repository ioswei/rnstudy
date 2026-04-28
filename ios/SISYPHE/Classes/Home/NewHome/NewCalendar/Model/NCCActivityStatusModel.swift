//
//  NCCActivityStatusModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

///小精灵 引导信息 区域动画信息
class NCCActivityStatusModel: HandyJSON {
    
    /// 活动结束时间 string(date-time)
    var activityEndDate:String = " "
    /// 活动开始时间 string(date-time)
    var activityStartDate:String = " "
    /// 活动开始时间
    var activityStart: Date? {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        if let date = dateFormatter.date(from: activityStartDate) {
            return date
        } else {
            return nil
        }
    }
    /// 活动开始时间
    var activityEnd: Date? {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        if let date = dateFormatter.date(from: activityEndDate) {
            return date
        } else {
            return nil
        }
    }
    /// 能否申请：true-可以，false-不可以 boolean
    var canApply:Bool = false
    /// 点击触发配置 玩法福利点击详情返回结果 - C端
    var clickConfig:NCClickConfigModel = NCClickConfigModel()
    /// 福利引导配置 玩法引导配置返回结果 - C端
    var guideConfig:NCGuideConfigModel = NCGuideConfigModel()
    
    required init() {}
    
}

class NCClickConfigModel: HandyJSON {
    
    /// 点击前效果：1-呼吸/2-光效划变 integer(int32)
    var clickBeforeEffect:Int = 0
    /// 点击时效果：1-弹跳/2-翻转/3-抖动/4-跳动 integer(int32)
    var clickEffect:Int = 0
    /// 点击出错效果：1-左右抖动出错 integer(int32)
    var clickErrorEffect:Int = 0
    /// 触发区域 integer(int32)
    var triggerArea:Int = 0
    
    required init() {}
    
}

class NCGuideConfigModel: HandyJSON {
    
    /// 动效文件类型：1-gif/2-json integer(int32)
    var effectFileType:Int = 0
    /// 动效文件内容 string
    var effectFileUrl:String = ""
    /// 动效播放延迟-秒 number
    var guideEffectDelay:Int = -2
    /// 动效循环次数 integer(int32)
    var guideEffectLoopTimes:Int = 0
    /// 动效出现规则：1-当天出现一次/2-用户未领取时，每次进入阅历都出现/3-用户为领取时，每隔x小时出现 integer(int32)
    var guideEffectShowRule:Int = 0
    /// 动效出现规则明细 string
    var guideEffectShowRuleDetail:String = " "
    /// 动效播放起始类型：阅历主页加载完成后 integer(int32)
    var guideEffectStartType:Int = 0
    /// 元素-高 number
    var guideSizeHeight:Double = 0.00
    /// 元素-宽 number
    var guideSizeWide:Double = 0.00
    /// 锚点x-偏移量 number
    var guideSizeXOffset:Double = 0.00
    /// 锚点y-偏移量 number
    var guideSizeYOffset:Double = 0.00
    /// 动效文件名称
    var effectFileName:String = ""
    
    required init() {}
    
}
