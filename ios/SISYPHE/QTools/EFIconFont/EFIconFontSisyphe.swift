//
//  EFIconFontSisyphe.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import Foundation
import EFIconFont

public extension EFIconFont {

    static let sisyphes = EFIconFontSisyphe.self
}

extension EFIconFontSisyphe: EFIconFontCaseIterableProtocol {

    public static var name: String {
        return "sisyphe"
    }

    public var unicode: String {
        return self.rawValue as String
    }
}

public enum EFIconFontSisyphe: NSString {
    ///tabbar聚焦未选中
    case iconTabbarHomeUnSelect = "\u{e90f}"
    ///tabbar聚焦选中
    case iconTabbarHomeSelect = "\u{e90e}"
    ///tabbar我的未选中
    case iconTabbarMeUnSelect = "\u{e911}"
    ///tabbar我的选中
    case iconTabbarMeSelect = "\u{e910}"
    ///tabbar购物车选中
    case iconTabbarCartSelect = "\u{e90c}"
    ///评论
    case iconComment = "\u{e90a}"
    ///一键购买
    case iconBuyall = "\u{e90b}"
    ///购物车
    case iconCart = "\u{e901}"
    ///(客服)
    case iconCustomerService = "\u{e902}"
    ///删除(X)
    case iconDelete = "\u{e903}"
    ///新增(+)
    case iconAdd = "\u{e904}"
    ///箭头上
    case iconArrowUp = "\u{e905}"
    ///箭头下
    case iconArrowDown = "\u{e906}"
    ///箭头左
    case iconArrowLeft = "\u{e907}"
    ///箭头右
    case iconArrowRight = "\u{e908}"
    ///分享
    case iconShare = "\u{e909}"
    ///...
    case iconMore = "\u{e939}"
    ///已点赞
    case iconLikeSelected = "\u{e921}"
    ///未点赞
    case iconLikeunSelected = "\u{e920}"
    ///已收藏
    case collectionSelected = "\u{e912}"
    ///未收藏
    case collectionunSelected = "\u{e900}"
    ///圆圈未选中
    case circleunSelected = "\u{e913}"
    ///圆圈选中
    case circleSelected = "\u{e914}"
    ///定位
    case iconLocate = "\u{e915}"
    ///电话
    case iconPhone = "\u{e916}"
    ///数字0
    case iconNumber0 = "\u{e91b}"
    ///数字1
    case iconNumber1 = "\u{e91c}"
    ///数字2
    case iconNumber2 = "\u{e91d}"
    ///数字3
    case iconNumber3 = "\u{e91e}"
    ///数字4
    case iconNumber4 = "\u{e91f}"
    ///数字5
    case iconNumber5 = "\u{e922}"
    ///数字6
    case iconNumber6 = "\u{e923}"
    ///数字7
    case iconNumber7 = "\u{e924}"
    ///数字8
    case iconNumber8 = "\u{e925}"
    ///数字9
    case iconNumber9 = "\u{e926}"

    static func iconQuestion(number:Int) -> EFIconFontSisyphe {
        if number == 0 {
            return .iconNumber0
        } else if number == 1 {
            return .iconNumber1
        } else if number == 2 {
            return .iconNumber2
        } else if number == 3 {
            return .iconNumber3
        } else if number == 4 {
            return .iconNumber4
        } else if number == 5 {
            return .iconNumber5
        } else if number == 6 {
            return .iconNumber6
        } else if number == 7 {
            return .iconNumber7
        } else if number == 8 {
            return .iconNumber8
        } else if number == 9 {
            return .iconNumber9
        } else {
            return .iconNumber0
        }
    }
}

