//
//  SiSYPHEAuth.swift
//  SiSYPHEAuth
//
//  Created by trimaximus on 2020/9/11.
//  Copyright © 2020 SiSYPHE. All rights reserved.
//

import Foundation
import class SensorsAnalyticsSDK.SensorsAnalyticsSDK
import let SiSYPHEBase.QNotification
import class SobotKit.ZCPlatformTools
import class SobotKit.ZCLibServer
import class SobotKit.ZCUICore
import class SobotKit.ZCIMChat

open class SiSYPHEAuth {
    public enum UserCenterNotificationKey {
        /// 登录失效通知
        case userCenterLoginForbiden
        /// 用户信息改变
        case userInfoChanged
        /// 用户登录
        case userLogin
        /// 用户登出
        case userLogout
        /// 用户登陆 并成功获取用户信息
        case userLoginInfo

        var name: Notification.Name {
            switch self {
            case .userCenterLoginForbiden:
                return Notification.Name("sisyPheAgainUserLogin")
            case .userInfoChanged:
                return Notification.Name("SiSYPHEUserInfoChanged")
            case .userLogin:
                return Notification.Name("SiSYPHEUserLogin")
            case .userLogout:
                return Notification.Name("SiSYPHEUserLogout")
            case .userLoginInfo:
                return Notification.Name("SiSYPHEUserLoginInfo")
            }
        }
    }

    public enum Environment {
        case develop
        case test
        case large
        case preProd
        case product
    }

    public enum ThirdParty: String, Codable {
        case wechat = "WEIXIN"
        case weibo = "WEIBO"
        case apple = "APPLEID"
        case miniApp = "WEIXIN_MINI_APPS"
        case unknown

        public init?(rawValue: String) {
            switch rawValue {
            case "WEIXIN":
                self = .wechat
            case "WEIBO":
                self = .weibo
            case "APPLEID":
                self = .apple
            case "WEIXIN_MINI_APPS":
                self = .miniApp
            default:
                self = .unknown
            }
        }
    }

    public enum Gender: String, Codable {
        case unknown = "UNKNOWN"
        case male = "MALE"
        case female = "FEMALE"

        public var displayText: String {
            switch self {
            case .male:
                return "男"
            case .female:
                return "女"
            default:
                return "未知"
            }
        }
    }

    /// 滑块业务类型
    public enum SMSCodeType: String, Codable {
        /// ==============================短信验证
        /// 登录
        case signIn = "LOGIN"
        /// 密码登录
        case passwordSignIn = "PASSWORD_LOGIN"
        /// 找回密码
        case retrievePassword = "RETRIEVE_PASSWORD"
        /// 修改密码
        case changePassword = "CHANGE_PASSWORD"
        /// 注销用户
        case writeOff = "WRITEOFF_USER"
        /// 绑定手机号
        case bind = "BINDING_USER"
        /// ==========================账户中心实名
        ///  用户实名认证
        case realName = "REAL_NAME"
        ///  更换账户实名信息
        case modifyRealName = "MODIFY_REALNAME"
        /// ==========================文化活动实名
        case addApplier = "ADDAPPLIER"
    }

    public enum PhoneAreaCode: String, Codable {
        case mainland = "0086"
        case hk = "0852"
        case macao = "0853"
        case taiwan = "0886"

        public var displayText: String {
            return "+" + self.rawValue.replacingOccurrences(of: "0", with: "")
        }

        public var areaText: String {
            switch self {
            case .mainland:
                return "中国大陆"
            case .hk:
                return "中国香港"
            case .macao:
                return "中国澳门"
            case .taiwan:
                return "中国台湾"
            }
        }
    }

    /// SDK运行环境
    public static var environment = Environment.product
    /// 使用SDK的应用id
    public private(set) static var xxfAppId = ""
    /// 注册来源编号
    public private(set) static var xxfAppRegisterOriginId = "1000"
    /// 持久化
    private static let userDefaults = UserDefaults(suiteName: "SiSYPHEAuth")
    /// 用户是否已经登录
    open class var isSignIn: Bool {
        return self.token.count > 0
    }

