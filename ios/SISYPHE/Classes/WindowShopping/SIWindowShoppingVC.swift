//
//  SIWindowShoppingVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/1.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import DynamicBlurView
import class SiSYPHEBase.SZHNavigationVC
import typealias RxSwift.RxTimeInterval
import class RxSwift.MainScheduler
import class RxSwift.Observable
import UIKit

class SIWindowShoppingVC: SBaseViewController {
    
    /// 背景
    private lazy var backgroundView = UIView().then {
        $0.isUserInteractionEnabled = true
    }
    
    /// 背景蒙版
    private lazy var backgroundViewBlur: UIVisualEffectView = {
        let effect = UIBlurEffect(style: .dark)
        let effectView = UIVisualEffectView(effect: effect)
        effectView.cornerRadius = 0
        effectView.clipsToBounds = true
        effectView.alpha = 0
        return effectView
    }()
    
    private lazy var navView: SIWSNavView = {
        let view = SIWSNavView()
        return view
    }()
    
    /// 广告
    private lazy var bannerView: SIWindowShoppingBannerView = {
        let view = SIWindowShoppingBannerView()
        return view
    }()
    
    /// 重磅
    private lazy var havyweightView: SIWindowShoppingGoodsView = {
        let view = SIWindowShoppingGoodsView()
        return view
    }()
    
    /// 主推商品
    private lazy var keyPromotionView: SIWSRecView = {
        let view = SIWSRecView()
        return view
    }()
    
    /// 独家定制
    private lazy var exclusiveView: SIWSExclusiveView = {
        let view = SIWSExclusiveView()
        return view
    }()
    
    /// 中间右边的功能组 将 店内找书、扫码、AI荐书放在里面，方便动画
    private lazy var rightFunctionView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    /// AI荐书
    private lazy var aiRecomView: SIWSAIRecomView = {
        let view = SIWSAIRecomView()
        return view
    }()
    
    /// 店内找书
    private lazy var findBookView: SIWSFunctionView = {
        let view = SIWSFunctionView()
        return view
    }()
    
    /// 扫码
    private lazy var scanView: SIWSFunctionView = {
        let view = SIWSFunctionView()
        return view
    }()
    
    /// 本地优惠
    private lazy var promotionView: SIWSPromotionView = {
        let view = SIWSPromotionView()
        return view
    }()
    
