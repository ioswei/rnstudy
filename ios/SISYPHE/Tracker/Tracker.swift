//
//  Tracker.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/9/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SensorsAnalyticsSDK

enum Tracker {
    static func track(event: String = "GeneralEvent", properties: [AnyHashable: Any]? = nil) {
        SensorsAnalyticsSDK.sharedInstance()?.track(event, withProperties: properties)
    }
    
}