    /// 用户token
    open class var token: String {
        get {
            return self.userDefaults?.string(forKey: "token") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "token")
            if newValue.count <= 0 {
                // 用户登出
                NotificationCenter.default.post(
                    name: UserCenterNotificationKey.userLogout.name, object: nil)
            }
        }
    }

    /// 微信AppId
    open private(set) class var wechatAppId: String {
        get {
            return self.userDefaults?.string(forKey: "wechatAppId") ?? "wxe40ca4c5e31d20d8"
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "wechatAppId")
        }
    }

    /// 微信状态
    open private(set) class var wechatState: String {
        get {
            return self.userDefaults?.string(forKey: "wechatState") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "wechatState")
        }
    }

    /// 微信能力范围？
    open private(set) class var wechatScope: String {
        get {
            return self.userDefaults?.string(forKey: "wechatScope") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "wechatScope")
        }
    }

    /// 用户信息模型
    public private(set) static var userModel: UserModel? {
        didSet {
            var data: Data?
            if let model = self.userModel {
                self.mobile = model.accountResponse?.phone ?? ""
                self.areaCode = model.accountResponse?.phoneAreaCode ?? .mainland
                data = try? JSONEncoder().encode(model)
            }
            Cache.save(data: data, forKey: .user)
        }
    }

    /// 最后一次验证码获取时间
    open private(set) class var latestSMSCodeTime: Date {
        get {
            return self.userDefaults?.value(forKey: "latestSMSCodeTime") as? Date
                ?? Date(timeIntervalSince1970: 0)
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "latestSMSCodeTime")
        }
    }

    /// 用户手机号（用于登录相关缓存）
    open class var mobile: String {
        get {
            return self.userDefaults?.string(forKey: "mobile") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "mobile")
        }
    }

    /// 加密手机号（省略中间4位）
    open class var encryptedMobile: String {
        var encryption = self.mobile.replacingOccurrences(of: " ", with: "").replacingOccurrences(
            of: "\n", with: "")
        if encryption.count > 0 {
            let startIndex = encryption.index(encryption.startIndex, offsetBy: 3)
            let endIndex = encryption.index(encryption.startIndex, offsetBy: min(6, encryption.count - 1))
            encryption = encryption.replacingCharacters(in: startIndex ... endIndex, with: "****")
        }
        return encryption
    }

    /// 用户手机区号（用于登录相关缓存）
    open private(set) class var areaCode: PhoneAreaCode {
        get {
            let rawValue = self.userDefaults?.string(forKey: "areaCode") ?? ""
            return PhoneAreaCode(rawValue: rawValue) ?? .mainland
        }
        set {
            self.userDefaults?.setValue(newValue.rawValue, forKey: "areaCode")
        }
    }

    /// 用户积分（外部接入，后续替换）
    open class var integral: Int {
        get {
            return self.userDefaults?.integer(forKey: "integral") ?? 0
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "integral")
        }
    }

    /// 积分开通时间
    open class var openTime: String {
        get {
            return self.userDefaults?.string(forKey: "openTime") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "openTime")
        }
    }

    /// 是否绑定微信
    open class var bindWechat: Bool {
        guard let array = self.userModel?.accountThirdPartRelResponses else { return false }
        return array.contains(where: { $0.thirdPartType == ThirdParty.wechat })
    }

    /// 是否绑定苹果
    open class var bindApple: Bool {
        guard let array = self.userModel?.accountThirdPartRelResponses else { return false }
        return array.contains(where: { $0.thirdPartType == ThirdParty.apple })
    }

    /// 用户编码（用于重复登录时判定是否为同一用户）
    open class var userCode: String {
        get {
            return self.userDefaults?.string(forKey: "userCode") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "userCode")
        }
    }

    open class var realNameAuthentication: Bool {
        get {
            guard let authentication = self.userModel?.accountResponse?.realNameAuth else { return false }
            return authentication == "YES"
        }
        set {
            self.userModel?.accountResponse?.realNameAuth = newValue ? "YES" : "NO"
        }
    }

    /// 是否可以一键登录
    public static var oneLoginEnable = false

    open private(set) class var oneLoginAppId: String {
        get {
            self.userDefaults?.string(forKey: "oneLoginAppId") ?? ""
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "oneLoginAppId")
        }
    }

    public static var firstTimeSignIn = false

    open class func register(
        xxfAppId: String, wechatHandler: (() -> Void)? = nil, oneLoginHandler: (() -> Void)? = nil
    ) {
        self.xxfAppId = xxfAppId
        if self.isSignIn {
            self.loadUserInfo()
            if let userData = Cache.loadData(forKey: .user) {
                self.userModel = try? JSONDecoder().decode(UserModel.self, from: userData)
            }
        }

        if self.wechatAppId.count > 0 {
            wechatHandler?()
        }
        self.loadWechatParameters(completion: { result, _ in
            if result {
                wechatHandler?()
            }
        })

        if self.oneLoginAppId.count > 0 {
            oneLoginHandler?()
        }
        self.queryAppInfo(completion: { result, _ in
            if result {
                oneLoginHandler?()
            }
        })
    }
    
    class func loadLocalUserInfo() {
        if let userData = Cache.loadData(forKey: .user) {
            self.userModel = try? JSONDecoder().decode(UserModel.self, from: userData)
        }
    }

    /// 绑定苹果ID
    /// - Parameters:
    ///   - identityToken: 身份标识
    ///   - userId: 苹果用户唯一标识符
    ///   - completion: 返回回调
    open class func bindAppleID(
        identityToken: String, userId: String, completion: ((Bool, Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "userID": userId, "identityToken": identityToken, "xxfAppId": SiSYPHEAuth.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
        ]

        QNetworking.requestAuth(AuthAPI.bindAppleID(parameters: parameters).mapi) { response in
            if response.code == .success {
                var thirdPartArray =
                    self.userModel?.accountThirdPartRelResponses ?? [UserModel.ThirdPartInfo]()
                let info = UserModel.ThirdPartInfo()
                info.thirdPartType = .apple
                thirdPartArray.append(info)
                self.userModel?.accountThirdPartRelResponses = thirdPartArray
            }
            completion?(
                response.code == .success, response.code == .bindThirdPartOther, response.message)
        }
    }

    /// 获取一件登录AppId
    /// - Parameter completion: 返回回调（true：可使用appId, false：错误处理）
    class func queryAppInfo(completion: ((Bool, String) -> Void)? = nil) {
        QNetworking.requestAuth(AuthAPI.queryAppInfo(parameters: ["xxfAppId": SiSYPHEAuth.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]).mapi) { response in
            if response.code == .success {
                if let data = response.data as? [String: Any],
                   let appId = data["appId"] as? String,
                   let enable = data["enabled"] as? Bool {
                    self.oneLoginAppId = appId
                    self.oneLoginEnable = enable
                    completion?(true, response.message)
                    return
                }
            }
            completion?(false, response.message)
        }
    }

    /// 一键登录
    /// - Parameters:
    ///   - authCode: 授权码
    ///   - proccessId: 流水号
    ///   - oneLoginToken: 运营商token
    ///   - completion: 返回回调
    class func signIn(
        authCode: String, proccessId: String, oneLoginToken: String,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "authCode": authCode, "processId": proccessId, "token": oneLoginToken,
            "xxfAppId": SiSYPHEAuth.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
        ]
        QNetworking.requestAuth(AuthAPI.signIn(parameters: parameters).mapi) { response in
            if let token = response.data as? String {
                self.token = token
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 解绑第三方
    /// - Parameters:
    ///   - thirdParty: 第三方类型
    ///   - completion: 返回回调
    open class func unbinding(thirdParty: ThirdParty, completion: ((Bool, String) -> Void)? = nil) {
        let parameters = ["thirdPartType": thirdParty.rawValue]
        QNetworking.requestAuth(AuthAPI.unbinding(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.userModel?.accountThirdPartRelResponses?.removeAll(where: {
                    $0.thirdPartType == thirdParty
                })
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 微信登录（已绑定用户）
    /// - Parameters:
    ///   - code: 微信返回的用户授权code
    ///   - completion: 返回回调
    open class func wechatSignIn(
        code: String, state: String, completion: ((Bool, String?, String) -> Void)? = nil
    ) {
        let parameters = [
            "state": state, "code": code, "stationCode": "CSNA00", "stationName": "线上商城_书店",
        ]
        QNetworking.requestAuth(AuthAPI.wechatSignIn(parameters: parameters).mapi) { response in
            if let token = response.data as? String {
                self.token = token
            }
            completion?(
                response.code == .success, response.code == .noneMobile ? response.message : nil,
                response.message)
        }
    }

    /// 已登录用户绑定微信
    /// - Parameters:
    ///   - code: 微信返回用户授权code
    ///   - state: 微信范围授权state
    ///   - completion: 返回回调
    open class func bindWechat(
        code: String, state: String, completion: ((Bool, Bool, String) -> Void)? = nil
    ) {
        let parameters = ["state": state, "code": code, "xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]
        QNetworking.requestAuth(AuthAPI.bindWechat(parameters: parameters).mapi) { response in
            if response.code == .success {
                var thirdPartArray =
                    self.userModel?.accountThirdPartRelResponses ?? [UserModel.ThirdPartInfo]()
                let info = UserModel.ThirdPartInfo()
                info.thirdPartType = .wechat
                thirdPartArray.append(info)
                self.userModel?.accountThirdPartRelResponses = thirdPartArray
            }
            completion?(
                response.code == .success, response.code == .bindThirdPartOther, response.message)
        }
    }

    /// 获取微信参数
    /// - Parameter completion: 返回回调
    open class func loadWechatParameters(completion: ((Bool, String) -> Void)? = nil) {
        let parameters = ["xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]
        QNetworking.requestAuth(AuthAPI.wechatParameters(parameters: parameters).mapi) { response in
            if let dictionary = response.data as? [String: Any] {
                if let appId = dictionary["appId"] as? String {
                    self.wechatAppId = appId
                }
                if let scope = dictionary["scope"] as? String {
                    self.wechatScope = scope
                }
                if let state = dictionary["state"] as? String {
                    self.wechatState = state
                }
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 获取用户信息
    /// - Parameter completion: 返回回调
    open class func loadUserInfo(completion: ((Bool, String) -> Void)? = nil) {
        QNetworking.requestAuth(AuthAPI.userInfo.mapi) { response in
            if let dictionary = response.data as? [String: Any],
               let data = try? JSONSerialization.data(
                   withJSONObject: dictionary, options: [.fragmentsAllowed]) {
                let userModel = try? JSONDecoder().decode(UserModel.self, from: data)
                self.userModel = userModel
                self.mobile = userModel?.accountResponse?.phone ?? ""
                /// 神策 用户登录 设置ID
                SensorsAnalyticsSDK.sharedInstance()?.login(userModel?.userCode ?? "")
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 通过用户号获取用户信息
    /// - Parameter completion: 返回回调
    open class func loadUserInfoByUserCode(
        userCode: String,
        completion: ((Bool, UserModel?) -> Void)? = nil
    ) {
        let parameters = ["userCode": userCode]
        QNetworking.requestAuth(AuthAPI.userInfoByUserCode(parameters: parameters).mapi) { response in
            var tempUserModel: UserModel?
            if let dictionary = response.data as? [String: Any],
               let data = try? JSONSerialization.data(
                   withJSONObject: dictionary, options: [.fragmentsAllowed]) {
                tempUserModel = try? JSONDecoder().decode(UserModel.self, from: data)
            }
            completion?(response.code == .success, tempUserModel)
        }
    }

    /// 申请修改用户信息
    /// - Parameters:
    ///   - nickname: 昵称
    ///   - avatarUrlString: 头像地址
    ///   - completion: 返回回调
    open class func applyModifyUserInfo(
        nickname: String? = nil,
        avatarUrlString: String? = nil,
        completion: ((Bool, Bool, String) -> Void)? = nil
    ) {
        var parameters = [String: Any]()
        if let validNickname = nickname,
           !validNickname.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            parameters.updateValue(validNickname, forKey: "nickName")
        }
        if let validAvatar = avatarUrlString,
           !validAvatar.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
           validAvatar.hasPrefix("http") {
            parameters.updateValue(validAvatar, forKey: "avatarUrl")
        }
        if parameters.count == 0 {
            completion?(false, false, "参数错误")
            return
        }
        QNetworking.requestAuth(AuthAPI.applyModify(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.code == .audit, response.message)
        }
    }

    /// 用户登出
    /// - Parameter completion: 返回回调
    open class func signOut(completion: ((Bool, String) -> Void)? = nil) {
        let parameters = ["xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]
        QNetworking.requestAuth(AuthAPI.signOut(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 密码登录
    /// - Parameters:
    ///   - phone: 手机号码
    ///   - phoneAreaCode: 手机区号
    ///   - password: 密码
    ///   - relCode: 第三方授权码
    ///   - completion: 返回回调
    open class func signIn(
        phone: String, phoneAreaCode: PhoneAreaCode,
        password: String, relCode: String? = nil,
        validationParameters: [String: Any]? = nil,
        completion: ((Bool, Bool, String) -> Void)? = nil
    ) {
        var parameters: [String: Any] = [
            "phone": phone, "phoneAreaCode": phoneAreaCode.rawValue,
            "plainTextPassword": password, "xxfAppId": self.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
            "stationCode": "CSNA00", "stationName": "线上商城_书店",
            "imei": QInfo.identifierNumber ?? "",
        ]
        if let validation = validationParameters {
            parameters.updateValue(validation, forKey: "validateTwiceRequest")
        }
        var api: AuthAPI
        if let authCode = relCode, !authCode.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            parameters.updateValue(authCode, forKey: "relCode")
            api = AuthAPI.signInWithBinding(parameters: parameters)
        } else {
            api = AuthAPI.passwordSignIn(parameters: parameters)
        }

        QNetworking.requestAuth(api.mapi) { response in
            if let token = response.data as? String {
                self.token = token
            }
            let needCaptch = response.code == .signInLimited
            completion?(response.code == .success, needCaptch, response.message)
        }
    }

    /// 短信验证码登录
    /// - Parameters:
    ///   - phone: 手机号
    ///   - phoneAreaCode: 手机区号
    ///   - smsCode: 短信验证码
    ///   - relCode: 第三方授权码
    ///   - completion: 返回回调
    open class func signIn(
        phone: String, phoneAreaCode: PhoneAreaCode,
        smsCode: String, relCode: String? = nil,
        completion: ((Bool, Bool, String) -> Void)? = nil
    ) {
        var parameters = [
            "phone": phone, "phoneAreaCode": phoneAreaCode.rawValue,
            "verificationCode": smsCode, "xxfAppId": self.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
            "stationCode": "CSNA00", "stationName": "线上商城_书店",
        ]
        var api: AuthAPI
        if let authCode = relCode, !authCode.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            parameters.updateValue(authCode, forKey: "relCode")
            api = AuthAPI.signInWithBinding(parameters: parameters)
        } else {
            api = AuthAPI.smsCodeSignIn(parameters: parameters)
        }
        QNetworking.requestAuth(api.mapi) { response in
            if let token = response.data as? String {
                self.token = token
            }
            completion?(response.code == .success, response.code == .bindPhoneOther, response.message)
        }
    }

    /// 苹果登录
    /// - Parameters:
    ///   - identityToken: 身份标识
    ///   - userID: 苹果用户唯一标识符
    ///   - completion: 返回回调
    open class func appleSignIn(
        identityToken: String, userID: String, completion: ((Bool, String?, String) -> Void)? = nil
    ) {
        let parameters = [
            "identityToken": identityToken, "userID": userID,
            "stationCode": "CSNA00", "stationName": "线上商城_书店",
            "xxfAppId": self.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
        ]
        QNetworking.requestAuth(AuthAPI.appleSignIn(parameters: parameters).mapi) { response in
            if let token = response.data as? String {
                self.token = token
            }
            completion?(
                response.code == .success, response.code == .noneMobile ? response.message : nil,
                response.message)
        }
    }

    /// 修改手机号
    /// - Parameters:
    ///   - phone: 新手机号
    ///   - phoneAreaCode: 手机区号
    ///   - smsCode: 短信验证码
    ///   - completion: 返回回调
    open class func changePhone(
        phone: String, phoneAreaCode: PhoneAreaCode, smsCode: String,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "phone": phone,
            "phoneAreaCode": phoneAreaCode.rawValue,
            "verificationCode": smsCode,
            "xxfAppId": self.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
        ]
        QNetworking.requestAuth(AuthAPI.changePhone(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 给原手机发送验证码
    /// - Parameter completion: 返回回调
    open class func sendSMSCodeToOrigin(completion: ((Bool, String) -> Void)? = nil) {
        QNetworking.requestAuth(AuthAPI.codeToOrigin.mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 验证原手机
    /// - Parameters:
    ///   - code: 短信验证码
    ///   - completion: 返回回调
    open class func verifyOriginPhone(
        code: String, completion: ((Bool, String?, String) -> Void)? = nil
    ) {
        let parameters = ["verificationCode": code]
        QNetworking.requestAuth(AuthAPI.verifyOriginCode(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.data as? String, response.message)
        }
    }

    /// 给新手机发送验证码
    /// - Parameters:
    ///   - phone: 新手机号
    ///   - phoneAreaCode: 新手机区号
    ///   - sign: 令牌
    ///   - completion: 返回回调
    open class func sendSMSCodeToNew(
        phone: String, phoneAreaCode: PhoneAreaCode, sign: String,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = ["phone": phone, "phoneAreaCode": phoneAreaCode.rawValue, "sign": sign]
        QNetworking.requestAuth(AuthAPI.codeToNew(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 修改用户基础信息
    /// - Parameters:
    ///   - birthday: 生日yyyy-MM-dd
    ///   - gender: 性别
    ///   - name: 姓名
    ///   - completion: 返回回调
    open class func modifyUserInfo(
        birthday: String? = nil, gender: Gender? = nil, name: String? = nil,
        cityName: String? = nil, cityCode: String? = nil,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        var parameters = [String: Any]()
        if let validBirthday = birthday,
           !validBirthday.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            parameters.updateValue(validBirthday, forKey: "birthDate")
        }
        if let validGender = gender {
            parameters.updateValue(validGender.rawValue, forKey: "gender")
        }
        if let validName = name, !validName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            parameters.updateValue(validName, forKey: "name")
        }
        if let cityName = cityName, let cityCode = cityCode, !cityName.isEmpty, !cityCode.isEmpty {
            parameters.updateValue(cityName, forKey: "cityName")
            parameters.updateValue(cityCode, forKey: "cityCode")
        }
        if parameters.count == 0 {
            completion?(false, "参数错误")
            return
        }
        parameters.updateValue(self.xxfAppId, forKey: "xxfAppId")
        parameters.updateValue(SiSYPHEAuth.xxfAppRegisterOriginId, forKey: "xxfAppRegisterOriginId")

        QNetworking.requestAuth(AuthAPI.modifyInfo(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let validBirthday = birthday,
                   !validBirthday.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    self.userModel?.accountResponse?.birthDate = validBirthday
                }
                if let validGender = gender {
                    self.userModel?.accountResponse?.gender = validGender
                }
                if let validName = name,
                   !validName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    self.userModel?.accountResponse?.name = validName
                }
                if let cityName = cityName, let cityCode = cityCode {
                    self.userModel?.accountResponse?.cityName = cityName
                    self.userModel?.accountResponse?.cityCode = cityCode
                }
                if let user = self.userModel, let data = try? JSONEncoder().encode(user) {
                    Cache.save(data: data, forKey: .user)
                }
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 新重置密码
    /// - Parameters:
    ///   - token: 短信验证码Token
    ///   - password: 新密码
    ///   - completion: 返回回调
    open class func resetPassword(
        token: String, password: String,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "token": token,
            "password": password,
            "xxfAppId": self.xxfAppId,
        ]
        QNetworking.requestAuth(AuthAPI.resetPassword(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 修改密码
    /// - Parameters:
    ///   - password: 密码
    ///   - smsCode: 短信验证码
    ///   - completion: 返回回调
    open class func modifyPassword(
        password: String, smsCode: String, completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = ["password": password, "verificationCode": smsCode, "xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]
        QNetworking.requestAuth(AuthAPI.modifyPassword(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 发送验证码
    /// - Parameters:
    ///   - phone: 手机号
    ///   - phoneAreaCode: 手机区号
    ///   - type: 验证码业务类型
    ///   - completion: 返回回调
    open class func sendSMSCode(
        phone: String,
        phoneAreaCode: PhoneAreaCode,
        type: SMSCodeType,
        validationParameters: [String: Any]? = nil,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        var parameters: [String: Any] = [
            "phone": phone, "phoneAreaCode": phoneAreaCode.rawValue, "codeType": type.rawValue,
        ]
        if type != .passwordSignIn {
            if let validation = validationParameters {
                parameters.updateValue(validation, forKey: "validateTwiceRequest")
            }
        }
        QNetworking.requestAuth(AuthAPI.sendSMSCode(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.latestSMSCodeTime = Date()
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 验证验证码
    /// - Parameters:
    ///   - phone: 手机号
    ///   - phoneAreaCode: 手机区号
    ///   - type: 验证码业务类型
    ///   - code: 验证码
    ///   - completion: 返回回调
    open class func verifySMSCode(
        phone: String, phoneAreaCode: PhoneAreaCode, type: SMSCodeType, code: String,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "phone": phone, "phoneAreaCode": phoneAreaCode.rawValue, "codeType": type.rawValue,
            "verificationCode": code,
        ]
        QNetworking.requestAuth(AuthAPI.codeVerification(parameters: parameters).mapi) { response in
            if response.code == .success {
                completion?(true, response.data as? String ?? "")
            } else {
                completion?(false, response.message)
            }
        }
    }

    /// 获取行为验证参数
    /// - Parameters:
    ///   - scene: 使用场景
    ///   - completion: 返回回调
    open class func registerCaptcha(
        scene: SMSCodeType, completion: ((Bool, [String: Any]?, String) -> Void)? = nil
    ) {
        let parameters: [String: Any] = ["app": "iOS", "clientType": "APP", "scene": scene.rawValue]
        QNetworking.requestAuth(CaptchaAPI.register(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.data as? [String: Any], response.message)
        }
    }

    /// 验证手机号是否合法
    /// - Parameters:
    ///   - phone: 手机号
    ///   - phoneAreaCode: 手机区号
    ///   - completion: 返回回调
    open class func checkPhone(
        phone: String, phoneAreaCode: PhoneAreaCode, completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = ["phone": phone, "phoneAreaCode": phoneAreaCode.rawValue]
        QNetworking.requestAuth(AuthAPI.checkPhone(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 账号注销检查项
    /// - Parameter completion: 返回回调
    open class func cancellationChecklist(completion: ((Bool, [String: Any]?, String) -> Void)? = nil)
    {
        QNetworking.requestAuth(AuthAPI.cancellationChecklist.mapi) { response in
            completion?(response.code == .success, response.data as? [String: Any], response.message)
        }
    }

    /// 提交注销申请信息
    /// - Parameters:
    ///   - reason: 注销原因
    ///   - smsCode: 短信验证码
    ///   - completion: 返回回调
    open class func cancellationApply(
        reason: String, smsCode: String, completion: ((Bool, String) -> Void)? = nil
    ) {
        let parameters = [
            "reason": reason, "verificationCode": smsCode, "phone": self.mobile,
            "xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
            "phoneAreaCode": self.areaCode.rawValue, "codeType": SMSCodeType.writeOff.rawValue,
        ]
        QNetworking.requestAuth(AuthAPI.cancellationApply(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 获取当前注销申请状态
    /// - Parameter completion: 返回回调
    open class func fetchCancellationStatus(
        completion: ((Bool, [String: Any]?, String) -> Void)? = nil
    ) {
        QNetworking.requestAuth(AuthAPI.currentApply.mapi) { response in
            completion?(response.code == .success, response.data as? [String: Any], response.message)
        }
    }

    /// 获取账号登录信息
    /// - Parameter completion: 返回回调
    open class func fetchSignInInfo(completion: ((Bool) -> Void)? = nil) {
        QNetworking.requestAuth(AuthAPI.signInInfo(parameters: ["xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]).mapi) { response in
            if let dictionary = response.data as? [String: Any],
               let firstTimeSignIn = dictionary["isFirstLogin"] as? Bool {
                self.firstTimeSignIn = firstTimeSignIn
            }
            completion?(self.firstTimeSignIn)
        }
    }

    open class func submitRegistrationInfo(
        avatarURLString: String? = nil, nickname: String? = nil,
        gender: Gender = .unknown, birthday: String? = nil,
        cityName: String? = nil, cityCode: String? = nil,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        var parameters: [String: Any] = ["xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId]
        if let urlString = avatarURLString, !urlString.isEmpty {
            parameters["avatarUrl"] = urlString
        }
        if let name = nickname, !name.isEmpty {
            parameters["nickName"] = name
        }
        if gender != .unknown {
            parameters["gender"] = gender.rawValue
        }
        if let birthday = birthday, !birthday.isEmpty {
            parameters["birthDate"] = birthday
        }
        if let name = cityName, let code = cityCode, !name.isEmpty && !code.isEmpty {
            parameters["cityName"] = name
            parameters["cityCode"] = code
        }
        QNetworking.requestAuth(AuthAPI.registrationInfo(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.loadUserInfo()
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 获取账号实名信息
    /// - Parameter completion: 返回回调
    open class func loadRealNameInfo(completion: ((RealName?, String) -> Void)? = nil) {
        QNetworking.requestAuth(AuthAPI.realNameInfo.mapi) { response in
            var realName: RealName?
            if response.code == .success {
                if let dictionary = response.data as? [String: Any],
                   let data = try? JSONSerialization.data(
                       withJSONObject: dictionary, options: [.fragmentsAllowed]) {
                    realName = try? JSONDecoder().decode(RealName.self, from: data)
                }
            }
            completion?(realName, response.message)
        }
    }

    /// 实名认证
    /// - Parameters:
    ///   - method: 证件类型
    ///   - name: 姓名
    ///   - number: 证件号
    ///   - completion: 返回回调
    open class func realNameAuthentication(
        by method: RealName.Method, name: String, number: String,
        validationParameters: [String: Any]? = nil,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        var parameters: [String: Any] = [
            "method": method.rawValue, "realName": name,
            "authCode": number, "xxfAppId": self.xxfAppId,
            "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
            "terminal": "APP",
        ]
        if let validation = validationParameters {
            parameters.updateValue(validation, forKey: "validateTwiceRequest")
        }
        QNetworking.requestAuth(AuthAPI.realNameAuthentication(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.userModel?.accountResponse?.realNameAuth = "YES"
            }
            completion?(response.code == .success, response.message)
        }
    }

    /// 更换实名认证信息
    /// - Parameters:
    ///   - method: 证件类型
    ///   - name: 姓名
    ///   - number: 证件号
    ///   - completion: 返回回调
    open class func realNameModification(
        by method: RealName.Method, name: String, number: String,
        validationParameters: [String: Any]? = nil,
        completion: ((Bool, String) -> Void)? = nil
    ) {
        var parameters: [String: Any] = [
            "method": method.rawValue, "realName": name,
            "authCode": number, "xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId,
            "terminal": "APP",
        ]
        if let validation = validationParameters {
            parameters.updateValue(validation, forKey: "validateTwiceRequest")
        }
        QNetworking.requestAuth(AuthAPI.realNameModification(parameters: parameters).mapi) { response in
            completion?(response.code == .success, response.message)
        }
    }

    /// 删除实名信息
    /// - Parameter completion: 返回回调
    open class func realNameDelete(completion: ((Bool, String) -> Void)? = nil) {
        let parameters = ["xxfAppId": self.xxfAppId, "xxfAppRegisterOriginId": SiSYPHEAuth.xxfAppRegisterOriginId, "terminal": "APP"]
        QNetworking.requestAuth(AuthAPI.realNameDelete(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.userModel?.accountResponse?.realNameAuth = "NO"
            }
            completion?(response.code == .success, response.message)
        }
    }

    open class func clear() {
        self.token = ""
        self.userModel = nil
        self.integral = 0
        self.openTime = ""
    }

    open class func save() {
        var data: Data?
        if let model = self.userModel {
            self.mobile = model.accountResponse?.phone ?? ""
            self.areaCode = model.accountResponse?.phoneAreaCode ?? .mainland
            data = try? JSONEncoder().encode(model)
        }
        Cache.save(data: data, forKey: .user)
    }
    
    // app退出登录
    class func logout(_ linkHome: Bool = true, _ completion: (() -> Void)? = nil) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.signOut(completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if !result {
                QToast(message: message)
            }
            completion?()
        })
        SiSYPHEAuth.logoutClearConfig()
        if linkHome {
            QLink.linkHome()
        }
    }
    
    /// 退出登录 清空一些配置
    open class func logoutClearConfig() {
        QViewModel().fetchClientId()
        if SiSYPHEAuth.isSignIn {
            SearchHistoryKit.clearAllHistory()
        }
        SiSYPHEAuth.clear()
        CardViewModel.reportCardsAgreementStatus = false
        PersonalInfo.instance.clear()
        SiSYPHEAuth.userCode = ""
        /// 神策 用户退出 清空用户ID
        SensorsAnalyticsSDK.sharedInstance()?.logout()
        /// 请空商品详情相关的缓存
        GoodsDetailData.clear()
        /// 移除亲情卡 tabbar弹窗
        SIHomeLoadConfig.sharedInstance.dismissReceiveCard()
        sessionEnd()
    }
    
    ///退出登录人工服务结束会话
    class func sessionEnd() {
        let config = ZCPlatformTools.sharedInstance()?.getPlatformInfo()?.config
        if config?.isArtificial == true {
            ZCLibServer.getLibServer()?.logOut(config)
            ZCIMChat.getZCIMChat()?.closeConnection()
            ZCUICore.getUICore()?.isSayHello = true
            ZCUICore.getUICore()?.isOffline = true
            ZCPlatformTools.sharedInstance()?.getPlatformInfo()?.config = nil
        }
    }
    
}
