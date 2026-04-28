//
//  RealName.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

public extension SiSYPHEAuth {
    
    class RealName: Codable {
        
        /// 实名认证类型
        public enum Method: String, Codable {
            /// 身份证
            case identity = "IDENTITY_CARD"
            /// 港澳居民往来大陆通行证
            case inland = "INLAND_PASS_CARD"
            /// 台胞证
            case tw = "TAIWAN_CARD"
            /// 护照
            case passport = "PASSPORT"
            
            var description: String {
                switch self {
                case .identity:
                    return "身份证"
                case .inland:
                    return "港澳居民往来内地通行证"
                case .tw:
                    return "台胞证"
                case .passport:
                    return "护照"
                }
            }
            
            var validNumberCount: Int {
                switch self {
                case .identity:
                    return 18
                case .inland:
                    return 11
                case .tw:
                    return 10
                case .passport:
                    return 9
                }
            }
        }
        
        /// 证件号
        var authCode: String?
        /// 认证时间
        var authTime: String?
        /// 认证类型
        var method: Method?
        /// 姓名
        var realName: String?
    }
    
}
