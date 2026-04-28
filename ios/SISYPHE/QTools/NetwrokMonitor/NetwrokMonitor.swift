//
//  NetwrokMonitor.swift
//  SISYPHE
//
//  Created by Link on 2022/8/4.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay
import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function


import Foundation
import Network

extension Notification.Name {
    static let connectivityStatus = Notification.Name(rawValue: "connectivityStatusChanged")
}

extension NWInterface.InterfaceType: CaseIterable {
    public static var allCases: [NWInterface.InterfaceType] = [
        .other,
        .wifi,
        .cellular,
        .loopback,
        .wiredEthernet
    ]
}

public enum QNetworkReachabilityStatus {
    case notReachable
    case reachable
}

final class NetwrokMonitor {
    static let shared = NetwrokMonitor()

    var status = BehaviorRelay<QNetworkReachabilityStatus>(value: .reachable)
    var block: FunctionParam?
    
    private let queue = DispatchQueue(label: "NetworkConnectivityMonitor")
    private let monitor: NWPathMonitor

    private(set) var isConnected = false
    private(set) var isExpensive = false
    private(set) var currentConnectionType: NWInterface.InterfaceType?

    private init() {
        monitor = NWPathMonitor()
    }

    func startMonitoring() {
        monitor.pathUpdateHandler = { [weak self] path in
            self?.isExpensive = path.isExpensive
            self?.currentConnectionType = NWInterface.InterfaceType.allCases.filter { path.usesInterfaceType($0) }.first
            self?.isConnected = path.status != .unsatisfied
            NotificationCenter.default.post(name: .connectivityStatus, object: nil)
        }
        monitor.start(queue: queue)
        
        NotificationCenter.default.addObserver(self, selector: #selector(showOfflineDeviceUI(notification:)), name: NSNotification.Name.connectivityStatus, object: nil)
    }

    func stopMonitoring() {
        monitor.cancel()
    }
    
    @objc func showOfflineDeviceUI(notification: Notification) {
        if NetwrokMonitor.shared.isConnected {
            if self.status.value != .reachable {
                DebugLogTool.sDebugPrint("SK:  Connected")
                self.status.accept(.reachable)
                self.block?(QNetworkReachabilityStatus.reachable)
            }
        } else {
            if self.status.value != .notReachable {
                DebugLogTool.sDebugPrint("SK:  Not connected")
                self.status.accept(.notReachable)
                self.block?(QNetworkReachabilityStatus.notReachable)
            }
        }
    }
}
