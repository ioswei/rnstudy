//
//  SIGetApiInvokeDegradationTime.swift
//  SISYPHE
//
//  Created by blank on 2024/6/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import CryptoKit
import Moya
import UIKit

enum SINetworkingConfigApi: SNetworkingProtocol {
    /// 获取API调用降级时间
    case getApiInvokeDegradationTime
    var path: String {
        return "app-application-common-api-v2/anonymous/common/sys/get-api-invoke-degradation-time"
    }

    var method: Moya.Method {
        return .get
    }
}

fileprivate class SINetworkingConfigModel: Codable {
    var endTime: String = ""
    var id: String = ""
    var maxDelay: String = ""
    var minDelay: String = ""
    var startTime: String = ""
    var startTimestamp: Double = 0.0
    var endTimestamp: Double = 0.0
    init() {}

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let endTime = try? container.decode(String.self, forKey: CodingKeys.endTime) {
            self.endTime = endTime
        }
        if let id = try? container.decode(String.self, forKey: CodingKeys.id) {
            self.id = id
        }
        if let maxDelay = try? container.decode(String.self, forKey: CodingKeys.maxDelay) {
            self.maxDelay = maxDelay
        }
        if let minDelay = try? container.decode(String.self, forKey: CodingKeys.minDelay) {
            self.minDelay = minDelay
        }
        if let startTime = try? container.decode(String.self, forKey: CodingKeys.startTime) {
            self.startTime = startTime
        }
        if let startTimestamp = try? container.decode(Double.self, forKey: CodingKeys.startTimestamp) {
            self.startTimestamp = startTimestamp
        }
        if let endTimestamp = try? container.decode(Double.self, forKey: CodingKeys.endTimestamp) {
            self.endTimestamp = endTimestamp
        }
        // 创建一个日期格式器
        let dateFormatter = DateFormatter()
        dateFormatter.timeZone = TimeZone(abbreviation: "GMT+8")
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        dateFormatter.locale = Locale(identifier: "zh_Hans_CN")
        dateFormatter.calendar = Calendar(identifier: .iso8601)
        // 将字符串转换为日期
        if let startDate = dateFormatter.date(from: startTime), let endDate = dateFormatter.date(from: endTime) {
            // 将日期转换为时间戳
            startTimestamp = startDate.timeIntervalSince1970
            endTimestamp = endDate.timeIntervalSince1970
        } else {
            startTimestamp = 0.0
            endTimestamp = 0.0
        }
    }

    fileprivate func getDelayTime() -> Double {
        if SiSYPHEAuth.isSignIn {
            return generateDelay(userCode: SiSYPHEAuth.userCode, minDelay: (Double(minDelay) ?? 0) / 1000.0, maxDelay: (Double(maxDelay) ?? 0) / 1000.0)
        }
        return (Double(maxDelay) ?? 0) / 1000.0
    }

    private func generateDelay(userCode: String, minDelay: Double = 0.1, maxDelay: Double = 2.0) -> Double {
        // Create a SHA256 hash of the userCode
        let hash = SHA256.hash(data: userCode.data(using: .utf8)!)
        let hashInt = hash.withUnsafeBytes { $0.load(as: UInt64.self) }

        // Use the hash to seed the random number generator
        var randomGenerator = SeededGenerator(seed: hashInt)
        let delay = Double.random(in: minDelay ... maxDelay, using: &randomGenerator)

        return delay
    }
}

fileprivate struct SeededGenerator: RandomNumberGenerator {
    private var state: UInt64

    init(seed: UInt64) {
        state = seed
    }

    mutating func next() -> UInt64 {
        state &+= 0x9E3779B97F4A7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58476D1CE4E5B9
        z = (z ^ (z >> 27)) &* 0x94D049BB133111EB
        return z ^ (z >> 31)
    }
}

public class SINetworkingConfig: NSObject {
    @objc static var shared: SINetworkingConfig {
        struct Static {
            static let instance: SINetworkingConfig = SINetworkingConfig()
        }
        return Static.instance
    }

    override public init() {
        super.init()
        subscribeToNotifications()
    }

    /// 超时时间
    var timeoutInterval: Double = 30

    /// 前端限流方案使用，定时器
    private var timer: Timer?
    /// 前端限流方案使用，延迟时间
//    fileprivate var delayArray: [SINetworkingConfigModel] = [SINetworkingConfigModel]()

    /// 前端限流方案使用，延迟时间
    fileprivate var delayModel: SINetworkingConfigModel?

    /// token无效码，重新登录回调
    var tokenInvalidBlock: (() -> Void)?

    /// 映射模型订阅成功回调
    var mapModelSubscribeOnNextBlock: ((Any, QApiTarget) -> Void)?

    /// 失败回调，@escaping (_ response: QModel)登录接口不需要，主要是处理空视图
    var errorBlock: ((MoyaError, Any, QApiTarget, String) -> Void)?

    /// 映射模型订阅成功刷新空视图回调
    var mapModelSubscribeRefreshBlock: ((QModel, QApiTarget, @escaping (_ response: QModel) -> Void) -> Void)?

    /// 失败刷新空视图回调
    var errorRefreshBlock: ((QModel, QApiTarget, @escaping (_ response: QModel) -> Void) -> Void)?

    /// 获取API调用降级时间
    func fetchApiInvokeDegradationTimeUsingGET() {
        QNetworking.request(SINetworkingConfigApi.getApiInvokeDegradationTime.mapi) { response in
            if response.code == .success, let model = SIConversionTool<SINetworkingConfigModel>().parseDic(response.data as? [String: Any]) {
                self.delayModel = model
            }
            self.startTimer()
        }
    }

    private func startTimer() {
        if timer == nil {
            timer = Timer.scheduledTimer(timeInterval: 60.0, target: self, selector: #selector(timerAction), userInfo: nil, repeats: true)
        }
    }

    private func stopTimer() {
        // 停止计时器
        timer?.invalidate()
        timer = nil
    }

    @objc private func timerAction() {
        fetchApiInvokeDegradationTimeUsingGET()
    }

    private func subscribeToNotifications() {
        NotificationCenter.default.addObserver(self, selector: #selector(didEnterBackground), name: UIApplication.didEnterBackgroundNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(willEnterForeground), name: UIApplication.willEnterForegroundNotification, object: nil)
    }

    @objc private func didEnterBackground() {
        stopTimer()
    }

    @objc private func willEnterForeground() {
        fetchApiInvokeDegradationTimeUsingGET()
    }

    /// 获取API调用降级时间
    /// - Returns: 时间
    class func getApiInvokeDegradationTimeUsing() -> Double {
#if DEBUG
        return 0.0
#else
        if let model = SINetworkingConfig.shared.delayModel {
            let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000
            if model.startTimestamp < nowTime && nowTime < model.endTimestamp {
                return model.getDelayTime()
            } else {
                return 0.0
            }
        }
        return 0.0
#endif
    }
    
    static var isTracficControlEnabled: Bool {
        return SINetworkingConfig.getApiInvokeDegradationTimeUsing() > 0
    }

    deinit {
        stopTimer()
        NotificationCenter.default.removeObserver(self)
    }
}
