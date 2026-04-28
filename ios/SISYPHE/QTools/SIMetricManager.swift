//
//  SIMetricManager.swift
//  SISYPHE
//
//  Created by yh on 2025/6/5.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import MetricKit

class SIMetricManager: NSObject, MXMetricManagerSubscriber {
    static let shared = SIMetricManager()
    
    func startMonitoring() {
        MXMetricManager.shared.add(self)
    }
    
    // 可以聚合相同类型的数据，比如能耗的打点和 CPU 的使用数据
    // Receive daily metrics
    func didReceive(_ payloads: [MXMetricPayload]) {
        // Process metrics
        for payload in payloads {
            //            // 这里可以访问电池、电量、CPU、内存等 applicationMetrics
            //            if let appMetrics = payload.networkTransferMetrics,
            //               let batteryMetrics = appMetrics.applicationBatteryMetrics {
            //                print("Battery metrics: \(batteryMetrics)")
            //            }
            print("Battery metrics: \\")
        }
    }
    
    // Receive diagnostics
    func didReceive(_ payloads: [MXDiagnosticPayload]) {
        // Process metrics
    }
    
}
