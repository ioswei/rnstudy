//
//  QDesign.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/10/30.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SwifterSwift
import SwiftyFitsize


///字体
extension UIFont {
    
    ///思源宋体Regular
    static let sRegular10 = UIFont.sRegular(10.fit)
    static let sRegular12 = UIFont.sRegular(12.fit)
    static let sRegular13 = UIFont.sRegular(13.fit)
    static let sRegular15 = UIFont.sRegular(15.fit)
    static let sRegular14 = UIFont.sRegular(14.fit)
    static let sRegular20 = UIFont.sRegular(20.fit)

    ///思源宋体Medium
    static let sMedium10 = UIFont.sMedium(10.fit)
    static let sMedium12 = UIFont.sMedium(12.fit)
    static let sMedium15 = UIFont.sMedium(15.fit)
    static let sMedium14 = UIFont.sMedium(14.fit)
    static let sMedium16 = UIFont.sMedium(16.fit)
    static let sMedium18 = UIFont.sMedium(18.fit)
    static let sMedium19 = UIFont.sMedium(19.fit)
    static let sMedium20 = UIFont.sMedium(20.fit)

    ///思源宋体Bold
    static let sBold10 = UIFont.sBold(10.fit)
    static let sBold12 = UIFont.sBold(12.fit)
    static let sBold14 = UIFont.sBold(14.fit)
    static let sBold15 = UIFont.sBold(15.fit)
    static let sBold16 = UIFont.sBold(16.fit)
    static let sBold17 = UIFont.sBold(17.fit)
    static let sBold18 = UIFont.sBold(18.fit)
    static let sBold20 = UIFont.sBold(20.fit)
    static let sBold22 = UIFont.sBold(22.fit)
    static let sBold24 = UIFont.sBold(24.fit)
    static let sBold25 = UIFont.sBold(25.fit)
    static let sBold32 = UIFont.sBold(32.fit)
    static let sBold36 = UIFont.sBold(36.fit)
    static let sBold39 = UIFont.sBold(39.fit)

    ///日期新字体
    static let stHeitiSCLight46 = R.font.fonteditor(size: 46)!
    static let stHeitiSCLight60 = R.font.fonteditor(size: 60)!
    static let stHeitiSCLight14 = R.font.fonteditor(size: 14)!
    static let stHeitiSCLight32 = R.font.fonteditor(size: 32)!
    static let stHeitiSCLight120 = R.font.fonteditor(size: 120)!
    static let stHeitiSCLight140 = R.font.fonteditor(size: 140)!
    static let stHeitiSCLight200 = R.font.fonteditor(size: 200)!
    
    class func xbarlowBoldItalic(_ size: CGFloat) -> UIFont {
        return R.font.barlowBoldItalic(size: size)!
    }
    
    
    class func xbarlowSemiBoldItalic(_ size: CGFloat) -> UIFont {
        return R.font.barlowSemiBoldItalic(size: size)!
    }
    
    class func xbarlowMediumItalic(_ size: CGFloat) -> UIFont {
        return R.font.barlowMediumItalic(size: size)!
    }
    
    
    class func xJiangXieTi(_ size: CGFloat) -> UIFont {
        return R.font.jiangChengXieHei700W(size: size)!
    }
}

///颜色
extension UIColor {
    
    //评论阅历：日期
    static let x076C33 = adapterColor(hexLight: "#076C33", hexDark: "#076C33", alpha: 1)
    //评论阅历： 标签
    static let x4F8B63 = adapterColor(hexLight: "#4F8B63", hexDark: "#4F8B63", alpha: 1)
    //评论阅历： 标签背景填充色
    static let xEFFBF3 = adapterColor(hexLight: "#EFFBF3", hexDark: "#EFFBF3", alpha: 1)
    //评论阅历： 主体模块边框颜色
    static let xCBCBCB = adapterColor(hexLight: "#CBCBCB", hexDark: "#CBCBCB", alpha: 1)
    static let xC8C8C8 = adapterColor(hexLight: "#C8C8C8", hexDark: "#C8C8C8", alpha: 1)

    static let xCACACA = adapterColor(hexLight: "#CACACA", hexDark: "#CACACA", alpha: 1)

    static let xCCCCCC = adapterColor(hexLight: "#CCCCCC", hexDark: "#CCCCCC", alpha: 1)
    static let xC1C1C1 = adapterColor(hexLight: "#C1C1C1", hexDark: "#C1C1C1", alpha: 1)

    //评论阅历： 书单主体标签背景颜色
    static let xFFDBA3 = adapterColor(hexLight: "#FFDBA3", hexDark: "#FFDBA3", alpha: 1)
    //评论阅历： 书单主体标签字体颜色
    static let xE1A953 = adapterColor(hexLight: "#E1A953", hexDark: "#E1A953", alpha: 1)

    // 我的客服用户聊天气泡背景色
    static let x689F81 = adapterColor(hexLight: "#689F81", hexDark: "#689F81", alpha: 1)
    static let xE8E8E8 = adapterColor(hexLight: "#E8E8E8", hexDark: "#E8E8E8", alpha: 1)
    
    ///黑色透明度-灰色
    static let xB2B2B2 = adapterColor(hexLight: "#B2B2B2", hexDark: "#B2B2B2", alpha: 1)
    static let xB9B9B9 = adapterColor(hexLight: "#B9B9B9", hexDark: "#B9B9B9", alpha: 1)

    static let xF5F5F5 = adapterColor(hexLight: "#F5F5F5", hexDark: "#F5F5F5", alpha:1)
    ///按钮禁用-灰色
    static let xD8D8D8 = adapterColor(hexLight: "#D8D8D8", hexDark: "#D8D8D8", alpha:1)
    static let xD9D9D9 = adapterColor(hexLight: "#D9D9D9", hexDark: "#D9D9D9", alpha:1)

    static let xDFDFDF = adapterColor(hexLight: "#DFDFDF", hexDark: "#DFDFDF", alpha: 1)
    ///灰色
    static let xE6E6E6 = adapterColor(hexLight: "#E6E6E6", hexDark: "#E6E6E6", alpha: 1)
    static let xCDCDCD = adapterColor(hexLight: "#CDCDCD", hexDark: "#CDCDCD", alpha:1)
    ///灰色989898
    static let x989898 = adapterColor(hexLight: "#989898", hexDark: "#989898", alpha:1)
    static let x979797 = adapterColor(hexLight: "#979797", hexDark: "#979797", alpha:1)
    
    static let x050B1B = UIColor(hex: 0x050B1B)!
    
    /// 输入警告-红色
    static let xE51818 = UIColor(hex: 0xE51818)!
    
    /// 背景色
    static let xDDDDDD = UIColor(hex: 0xDDDDDD)!
    static let x007F4F = UIColor(hex: 0x007F4F)!
    
    /// 文字颜色
    static let x181818 = UIColor(hex: 0x181818)!
    /// 文字颜色
    static let x905B16 = UIColor(hex: 0x905B16)!
    
    /// 分割线
    static let xEDEDED = UIColor(hex: 0xEDEDED)!
    
    /// 泥土颜色
    static let xA9A9A9 = UIColor(hex: 0xA9A9A9)!
    
    static let xF3F3F3 = UIColor(hex: 0xF3F3F3)!
    
    static let x25262D = UIColor(hex: 0x25262D)!
    
    static let xF2F2F2 = UIColor(hex: 0xF2F2F2)!
    
}

