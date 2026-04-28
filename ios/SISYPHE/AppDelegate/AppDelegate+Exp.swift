//
//  AppDelegate+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/7/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import AMapFoundationKit
import AVFoundation
#if !targetEnvironment(simulator)
import Bugly
#endif
import Foundation
import IQKeyboardManagerSwift
import Kingfisher
import SensorsAnalyticsSDK
import let SiSYPHEBase.QNotification
import class SiSYPHEBase.UIKitCategoryConfig
import SiSYPHECache
import SiSYPHENetworkCache
import SiSYPHEUrlRoutes
import Toast_Swift
import UIKit

import class SiSYPHEBase.DebugLogTool
import class SobotKit.ZCChatController

#if DEBUG
import FLEX
#endif

extension AppDelegate: CAAnimationDelegate {
    /// 部分SDK需要网络状态变更之后重新注册，（以前逻辑）
    func sdkNetwSDKConfigurationWithInternetAccess() {
        /// 注册新浪微博
        SinaWeibo.share.register()
        // 注册智齿客服机器人
        SobotKit.register()
    }
    
    func sdkDefaultConfig(_ launchOptions: [UIApplication.LaunchOptionsKey: Any]?) {
        SIMetricManager.shared.startMonitoring()
#if !targetEnvironment(simulator)
        /// Bugly
        Bugly.start(withAppId: QUnion.appId.bugly)
#endif
        
        // 设置自定义字体
        RemoteResourcesManager.shared.loadFonts()
        LaunchTasksManager.shared.install()
        // 读取缓存数据
        SiSYPHECache.initialize()
        let saConfigString = QData.cache.string(forKey: QKeys.saConfig.rawValue)
        // 初始化SQLite数据库
        SQLiteManager.sharedInstance.initialize()
        // 神策
        let options = SAConfigOptions(
            serverURL: QHostConfig.getStatisticsEnviment, launchOptions: launchOptions)
        // 打通 App 与 H5(开启 App 打通 H5)
        options.enableJavaScriptBridge = true
        // 开启全埋点 .eventTypeAppClick,
        options.autoTrackEventType = [
            .eventTypeAppClick, .eventTypeAppStart, .eventTypeAppEnd, .eventTypeAppViewScreen,
        ]
        // 设置上报网络策略，默认 3G、4G、5G、WiFi
        options.flushNetworkPolicy = SensorsAnalyticsNetworkType.typeALL
        // 开启页面离开事件采集
        options.enableTrackPageLeave = true
        if let item = SAConfigModel.deserialize(from: saConfigString) {
            // 设置触发间 隔，默认 15 * 1000 毫秒
            options.flushInterval = item.flushInterval
            // 设置触发条数，默认 100 条
            options.flushBulkSize = item.flushBulkSize
        } else {
            // 设置触发间 隔，默认 15 * 1000 毫秒
            options.flushInterval = 15 * 1000
            // 设置触发条数，默认 100 条
            options.flushBulkSize = 100
            options.register(SAAESStorePlugin())
        }
        SensorsAnalyticsSDK.start(configOptions: options)
        // 设置登录用户ID - 如果已经登录
        /// 如果未登录 清空
        SensorsAnalyticsSDK.sharedInstance()?.login(SiSYPHEAuth.isSignIn ? SiSYPHEAuth.userCode : "")
        // 记录激活事件(#error 如果您之前使用 - trackInstallation:  触发的激活事件，需要继续保持原来的调用，无需改为 - trackAppInstall: , 否则会导致激活事件数据分离。)
        SensorsAnalyticsSDK.sharedInstance()?.trackAppInstall(withProperties: [
            "DownloadChannel": "AppStore",
        ])
        
        // 注册路由
        URLNavigationMap.initialize()
        
        // 配置UI
        QKitHelper.kitHelper.configKit()
        IQKeyboardManager.shared.enable = true
        IQKeyboardManager.shared.shouldResignOnTouchOutside = true
        IQKeyboardManager.shared.enableAutoToolbar = false
        IQKeyboardManager.shared.disabledTouchResignedClasses = [
            SignInCodeVC.self,
            StoreListVC.self,
            SearchRootVC.self,
            SearchResultVC.self,
            ZCChatController.self,
            RealNameVC.self,
            ChildrenSearchRootVC.self,
            ChildrenSearchResultVC.self,
        ]
        IQKeyboardManager.shared.disabledDistanceHandlingClasses = [
            TabBarViewController.self,
            SignInBaseVC.self,
            ZCChatController.self,
            RealNameVC.self,
            ChatViewController<ChatView>.self,
        ]
        // 初始化缓存
        SiSYPHENetworkCache.initialize(environment: QHostConfig.getDetailEnviment)
        // 骨架屏配置
        SkeletonAppearance.default.tintColor = UIColor(hex: 0xF2F2F2)!
        SkeletonAppearance.default.multilineCornerRadius = 2
        // toastUI设置
        ToastManager.shared.style.backgroundColor = UIColor.xBlack(0.7)
        ToastManager.shared.style.horizontalPadding = 12
        ToastManager.shared.style.verticalPadding = 8
        ToastManager.shared.style.cornerRadius = 4
        
        // 高德地图
        AMapServices.shared().enableHTTPS = true
        AMapServices.shared().apiKey = "da5f8ca844f60f8d792f509f800fa2b6"
        
        /// 图片缓存限制设置
        let cache = ImageCache.default
        cache.memoryStorage.config.totalCostLimit = 300 * 1024 * 1024
        cache.memoryStorage.config.countLimit = 150
        
        /// JS准备
        SIJSBridgeTools.prepareJSBridge()
        // 设置冷启动页面名称
        /// swift 必须完整模块名+类名才有效
        let className = String(reflecting: ColdLuachVC.self)
        UIKitCategoryConfig.setColdLuachVC(name: className)
        // 设置返回主页的方法
        UIKitCategoryConfig.setShowMianVC {
            QTools.switchTabBarRootViewVC()
        }
        // 设置网络
        AppDelegate.setNetWorking()
        do {
            try AVAudioSession.sharedInstance().setCategory(AVAudioSession.Category.playback)
        } catch {}
        if #available(iOS 13.0, *) {
            self.window?.overrideUserInterfaceStyle = .light
        }
        
