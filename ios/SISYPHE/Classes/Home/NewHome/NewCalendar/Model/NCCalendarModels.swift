//
//  NCCalendarModels.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

/// 明天见下面的百分比数据
class NCCalendarTomorrowModel: HandyJSON {
    ///今天是今年的第几天
    var dayOfYear = ""
    /// 今年已过去的百分比
    var yearPassedPercentage: String = ""
 
    func didFinishMapping() {
       
    }
    required init() {}
}

//校验点击区域-点击时判断该区域是否能够获取福利
class NCCalendarAreaClickModel: HandyJSON {

/// 活动id integer(int64)
    var activityId:String = ""
/// 是否显示宝箱 true-显示/false-不显示 boolean
    var isShow:Bool = false

    required init() {}

}
