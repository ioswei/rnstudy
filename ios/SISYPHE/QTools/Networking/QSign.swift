//
//  QSign.swift
//  SISYPHE
//
//  Created by Link on 2022/1/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

private let kSignAppId = "sisyphe-app"

private var kSignAppSecret: String {
    let environment = QHostConfig.enviroment
    if environment == 0 {
        #if DEBUG
            return "sisyphe-app"
        #else
            return "9236577dc628e9a7acfc31885face5cf"
        #endif
    } else {
        switch environment {
        case 1, 2, 3:
            return "sisyphe-app"
        default:
            return "9236577dc628e9a7acfc31885face5cf"
        }
    }
}

/// 服务器获取时间接口
private let kGetTimeUrlString = "app-application-common-api-v2/anonymous/common/sys/get-system-time"

class QSign {
    static let shared = QSign()
    private init() {}

    /// 时间戳偏移量（服务器时间-系统时间）
    var offsetTimestamp: Double = 0

    /// 随机字符串
    var nonce = ""

    var timestamp = ""

    /// 是否加载成功服务器时间
    var isSuccessLoadTime = false

    /// 用于计算性能记录
    var preSystemTime: Double = 0

    /// 签名
    func signWithParmar(paramsString: String) -> String {
        let serverTimestamp = getSystemTimestamp() + offsetTimestamp
        nonce = serverTimestamp.string
        let date = Date(timeIntervalSince1970: serverTimestamp * 0.001)
        let dateFormatte = DateFormatter()
        dateFormatte.timeZone = TimeZone(abbreviation: "GMT+8")
        dateFormatte.dateFormat = "yyyy-MM-dd HH:mm:ss"
        dateFormatte.locale = Locale(identifier: "zh_Hans_CN")
        dateFormatte.calendar = Calendar(identifier: .iso8601)
        timestamp = dateFormatte.string(from: date)

        let signString = kSignAppId + timestamp + nonce + paramsString + kSignAppSecret
        return signString.sha256.uppercased()
    } 

    /// 获取服务器时间
    func getServerTimestamp() {
        guard let url = URL(string: QHostConfig.mainDomain + kGetTimeUrlString) else { return }

        var urlRequest = URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 5)

        #if DEBUG
            urlRequest.setValue(QTools.shared.preProdTrafficId, forHTTPHeaderField: "xxf_traffic_id")
        #else
            urlRequest.setValue(QTools.shared.productTrafficId, forHTTPHeaderField: "xxf_traffic_id")
        #endif

        let dataTask = URLSession.shared.dataTask(with: urlRequest) { [weak self] timeData, _, error in
            if timeData == nil {
                return
            }
            if error != nil {
                return
            }
            self?.dataBack(timeData: timeData!)
            self?.isSuccessLoadTime = true
        }
        dataTask.resume()
    }

    func dataBack(timeData: Data) {
        do {
            let dict = try JSONSerialization.jsonObject(with: timeData, options: .allowFragments) as! NSDictionary
            let timestampString = "\(dict["data"] ?? getSystemTimestamp())" // String(format: "%@", dict["data"] as! CVarArg)
            let timestamp = timestampString.double() ?? getSystemTimestamp()
            offsetTimestamp = timestamp - getSystemTimestamp()
        } catch {
        }
    }

    /// 获取系统时间（毫秒）
    func getSystemTimestamp() -> Double {
        let millisecond = CLongLong(round(Date().timeIntervalSince1970 * 1000))
        return Double(millisecond)
    }

    /// 获取APPID
    func getAppId() -> String {
        return kSignAppId
    }

    /// 获取系统时间
    func getSystemTime() -> Date {
        let serverTimestamp = getSystemTimestamp() + offsetTimestamp
        nonce = serverTimestamp.string
        let date = Date(timeIntervalSince1970: serverTimestamp * 0.001)
        return date
    }
}
