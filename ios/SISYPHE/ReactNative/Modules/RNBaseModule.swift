//
//  RNBaseModule.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import React
import SiSYPHEUrlRoutes
import UIKit
import let SiSYPHEBase.QNotification

@objc(RNBaseModule)
class RNBaseModule: NSObject {
    @objc(navigate:query:)
    func navigate(_ path: String, query: [String: Any]) -> Bool {
        routeToURL(path, query) != nil
    }

    @objc
    func push(_ module: String, initialProperties: [AnyHashable: Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.navigationController?.pushViewController(viewController)
    }

    @objc
    func present(_ module: String, initialProperties: [AnyHashable: Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.present(viewController, animated: true)
    }

    @objc
    func integer(forKey key: String) -> NSNumber {
        NSNumber(value: UserDefaults.standard.integer(forKey: key))
    }

    @objc
    func set(_ value: Any?, forKey key: String) {
        UserDefaults.standard.set(value, forKey: key)
    }

    @objc
    func constantsToExport() -> [String: Any]! {
        return ["someKey": "someValue"]
    }

    @objc
    static func requiresMainQueueSetup() -> Bool {
        return true
    }
}

@objc(Route)
class Route: NSObject {
    @objc(navigate:query:)
    func navigate(_ path: String, query: [String: Any]) -> Bool {
        routeToURL(path, query) != nil
    }

    @objc
    func push(_ module: String, initialProperties: [AnyHashable: Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.navigationController?.pushViewController(viewController)
    }

    @objc
    func present(_ module: String, initialProperties: [AnyHashable: Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.present(viewController, animated: true)
    }

    @objc
    func back() {
        UIViewController.topMost?.navigationController?.popViewController()
    }

    @objc
    func constantsToExport() -> [String: Any]! {
        return ["someKey": "someValue"]
    }

    @objc
    static func requiresMainQueueSetup() -> Bool {
        return true
    }
}

@objc(FunctionModule)
class FunctionModule: NSObject {
    enum ProtocolType: String {
        /**
         * 用户协议
         */
        case UserProtocol

        /**
         * 隐私政策
         */
        case UserPrivacy

        /**
         * 第三方共享清单
         */
        case ThirdSdk

        /**
         * 收集个人信息清单
         */
        case PersonSdk

        /**
         * 注销须知
         */
        case LogoutProtocol

        /**
         * 社区公约
         */
        case Community

        /**
         * 常见问题
         */
        case AskQuestion
    }

    /// 获取协议
    /// - Parameter callback: 数据回调
    @objc(getH5Protocol:callback:)
    func getH5Protocol(_ protocolType: String, callback: @escaping RCTResponseSenderBlock) {
        let type = ProtocolType(rawValue: protocolType)
        switch type {
        case .UserProtocol:
            callback([QWebUrl.userProtocol])
        case .UserPrivacy:
            callback([QWebUrl.userPrivacy])
        case .ThirdSdk:
            callback([QWebUrl.thirdPart])
        case .PersonSdk:
            callback([QWebUrl.collectionInfo])
        case .LogoutProtocol:
            callback([QWebUrl.logoutAgreement])
        case .Community:
            callback([QWebUrl.communityConvention])
        case .AskQuestion:
            callback([QWebUrl.askQuestion])
        case nil:
            break
        }
    }

    /// 注销账号
    @objc(cancelAccount)
    func cancelAccount() {
        let cancellationViewModel = CancellationViewModel()
        cancellationViewModel.status.subscribe(onNext: { status in
            switch status {
            case .none, .reject, .revoke:
                routeToURL(SiSYPHEURLPathMap.routeLogoutAccount.rawValue, ["isRejected": status == .reject])
            case .waiting:
                routeToURL(SiSYPHEURLPathMap.routeLogoutAccount2Successfully.rawValue)
            case .success:
                CommonAlertView.exp_show("账号已被系统注销", nil, nil, "关闭") { _ in
                    SiSYPHEAuth.logout()
                }
            }
        }).disposed(by: rx.disposeBag)
        cancellationViewModel.fetchCancellationStatus()
    }

    /// 账号安全获取数据
    /// - Parameter callback: 数据回调
    @objc(getAccountSecurityData:)
    func getAccountSecurityData(callback: @escaping RCTResponseSenderBlock) {
        var passwordState = false
        let info = SiSYPHEAuth.userModel?.accountResponse
        if info?.passwordState == .setted {
            passwordState = true
        }
        callback([["phone": "\(SiSYPHEAuth.areaCode.displayText) \(SiSYPHEAuth.encryptedMobile)",
                   "passwordState": "\(passwordState)",
                   "realNameAuthenticationState": "\(SiSYPHEAuth.realNameAuthentication)",
                   "weChat": "\(SiSYPHEAuth.bindWechat)",
                   "apple": "\(SiSYPHEAuth.bindApple)"]])
    }
    
    /// 绑定微信
    /// - Parameter callback: 回调
    @objc(accountSecurityBindWeChat:)
    func accountSecurityBindWeChat(callback: @escaping RCTResponseSenderBlock) {
        let viewModel = QSafeViewModel()
        viewModel.refreshObject.subscribe(onNext: { _ in
            callback([["wechat": SiSYPHEAuth.bindWechat]])
        }).disposed(by: rx.disposeBag)
        if SiSYPHEAuth.bindWechat {
            let content = "是否确认解绑微信"
            let alertView = QTwoBtnAlert(content: content) {
                viewModel.unbindWechat()
            }
            alertView.show()
        } else {
            viewModel.bindWechat()
        }
    }
    
    /// 绑定苹果
    /// - Parameter callback: 回调
    @objc(accountSecurityBindApple:)
    func accountSecurityBindApple(callback: @escaping RCTResponseSenderBlock) {
        let viewModel = QSafeViewModel()
        viewModel.refreshObject.subscribe(onNext: { _ in
            callback([["apple": SiSYPHEAuth.bindApple]])
        }).disposed(by: rx.disposeBag)
        if SiSYPHEAuth.bindApple {
            let content = "是否确认解绑苹果"
            let alertView = QTwoBtnAlert(content: content) {
                viewModel.unbindApple()
            }
            alertView.show()
        } else {
            viewModel.bindApple()
        }
    }
    
    /// 拨打电话
    /// - Parameter phoneNumber: 电话号码
    @objc(call:)
    func call(phoneNumber: String) {
        // 确保号码是一个可以打电话的URL
        guard let url = URL(string: "tel://\(phoneNumber)"), UIApplication.shared.canOpenURL(url) else {
            debugPrint("无法拨打电话")
            return
        }
        // 打开URL，这将触发拨打电话
        UIApplication.shared.open(url, options: [:], completionHandler: nil)
    }

    /// 获取版本号
    /// - Parameter callback: 回调
    @objc(getVersion:)
    func getVersion(callback: @escaping RCTResponseSenderBlock) {
        let version = QInfo.version ?? ""
        callback([version])
    }

    /// 选择手机区域
    /// - Parameter callback: 回调
    @objc(openAreaPhoneDialog:callback:)
    func openAreaPhoneDialog(areaCode: String, callback: @escaping RCTResponseSenderBlock) {
        guard let areaCode = SiSYPHEAuth.PhoneAreaCode(rawValue: areaCode) else { return }
        let actionSheet = PhoneAreaCodeActionSheet()
        actionSheet.show(selectedCode: areaCode, selectionClosure: { resultCode in
            callback([resultCode])
        })
    }

    /// 选择区域
    /// - Parameter callback: 回调
    @objc(openAreaDialog:)
    func openAreaDialog(callback: @escaping RCTResponseSenderBlock) {
        let regionComponent = RegionSelectionComponent().then { [weak self] component in
            guard let self = self else { return }
            component.regionSelected = { [weak self] address in
                guard let self = self else { return }
                if let dic = address.toJSON() {
                    callback([self.dealDic(dic: dic)])
                }
            }
        }
        regionComponent.show()
    }

    /// 打开 Native 端检查更新弹窗
    /// - Parameter params: 暂时没用
    @objc(openUpdateDialog:)
    func openUpdateDialog(params: String) {
        if VersionUpdateManager.instance.shouldDisplayRedDot {
            VersionUpdateAlertView.display()
        } else {
            QToast(message: "当前已是最新版本")
        }
    }

    
    /// 获取用户Token
    /// - Parameter callback: 回调
    @objc(getUserToken:)
    func getUserToken(callback: @escaping RCTResponseSenderBlock) {
        if SiSYPHEAuth.isSignIn {
            callback([SiSYPHEAuth.token])
        } else {
            callback([""])
        }
    }
    
    @objc(salt:environment:bodyType:callback:)
    func salt(params: String, environment: String, bodyType: String, callback: @escaping RCTResponseSenderBlock) {
        let headers = [
            "salt": QSign.shared.signWithParmar(paramsString: params),
            "appId": QSign.shared.getAppId(),
            "nonce": QSign.shared.nonce,
            "timestamp": QSign.shared.timestamp,
        ]
        callback([headers.jsonString() ?? ""])
    }
    
    /// 获取用户信息
    /// - Parameter callback: 回调用户信息
    @objc(getUserInfo:)
    func getUserInfo(callback: @escaping RCTResponseSenderBlock) {
        if SiSYPHEAuth.isSignIn {
            callback([SiSYPHEAuth.userModel?.jsonString ?? ""])
        } else {
            callback([""])
        }
    }
    
    /// 转string字典
    /// - Parameter dic: 字典
    /// - Returns: string 字典
    private func dealDic(dic: [String: Any]) -> [String: String] {
        var handleDic: [String: String] = [:]
        for (key, _) in dic {
            if let conValue = dic[key] as? String {
                handleDic[key] = conValue
            } else if let conValue = dic[key] as? Int {
                handleDic[key] = "\(conValue)"
            } else if let conValue = dic[key] as? Float {
                handleDic[key] = "\(conValue)"
            } else if let conValue = dic[key] as? Bool {
                handleDic[key] = "\(conValue)"
            }
        }
        return handleDic
    }
    
    /// 退出登陆
    @objc(logout:)
    func logout(callback: @escaping RCTResponseSenderBlock) {
        SiSYPHEAuth.logout { 
            callback([])
        }
    }
    
    /// 存储数据到本地
    /// - Parameters:
    ///   - key: key
    ///   - value: value
    @objc(setStorage:value:)
    func setStorage(key: String, value: String) {
        QData.cache.set(string: value, forKey: key)
    }
    
    /// 获取本地存储
    /// - Parameters:
    ///   - key: key
    ///   - callback: 回调
    @objc(getStorage:callback:)
    func getStorage(key: String, callback: @escaping RCTResponseSenderBlock) {
        let value = QData.cache.string(forKey: key)
        callback([value])
    }
    
    /// 获取本地host
    /// - Returns: host
    @objc
    func getAPIHost() -> String {
        return String(QHostConfig.mainDomain.dropLast())
    }
    
    /// 获取本地host
    /// - Returns: host
    @objc
    func getWebAPIHost() -> String {
        return String(QHostConfig.webShareMainDomain.dropLast())
    }
    
}
