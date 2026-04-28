//
//  TabBarViewController.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes
import class SiSYPHEBase.SZHNavigationVC
import class RxSwift.Observable
import SiSYPHEUIKit
import Lottie
import UIKit

/// tabbar的枚举
enum TabbarEnum: Int {
    /// 首页
    case home = 0
    /// 商城
    case mall = 1
    //    /// 门店
    //    case store = 2
    /// 购物车
    case cart = 3
    /// 我的
    case mine = 4
    /// ai
    case ai = 5
    /// 逛店
    case windowShopping = 6
}

class TabBarViewController: UITabBarController {
    static let instance = TabBarViewController()
    
    /// AI 悬浮入口
    private lazy var aiFloatingImageView: SIAIFloatingView = {
        let imageView = SIAIFloatingView()
        return imageView
    }()
    
    lazy var animationTabBar = AnimationTabBar()
    
    /// S 新人登录礼包
    lazy var newUserGift: UIImageView = {
        let imgView = UIImageView(image: R.image.s_icon_redgift())
        imgView.contentMode = .scaleAspectFill
        imgView.isHidden = true
        
        let markImgView = UIImageView(image: R.image.s_icon_redgiftleft())
        markImgView.contentMode = .scaleAspectFill
        imgView.addSubview(markImgView)
        markImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 14.fit, height: 16.8.fit))
            make.left.equalToSuperview().offset(8.fit)
            make.top.equalToSuperview().offset(6.6.fit)
        }
        
        let textImgView = UIImageView(image: R.image.s_icon_redgifttext())
        textImgView.contentMode = .scaleAspectFit
        imgView.addSubview(textImgView)
        textImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 98.fit, height: 18.fit))
            make.centerX.equalToSuperview().offset(1.fit)
            make.top.equalToSuperview().offset(6.fit)
        }
        
        imgView.addSubview(giftCloseButton)
        giftCloseButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 8.fit, height: 8.fit))
            make.centerY.equalTo(markImgView)
            make.right.equalToSuperview().inset(10.fit)
        }
        
        return imgView
    }()
    
    /// 新人登录礼包关闭按钮
    lazy var giftCloseButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setImage(R.image.shareClose(), for: .normal)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        return button
    }()
    
    private lazy var tabBarAnimating = false
    
    private lazy var initialized = false
    
    private var homeItem: AnimationTabBarItem = AnimationTabBarItem()
    
    private var mallItem: AnimationTabBarItem = AnimationTabBarItem()
    
    private var aiItem: AnimationTabBarItem = AnimationTabBarItem()
    
    private var windowShoppingItem: AnimationTabBarItem = AnimationTabBarItem()
    
    private var cartItem: AnimationTabBarItem = AnimationTabBarItem()
    
    private var meItem: AnimationTabBarItem = AnimationTabBarItem()
    
    //    private var virtualStoreMapVC = VirtualStoreMapVC()
    
    private var homeVC = SIHomeVC()
    private var mallVC = MallVC()
    
    private lazy var cartVC: CartVC = {
        let cartVC = CartVC()
        cartVC.showTabBar = true
        return cartVC
    }()
    
    private lazy var mineVC: RNBaseViewController = {
        /// RN 我的
        var initialProperties: [AnyHashable: Any]?
        if SiSYPHEAuth.isSignIn {
            SiSYPHEAuth.loadLocalUserInfo()
            initialProperties = ["user": SiSYPHEAuth.userModel?.jsonString ?? ""]
        }
        let mineVC = RNBaseViewController(
            module: "UserHome",
            initialProperties: initialProperties,
            isLifecycleEventEnabled: true
        )
        return mineVC
    }()
    
    /// 是否需要选中购物车
    private var shouldSelectCartItem: Bool = false
    
    /// 显示类型 OPTIONAL 为逛店和AI可选  NONE 显示AI ENTER 直接进入逛店模式
    private var tabBarShowStyle: SIWindowShoppingMode = .OPTIONAL
    
    //    /// 选择Tabbar类型
    //    var selectType: TabbarEnum = .home {
    //        didSet {
    //            if let item = self.animationTabBar.items.filter({ $0.tabbarEnum == selectType}).first, let index = self.animationTabBar.items.firstIndex(of: item) {
    //                self.selectedIndex = index
    //            }
    //        }
    //    }
    
    // 开屏广告
    var adView: LuanchAdvertisementView?
    
    /// 检查是否是第一次打开应用程序
    var isLaunched = UserDefaults.standard.bool(forKey: "isLaunched")
    
    var isNewUser = true {
        didSet {
            if !isNewUser {
                showGuidePage()
            }
        }
    }
    
    private let impactFeedbackGenerator = UIImpactFeedbackGenerator(style: .medium)
    private let customTransitioningDelegate = ChatViewTransitioningDelegate()
    
    /// 跳转到逛店模式需要延迟的时间
    private var wsDelay: CGFloat = 0.0
    
