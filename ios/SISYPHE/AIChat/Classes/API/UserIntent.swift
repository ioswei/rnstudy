//
//  UserIntent.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/11.
//

import Foundation

/// 调用模型获取的用户意图，用于分类用户的意图。
/// {
/// "thought": "用户提到了作者余华的名字。",
/// "subject": "搜索作者",
/// "authors": ["余华"]
/// }
public struct UserIntent: Codable, CustomStringConvertible {
    public enum Subject: String, Codable {
        case searchBook = "搜索图书"
        case searchAuthor = "搜索作者"
        case bookRecommendation = "图书推荐"
        case appFunction = "App功能"
        case searchStore = "门店找书"
        case storeInventory = "门店库存"
        case customerService = "售后相关"
        case other = "其他"
    }
    
    var subject: Subject?
    var thought: String
    var books: [String]?
    var authors: [String]?
    var functions: [AppFunction]?
    var city: String?
    var province: String?
    
    public enum AppFunction: String, Codable {
//        case memberCode = "会员码"
//        case rewardPoints = "积分"
//        case cards = "卡包"
//        case order = "订单"
//        case coupon = "优惠券"
//        case logOn = "登录"
//        case flow = "物流 LOGISTICS"
        case memberCode = "MEMBERSHIP_CODE"
        case rewardPoints = "POINTS"
        case cards = "CARD_PACKS"
        case order = "ORDERS"
        case coupon = "COUPONS"
        case logOn = "LOGIN"
        case logistics = "LOGISTICS"
    }
    
    var prompt: String? {
        switch subject {
        case .searchBook:
            if let book = books?.first {
                return "介绍这本书：\(book)。不用再推荐其他书了。"
            }
            return nil
        case .searchAuthor:
            if let author = authors?.first {
                return "介绍这个作者：\(author)"
            }
            return nil
        case .bookRecommendation:
            return nil
        case .appFunction:
            return nil
        case .searchStore:
            return nil
        case .customerService:
            return nil
        case .other:
            return nil
        case .storeInventory:
            return nil
        case .none:
            return nil
        }
    }
    
    public var description: String {
        return
            """
            用户意图：\(thought)"
            意图主题：\(subject?.rawValue ?? "无")
            书名：\(books?.joined(separator: ", ") ?? "无")
            作者：\(authors?.joined(separator: ", ") ?? "无")
            功能：\(functions?.map { $0.rawValue }.joined(separator: ", ") ?? "无")
            城市：\(city ?? "无")
            省份：\(province ?? "无")
            """
    }
    
    var fetchSubject: String {
        switch subject {
        case .searchBook:
            return "搜索图书"
        case .searchStore:
            return "门店找书"
        case .storeInventory:
            return "门店库存"
        default:
            return "图书推荐"
        }
    }
    
}
