//
//  String+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/8/8.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import CommonCrypto
import Foundation
import UIKit

extension String {
    /// 给特定的字符增加样式
    /// - Parameters:
    ///   - masString: 匹配的字符串
    ///   - lineSpace: 行间距
    ///   - span: 字间距
    ///   - color: 字体颜色
    ///   - font: 字体大小
    /// - Returns: 富文本
    func masString(masString: String, lineSpace: CGFloat = 0, span: CGFloat = 0, color: UIColor, font: UIFont) -> NSMutableAttributedString {
        return self.nsString.masString(masString, lineSpace: lineSpace, span: span, with: color, with: font)
    }

    func masStringArray(masStrings: [String], lineSpace: CGFloat = 0, colors: [UIColor], fonts: [UIFont]) -> NSMutableAttributedString {
        return self.nsString.masStringArray(masStrings, lineSpace: lineSpace, withColors: colors, withFonts: fonts)
    }

    func getSpecialDayName() -> String {
        switch self {
        case "2021-02-11", "2022-01-31", "2023-01-21", "2024-02-09", "2025-01-28", "2026-02-16", "2027-02-06", "2028-01-25", "2029-02-12", "2030-02-02":
            return FestivalType.chuxi.rawValue
        case "2021-02-12", "2022-02-01", "2023-01-22", "2024-02-10", "2025-01-29", "2026-02-17", "2027-02-07", "2028-01-26", "2029-02-13", "2030-02-03":
            return FestivalType.chunjie.rawValue
        case "2021-02-26", "2022-02-15", "2023-02-05", "2024-02-24", "2025-02-12", "2026-03-03", "2027-02-20", "2028-02-09", "2029-02-27", "2030-02-17":
            return FestivalType.yuanxiao.rawValue
        case "2021-04-04", "2022-04-05", "2023-04-05", "2024-04-04", "2025-04-04", "2026-04-05", "2027-04-05", "2028-04-04", "2029-04-04", "2030-04-05":
            return FestivalType.qingming.rawValue
        case "2021-06-14", "2022-06-03", "2023-06-22", "2024-06-10", "2025-05-31", "2026-06-19", "2027-06-09", "2028-05-28", "2029-06-16", "2030-06-05":
            return FestivalType.duanwu.rawValue
        case "2021-08-14", "2022-08-04", "2023-08-22", "2024-08-10", "2025-08-29", "2026-08-19", "2027-08-08", "2028-08-26", "2029-08-16", "2030-08-05":
            return FestivalType.qixi.rawValue
        case "2021-09-21", "2022-09-10", "2023-09-29", "2024-09-17", "2025-10-06", "2026-09-25", "2027-09-15", "2028-10-03", "2029-09-22", "2030-09-12":
            return FestivalType.zhongqiu.rawValue
        case "2021-10-01", "2022-10-01", "2023-10-01", "2024-10-01", "2025-10-01", "2026-10-01", "2027-10-01", "2028-10-01", "2029-10-01", "2030-10-01":
            return FestivalType.guoqing.rawValue
        case "2021-10-14", "2022-10-04", "2023-10-23", "2024-10-11", "2025-10-29", "2026-10-18", "2027-10-08", "2028-10-26", "2029-10-16", "2030-10-05":
            return FestivalType.chongyang.rawValue
        default:
            return ""
        }
    }

    /// 给网络图片添加压缩显示规则
    /// - Parameters:
    ///   - imgWidth: 图片宽度
    ///   - imgQ: 压缩程度
    ///   - multiple: 宽度倍数
    /// - Returns: 带压缩规格的链接
    func resizeImage(_ imgWidth: CGFloat, _ imgQ: Int = 70, _ multiple: CGFloat = UIScreen.main.scale) -> String {
        return "\(self)?x-oss-process=image/resize,w_\(floor(imgWidth * multiple).int)/quality,q_\(imgQ)"
    }
}

public extension FloatLiteralType {
    func handlingDecimalPoints() -> String {
        let number = NSDecimalNumber(floatLiteral: self)
        if number.stringValue.contains(".") {
            return String(format: "%.2f", number.floatValue)
        } else {
            return number.stringValue
        }
    }
}