    /// 功能集合
    private lazy var functionView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var mainScrollView: UIScrollView = {
        let view = UIScrollView()
        view.backgroundColor = .clear
        view.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: SIWSAIBottomView.height(), right: 0)
        return view
    }()
    
    /// 底部AI
    private lazy var bottomView: SIWSAIBottomView = {
        let view = SIWSAIBottomView()
        return view
    }()
    
    /// 会员码弹窗
    private lazy var membershipCodeSheetView: SIWSMembershipCodeSheetView = {
        let view = SIWSMembershipCodeSheetView()
        return view
    }()
    
    /// 选择门店
    private lazy var stationSheet: SIWSSelectStationSheet = {
        let view = SIWSSelectStationSheet()
        view.linkPage = .dailyTopic
        return view
    }()
    
    /// 正在操作  显示移除
    var animationDoing: Bool = false
    
    private let viewModel = SIWindowShoppingViewModel()
    
    private let righToLeftTransitioningDelegate = SIWSRightToLeftTransitioningDelegate()
    
    private let aiTransitioningDelegate = SIWSAIBottomToTopTransitioningDelegate()

    private var tracker: Bool = true
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.modalPresentationCapturesStatusBarAppearance = true
        setNeedsStatusBarAppearanceUpdate()
        view.backgroundColor = .clear
        customNavBarView.isHidden = true
        viewLayout()
        bind()
        let currentDate = String.getCurrentDateString()
        let isShowAler = QData.cache.string(forKey: QKeys.shopAroundNoAler.rawValue).isEmpty ? true : false
        if QData.cache.string(forKey: QKeys.shopAroundAler.rawValue) != currentDate
            && SIWindowShoppingManager.instance.modeRelay.value == .ENTER
            && isShowAler {
            showAler()
        }
        righToLeftTransitioningDelegate.onDismiss = { [weak self] in
            self?.trackerExposure()
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        trackerExposure()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        
        view.addSubviews([backgroundView])
        backgroundView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        backgroundView.addSubview(backgroundViewBlur)
        backgroundViewBlur.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        let blurView = backgroundViewBlur.contentView
        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 1).cgColor, UIColor.black.cgColor],
                                     locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                     end: CGPoint(x: 1, y: 1))
        blurView.backgroundColor = .xBlack(0.17)
        backgroundViewBlur.alpha = 1
        
        view.addSubview(mainScrollView)
        view.addSubview(bottomView)
        view.addSubview(navView)
        navView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(44)
            make.bottom.equalTo(customNavBarView.snp.bottom)
        }
        
        mainScrollView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.right.bottom.equalToSuperview()
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }
        
        mainScrollView.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.width.equalTo(view.snp.width)
        }
        
        contentView.addSubviews([bannerView,
                                 havyweightView,
                                 keyPromotionView,
                                 exclusiveView,
                                 rightFunctionView,
                                 promotionView,
                                 functionView])
        
        rightFunctionView.addSubviews([aiRecomView,
                                       findBookView,
                                       scanView])
        
        bannerView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(SIWindowShoppingBannerView.sBannerHeight)
        }
        
        havyweightView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(bannerView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.size.equalTo(SIWindowShoppingGoodsView.size())
        }
        
        keyPromotionView.snp.makeConstraints { make in
            make.left.equalTo(havyweightView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(havyweightView.snp.top)
            make.size.equalTo(SIWindowShoppingGoodsView.size())
        }
        
        exclusiveView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(keyPromotionView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.size.equalTo(SIWSExclusiveView.size())
        }
        
        rightFunctionView.snp.makeConstraints { make in
            make.left.equalTo(exclusiveView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(exclusiveView.snp.top)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        aiRecomView.snp.makeConstraints { make in
            make.top.right.left.right.equalToSuperview()
            make.height.equalTo(SIWSAIRecomView.size().height)
        }
        
        findBookView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(aiRecomView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(SIWSFunctionView.height())
            make.bottom.equalToSuperview()
        }
        
        scanView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.left.equalTo(findBookView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(findBookView.snp.top)
            make.width.equalTo(findBookView.snp.width)
            make.height.equalTo(SIWSFunctionView.height())
        }
        
        promotionView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(rightFunctionView.snp.bottom).offset(SpacingMacro.spacing_s)
        }
        
        functionView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(promotionView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        setupFunction(4, nil)
        
        mainScrollView.isScrollEnabled = false
    }
    
    // MARK: - bind
    
    private func bind() {
        
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        /// 下拉刷新
        mainScrollView.si.addPullToRefresh(type: .white, handler: { [weak self] in
            guard let self = self else { return }
            self.fetchHome(false)
        })
        
        /// 选择门店弹窗选择完成
        stationSheet.selectCompelet = { [weak self] value in
            guard let `self` = self, value.stationCode != self.viewModel.selectStation?.stationCode else { return }
            self.viewModel.selectStation = value
            self.navView.selectStation = value
            SIWindowShoppingManager.instance.station = value
            self.mainScrollView.si.autoHeaderFresh()
//            self.fetchHome()
        }
        
        /// 导航栏关闭页面
        navView.dissmissBlock = { [weak self]  in
            guard let `self` = self else { return }
            //            self.view.removeFromSuperview()
            self.leftAction()
        }
        
        /// 导航栏选择门店
        navView.selectShopBlock = { [weak self]  in
            guard let `self` = self else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—门店选择器"])
            if self.viewModel.stationRelay.value.count == 0 {
                self.view.si.addHud()
                self.viewModel.fetchStation().subscribe(onNext: { [weak self]
                    resp in
                    guard let self = self else { return }
                    if resp.code == .success {
                        self.stationSheet.stations = self.viewModel.stationRelay.value
                        self.stationSheet.show()
                    }
                    self.view.si.dismissHud()
                }).disposed(by: rx.disposeBag)
            } else {
                self.stationSheet.show()
            }
        }
        
        /// 重磅推荐
        havyweightView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.viewModel.homeRelay.value != nil, let stationCode = self.viewModel.selectStation?.stationCode else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—重磅推荐"])
            let vc = SIWSStronglyRecoVC()
            vc.stationCode = stationCode
            self.ws_GaussianBlurPush(self.righToLeftTransitioningDelegate, to: vc)
        }).disposed(by: rx.disposeBag)
        
        /// 独家专享
        exclusiveView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.viewModel.homeRelay.value != nil, let stationCode = self.viewModel.selectStation?.stationCode else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—独家推荐"])
            let vc = SIWSListVC(type: .exclusive, stationCode: stationCode)
            self.ws_GaussianBlurPush(self.righToLeftTransitioningDelegate, to: vc)
        }).disposed(by: rx.disposeBag)
        
        /// 主推商品
        keyPromotionView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.viewModel.homeRelay.value != nil, let stationCode = self.viewModel.selectStation?.stationCode else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—主推商品"])
            let vc = SIWSListVC(type: .mainlyPromote, stationCode: stationCode)
            self.ws_GaussianBlurPush(self.righToLeftTransitioningDelegate, to: vc)
        }).disposed(by: rx.disposeBag)
        
        //        /// 会员码
        //        findBookView.rx.tap().subscribe(onNext: { [weak self] _ in
        //            guard let `self` = self, self.viewModel.homeRelay.value != nil else { return }