//    lazy var chatViewController: UIViewController = {
//        let vc = makeChatViewController()
//        return vc
//    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        addNotification()
        if SIWindowShoppingManager.instance.modeRelay.value == .NONE {
            // 附件没有门店
            showNoShopAler()
        } else {
            self.tabBarShowStyle = SIWindowShoppingManager.instance.modeRelay.value ?? .OPTIONAL
        }
        
        self.viewLayout()
        self.bind()
    }
    
    override var selectedIndex: Int {
        didSet {
            self.animationTabBar.updateItems(selectedIndex: self.selectedIndex)
            QAnalyticsPublicEventFunction.clickTabbar(oldSelectIndex: oldValue, selectedIndex: self.selectedIndex)
            if #available(iOS 10.0, *) {
                let impactor = UIImpactFeedbackGenerator(style: .medium)
                if #available(iOS 13.0, *) {
                    impactor.impactOccurred(intensity: 0.5)
                } else {
                    impactor.impactOccurred()
                }
            }
        }
    }
    
    override var childForStatusBarStyle: UIViewController? {
        return nil
    }
    
    override var childForStatusBarHidden: UIViewController? {
        return nil
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if shouldSelectCartItem {
            shouldSelectCartItem = false
        }
        if self.animationTabBar.selectedItemRelay.value.0?.tabbarEnum == .cart && !SiSYPHEAuth.isSignIn {
            selectedIndex = 0
        }
    }
    
    private func viewLayout() {
        self.tabBar.isHidden = true
        self.view.addSubview(self.animationTabBar)
        self.animationTabBar.snp.makeConstraints { maker in
            maker.leading.bottom.trailing.equalToSuperview()
            maker.height.equalTo(QHeightBottom + 50)///280 AI需求，要改成50。
        }
        
        self.view.addSubview(aiFloatingImageView)
        aiFloatingImageView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.bottom.equalTo(animationTabBar.snp.top).offset(-62 - SpacingMacro.spacing_xs)
            make.size.equalTo(SIAIFloatingView.size())
        }
        aiFloatingImageView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.jumpToAI()
        }).disposed(by: rx.disposeBag)
        
        updateTabItmes()
    }
    
    private func addNotification() {
        
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil, queue: OperationQueue.main) { [weak self] _ in
            guard let self = self else { return }
            if self.shouldSelectCartItem {
                if let cartItem = self.animationTabBar.items.filter({ $0.tabbarEnum == .cart}).first, let index = self.animationTabBar.items.firstIndex(of: cartItem) {
                    self.selectedIndex = index
                }
            }
        }
        
        QNotification.rx.notification(UIApplication.didBecomeActiveNotification).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            TabBarViewController.instance.setTabBarHidden(isHidden: false)// 以前有的逻辑
            // 判断当前视图控制器是否显示在屏幕上
            if self.isVisibleOnScreen && self.adView == nil {
                SIWindowShoppingManager.instance.startLocation()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    private func bind() {
        
        /// 最新时间更新
        TimeUnit.sharedInstance.configModelVariable.skip(1).subscribe(onNext: { config in
//            guard let self = self else { return }
            //            if self.tabBarShowStyle == config.aiConfig.isBetaUser {
            //                return
            //            }
            //            self.tabBarShowStyle = config.aiConfig.isBetaUser
            //            self.updateTabItmes()
        }).disposed(by: rx.disposeBag)
        
        SIWindowShoppingManager.instance.modeRelay.skip(2).subscribe(onNext: { [weak self] config in
            guard let self = self else { return }
            self.updateShoppingMode(true)
        }).disposed(by: rx.disposeBag)
        
        /// 购物车
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.animationTabBar.updateMesCount(TabbarEnum.cart.rawValue, count)
        }).disposed(by: rx.disposeBag)
        
        self.animationTabBar.doubleClickBlock = { [weak self] index in
            guard let self = self else { return }
            if index == TabbarEnum.home.rawValue {
                if let homeVC = self.viewControllers?.first(where: { $0.isKind(of: SIHomeVC.self) }) as? SIHomeVC {
                    DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.25) {
                        homeVC.scrollViewRestoration(animated: true)
                    }
                }
            } else if index == TabbarEnum.mall.rawValue {
                if let mallVC = self.viewControllers?.first(where: { $0.isKind(of: MallVC.self) }) as? MallVC {
                    DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.25) {
                        mallVC.scrollViewRestoration(animated: true)
                    }
                }
            }
        }
        
        self.animationTabBar.oneClickAlreadySelected = { [weak self] index in
            guard let self = self else { return }
            if index == TabbarEnum.home.rawValue {
                if let homeVC = self.viewControllers?.first(where: { $0.isKind(of: SIHomeVC.self) }) as? SIHomeVC {
                    DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.25) {
                        homeVC.scrollViewRestoration(animated: true)
                    }
                }
            } else if index == TabbarEnum.cart.rawValue {
                if let cartVC = self.viewControllers?.first(where: { $0.isKind(of: CartVC.self) }) as? CartVC {
                    cartVC.refresh()
                }
            }
        }
        
        self.animationTabBar.selectedItemRelay.subscribe(onNext: { [weak self] value in
            guard let self = self else { return }
            let index = value.1
            let tabItem = value.0
            self.aiFloatingImageView.isHidden = tabItem?.tabbarEnum == .mine || self.tabBarShowStyle == .NONE
            if !self.initialized {
                self.initialized = true
                return
            }
            if !SiSYPHEAuth.isSignIn && tabItem?.tabbarEnum == .cart {
                QLink.linkLogin()
                shouldSelectCartItem = true
                return
            }
            
            if self.tabBarShowStyle == .NONE && tabItem?.tabbarEnum == .ai  {
                /// 显示逛AI
                jumpToAI()
                return
            }
            
            /// 显示逛店
            if self.tabBarShowStyle != .NONE && tabItem?.tabbarEnum == .windowShopping  {
                Tracker.track(properties: ["EventType": "Click",
                                           "Page": "首页",
                                           "Component": "首页—逛店底导"])
                let locationManager = SIWindowShoppingManager.instance.locationManager
                switch locationManager.locationManager.authorizationStatus {
                case .denied, // 用户明确拒绝了位置服务的授权。
                        .restricted: // "受限"
                    SIWSPositioningPromptView().show(self.view)
                case .notDetermined, // "未决定"
                        .authorizedAlways, // "始终授权"
                        .authorizedWhenInUse: // 使用时授权，开始定位
                    SIWindowShoppingManager.instance.modeRelay.skip(1).take(1).subscribe(onNext: {[weak self] config in
                        guard let self = self else { return }
                        if !self.isVisibleOnScreen {
                            return
                        }
                        if config == .OPTIONAL {
                            if self.windowShoppingItem.state == .normal {
                                routeToURL(SiSYPHEURLPathMap.routeShopAroud.rawValue, ["animated": true])
                            } else {
                                self.windowShoppingItem.setStateNormal()
                                DispatchQueue.main.asyncAfter (deadline: .now() + 0.4) {
                                    routeToURL(SiSYPHEURLPathMap.routeShopAroud.rawValue, ["animated": true])
                                }
                            }
                        }
                    }).disposed(by: rx.disposeBag)
                    SIWindowShoppingManager.instance.startLocation()
                @unknown default: // 未知状态
                    SIWSPositioningPromptView().show(self.view)
                }
                return
            }
            self.selectedIndex = index
        }).disposed(by: self.rx.disposeBag)
        
        newUserGift.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
            /// 空事件。只是为了点击不穿透
            _ = QLink.hasJumpLogin()
        }).disposed(by: self.rx.disposeBag)
        
        giftCloseButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            // 关闭红包提示
            guard let `self` = self else { return }
            self.loginRemoveRedLoginGiftTip()
        }).disposed(by: self.rx.disposeBag)
        
        if SiSYPHEAuth.isSignIn {
            CartCountRefreshManager.instance.fetchShoppingCartSum()
        }
    }
    
    
    
    private func updateTabItmes() {
        //        let isBetaUser = TimeUnit.sharedInstance.configModelVariable.value.aiConfig.isBetaUser
        //        if isBetaUser {
        //            self.setViewControllers([homeVC, mallVC, AIChatContainerViewController(), cartVC, mineVC], animated: false)
        //        } else {
        //            self.setViewControllers([homeVC, mallVC, virtualStoreMapVC, cartVC, mineVC], animated: false)
        //        }
//        if SIWindowShoppingManager.instance.modeRelay.value == self.tabBarShowStyle {
//            return
//        }
//        self.tabBarShowStyle = SIWindowShoppingManager.instance.modeRelay.value ?? .OPTIONAL
        
        aiFloatingImageView.isHidden = self.tabBarShowStyle == .NONE
        /// 是否显示逛店
        let showWindowShopping = self.tabBarShowStyle != .NONE
        
        if showWindowShopping {
            self.setViewControllers([homeVC, mallVC, UIViewController(), cartVC, mineVC], animated: false)
        } else {
            self.setViewControllers([homeVC, mallVC, AIChatContainerViewController(), cartVC, mineVC], animated: false)
        }
        
        homeItem = AnimationTabBarItem(title: "首页",
                                       image: R.image.tabHomeNormal(),
                                       selectImage: R.image.tabHomeSelected())
        homeItem.tabbarEnum = .home
        
        mallItem = AnimationTabBarItem(title: "商城",
                                       image: R.image.tab_shop_normal(),
                                       selectImage: R.image.tab_shop_selected())
        homeItem.tabbarEnum = .mall
        
        windowShoppingItem = AnimationTabBarItem(title: "逛店",
                                                 centerImage: R.image.tab_window_shopping())
        windowShoppingItem.tabbarEnum = .windowShopping
        
        aiItem = AnimationTabBarItem(title: "AI助手",
                                     animation: LottieAnimation.named("ai_tab_bar_icon"))
        aiItem.tabbarEnum = .ai
        
        cartItem = AnimationTabBarItem(title: "购物车",
                                       image: R.image.tabCartNormal(),
                                       selectImage: R.image.tabCartSelected())
        cartItem.tabbarEnum = .cart
        
        meItem = AnimationTabBarItem(title: "我的",
                                     image: R.image.tabMeNormal(),
                                     selectImage: R.image.tabMeSelected())
        meItem.tabbarEnum = .mine
        
        if showWindowShopping {
            self.animationTabBar.setItems([homeItem, mallItem, windowShoppingItem, cartItem, meItem], true, self.animationTabBar.selectedItemRelay.value.1)
        } else {
            self.animationTabBar.setItems([homeItem, mallItem, aiItem, cartItem, meItem], true, self.animationTabBar.selectedItemRelay.value.1)
        }
    }
    
    /// 检测是否显示新人登录礼包提示
    private func checkFirstOpenRedLoginGift() {
        let gift = QData.cache.string(forKey: QKeys.sFirstOpenRedLoginGift.rawValue)
        if gift != "1" {
            if SiSYPHEAuth.isSignIn {
                /// 已登陆时 记录成 已关闭状态
                QData.cache.set(string: "1", forKey: QKeys.sFirstOpenRedLoginGift.rawValue)
                //                newUserGift.isHidden = true
            } else {
                /// 新人登录礼包提示 - 未登录
                view.addSubview(newUserGift)
                //                newUserGift.isHidden = false
                newUserGift.snp.makeConstraints { make in
                    make.size.equalTo(CGSize(width: 152.fit, height: 34.45.fit))
                    make.centerX.equalToSuperview()
                    make.bottom.equalToSuperview().inset(QHeightBottom + QHeightTabbar + 14)
                }
            }
        }
    }
    
    /// 登录移除 新人登录礼包提示
    public func loginRemoveRedLoginGiftTip() {
        /// 记录登录次数状态
        QData.cache.set(string: "1", forKey: QKeys.sFirstOpenRedLoginGift.rawValue)
        /// 移除tab 新人礼包提示
        newUserGift.isHidden = true
        newUserGift.removeFromSuperview()
    }
    
    func setTabBarHidden(isHidden: Bool) {
        if self.tabBarAnimating { return }
        if isHidden && self.animationTabBar.transform.ty == QHeightBottom + QHeightTabbar {
            return
        }
        if !isHidden && self.animationTabBar.transform.ty == 0 {
            return
        }
        
        self.tabBarAnimating = true
        UIView.animate(withDuration: 0.1, animations: {
            self.animationTabBar.transform = CGAffineTransform(translationX: 0, y: isHidden ? (QHeightBottom + QHeightTabbar) : 0)
        }, completion: { _ in
            self.tabBarAnimating = false
        })
    }
    
    /// 跳转到AI
    private func jumpToAI() {
        let chatViewController = makeChatViewController()
        let navigationController = SZHNavigationVC(rootViewController: chatViewController)
        navigationController.transitioningDelegate = customTransitioningDelegate
        customTransitioningDelegate.interactiveTransition.attachToViewController(navigationController, chatViewController)
        navigationController.modalPresentationStyle = .custom
        ChatViewModel.shared.isRefreshNeeded = true
        present(navigationController, animated: true, completion: nil)
        impactFeedbackGenerator.impactOccurred()
        if self.tabBarShowStyle == .NONE {
            Tracker.track(properties: ["EventType": "Click",
                                       "Component": "底导AI助手"])
        } else {
            let tabbarEnum = self.animationTabBar.selectedItemRelay.value.0?.tabbarEnum ?? .home
            var component = ""
            switch tabbarEnum {
            case .home:
                component = "首页—AI悬浮"
            case .mall:
                component = "商城—AI悬浮"
            case .cart:
                component = "购物车—AI悬浮"
            default:
                break
            }
            Tracker.track(properties: ["EventType":"Click",
                                       "Page": "首页",
                                       "Component": component])
            
        }
    }
    
    /// 门店模式状态更新
    private func updateShoppingMode(_ animated: Bool) {
        let value = SIWindowShoppingManager.instance.modeRelay.value ?? .OPTIONAL
        if value == .ENTER && !SIWindowShoppingManager.instance.forceOffAutomaticJump {
            // 直接进入逛店模式
            if !self.isVisibleOnScreen {
                return
            }
            if self.windowShoppingItem.state == .normal {
                routeToURL(SiSYPHEURLPathMap.routeShopAroud.rawValue, ["animated": animated])
            } else {
                self.windowShoppingItem.setStateNormal()
                DispatchQueue.main.asyncAfter (deadline: .now() + 0.4) {
                    routeToURL(SiSYPHEURLPathMap.routeShopAroud.rawValue, ["animated": animated])
                }
            }
        }
        SIWindowShoppingManager.instance.forceOffAutomaticJump = false
 
        if self.tabBarShowStyle == value {
            return
        }
        self.tabBarShowStyle = value
        if value == .NONE {
            // 没有门店弹窗
            self.showNoShopAler()
        } else {
            self.updateTabItmes()
        }
    }
    
    /// 附近暂时门店弹窗
    private func showNoShopAler() {
        if SIWindowShoppingManager.instance.modeRelay.value == .NONE {
            let altert = SIDialog(title: "", content: "您所在地附近暂时没有门店哦，\n即将切换AI模式...", true)
            let cancleAction = SiDialogAction(title: "我知道了（3s）", style: .confirm) { [weak self] in
                guard let self = self else { return }
                self.tabBarShowStyle = .NONE
                self.updateTabItmes()
                altert.dismissAlert()
            }
            altert.alertActions = [cancleAction]
            altert.showAlert(self.view)
            // 倒计时总秒数
            let countdownSeconds = 3
            Observable<Int>.interval(RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
                .map { countdownSeconds - $0 }
                .take(countdownSeconds + 1)
                .subscribe(onNext: { value in
                    let cancleAction = SiDialogAction(title: "我知道了( \(value)s)", style: .confirm) { [weak self] in
                        guard let self = self else { return }
                        altert.dismissAlert()
                        self.tabBarShowStyle = .NONE
                        self.updateTabItmes()
                    }
                    altert.alertActions = [cancleAction]
                }, onCompleted: {[weak self] in
                    guard let self = self else { return }
                    self.tabBarShowStyle = .NONE
                    self.updateTabItmes()
                    altert.dismissAlert()
                })
                .disposed(by: rx.disposeBag)
        }
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
}

/// 开屏广告相关
extension TabBarViewController {
    
    /// 隐藏启动屏幕
    /// - Parameters:
    ///   - animation: 是否执行隐藏动画
    ///   - dealAfterLuanch: 是否为冷启动
    ///   - automaticJumpToShop: 是否在逛店模式为mode = enter时自动进入逛店模式
    func hideLaunchScreen(animation: Bool, dealAfterLuanch: Bool = true, automaticJumpToShop: Bool = true) {
        if let delegate = UIApplication.shared.delegate as? AppDelegate {
            // 设置当前VC为主页
            delegate.window?.rootViewController = TabBarViewController.instance.si.addNavigation()
            if #available(iOS 13.0, *) {
                delegate.window?.addSubview(FullMaskView.shareInterface)
            }
            
            /// 添加启动页
            LaunchScreenAnimator.display()
            /// 启动页消失动画
            LaunchScreenAnimator.dismiss(animation: animation)
            
            delegate.configTestTool()
            
            if dealAfterLuanch {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
                    // 处理启动后的事情，包括推送
                    self?.dealAfterLuanch()
                }
                if automaticJumpToShop {
                    updateShoppingMode(false)
                }
            }
        }
    }
    
    /// 显示广告页
    func showAdvertisement() {
        SILuanchGetConfiguration.instance.isAutoPlayFlag = false
        hideLaunchScreen(animation: false,
                         dealAfterLuanch: false,
                         automaticJumpToShop: false)
        
        if let model = LuanchAdvertisementViewModel.instance.currentAdvertismentRelay.value {
            let adView = LuanchAdvertisementView()
            self.adView = adView
            view.addSubview(adView)
            adView.frame = view.bounds
            adView.configue(model: model)
            
            // 显示主页
            adView.showHomeBlock = { [weak self] in
                self?.updateShoppingMode(false)
                self?.dismissAdvertisement()
            }
            
            // 跳转到广告详情
            adView.showAdvertisementDetialBlock = { [weak self] model in
                let skipName = model.skipName
                let skipValue = model.skipValue
                let subSkipValue = model.subSkipValue
                let subSkipType = model.subSkipType
                let linkTypeString = model.linkType
                let linkType = QNewLinkType(rawValue: linkTypeString) ?? .NONE
                linkType.linkJump(name: skipName, skipValue: skipValue, subSkipValue: subSkipValue, subSkipType: subSkipType, pageName: "商城页")
                
                self?.dismissAdvertisement()
            }
        }
    }
    
    /// 隐藏广告页
    func dismissAdvertisement() {
        adView?.removeFromSuperview()
        adView = nil
        
        dealAfterLuanch()
    }
    
    // 处理启动后的事情
    func dealAfterLuanch() {
        // 版本更新和强制更新，唤醒提醒
        VersionUpdateManager.instance.checkUpdate()
        
        /// 注册个推
        QGetui.shared.register()
        
        QGetui.shared.handleLaunchOptions(SILuanchGetConfiguration.instance.launchOptions)
        
        if AppDelegate.instance.isCold3dLuach {
            AppDelegate.instance.handly3Dtouch()
        }
        
        AppDelegate.instance.handleUniversalLinkIfNeeed()
    }
    
    // 显示引导页
    func showGuidePage() {}
    
    // 消失弹窗
    func popGuidePage() {}
}
