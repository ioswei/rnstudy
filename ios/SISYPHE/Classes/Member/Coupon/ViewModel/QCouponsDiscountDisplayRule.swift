//
//  QCouponsDiscountDisplayRule.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SwiftUI
enum CouponsDiscountDisplayStyle {
    case strong, middle, small
}

class QCouponsDiscountDisplayRule: NSObject {
    /// ”金额“ 字号大小
    /// - Parameters:
    ///   - style: CouponsDiscountDisplayStyle
    ///   - disCount: 金额
    /// - Returns: ”金额“ 字号大小
    class func discountFontDisplayRule(by style: CouponsDiscountDisplayStyle, disCount: String) -> UIFont {
        switch style {
        case .strong:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(30)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(24)
            } else {
                return UIFont.xbarlowBoldItalic(26)
            }
        case .middle:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(30)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(24)
            } else {
                return UIFont.xbarlowBoldItalic(21)
            }
        case .small:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(28)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(23)
            } else {
                return UIFont.xbarlowBoldItalic(18)
            }
        }
    }
    /// ”折 “ 字号大小
    /// - Parameters:
    ///   - style: CouponsDiscountDisplayStyle
    ///   - disCount: 金额
    /// - Returns: ”折 “ 字号大小
    class func textFontDisplayRule(by style: CouponsDiscountDisplayStyle, disCount: String) -> UIFont {
        switch style {
        case .strong:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xMedium(12)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xMedium(10)
            } else {
                return UIFont.xMedium(10)
            }
        case .middle:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xMedium(12)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xMedium(10)
            } else {
                return UIFont.xMedium(10)
            }
        case .small:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xMedium(11)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xMedium(9)
            } else {
                return UIFont.xMedium(9)
            }
        }
    }
    /// ￥字号大小
    /// - Parameters:
    ///   - style: CouponsDiscountDisplayStyle
    ///   - disCount: 金额
    /// - Returns: ￥字号大小
    class func moneyFontDisplayRule(by style: CouponsDiscountDisplayStyle, disCount: String) -> UIFont {
        switch style {
        case .strong:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(12)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(10)
            } else {
                return UIFont.xbarlowBoldItalic(10)
            }
        case .middle:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(12)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(10)
            } else {
                return UIFont.xbarlowBoldItalic(10)
            }
        case .small:
            if disCount.count > 0 && disCount.count <= 3 {
                return UIFont.xbarlowBoldItalic(11)
            } else if disCount.count > 3 && disCount.count <= 5 {
                return UIFont.xbarlowBoldItalic(9)
            } else {
                return UIFont.xbarlowBoldItalic(9)
            }
        }
    }
    
    /// 字间距
    /// - Parameters:
    ///   - style: CouponsDiscountDisplayStyle
    ///   - disCount: 金额
    /// - Returns: 字间距
    class func textSpaceDisplayRule(by style: CouponsDiscountDisplayStyle, disCount: String) -> CGFloat {
        switch style {
        case .strong:
           return 0
        case .middle:
            return -1
        case .small:
            return -1
        }
    }
}
