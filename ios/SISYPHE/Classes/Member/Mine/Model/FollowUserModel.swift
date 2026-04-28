//
//  FollowUserModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit
enum SSIdentityCodeType: String {
    case officialLogo = "SF001" // SF001官方用户
}

class FollowUserModel: HandyJSON, Equatable {
    static func == (lhs: FollowUserModel, rhs: FollowUserModel) -> Bool {
        return lhs.userCode == rhs.userCode
    }

    /// 用户头像
    var avatarUrl = ""
    /// 默认头像占位图
    var avatarPlaceholder: UIImage? {
        return genderType == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
    }

    /// 背景图
    var backgroudImg = ""
    /// 关注事件
    var createTime = ""
    /// 个性签名
    var displayMessage = ""
    var brief: String {
        if displayMessage.count > 0 {
            return displayMessage
        }
        return "这个人很懒，什么都没介绍。"
    }

    /// 关注状态
    var focusStatus = FocusStatus.unfocused
    /// 性别
    var gender = "UNKNOWN"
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

    var genderDisplayText: String {
        switch genderType {
        case .male:
            return "男"
        case .female:
            return "女"
        default:
            return "未知"
        }
    }

    /// 1-已读 0-未读
    var isRead: Int = 0
    /// 关注表ID
    var id = 0
    /// 昵称
    var name = ""
    /// 昵称(搜索模型使用  后端没有统一)
    var nickName = ""
    /// 手机号
    var phone = ""
    /// 手机区号
    var phoneAreaCode = ""
    /// 用户编码
    var userCode = ""
    /// 用户状态
    var status = PersonalStatus.normal
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    /// 用户身份认证信息
    var userIdentityInfoResponses: [UserIdentityModel]?
    /// 官方
    var officialIdentityInfo: UserIdentityModel?
    /// 官方V
    var officialIdentityImageUrl = ""
    /// v1.11.0 视频官方号认证描述
    var authDesc = ""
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

/// 用户身份认证信息
class UserIdentityModel: HandyJSON {
    /// 特殊用户编码（SF001 官方V）
    var identityCode: String?
    /// 特殊用户标识
    var identityDesc: String?
    /// 身份ID
    var identityId: String?
    /// 身份名称
    var identityName: String?
    /// 身份图标
    var identityIconUrl: String?

    required init() {}
}
