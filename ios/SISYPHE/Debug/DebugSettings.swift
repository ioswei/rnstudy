//
//  DebugSettings.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG

import SwiftUI
import UIKit

@propertyWrapper
struct DebugSetting<V: Codable> {
    var keyPath: String
    var defaultValue: V
    var restartNeeded: Bool
    
    var wrappedValue: V {
        didSet {
            if let data = try? JSONEncoder().encode(wrappedValue) {
                UserDefaults.standard.set(data, forKey: "DebugSetting" + keyPath)
                UserDefaults.standard.synchronize()
                if restartNeeded {
                    UIAlertController.show("提示", "设置生效需要重启App。", "重新启动", "取消") { confirm in
                        if confirm {
                            let content = UNMutableNotificationContent()
                            content.title = "提示"
                            content.body = "点击启动App"
                            content.sound = UNNotificationSound.default
                            let request = UNNotificationRequest(
                                identifier: "com.sisyphe.app.reboot", content: content, trigger: UNTimeIntervalNotificationTrigger(timeInterval: 1, repeats: false))
                            UNUserNotificationCenter.current().add(request) { error in
                                if let error = error {
                                    print("Error adding notification request: \(error.localizedDescription)")
                                }
                            }
                            exit(0)
                        }
                    }
                }
            }
        }
    }
    
    init(keyPath: String, defaultValue: V, restartNeeded: Bool = false) {
        self.keyPath = keyPath
        self.defaultValue = defaultValue
        self.restartNeeded = restartNeeded
        if let data = UserDefaults.standard.data(forKey: "DebugSetting" + keyPath) {
            let decoder = JSONDecoder()
            self.wrappedValue = (try? decoder.decode(V.self, from: data)) ?? defaultValue
        } else {
            self.wrappedValue = defaultValue
        }
    }
}

struct DebugSettings {
    static var shared = DebugSettings()
    
    @DebugSetting(keyPath: "isPulseEnabled", defaultValue: false, restartNeeded: true)
    var isPulseEnabled: Bool
    
    @DebugSetting(keyPath: "isDoraemonEnabled", defaultValue: false, restartNeeded: true)
    var isDoraemonEnabled: Bool
    
    enum Environment: Int, CaseIterable, Codable, CustomStringConvertible, Identifiable {
        var id: Int {
            rawValue
        }
        
        case development = 1
        case test = 2
        case preProduction = 4
        case production = 5
        
        var description: String {
            switch self {
            case .development:
                return "开发环境"
            case .test:
                return "测试环境"
            case .preProduction:
                return "预生产环境"
            case .production:
                return "生产环境"
            }
        }
    }
    
    @DebugSetting(keyPath: "environment", defaultValue: .production, restartNeeded: true)
    var environment: Environment {
        didSet {
            UserDefaults.standard.set(environment.rawValue, forKey: "environment")
        }
    }
    
    enum DebugViewPresentation: Int, CaseIterable, Codable, CustomStringConvertible, Identifiable {
        var id: Int {
            rawValue
        }
        
        case sheet = 1
        case navigation = 2
        
        var description: String {
            switch self {
            case .sheet:
                return "Sheet"
            case .navigation:
                return "Navigation"
            }
        }
    }
    
    @DebugSetting(keyPath: "debugViewPresentation", defaultValue: .sheet) var debugViewPresentation:
        DebugViewPresentation
    
    /// 是否摇一摇展示Debug View
    @DebugSetting(keyPath: "isShakeEnabled", defaultValue: true) var isShakeEnabled: Bool
    
    /// 是否启用Injection
    @DebugSetting(keyPath: "isInjectionEnabled", defaultValue: false) var isInjectionEnabled: Bool
    
    /// 控制台是否启用网络日志
    @DebugSetting(keyPath: "isNetworkLogEnabled", defaultValue: false) var isNetworkLogEnabled: Bool
}

struct DebugConfiguration: Installable {
    static func install() {}
}

#endif
