//
//  UserProtocolManager.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class UserProtocolManager {
    
    static let instance = UserProtocolManager()
    
    private static let userDefaults = UserDefaults(suiteName: "UserProtocol")!
    private static let kProtocolVersion = "kProtocolVersion"
    private static let kAppPreVersion = "kAppPreVersion"
    
    var protocolVersion: String {
        get {
            return Self.userDefaults.string(forKey: Self.kProtocolVersion) ?? ""
        }
        set {
            Self.userDefaults.set(newValue, forKey: Self.kProtocolVersion)
            Self.userDefaults.synchronize()
        }
    }
    
    var appPreVersion: String {
        get {
            return Self.userDefaults.string(forKey: Self.kAppPreVersion) ?? ""
        }
        set {
            Self.userDefaults.set(newValue, forKey: Self.kAppPreVersion)
            Self.userDefaults.synchronize()
        }
    }
    
    private lazy var currentProtocolVersion = self.protocolVersion
    
    func checkProtocolAgreement() {
        QNetworking.request(UserApi.userAppProtocol.mapi) { [weak self] response in
            guard let self = self else { return }
            var shouldDisplayProtocol = false
            if self.appPreVersion.isEmpty { //去除每个版本都判断
                shouldDisplayProtocol = true
            }
            if response.code == .success, let info = response.transform(type: UserProtocolModel.self) {
                if !shouldDisplayProtocol { //需要弹框 = 1 && 协议版本号
                    shouldDisplayProtocol = info.popupConfirm == "1" && self.protocolVersion != info.protocolVersion && !self.protocolVersion.isEmpty
                }
                self.currentProtocolVersion = info.protocolVersion
            }
            if shouldDisplayProtocol {
                /// 安装时 不同意协议 不弹出二次确认
                UserProtocolAlertView.display()
            } else {
                // 不需要展示用户协议 -> 检查是否有启动广告
                
            }
        }
        
        // 2.7.0修改 异步 检查是否有启动广告
        LuanchAdvertisementViewModel.instance.checkAdvertisement()
        
    }
    // 当统一协议才会调用
    func updateProtocolVersion() {
        self.appPreVersion = QInfo.currentVersion ?? ""
        self.protocolVersion = self.currentProtocolVersion
    }
}

class UserProtocolModel: HandyJSON {
    /// 版本号
    var protocolVersion = ""
    /// 1.弹框，2.不弹框
    var popupConfirm = ""
    
    required init() {}
    
}
