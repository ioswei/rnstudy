//
//  VersionUpdateManager.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class VersionUpdateManager {
    
    static let instance = VersionUpdateManager()
    
    private static let userDefaults = UserDefaults(suiteName: "VersionUpdate")!
    private static let kVersionInfo = "kVersionInfo"
    
    private var _versionInfo: VersionUpdateModel?
    var versionInfo: VersionUpdateModel {
        get {
            if let info = _versionInfo {
                return info
            }
            let dictionary = Self.userDefaults.dictionary(forKey: Self.kVersionInfo)
            return VersionUpdateModel.deserialize(from: dictionary) ?? VersionUpdateModel()
        }
        set {
            _versionInfo = newValue
            let dictionary = newValue.toJSON()
            Self.userDefaults.set(dictionary, forKey: Self.kVersionInfo)
        }
    }
    
    /// 是否展示更新弹窗或在设置中显示检查更新
    var shouldDisplayUpdate: Bool {
        if self.versionInfo.platform == 2 || self.versionInfo.iosAudit == 1 {
            return false
        }
        
        let isUpDate = self.versionInfo.hasNewestVersion && self.versionInfo.updateStrategy != 2
        let isVersion = QData.cache.string(forKey: QKeys.updateVersion.rawValue)
        if isUpDate {
            
            if self.versionInfo.updateStrategy != 3 && isVersion.count > 0 && isVersion == self.versionInfo.versionNo {
                return false
            }
            
        }
        
        
        return isUpDate
    }
    
    /// 是否在设置中显示小红点
    var shouldDisplayRedDot: Bool {
        if self.versionInfo.platform == 2 || self.versionInfo.iosAudit == 1 {
            return false
        }
        return self.versionInfo.hasNewestVersion
    }
    
    func checkUpdate() {
        QNetworking.request(UserApi.latestVersion.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success, let versionInfo = response.transform(type: VersionUpdateModel.self) {
                self.versionInfo = versionInfo
                if versionInfo.versionNo == QInfo.currentVersion {
                    SignInViewModel.thirdPartVisible = versionInfo.iosAudit != 1
                } else {
                    SignInViewModel.thirdPartVisible = true
                }
                if self.shouldDisplayUpdate {
                    VersionUpdateAlertView.display()
                }
            }
        }
    }
}

class VersionUpdateModel: HandyJSON {
    
    /// 版本号
    var versionNo = ""
    /// 平台：1.iOS；2.Android；3.全部
    var platform = -1
    /// 更新策略：1.提醒更新；2.不提醒更新（默认，防止审核期间弹窗）；3.强制更新
    var updateStrategy = 2
    /// 标题
    var title = ""
    /// 升级内容
    var versionExplain = ""
    /// 内部版本号
    var innerVersionNo = ""
    /// App是否审核中：1为审核中（默认，防止审核期间弹窗）
    var iosAudit = 1
    /// 是否有新版本
    var hasNewestVersion = false
    
    required init() {}
    
    func didFinishMapping() {
        self.hasNewestVersion = self.calculateIfDisplayUpdate()
    }
    
    func calculateIfDisplayUpdate() -> Bool {
        guard self.platform != 2 else { return false }
        guard let localVersion = QInfo.currentVersion else { return false }
        let storeVersion = self.versionNo
        let localComponents = localVersion.components(separatedBy: ".").map { $0.int ?? 0 }
        let storeComponents = storeVersion.components(separatedBy: ".").map { $0.int ?? 0 }
        guard localComponents.count == 3, storeComponents.count == 3 else { return false }
        if storeComponents[0] > localComponents[0] {
            return true
        } else if storeComponents[0] == localComponents[0] {
            if storeComponents[1] > localComponents[1] {
                return true
            } else if storeComponents[1] == localComponents[1] {
                return storeComponents[2] > localComponents[2]
            }
        }
        return false
    }
}
