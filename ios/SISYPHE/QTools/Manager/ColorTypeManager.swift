//
//  ColorTypeManager.swift
//  SISYPHE
//
//  Created by Link on 2023/3/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEOCLegacy.CCColorCube
import UIKit

class ColorTypeManager: NSObject {
    static let shared = ColorTypeManager()

    // 获取背景吸色
    func handleColor(backColor: UIColor) -> ColorType {
        // 获取hue
        var h: CGFloat = 0
        var s: CGFloat = 0
        var b: CGFloat = 0
        var a: CGFloat = 0
        backColor.getHue(&h, saturation: &s, brightness: &b, alpha: &a)

        switch h * 360 {
        case 0.0...15.0, 331.0...360.0:
            return ColorType.red
        case 16.0...55.0:
            return ColorType.yellow
        case 56.0...170.0:
            return ColorType.green
        case 171.0...225.0:
            return ColorType.blue
        case 226.0...330.0:
            return ColorType.purple
        default:
            return ColorType.none
        }
    }

    // 获取缓存吸色
    func fetchColorType(iconStr: String, image: UIImage) -> ColorType {
        if QData.isFindBookbackColor(url: iconStr) == false {
            if let tintColor = CCColorCube().extractColors(
                from: image, flags: .init(rawValue: 5), count: 4
            )?.first {
                let type = handleColor(backColor: tintColor)
                QData.insertBookbackColor(url: iconStr, type: type)
                return type
            }
        } else {
            let type = QData.fetchBookbackColor(url: iconStr)
            return type
        }
        return ColorType.none
    }
}
