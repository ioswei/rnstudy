//
//  AppDelegate.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/10/29.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import OneLoginSDK
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import URLNavigator

import class SensorsAnalyticsSDK.SensorsAnalyticsSDK
import SiSYPHEUIKit
import class UPPayment.UMSPPPayUnifyPayPlugin

class FullMaskView: UIView {
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        return nil
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.frame = UIScreen.main.bounds
        backgroundColor = UIColor.gray
        layer.compositingFilter = "saturationBlendMode"
    }
    
    required init? (coder: NSCoder) {
        super.init(coder: coder)
    }
    
    static let shareInterface = FullMaskView()
}

@UIApplicationMain
class AppDelegate: UIResponder, UIApplicationDelegate {
    static var instance: AppDelegate {
        return UIApplication.shared.delegate as! AppDelegate
    }
    
    lazy var window: UIWindow? = UIWindow(frame: UIScreen.main.bounds)
    
    /// 是否是冷启动
    private var isColdLuach = true
    /// 是否是冷启动,3d  touch
    var isCold3dLuach = false
    var handly3DshortcutItem: UIApplicationShortcutItem?
    
    private var fromBackground = false
    /// 系统时间被修改 刷新服务器时间差
    var isSystemTimeChange = false
    /// 浏览器跳转应用信息
    var universalLink: String?
    /// sisyhe scheme url
    var sisypheSchemeURL: String?
    
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        if launchOptions?[.shortcutItem] as? UIApplicationShortcutItem != nil {
            SIWindowShoppingManager.instance.forceOffAutomaticJump = true
        }
        sdkDefaultConfig(launchOptions)
        defaultConfig(launchOptions)
        window?.backgroundColor = .black
        window?.rootViewController = ColdLuachVC().si.addNavigation()
        window?.makeKeyAndVisible()
        // 3D快捷菜单
        shortcutItems()
        return true
    }
    
    func applicationDidBecomeActive(_ application: UIApplication) {
        // 唤起APP的URL是否是活动URL
        var urlIsActivity = false
        if isColdLuach, let url = universalLink {
            let activityModel = QActivityModel()
            activityModel.activityUrl = url
            urlIsActivity = activityModel.pageType == .activity
            SILuanchGetConfiguration.instance.isAutoPlayFlag = false
        }
        
        if isColdLuach && !urlIsActivity {
            // 是冷启动，并且没有通过活动 UniversalLink打开APP
            // 检查用户协议 -> 检查是否有启动广告 -> 进入主页【检查更新，注册通知, 开启定位】
            
            // 检查用户协议
            UserProtocolManager.instance.checkProtocolAgreement()
        }
        
        if isColdLuach && urlIsActivity {
            // 冷启动，并且通过活动 UniversalLink打开APP
            // 隐藏启动页
            LaunchScreenAnimator.dismiss(animation: false)
        }
        
        if fromBackground {
            // 如果弹了通知权限，定位权限，操作后都会调用applicationDidBecomeActive，所以需要通过fromBackground判断下
            // 只有从后台切换到前台才需要检查版本更新。
            VersionUpdateManager.instance.checkUpdate()
        }
        
        isColdLuach = false
        
        // 变活跃状态时，发送通知，查看地图是否有定位权限
        QNotification.post(name: QNotificationKey.refreshMapLocation.name, object: nil)
        
        UIApplication.shared.applicationIconBadgeNumber = 0
        if isSystemTimeChange == true { /// 系统时间被改变，更新时间差
            isSystemTimeChange = false
            QSign.shared.getServerTimestamp()
        }
        QLoadUserConfiguration.fetchUserBehaviorAuthShield()
        
        if let urlString = universalLink, !urlString.isEmpty {
            if !isColdLuach {
                if handleUniversalLink(urlString) {
                    universalLink = nil
                    return
                }
            }
            
            // 通过UniversalLink打开APP -> 打开链接
            let jump = QActivityPageLink.skip(url: urlString, fromBackground: fromBackground)
            if jump {
                universalLink = nil
            }
            // 跳转页面时关闭弹窗
            QNotification.post(name: QNotificationKey.closePopView.name, object: nil)
        }
    }
    
    func applicationDidEnterBackground(_ application: UIApplication) {
        // 发送一个通知，暂停视频详情页正在播放的视频
        NotificationCenter.default.post(name: Notification.Name(rawValue: VideoDetailVC.EnterBackgroundWhenVideoIsPlayingNotification), object: nil)
        
        fromBackground = true
    }
    
    /// 新浪微博调用
    func application(
        _ application: UIApplication, open url: URL, sourceApplication: String?, annotation: Any
    ) -> Bool {
        if UMSPPPayUnifyPayPlugin.handleOpen(url, otherDelegate: QWeixin.share) {
            return true
        }
        SinaWeibo.share.handleOpenURL(url: url)
        return true
    }
    
    func application(
        _ app: UIApplication, open url: URL, options: [UIApplication.OpenURLOptionsKey: Any] = [:]
    ) -> Bool {
        if url.absoluteString.hasPrefix("sisyphe://") {
            sisypheSchemeURL = url.absoluteString
            
            // TODO: - 后期需要替换为正经路由判断 search scan vip
            if url.absoluteString.hasSuffix("search") {
                handly3DshortcutItem = UIApplicationShortcutItem(type: "search", localizedTitle: "搜图书")
            } else if url.absoluteString.hasSuffix("sweep") {
                handly3DshortcutItem = UIApplicationShortcutItem(type: "sweep", localizedTitle: "扫一扫")
            } else if url.absoluteString.hasSuffix("vip") {
                handly3DshortcutItem = UIApplicationShortcutItem(type: "vip", localizedTitle: "会员码")
            }
            if !isColdLuach {
                handly3Dtouch()
            } else {
                isCold3dLuach = true
                SILuanchGetConfiguration.instance.isAutoPlayFlag = false
            }
            
            if !isColdLuach && handleSisypheURL(url.absoluteString) {
                sisypheSchemeURL = nil
                return true
            }
            
            return true
        }
        /// 易宝 - 支付宝回调
        if url.absoluteString.hasPrefix("sisyphe.qmfpppay://") {
            if let components = URLComponents(url: url, resolvingAgainstBaseURL: false),
               let queryItems = components.queryItems,
               let dataItem = queryItems.first(where: { $0.name == "status" }) {
                QNotification.post(name: QNotificationKey.yiBaoAliPayResultKey.name, object: dataItem.value)
            }
            return true
        }
        
        if SensorsAnalyticsSDK.sharedInstance()?.handleSchemeUrl(url) ?? false {
            return true
        }
        
        QWeixin.share.exp_application(app, open: url, options: options)
        
        if UMSPPPayUnifyPayPlugin.handleOpen(url, otherDelegate: nil) {
            return true
        }
        
        //        QWeixin.share.exp_application(app, open: url, options: options)
        SinaWeibo.share.handleOpenURL(url: url)
        QAlipay.share.exp_application(app: app, url: url)
        
        return true
    }
    
    /// UniversalLink
    func application(
        _ application: UIApplication, continue userActivity: NSUserActivity,
        restorationHandler: @escaping ([UIUserActivityRestoring]?) -> Void
    ) -> Bool {
        QWeixin.share.exp_application(
            application, continue: userActivity, restorationHandler: restorationHandler)
        universalLink = userActivity.webpageURL?.absoluteString
        // 当限流时候不会走首页,但需要加载基础信息
        if isColdLuach {
            TimeUnit.sharedInstance.resetServerTime()
        }
        if application.applicationState == .active, let urlString = universalLink {
            DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(300)) {
                let jump = QActivityPageLink.skip(url: urlString, fromBackground: self.fromBackground)
                // 跳转页面时关闭弹窗
                QNotification.post(name: QNotificationKey.closePopView.name, object: nil)
                if jump {
                    self.universalLink = nil
                }
            }
        }
        return true
    }
    
    func application(
        _ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error
    ) {
        // DebugLogTool.sprint("RemoteNotification \(error.localizedDescription)")
    }
    
    func application(
        _ application: UIApplication, supportedInterfaceOrientationsFor window: UIWindow?
    ) -> UIInterfaceOrientationMask {
        if SILuanchGetConfiguration.instance.restrictRotation == true {
            return .all
        } else {
            return .portrait
        }
    }
    
    // MARK: - 3D快捷菜单
    
    func application(_ application: UIApplication, performActionFor shortcutItem: UIApplicationShortcutItem, completionHandler: @escaping (Bool) -> Void) {
        SIWindowShoppingManager.instance.forceOffAutomaticJump = true
        handly3DshortcutItem = shortcutItem
        if !isColdLuach {
            handly3Dtouch()
        } else {
            isCold3dLuach = true
            SILuanchGetConfiguration.instance.isAutoPlayFlag = false
        }
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}
