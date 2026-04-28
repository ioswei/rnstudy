//
//  QZHDesign.swift
//  TemplateSwift
//
//  Created by 米翊米 on 2019/7/21.
//  Copyright © 2019 米翊米. All rights reserved.
//

import func SiSYPHEBase.RGBA
import func SiSYPHEBase.RGB
import func SiSPHEBase.RGB
import UIKit
import Foundation

func UIColorFromHex(hex: String, _ alpha: CGFloat = 1) -> UIColor {
    return UIColor(hexString: hex, transparency: alpha)!
}

extension UIColor {
    open class var xFFFFFF: UIColor { return UIColorFromHex(hex: "0xFFFFFF") }
    open class var x000000: UIColor { return UIColorFromHex(hex: "0x000000") }
    open class var x000000_85: UIColor { return UIColorFromHex(hex: "0x000000", 0.85) }
    open class var x000000_65: UIColor { return UIColorFromHex(hex: "0x000000", 0.65) }
    open class var x000000_45: UIColor { return UIColorFromHex(hex: "0x000000", 0.45) }
    open class var x000000_25: UIColor { return UIColorFromHex(hex: "0x000000", 0.25) }
    open class var xEDEDED: UIColor { return UIColorFromHex(hex: "0xEDEDED") }
    open class var x8E8E93: UIColor { return UIColorFromHex(hex: "0x8E8E93") }
    open class var x3C3C43_29: UIColor { return UIColorFromHex(hex: "0x3C3C43", 0.29) }
    open class var x3C3C43_60: UIColor { return UIColorFromHex(hex: "0x3C3C43", 0.60) }
    open class var xF7F7F7: UIColor { return UIColorFromHex(hex: "0xF7F7F7") }
    open class var xF13A24: UIColor { return UIColorFromHex(hex: "0xF13A24") }
    
    open class var xNaviBarItemTitleColor: UIColor { return UIColorFromHex(hex: "0x6EB62A", 1) }
    open class var xThemeColor: UIColor { return UIColorFromHex(hex: "0x6EB62A", 1) }
    
    public class func randomColor() -> UIColor{
        let rr = arc4random()%255
        let gg = arc4random()%255
        let bb = arc4random()%255

        return RGBA(CGFloat(Float(rr)), g: CGFloat(Float(gg)), b: CGFloat(Float(bb)), a: 1.0)
    }
    
    public class func RGB(r:CGFloat, g:CGFloat, b:CGFloat) ->UIColor {
        return RGBA(r, g: g, b: b, a: 1.0)
    }
    
    public class func RGBA (_ r:CGFloat, g:CGFloat, b:CGFloat, a:CGFloat) ->UIColor {
        return UIColor (red: r/255.0, green: g/255.0, blue: b/255.0, alpha: a)
    }
}

extension UIFont {
    open class var xRegular20: UIFont { return UIFont.systemFont(ofSize: 20, weight: .regular) }
    open class var xRegular19: UIFont { return UIFont.systemFont(ofSize: 19, weight: .regular) }
    open class var xRegular18: UIFont { return UIFont.systemFont(ofSize: 18, weight: .regular) }
    open class var xRegular17: UIFont { return UIFont.systemFont(ofSize: 17, weight: .regular) }
    open class var xRegular16: UIFont { return UIFont.systemFont(ofSize: 16, weight: .regular) }
    open class var xRegular15: UIFont { return UIFont.systemFont(ofSize: 15, weight: .regular) }
    open class var xRegular14: UIFont { return UIFont.systemFont(ofSize: 14, weight: .regular) }
    open class var xRegular13: UIFont { return UIFont.systemFont(ofSize: 13, weight: .regular) }
    open class var xRegular12: UIFont { return UIFont.systemFont(ofSize: 12, weight: .regular) }
    open class var xRegular11: UIFont { return UIFont.systemFont(ofSize: 11, weight: .regular) }
    open class var xRegular10: UIFont { return UIFont.systemFont(ofSize: 10, weight: .regular) }
    
    open class var xMedium34: UIFont { return UIFont.systemFont(ofSize: 34, weight: .medium) }
    open class var xMedium26: UIFont { return UIFont.systemFont(ofSize: 24, weight: .medium) }
    open class var xMedium24: UIFont { return UIFont.systemFont(ofSize: 24, weight: .medium) }
    open class var xMedium22: UIFont { return UIFont.systemFont(ofSize: 22, weight: .medium) }
    open class var xMedium20: UIFont { return UIFont.systemFont(ofSize: 20, weight: .medium) }
    open class var xMedium18: UIFont { return UIFont.systemFont(ofSize: 18, weight: .medium) }
    open class var xMedium17: UIFont { return UIFont.systemFont(ofSize: 17, weight: .medium) }
    open class var xMedium16: UIFont { return UIFont.systemFont(ofSize: 16, weight: .medium) }
    open class var xMedium15: UIFont { return UIFont.systemFont(ofSize: 15, weight: .medium) }
    open class var xMedium14: UIFont { return UIFont.systemFont(ofSize: 14, weight: .medium) }
    open class var xMedium13: UIFont { return UIFont.systemFont(ofSize: 13, weight: .medium) }
    open class var xMedium12: UIFont { return UIFont.systemFont(ofSize: 12, weight: .medium) }
    open class var xMedium11: UIFont { return UIFont.systemFont(ofSize: 11, weight: .medium) }
    open class var xMedium10: UIFont { return UIFont.systemFont(ofSize: 10, weight: .medium) }
    
    
    open class var xNaviBarItemTitleFont: UIFont { return UIFont.systemFont(ofSize: 17, weight: .regular) }
}
