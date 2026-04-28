//
//  UserModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

public extension SiSYPHEAuth {
    class UserModel: Codable {
        /// 用户ID
        var id: String?
        /// 用户详细信息
        var accountResponse: Account?
        /// 用户编码
        var userCode: String?
        /// 卡号
        var cardCode: String?
        /// 未知字段
        var businessDTO: Business?
        /// 头像
        var avatarUrl: String?
        /// 昵称
        var nickName: String?
        /// 账户状态
        var status: AccountStatus?
        /// 存储冻结时长
        var freezeDuration: String?
        /// 剩余冻结时长，单位天
        var remainFreezeDuration: String?
        /// 解除冻结时间
        var freezeEndTime: String?
        /// 备注
        var memo: String?
        /// 用户身份认证信息
        var userIdentityInfoDtos: [InfoDot]?
        /// 注册时间
        var registerTime: String?
        /// 第三方登录信息
        var accountThirdPartRelResponses: [ThirdPartInfo]?

        /// 用户详细信息
        class Account: Codable {
            /// 用户ID
            var id: String?
            /// 西西弗唯一ID
            var xxfId: String?
            /// 手机区号
            var phoneAreaCode: PhoneAreaCode?
            /// 手机号
            var phone: String?
            /// 注册时间
            var registerTime: String?
            /// 姓名
            var name: String?
            /// 性别
            var gender: SiSYPHEAuth.Gender?
            /// 密码
            var password: String?
            /// 密码设置状态
            var passwordState: PassWordState?
            /// 生日
            var birthDate: String?
            /// 账号状态
            var status: AccountStatus?
            /// 城市名称
            var cityName: String?
            /// 城市编码
            var cityCode: String?
            /// 用户是否实名认证：NO-否，YES-是
            var realNameAuth: String?
            
            /// 密码设置状态
            enum PassWordState: String, Codable {
                /// 已设置
                case setted = "SETTED"
                /// 未设置
                case unset = "UNSET"
            }
        }

        /// 未知字段
        class Business: Codable {
            var addTime: String?
            var businessCode: String?
            var businessName: String?
            var businessPrefix: String?
            var defaultAvatarUrl: String?
            var description: String?
        }

        /// 账户状态
        enum AccountStatus: String, Codable {
            /// 正常
            case normal = "NORMAL"
            /// 冻结
            case freezed = "FREEZED"
            /// 注销
            case writeOff = "WRITE_OFF"
        }

        /// 用户身份认证信息
        class InfoDot: Codable {
            var id: String?
            var identityCode: String?
            var identityDesc: String?
            var userCode: String?
        }

        class ThirdPartInfo: Codable {
            var id: String?
            var thirdPartType: ThirdParty?
            var thirdPartId: String?
            var openId: String?
            var nickName: String?
            var avatarUrl: String?
            var xxfId: String?
        }

        
        var json: [String: Any] {
            let encoder = JSONEncoder()
            let data = try? encoder.encode(self)
            let dict = try? JSONSerialization.jsonObject(with: data!, options: .allowFragments) as? [String: Any]
            return dict ?? [:]
        }
        
        var jsonString: String? {
            let encoder = JSONEncoder()
            let data = try? encoder.encode(self)
            return String(data: data!, encoding: .utf8)
        }
    }
    
}

internal extension SiSYPHEAuth.UserModel {

    class func save(_ userModel: SiSYPHEAuth.UserModel) {
        
    }
}