//                    if !SiSYPHEAuth.isSignIn {
//                        QLink.linkLogin(from: self)
//                        return
//                    }
        //            self.membershipCodeSheetView.refreshData()
        //            self.membershipCodeSheetView.show(self.view)
        //        }).disposed(by: rx.disposeBag)
        
        /// AI推书
        aiRecomView.rx.tap().subscribe(onNext: { [weak self] _ in
            // TODO: AI推书
            guard let `self` = self, let stationCode = self.viewModel.selectStation?.stationCode else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—AI荐书"])
            if !SiSYPHEAuth.isSignIn {
                let vc = SIWSAIRecoVC(stationCode: stationCode,
                                      isAIRecommendedBookTagSelected: false)
                self.ws_GaussianBlurPush(self.righToLeftTransitioningDelegate,
                                         to: vc)
                return
            } else {
                self.viewModel.fetchAiRecommendBookTagIsSelected().subscribe(onNext: { [weak self] _ in
                    guard let `self` = self else { return }
                    if self.isVisibleOnScreen == false {
                        return
                    }
                    let vc = SIWSAIRecoVC(stationCode: stationCode,
                                          isAIRecommendedBookTagSelected: self.viewModel.aiRecommendBookTagIsSelected)
                    self.ws_GaussianBlurPush(self.righToLeftTransitioningDelegate,
                                             to: vc)
                }).disposed(by: rx.disposeBag)
            }
          
        }).disposed(by: rx.disposeBag)
        
        /// 门店找书
        findBookView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, let selectStation = self.viewModel.selectStation, self.viewModel.homeRelay.value != nil else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—店内找书"])
            let findVC = FindBookViewController()
            findVC.online = false
            findVC.useExchange = false
            let shopModel = StoreInfoModel()
            shopModel.showName = selectStation.showName
            shopModel.stationCode = selectStation.stationCode
            shopModel.distance = selectStation.distance
            shopModel.addressDetail = selectStation.addressDetail
            shopModel.glatitude = selectStation.glatitude
            shopModel.glongitude = selectStation.glongitude
            shopModel.mirrorType = selectStation.stationCode == "HDQB01" ? .winWill : .none
            findVC.shopModel = shopModel
            ShareData.instance.stationCode = selectStation.stationCode
            QLink.link(findVC)
        }).disposed(by: rx.disposeBag)
        
        /// 扫码解书
        scanView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.viewModel.homeRelay.value != nil, let selectStation = self.viewModel.selectStation else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—扫码解书"])
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue,
                       ["stationCode": selectStation.stationCode])
        }).disposed(by: rx.disposeBag)
        
        ///  本店优惠
        promotionView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.viewModel.homeRelay.value != nil, let selectStation = self.viewModel.selectStation else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—本店优惠"])
            let vc = SIWSDiscountsListVC(stationCode: selectStation.stationCode)
            QLink.link(vc)
        }).disposed(by: rx.disposeBag)
        
        /// AI
        bottomView.rx.tap().subscribe(onNext: { [weak self] _ in
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—AI输入框"])
            guard let `self` = self, self.viewModel.selectStation != nil else { return }
            let vc = SIAIViewController(.STORE_VISIT,
                                        self.viewModel.selectStation)
            ChatViewModel.shared.isRefreshNeeded = true
            self.ws_AIPresent(self.aiTransitioningDelegate,
                              to: vc)
        }).disposed(by: rx.disposeBag)
        
        viewModel.homeRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self else { return }
            self.showData()
        }).disposed(by: rx.disposeBag)
        
        /// 选择门店
        viewModel.stationRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self else { return }
            //            self.view.si.dismissHud()
            self.navView.selectStation = self.viewModel.selectStation
            self.stationSheet.stations = value
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard self != nil else { return }
            switch action {
            case .toast(let message):
                SIToast.makeToast(message, .failure)
            case .refresh(_):
                break
            case .lost:
                break
            case .failed:
                break
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            if self.tracker {
                self.trackerExposure()
            }
            self.mainScrollView.si.closeLoading()
            self.mainScrollView.isScrollEnabled = true
            self.view.si.dismissHud()
            if state == .netLost {
                self.navView.colorType = .black
                self.view.si.reloadEmptyView(.lost)
                self.view.emptyView.backgroundColor = .white
                self.view.bringSubviewToFront(self.navView)
            } else if state == .success {
                self.navView.colorType = .white
                self.view.si.removeEmptyView()
            } else {
                self.navView.colorType = .black
                self.view.si.reloadEmptyView(.faild)
                self.view.emptyView.backgroundColor = .white
                self.view.bringSubviewToFront(self.navView)
            }
        }).disposed(by: rx.disposeBag)
        refresh(false)
    }
    
    // MARK: - Function
    
    private func trackerExposure() {
        guard let selectStation = self.viewModel.selectStation else { return }
        tracker = false
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "逛店模式主页",
                                   "stationCode": selectStation.stationCode])
    }
    
    private func showAler() {
        let currentDate = String.getCurrentDateString()
        QData.cache.set(string: currentDate, forKey: QKeys.shopAroundAler.rawValue)
        let altert = SIDialog(title: "", main: SIWSPromptAlerView())
        let cancleAction = SiDialogAction(title: "我知道了", style: .confirm) {
            altert.dismissAlert()
        }
        let noMorePromptsAction = SiDialogAction(title: "不再提醒", style: .cancle) {
            QData.cache.set(string: currentDate, forKey: QKeys.shopAroundNoAler.rawValue)
            altert.dismissAlert()
        }
        altert.alertActions = [noMorePromptsAction, cancleAction]
        altert.showAlert(self.view)
//        // 倒计时总秒数
//        let countdownSeconds = 3
//        Observable<Int>.interval(RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
//            .map { countdownSeconds - $0 }
//            .take(countdownSeconds + 1)
//            .subscribe(onNext: { value in
//                let cancleAction = SiDialogAction(title: "我知道了( \(value)s)", style: .confirm) {
//                    altert.dismissAlert()
//                }
//                altert.alertActions = [noMorePromptsAction, cancleAction]
//            }, onCompleted: {
//                altert.dismissAlert()
//            })
//            .disposed(by: rx.disposeBag)
    }
    
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        viewModel.getAllData()
    }
    
    private func fetchHome(_ hud: Bool = true) {
        if hud {
            view.si.addHud()
        }
        viewModel.fetchHome().subscribe(onNext: { [weak self]
            resp in
            guard let self = self else { return }
            self.mainScrollView.si.closeLoading()
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
    }
    
    private func showData() {
        guard let model = viewModel.homeRelay.value else { return }
        bannerView.isHidden = model.bannerList.count == 0
        bannerView.model = model.bannerList
        havyweightView.snp.remakeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            if model.bannerList.count == 0 {
                make.top.equalToSuperview()
            } else {
                make.top.equalTo(bannerView.snp.bottom).offset(SpacingMacro.spacing_s)
            }
            make.size.equalTo(SIWindowShoppingGoodsView.size())
        }
        exclusiveView.model = model.exclusiveRecommendList
        keyPromotionView.model = model.mainPromotedList
        havyweightView.model = model.heavyRecommend
        aiRecomView.model = model
        promotionView.model = model.marketingActivityList
        setupFunction(model.functionList.count, model.functionList)
        /// 店内找书
        findBookView.titleLabel.text = "店内找书"
        findBookView.iconImageView.image = UIImage.kitIcon(.search).si.imageWithTintColor(color: .color_text_icon_white_1).si.imageWithTintColor(color: .color_text_icon_white_1)
        findBookView.bgImageView.image = UIImage.init(named: "ws_find_book")
        /// 扫码
        scanView.titleLabel.text = "扫码解书"
        scanView.iconImageView.image = UIImage.kitIcon(.scan).si.imageWithTintColor(color: .color_text_icon_white_1)
        scanView.bgImageView.image = UIImage.init(named: "ws_scan")
    }
    
    /// 常用功能 空数据
    /// - Parameter count: 数量
    /// - Parameter dataArray: 数据源
    private func setupFunction(_ count: Int = 4, _ dataArray: [SIWSAppFunction]?) {
        functionView.removeSubviews()
        if count == 0 {
            return
        }
        if let dataArray = dataArray, dataArray.count == 0 {
            return
        }
        var lastLeftView: UIView?
        var lastTopView: UIView?
        /// 行间距
        let lineSpacing = SpacingMacro.spacing_s
        /// 列间距
        let columneSpacing = SpacingMacro.spacing_s
        /// 列
        let line = 4.0
        let width = (QWidthScreen - SpacingMacro.spacing_m*2 - columneSpacing*(line-1))/line
        let height = SIWSFunctionView.height()
        for index in 0 ..< count {
            let view = SIWSFunctionView()
            if let model = dataArray?[safe: index] {
                view.model = model
                view.rx.tap().subscribe(onNext: { [weak self] _ in
                    guard let `self` = self else { return }
                    self.functionJump(model)
                }).disposed(by: rx.disposeBag)
            }
            
            functionView.addSubview(view)
            view.snp.makeConstraints { make in
                if let lastLeftView = lastLeftView {
                    make.left.equalTo(lastLeftView.snp.right).offset(columneSpacing)
                } else {
                    make.left.equalToSuperview()
                }
                if let lastTopView = lastTopView {
                    make.top.equalTo(lastTopView.snp.bottom).offset(lineSpacing)
                } else {
                    make.top.equalToSuperview()
                }
                if index == count - 1 {
                    make.bottom.equalToSuperview()
                }
                make.width.equalTo(width)
                make.height.equalTo(height)
            }
            if (index + 1) % Int(line) == 0 {
                lastLeftView = nil
                lastTopView = view
            } else {
                lastLeftView = view
            }
        }
    }
    
    /// 功能点击跳转
    /// - Parameter function: 功能
    private func functionJump(_ function: SIWSAppFunction) {
        switch function {
        case .rewardPoints:
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—积分"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            let sheet = SIWSIntegralSheetView()
            sheet.show(self.view)
        case .cards:
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—卡包"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            let sheet = SIWSCardBagSheetView()
            sheet.show(self.view)
        case .order:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            // TODO: 订单 ？？？
            break
        case .coupon:
            // 优惠券
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—优惠券"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            guard let stationCode = self.viewModel.selectStation?.stationCode else { return }
            let vc = SIWSCouponListVC()
            vc.stationCode = stationCode
            QLink.link(vc)
        case .collect:
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—我的收藏"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            // 收藏
            routeToURL(SiSYPHEURLPathMap.routeUserMyFavoritesList.rawValue,
                       ["userCode": SiSYPHEAuth.userModel?.userCode])
        case .culturalActivity:
            // 文化活动
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—活动报名"])
            guard let stationCode = self.viewModel.selectStation?.stationCode else { return }
            routeToURL(SiSYPHEURLPathMap.routeFindAllCultural.rawValue,
                       ["stationCode": stationCode])
        case .memberCode:
            // 会员码
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—会员码"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            self.membershipCodeSheetView.refreshData()
            self.membershipCodeSheetView.show(self.view)
        }
    }
    
    // MARK: - Animation
    
    func dismissAnimation(progress: CGFloat) {
        transformView(with: bannerView, translationY: 50 * progress, progress: progress)
        transformView(with: havyweightView, translationX: -50 * progress, translationY: 150 * progress, progress: progress)
        transformView(with: keyPromotionView, translationX: 50 * progress, translationY: 150 * progress, progress: progress)
        transformView(with: exclusiveView, translationX: -50 * progress, translationY: 200 * progress, progress: progress)
        transformView(with: rightFunctionView, translationX: 50 * progress, translationY: 200 * progress, progress: progress)
        transformView(with: promotionView, translationX: 0, translationY: 250 * progress, progress: progress)
        transformView(with: functionView, translationX: 0, translationY: 200 * progress, progress: progress)
        bottomView.alpha = 1 - progress
    }
    
    private func transformView(with transformView: UIView, maxScale: CGFloat = 1.2, translationX: CGFloat = 0, translationY: CGFloat = 0, progress: CGFloat) {
        let scaleX = 1.0 + (maxScale - 1.0) * progress
        let scaleY = 1.0 + (maxScale - 1.0) * progress
        let scaleTransform = CGAffineTransform(scaleX: scaleX, y: scaleY)
        let translationTransform = CGAffineTransform(translationX: translationX, y: translationY)
        transformView.transform = scaleTransform.concatenating(translationTransform)
    }
    
    func cancelDismissAnimation() {
        bannerView.transform = .identity
        havyweightView.transform = .identity
        keyPromotionView.transform = .identity
        exclusiveView.transform = .identity
        rightFunctionView.transform = .identity
        promotionView.transform = .identity
        functionView.transform = .identity
        bottomView.alpha = 1
    }
    
    // MARK: - UIStatusBarStyle
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    // MARK: - deinit
    
    deinit {
        SIWindowShoppingManager.instance.station = nil
        SIWindowShoppingManager.instance.showWindowShoppingVC = false
    }
}
