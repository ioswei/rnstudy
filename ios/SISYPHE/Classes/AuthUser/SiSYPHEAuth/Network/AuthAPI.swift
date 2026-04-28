//
//  AuthAPI.swift
//  SiSYPHEAuth
//
//  Created by trimaximus on 2020/9/11.
//  Copyright © 2020 SiSYPHE. All rights reserved.
//

import Foundation
import Moya

public protocol SIAuthNetworkingProtocol: SNetworkingProtocol {
}

extension SIAuthNetworkingProtocol {
    var policy: URLRequest.CachePolicy? {
        return .useProtocolCachePolicy
    }

    var addHeaders: [String: String]? {
        return ["xxf_traffic_id": "ab82596b1c9c",
                "Content-Type": "application/json;charset=UTF-8",
        ]
    }
}

internal enum AuthAPI: SIAuthNetworkingProtocol {
    /// 账号密码登录
    case passwordSignIn(parameters: [String: Any])
    /// 手机短信验证码登录
    case smsCodeSignIn(parameters: [String: Any])
    /// 获取验证码
    case sendSMSCode(parameters: [String: Any])
    /// 绑定苹果ID
    case bindAppleID(parameters: [String: Any])
    /// 获取一键登录应用信息
    case queryAppInfo(parameters: [String: Any])
    /// 一键登录
    case signIn(parameters: [String: Any])
    /// 解绑第三方账号
    case unbinding(parameters: [String: Any])
    /// 微信登录
    case wechatSignIn(parameters: [String: Any])
    /// 微信登录参数获取
    case wechatParameters(parameters: [String: Any])
    /// 已登录用户绑定微信
    case bindWechat(parameters: [String: Any])
    /// 获取用户信息
    case userInfo
    /// 通过用户号获取用户信息
    case userInfoByUserCode(parameters: [String: Any])
    /// 申请修改用户信息
    case applyModify(parameters: [String: Any])
    /// 用户登出
    case signOut(parameters: [String: Any])
    /// 已授权再登录并绑定服务
    case signInWithBinding(parameters: [String: Any])
    /// 苹果登录
    case appleSignIn(parameters: [String: Any])
    /// 修改手机号
    case changePhone(parameters: [String: Any])
    /// 给原来手机发送验证码
    case codeToOrigin
    /// 给新手机发送验证码
    case codeToNew(parameters: [String: Any])
    /// 验证旧手机验证码
    case verifyOriginCode(parameters: [String: Any])
    /// 修改账号信息
    case modifyInfo(parameters: [String: Any])
    /// 重置密码
    case resetPassword(parameters: [String: Any])
    /// 修改密码
    case modifyPassword(parameters: [String: Any])
    /// 验证验证码
    case codeVerification(parameters: [String: Any])
    /// 验证手机号是否合法
    case checkPhone(parameters: [String: Any])
    /// 账号注销检查项
    case cancellationChecklist
    /// 账号注销申请
    case cancellationApply(parameters: [String: Any])
    /// 账号注销申请当前状态
    case currentApply
    /// 账号登录信息
    case signInInfo(parameters: [String: Any])
    /// 用户实名认证
    case realNameAuthentication(parameters: [String: Any])
    /// 用户实名信息
    case realNameInfo
    /// 更换账户实名信息
    case realNameModification(parameters: [String: Any])
    /// 删除实名认证
    case realNameDelete(parameters: [String: Any])
    /// 首次登录信息修改
    case registrationInfo(parameters: [String: Any])

    var method: Moya.Method {
        switch self {
        case .passwordSignIn,
             .smsCodeSignIn,
             .sendSMSCode,
             .bindAppleID,
             .queryAppInfo,
             .signIn,
             .unbinding,
             .wechatSignIn,
             .wechatParameters,
             .bindWechat,
             .userInfo,
             .userInfoByUserCode,
             .applyModify,
             .signOut,
             .signInWithBinding,
             .appleSignIn,
             .changePhone,
             .codeToOrigin,
             .codeToNew,
             .verifyOriginCode,
             .modifyInfo,
             .resetPassword,
             .modifyPassword,
             .codeVerification,
             .checkPhone,
             .cancellationChecklist,
             .cancellationApply,
             .currentApply,
             .signInInfo,
             .realNameAuthentication,
             .realNameModification,
             .realNameDelete,
             .registrationInfo:
            return .post
        case .realNameInfo:
            return .get
        }
    }

