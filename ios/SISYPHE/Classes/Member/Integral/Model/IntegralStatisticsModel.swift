//
//  IntegralStatisticsModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation


class IntegralStatisticsModel: HandyJSON {
    
    static var instance = IntegralStatisticsModel()
    
    /// 当前有效积分
    var validAmount = ""
    /// 待生效积分
    var waitAmount = ""
    /// 总积分（当前有效积分+待生效积分)
    var totalAmount = ""
    /// 本月到期积分
    var willDueAmount = ""
    /// 当月最后一天
    var willDueDate = ""
    
    required init() {}
}

extension IntegralStatisticsModel {
    
    private static let kLatestCloseTime = "LatestCloseTime"
    private static let suite = UserDefaults(suiteName: "IntegralStatistics")!
    
    static var latestCloseTime: TimeInterval {
        get {
            return self.suite.double(forKey: kLatestCloseTime + (SiSYPHEAuth.userModel?.userCode ?? ""))
        }
        set {
            self.suite.set(newValue, forKey: kLatestCloseTime + (SiSYPHEAuth.userModel?.userCode ?? ""))
        }
    }
    
    static var closedInToday: Bool {
        if self.latestCloseTime > 0 {
            let calendar = Calendar.current
            let latestDate = Date(timeIntervalSince1970: self.latestCloseTime)
            let latestComponents = calendar.dateComponents([.year, .month, .day], from: latestDate)
            let currentComponents = calendar.dateComponents([.year, .month, .day], from: Date())
            return !(latestComponents.day != currentComponents.day ||
                     latestComponents.month != currentComponents.month ||
                     latestComponents.year != currentComponents.year)
        } else {
            return false
        }
    }
}
