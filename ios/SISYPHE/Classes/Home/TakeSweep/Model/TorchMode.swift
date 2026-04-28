//
//  TorchMode.swift
//  SwiftScanner
//
//  Created by Jason on 2018/11/29.
//  Copyright © 2018 Jason. All rights reserved.
//

import AVFoundation
import UIKit

/// Wrapper around `AVCaptureTorchMode`.
public enum TorchMode {
    case on
    case off
    
    /// Returns the next torch mode.
    var next: TorchMode {
        switch self {
        case .on:
            return .off
        case .off:
            return .on
        }
    }
    
    /// Torch mode image.
    var image: UIImage {
        switch self {
        case .on:
            return UIImage(named: "flashOn") ?? UIImage()
        case .off:
            return UIImage(named: "flashOff") ?? UIImage()
        }
    }
    
    /// Returns `AVCaptureTorchMode` value.
    var captureTorchMode: AVCaptureDevice.TorchMode {
        switch self {
        case .on:
            return .on
        case .off:
            return .off
        }
    }
}

public extension Date {
    /// 日期判断
    /// - Returns: 是否2025
    static func shouldExecuteNewLogic(_ date: String? = nil) -> Bool {
        if let dateSr = date {
            return dateSr >= "2025-01-01"
        } else {
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            let time = dateFormatter.string(from: QSign.shared.getSystemTime())
            
            // 判断当前日期是否大于等于 2025-01-01
            return time >= "2025-01-01 00:00:00"
        }
    }

}
