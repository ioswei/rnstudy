//
//  LaunchTasksManager.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import Foundation
import UIKit

class LaunchTasksManager {
    static let shared = LaunchTasksManager()
#if DEBUG
    
    var debugInstallables: [Installable.Type] =
        [
            PulseConfiguration.self,
            Doraemon.self,
            Injection.self
        ]
    
    var cancellable: Cancellable?
#endif
    
    var installables: [Installable.Type] =
        [
        ]
    
    let impactor = UIImpactFeedbackGenerator(style: .heavy)
    
    func install() {
#if DEBUG
        debugInstallables.forEach { $0.install() }
        /// 因为系统级别摇一摇的代理方法被ReactNative劫持，所以需要通过通知来触发
        cancellable = NotificationCenter.default.publisher(for: Notification.Name("RCTShowDevMenuNotification"))
            .sink { _ in
                if DebugSettings.shared.isShakeEnabled, DebugSettingsView.show() {
                    self.impactor.impactOccurred()
                }
            }
#endif
        installables.forEach { $0.install() }
    }
}