        NotificationCenter.default.addObserver(
            self, selector: #selector(systemTimeChange),
            name: UIApplication.significantTimeChangeNotification, object: nil)
    }
    
    func defaultConfig(_ launchOptions: [UIApplication.LaunchOptionsKey: Any]?) {
        SILuanchGetConfiguration.instance.launchOptions = launchOptions
        UserDefaults.standard.set(["zh-hans"], forKey: "AppleLanguages")
        // 清除from值
        UserDefaults.standard.removeObject(forKey: "from")
        // 请求启动广告
        LuanchAdvertisementViewModel.instance.getConfig()
        
        /// 启动页动画
        LaunchScreenAnimator.display()
        
        NetwrokMonitor.shared.startMonitoring()
        NetwrokMonitor.shared.status.skip(1).bind { status in
            if status == .reachable {
                self.sdkNetwSDKConfigurationWithInternetAccess()
                SILuanchGetConfiguration.refresh()
            }
        }.disposed(by: rx.disposeBag)
        sdkNetwSDKConfigurationWithInternetAccess()
        /// 获取配置信息
        SILuanchGetConfiguration.loadAllData()
        /// 注册用户中心SDK
        registerUserSDK()
        
        QSign.shared.getServerTimestamp()
#if DEBUG
        QTools.shared.fetchTrafficId()
#endif
    }
    
    @objc func systemTimeChange(notification: Notification) {
        isSystemTimeChange = true
    }
    
    /// 配置测试工具
    func configTestTool() {
#if DEBUG
        FloatingDebugButton.shared.show()
#endif
    }
}

// MARK: - 3D Touch

extension AppDelegate {
    func shortcutItems() {
        // 图标
        let icon1 = UIApplicationShortcutIcon(templateImageName: "ic_3d_search") // 搜图书
        let icon2 = UIApplicationShortcutIcon(templateImageName: "ic_3d_sweep") // 扫一扫
        let icon3 = UIApplicationShortcutIcon(templateImageName: "ic_3d_qr") // 会员码
        
        // 菜单
        let item1 = UIApplicationShortcutItem(type: "search", localizedTitle: "搜图书", localizedSubtitle: nil, icon: icon1, userInfo: nil)
        let item2 = UIApplicationShortcutItem(type: "sweep", localizedTitle: "扫一扫", localizedSubtitle: nil, icon: icon2, userInfo: nil)
        let item3 = UIApplicationShortcutItem(type: "vip", localizedTitle: "会员码", localizedSubtitle: nil, icon: icon3, userInfo: nil)
        
        // 设置
        UIApplication.shared.shortcutItems = [item1, item2, item3]
    }
    
    func handly3Dtouch() {
        if let shortcutItem = handly3DshortcutItem {
            if shortcutItem.type == "search" {
                // TODO: 搜索
                routeSearch()
            } else if shortcutItem.type == "sweep" {
                routeScan()
            } else if shortcutItem.type == "vip" {
                // 会员码
                routeVip()
            }
        }
    }
    
    @objc func toVipVC() {
        MemberCodeViewModel.instance.refreshMemberCode()
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
            routeToURL(SiSYPHEURLPathMap.routeUserUserCode.rawValue)
        }
    }
    
    // MARK: - 通用搜索
    
    func routeSearch() {
        routeToURL(SiSYPHEURLPathMap.routeSearchSearchNew.rawValue)
    }
    
    // MARK: - 扫一扫
    
    func routeScan() {
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
    }
    
    // MARK: - 会员码
    
    func routeVip() {
        DispatchQueue.global().async {
            _ = UIImage.createClearQRCodeImage(text: "1", color: .black, scale: 30)
            _ = UIImage.generateBarCode(messgae: "1", width: 264, height: 62)
        }
        MemberCodeViewModel.instance.refreshMemberCode()
        if QLink.hasJumpLogin() {
            guard let currentController = QLink.getCurrentVC() else { return }
            if currentController is MemberCodeVC { return }
            routeToURL(SiSYPHEURLPathMap.routeUserUserCode.rawValue)
        } else {
            QNotification.addObserver(self, selector: #selector(toVipVC),
                                      name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                      object: nil)
        }
    }
}
