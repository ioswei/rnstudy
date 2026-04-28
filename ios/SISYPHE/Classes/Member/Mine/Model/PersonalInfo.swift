//
//  PersonalInfo.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum

/// 关注状态
public enum FocusStatus: Int, HandyJSONEnum {
    /// 用户本人
    case host
    /// 未关注（关注）
    case unfocused = 1
    /// 已关注
    case focused = 2
    /// 相互关注
    case mutual = 3
    /// 未登录
    case unlogin = -1
}

/// 账户状态
public enum PersonalStatus: String, HandyJSONEnum {
    /// 正常
    case normal = "NORMAL"
    /// 冻结
    case freezed = "FREEZED"
    /// 注销
    case writeOff = "WRITE_OFF"
}

class PersonalInfo: HandyJSON {
    private static let kPersonalInfo = "kPersonalInfo"

    private static var privateInstance: PersonalInfo?

    class var instance: PersonalInfo {
        get {
            if let singleton = privateInstance {
                return singleton
            } else {
                let json = QData.cache.string(forKey: kPersonalInfo)
                privateInstance = PersonalInfo.deserialize(from: json)
                return privateInstance ?? PersonalInfo()
            }
        }
        set {
            privateInstance = newValue
            QData.cache.set(string: newValue.toJSONString() ?? "", forKey: kPersonalInfo)
            SiSYPHEAuth.userModel?.avatarUrl = newValue.avatarUrl
            SiSYPHEAuth.userModel?.nickName = newValue.name
            SiSYPHEAuth.userModel?.accountResponse?.gender = newValue.genderType
            SiSYPHEAuth.save()
        }
    }

    /// 关注/被关注数量
    struct FocusAmount: HandyJSON {
        /// 关注数量
        var activeAmount = 0
        /// 被关注数量
        var passtiveAmount = 0
    }

    /// 背景图
    var backgroundImg: String?
    /// 个性签名
    var displayMessage = ""
    /// 关注/被关注数量
    var focusAmount = FocusAmount()
    /// 关注状态
    var focusStatus = FocusStatus.host
    /// 背景图ID
    var imgId: String?
    /// 勋章数量
    var medalCount = 0
    /// 用户编码
    var userCode = ""
    /// 用户昵称
    var name = ""
    /// 用户头像
    var avatarUrl = ""
    /// 用户性别
    var gender = ""
    /// 用户状态
    var status = PersonalStatus.normal
    /// 个人中心分享地址
    var shareUrl: String?
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    /// 官方认证说明
    var authDesc: String?
    /// 用户身份认证信息
    var userIdentityInfoResponses: [UserIdentityModel]?
    /// 获得的点赞数量
    var gainThumbUpQuantity = 0
    /// 动态数量
    var reviewCount = 0
    /// 性别
    var genderType: SiSYPHEAuth.Gender {
        switch gender {
        case "MALE":
            return .male
        case "FEMALE":
            return .female
        default:
            return .unknown
        }
    }

    /// 个人简介
    var brief: String {
        return displayMessage.count > 0 ? displayMessage : "这个人很懒，什么都没有介绍。"
    }

    func save() {
        QData.cache.set(string: toJSONString() ?? "", forKey: Self.kPersonalInfo)
    }

    func clear() {
        Self.instance = PersonalInfo()
    }

    // ------------------从用户中心接口取数据-----------------------
    /// 城市名称
    var cityName: String?
    /// 城市编码
    var cityCode: String?
    /// 生日 yyyy-MM-dd
    var birthDate: String?

    /// 官方
    var officialIdentityInfo: UserIdentityModel?
    /// 官方V
    var officialIdentityImageUrl = ""

    required init() {}

    func didFinishMapping() {
        if status != .writeOff {
            if (userIdentityInfoResponses?.filter({ $0.identityCode == SSIdentityCodeType.officialLogo.rawValue }))?.first != nil {
                isOfficialAccount = true
            }
        }

        officialIdentityInfo = userIdentityInfoResponses?.first(where: { $0.identityCode == SSIdentityCodeType.officialLogo.rawValue })
        if let item = officialIdentityInfo {
            officialIdentityImageUrl = item.identityIconUrl ?? ""
        }
    }
}

extension PersonalInfo {
    func shareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.shareUrl = shareUrl
        shareModel.avatarUrl = avatarUrl
        shareModel.title = "分享" + name + " 在#西西弗#的个人主页"
        shareModel.urlTitle = "@" + name + " 的个人主页"
        shareModel.desc = brief
        shareModel.name = name
        shareModel.brief = brief
        shareModel.shareType = 3
        shareModel.userCode = userCode
        shareModel.gender = genderType
        shareModel.isOfficialAccount = isOfficialAccount
        return shareModel
    }

    func userModel() -> FollowUserModel {
        let user = FollowUserModel()
        user.userCode = userCode
        user.name = name
        user.isOfficialAccount = isOfficialAccount
        return user
    }
}
