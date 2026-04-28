//
//  QGetui.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/13.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.DebugLogTool
import UIKit
import GTSDK

class QGetui {
    
    private static let giftDefaults = UserDefaults(suiteName: "GiftRegist")!
    
    static let shared = QGetui()
    
    let appId = QUnion.appId.getui
    let appKey = QUnion.appKey.getui
    let appSecret = QUnion.appSecret.getui
    
    var suspendedPush: QPushModel?
    
    init() {
        NotificationCenter.default.addObserver(
            forName: UIApplication.didBecomeActiveNotification, object: nil,
            queue: OperationQueue.main) { [weak self] _ in
                if let suspendedPush = self?.suspendedPush {
                    self?.nextPage(suspendedPush)
                }
            }
    }
    
    ///注册推送
    func register() {
        DispatchQueue.main.async {
            GeTuiSdk.start(
                withAppId: self.appId, appKey: self.appKey,
                appSecret: self.appSecret,
                delegate: AppDelegate.instance
            )
            self.registerRemoteNotification()
        }
    }
    var isFirstLoginActivityNet: Bool = false
    var remoteNotificationCount: Int = 0 {
        didSet {
            if self.remoteNotificationCount == 1 {
//                let indexNumber = QData.cache.string(forKey: QKeys.giftRegistpop.rawValue).int ?? 0
                let indexNumber = Self.giftDefaults.string(forKey: QKeys.giftRegistpop.rawValue)?.int ?? 0
                if indexNumber == 0 {
//                    QData.cache.set(string: "1", forKey: QKeys.giftRegistpop.rawValue)
                    Self.giftDefaults.set("1", forKey: QKeys.giftRegistpop.rawValue)
                    Self.giftDefaults.synchronize()
                    LaunchScreenAnimator.firstLoginActivityNet()
                    self.isFirstLoginActivityNet = true
                } else {
                    if !self.isFirstLoginActivityNet {
//                        let indexNumber = QData.cache.string(forKey: QKeys.indexNumber.rawValue).int ?? 0
                        let indexNumber = LaunchScreenAnimator.userDefaults.string(forKey: QKeys.indexNumber.rawValue)?.int ?? 0
                        
                        if indexNumber > 1 {
                            let requestAPI = QOrderApi.loginActivityInfo.mapi
                            QNetworking.request(requestAPI) { response in
                                if response.code == .success {
                                    if let model = response.transform(type: LoginActivityInfoModel.self) {
                                        ShareData.instance.loginActivityModel = model
                                        ShareData.instance.handlyReceiveLoginActivity(model: model)
                                    }
                                } else {
                                    QToast(message: response.message ?? "网络错误")
                                }
                            }
                        } else {
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                                LaunchScreenAnimator.loginActivityNet()
                            }
                        }
                    }
                }
            }
        }
    }
    
    func registerRemoteNotification() {
        self.remoteNotificationCount = 0
        DispatchQueue.main.async {
            GeTuiSdk.registerRemoteNotification([.badge, .sound, .alert])
            UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { (success, error) in
                self.remoteNotificationCount += 1
            }
        }
    }

    func localNotification(_ model: QPushModel) {
        DebugLogTool.sprint("applicationState \(UIApplication.shared.applicationState.rawValue)")
        if UIApplication.shared.applicationState != .active || !SiSYPHEAuth.isSignIn {
            return
        }
        if #available(iOS 10.0, *) {
            let notification = UNMutableNotificationContent.init()
            notification.title = model.title ?? ""
            notification.subtitle = model.subTitle ?? ""
            notification.body = model.content ?? ""
            notification.sound = .default
            if let userInfo = model.toJSON() {
                notification.userInfo = userInfo
            }
            let notificationTrigger = UNTimeIntervalNotificationTrigger.init(timeInterval: 1, repeats: false)
            let notificationRequest = UNNotificationRequest(identifier: "sisyphe+\(Date().unixTimestamp)", content: notification, trigger: notificationTrigger)
            UNUserNotificationCenter.current().add(notificationRequest, withCompletionHandler: nil)
        } else {
            // Fallback on earlier versions
            let notif = UILocalNotification()
            notif.fireDate = Date()
            notif.alertTitle = model.title ?? ""
            notif.alertBody = model.content
            notif.soundName = UILocalNotificationDefaultSoundName
            notif.applicationIconBadgeNumber = 1
            UIApplication.shared.scheduleLocalNotification(notif)
        }
    }

    func nextPage(_ model: QPushModel) {
        if UIApplication.shared.applicationState == .active {
            QPageLink.skip(type: model.linkType, skipValue: model.url, skipName: model.title, isOut: false)
            self.suspendedPush = nil
        } else {
            self.suspendedPush = model
        }
    }
    
    func handleLaunchOptions(_ launchOptions: [UIApplication.LaunchOptionsKey: Any]?) {
        guard let options = launchOptions, let userInfo = options[.remoteNotification] as? [String: Any],
              let json = userInfo["payload"] as? String, let push = QPushModel.deserialize(from: json)
        else { return }
        self.nextPage(push)
        SILuanchGetConfiguration.instance.launchOptions = nil
    }
}

extension AppDelegate: GeTuiSdkDelegate {
    func geTuiSdkDidRegisterClient(_ clientId: String) {
        DebugLogTool.sprint("个推clientId：\(clientId)")
        QData.cache.set(string: clientId, forKey: QKeys.clientid.rawValue)
        if SiSYPHEAuth.isSignIn {
            DispatchQueue.global(qos: .background).async {
                QViewModel().fetchClientId()
            }
        }
    }
    
    @available(iOS 10.0, *)
    func geTuiSdkNotificationCenter(_ center: UNUserNotificationCenter,
                                    willPresent notification: UNNotification,
                                    completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        DebugLogTool.sprint("userInfo3 \(notification.request.content.userInfo) \(notification.request.content.debugDescription)")
        completionHandler([.alert, .badge, .sound])
    }
    
    @available(iOS 10.0, *)
    func geTuiSdkDidReceiveNotification(_ userInfo: [AnyHashable : Any], notificationCenter center: UNUserNotificationCenter?,
                                        response: UNNotificationResponse?, fetchCompletionHandler
                                        completionHandler: ((UIBackgroundFetchResult) -> Void)? = nil) {
        GeTuiSdk.handleRemoteNotification(userInfo)
        DebugLogTool.sprint(userInfo)
        if let json = userInfo["payload"] as? String, let push = QPushModel.deserialize(from: json) {
            QGetui.shared.nextPage(push)
        } else if let push = QPushModel.deserialize(from: userInfo as? [String: Any]) {
            QGetui.shared.nextPage(push)
        }
        completionHandler?(.newData)
    }
    
    func geTuiSdkDidReceiveSlience(_ userInfo: [AnyHashable : Any], fromGetui: Bool,
                                   offLine: Bool, appId: String?, taskId: String?, msgId: String?,
                                   fetchCompletionHandler completionHandler: ((UIBackgroundFetchResult) -> Void)? = nil) {
        guard !offLine else { return }
        if let json = userInfo["payload"] as? String, let push = QPushModel.deserialize(from: json) {
            DebugLogTool.sprint("userInfo1 \(userInfo)")
            if let suspendedPush = QGetui.shared.suspendedPush, suspendedPush == push,
                UIApplication.shared.applicationState != .active {
                return
            }
            QGetui.shared.localNotification(push)
            UIApplication.shared.applicationIconBadgeNumber = 1
            completionHandler?(.newData)
        }
    }
}
