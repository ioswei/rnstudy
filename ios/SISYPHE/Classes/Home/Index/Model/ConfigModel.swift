//
//  ConfigModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/30.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class ConfigModel: HandyJSON {
    ///当前服务器时间
    var time: String?
    ///ios下载地址
    var appIosUrl: String?
    ///积分说明
    var pointsPolicy: String?
    ///控制是否显示三方按钮 0-隐藏 1-显示
    var thirdLogin: Int = 0
    /// 开启灰色
    var enabledGreyStyle: Bool = false
    ///卡包配置
    var prepaidCardConfig = PrepaidCardConfig()
    /// 跳转到新商详页配置
    var productQueryConfig = ProductQueryConfig()
    ///  AI配置
    var aiConfig = ProductAIConfig()
    var fmtTime: String {
        if let serverTime = time {
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            let data = dateFormatter.date(from: serverTime)
            dateFormatter.dateFormat = "MM月dd日"
            return dateFormatter.string(from: data!)
        }
        return ""
    }

    required init() {

    }
}

struct PrepaidCardConfig: HandyJSON {
    /// 卡包是否开启实名验证
    var enableRealNameAuthn: Bool = true
}

struct ProductQueryConfig: HandyJSON {
    /// 是否打开新版商详
    var enableBookNewProductDetail: Bool = false
}

struct ProductAIConfig: HandyJSON {
    var isBetaUser: Bool = false
}