    var task: Task {
        switch self {
        case let .passwordSignIn(parameters),
             let .smsCodeSignIn(parameters),
             let .sendSMSCode(parameters),
             let .bindAppleID(parameters),
             let .queryAppInfo(parameters),
             let .signIn(parameters),
             let .unbinding(parameters),
             let .wechatSignIn(parameters),
             let .wechatParameters(parameters),
             let .bindWechat(parameters),
             let .userInfoByUserCode(parameters),
             let .applyModify(parameters),
             let .signOut(parameters),
             let .signInWithBinding(parameters),
             let .appleSignIn(parameters),
             let .changePhone(parameters),
             let .codeToNew(parameters),
             let .verifyOriginCode(parameters),
             let .modifyInfo(parameters),
             let .resetPassword(parameters),
             let .modifyPassword(parameters),
             let .codeVerification(parameters),
             let .checkPhone(parameters),
             let .cancellationApply(parameters),
             let .signInInfo(parameters),
             let .realNameAuthentication(parameters),
             let .realNameModification(parameters),
             let .realNameDelete(parameters),
             let .registrationInfo(parameters):
            if let data = try? JSONSerialization.data(withJSONObject: parameters, options: []) {
                return .requestData(data)
            }
            return .requestPlain
        default:
            return .requestPlain
        }
    }

    var path: String {
        switch self {
        /// 账号密码登录
        case .passwordSignIn:
            return "user-center-web/signon/password"
        /// 手机短信验证码登录
        case .smsCodeSignIn:
            return "user-center-web/signon/sms-code"
        /// 获取验证码
        case .sendSMSCode:
            return "user-center-web/verifycode/send"
        /// 绑定苹果ID
        case .bindAppleID:
            return "user-center-web/third-part/apple/signup/binding"
        /// 获取一键登录应用信息
        case .queryAppInfo:
            return "user-center-web/fast/queryAppInfo"
        /// 一键登录
        case .signIn:
            return "user-center-web/fast/signon"
        /// 解绑第三方账号
        case .unbinding:
            return "user-center-web/third-part/signup/unbinding"
        /// 微信登录
        case .wechatSignIn:
            return "user-center-web/third-part/weixin/sigon"
        /// 微信登录参数获取
        case .wechatParameters:
            return "user-center-web/third-part/weixin/sigon/code-params"
        /// 已登录用户绑定微信
        case .bindWechat:
            return "user-center-web/third-part/weixin/signup/binding"
        /// 获取用户信息
        case .userInfo:
            return "user-center-web/user/getUserInfo"
        /// 通过用户号获取用户信息
        case .userInfoByUserCode:
            return "user-center-web/user/getUserInfoByUserCode"
        /// 申请修改用户信息
        case .applyModify:
            return "user-center-web/user/usermodifyapply/apply-modify"
        /// 用户登出
        case .signOut:
            return "user-center-web/signout"
        /// 已授权再登录并绑定服务
        case .signInWithBinding:
            return "user-center-web/third-part/sigon/sms-code/with-binding-third-part"
        /// 苹果登录
        case .appleSignIn:
            return "user-center-web/third-part/apple/signon"
        /// 修改手机号
        case .changePhone:
            return "user-center-web/account/account-modify-phone/modify"
        /// 给原来手机发送验证码
        case .codeToOrigin:
            return "user-center-web/account/account-modify-phone/send-verify-code"
        /// 给新手机发送验证码
        case .codeToNew:
            return "user-center-web/account/account-modify-phone/send-verify-code-new"
        /// 验证旧手机验证码
        case .verifyOriginCode:
            return "user-center-web/account/account-modify-phone/verify"
        /// 修改账号信息
        case .modifyInfo:
            return "user-center-web/account/modify/info"
        /// 重置密码
        case .resetPassword:
            return "user-center-web/account/reset-password-by-phone-reset"
        /// 修改密码
        case .modifyPassword:
            return "user-center-web/account/update-password-by-phone"
        /// 验证验证码
        case .codeVerification:
            return "user-center-web/verifycode/check"
        /// 验证手机号是否合法
        case .checkPhone:
            return "user-center-web/Phone/Check"
        /// 账号注销检查项
        case .cancellationChecklist:
            return "user-center-web/account/write-off/precondition"
        /// 账号注销申请
        case .cancellationApply:
            return "user-center-web/account/write-off/apply"
        /// 账号注销申请当前状态
        case .currentApply:
            return "user-center-web/account/write-off/current-apply"
        /// 账号登录信息
        case .signInInfo:
            return "user-center-web/account/account-login/info"
        /// 用户实名认证
        case .realNameAuthentication:
            return "user-center-web/account/real-name-auth"
        /// 用户实名信息
        case .realNameInfo:
            return "user-center-web/account/query-real-name-auth"
        /// 更换账户实名信息
        case .realNameModification:
            return "user-center-web/account/modify-real-name-auth"
        /// 删除实名认证
        case .realNameDelete:
            return "user-center-web/account/delete-real-name-auth"
        /// 首次登录信息修改
        case .registrationInfo:
            return "user-center-web/user/usermodifyapply/apply-multi-modify"
        }
    }
}

/// 行为验证
internal enum CaptchaAPI: SIAuthNetworkingProtocol {
    var path: String {
        return "sensebot-web/register"
    }

    case register(parameters: [String: Any])

    var method: Moya.Method {
        return .post
    }

    var task: Task {
        switch self {
        case let .register(parameters):
            if let data = try? JSONSerialization.data(withJSONObject: parameters, options: []) {
                return .requestData(data)
            }
            return .requestPlain
        }
    }
}
