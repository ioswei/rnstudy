//
//  TimeUnit.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/28.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.DebugLogTool


import UIKit

class TimeUnit: NSObject {
    static let sharedInstance = TimeUnit()
    let configModelVariable = BehaviorRelay<ConfigModel>(value: ConfigModel())
    /// 和服务器时间差,用于服务器时间同步
    var serverTimeInterval: TimeInterval = 0
    /// 是否显示全屏灰色样式
    var enabledGreyStyle: Bool = false
    /// 和服务器时间对比后的当前时间戳
    var nowTimeInterval = NSDate().timeIntervalSince1970
    var time: String? = ""
    var fmtTime: String {
        if let serverTime = time {
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            if let data = dateFormatter.date(from: serverTime) {
                return dateFormatter.string(from: data)
            }
        }
        return ""
    }
    /// 从服务器请求最新的时间
    func resetServerTime() {
        // 从服务器请求最新的时间
        QNetworking.request(IndexApi.config.mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: ConfigModel.self) {
                    // 请求成功
                    self.time = tempModel.time
                    if let point = tempModel.pointsPolicy {
                        QData.cache.set(string: point, forKey: QKeys.points.rawValue)
                    }
                    if let url = tempModel.appIosUrl {
                        QData.cache.set(string: url, forKey: QKeys.downurl.rawValue)
                    }
                    QData.cache.set(value: Int32(tempModel.thirdLogin), forKey: QKeys.thirdShow.rawValue)
                    self.enabledGreyStyle = tempModel.enabledGreyStyle
                    self.configModelVariable.accept(tempModel)
                    return
                }
            }
            self.enabledGreyStyle = false
            self.configModelVariable.accept(ConfigModel())
        }
    }
    /// 时间差值计算方法
    /// - Parameter time:
    /// - Returns: 时间差
    func lefTimeInterval(time: TimeInterval) -> TimeInterval {
       let leftTime = time - NSDate().timeIntervalSince1970
        DebugLogTool.sprint("时间差： \(leftTime)")
        return leftTime
    }
}
