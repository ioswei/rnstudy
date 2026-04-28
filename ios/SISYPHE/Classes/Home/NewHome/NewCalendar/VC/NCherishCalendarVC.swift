//
//  NCherishCalendarVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 阅历页面

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import IQKeyboardManagerSwift
import Lottie
import SiSYPHEUIKit

enum NCCalendarType: String {
    case norm = "norm" ///标准版
    case zodiac = "zodiac" ///生肖版
    
    
    func getCalendarThemeColor() -> UIColor {
        switch self {
        case .norm:
            return .x046626
        default:
            return .adapterColor("#0B0708")
        }
    }
    
}

enum NCCalendarFromType: Int {
    case find = 1 ///发现页
    case personalComment = 2 //系统通知，点击「查看详情」后
    case none = 0
}

class NCherishCalendarVC: SBaseViewController {
    
    /// 阅历主界面的高度
    let mainHeight = (QWidthScreen - 32.0) * (526.0/343.0) + (QWidthScreen - 48) * (10.0/327.0)
    
    /// 主界面 最小宽度比例
    private var mainScaleW: CGFloat {
        get{
            return CGFloat(48.fit / (QWidthScreen - 32.0))
        }
    }
    
    /// 主界面 最小高度比例
    private var mainScaleH: CGFloat {
        get{
            return CGFloat(67.fit / mainHeight)
        }
    }
    
    /// 进入阅历类型
    var fromType: NCCalendarFromType = .none
    
    /// 传入的评论ID
    var refId: String = "" {
        didSet{
            (bottomSheet.contentView as? NCCalendarCommentView)?.refTuple = (refId, 2)
        }
    }

    /// 要显示的时间
    var createTimeLong: Double?
    
    /// 数据列表
    var dateList: [FocusConfigCalendarModel] = [FocusConfigCalendarModel]()
    
    /// 主页数据请求
    let viewModel = CherishCalendarViewModel()
    ///礼包
    let chestViewModel = CalendarPlayViewModel()
    var lastDataSource: [FocusConfigCalendarModel]?
    var nextDataSource: [FocusConfigCalendarModel]?
    
    // TODO: - 加载类型 当前 前翻 后翻
    var fetchDatgaAttribute: FetchDatAattribute = .normal
    
    /// 类型
    var calendarType: NCCalendarType = .norm {
        didSet{
            themeColor = calendarType.getCalendarThemeColor()
            
            allViewControllers.forEach({ $0.calendarType = calendarType })
            ///记录选中的状态
            UserConfigurationData.updteConfig(kCalendarType, "\(calendarType.rawValue)", isCalendar: true)
            mainPagingView.image = calendarType == .norm ? R.image.nc_norm_paging() : R.image.nc_zod_paging()
        }
    }
    
    ///当前是否为扫码跳转
    var isSweep: Bool = false
    
    /// 是否扫码进来的今日 - 直接打开宝箱
    var isToday: Bool = false
    
    /// 是否在显示4个异常弹窗
    var isErrorShow: Bool = false
    
    /// 主题色
    var themeColor: UIColor = .x046626
    
    /// 日历
    lazy var calendarButton = QButton().then {
        $0.setImage(R.image.calendar_icon(), for: .normal)
        $0.setImage(R.image.calendar_icon()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
        $0.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        $0.isEnabled = false
    }
    
    /// 分享
    lazy var shareButton = QButton().then {
        $0.setImage(R.image.nc_icon_share(), for: .normal)
        $0.setImage(R.image.nc_icon_share()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
        $0.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        $0.isEnabled = false
    }
    
    /// 领取记录
    lazy var giftButton = QButton().then {
        $0.setImage(R.image.nc_icon_gift(), for: .normal)
        $0.setImage(R.image.nc_icon_gift()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
        $0.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        $0.isEnabled = false
        $0.isHidden = Date.shouldExecuteNewLogic()
    }
    
    /// 回到今日
    lazy var todayButton = QButton().then {
        $0.setImage(R.image.nc_icon_today(), for: .normal)
        $0.setImage(R.image.nc_icon_today()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
        $0.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        $0.isHidden = true
    }
    
    /// 页面标题
    lazy var titleLalbel = UILabel().then { label in
        label.text = "惜福阅历"
        label.textColor = .white
        label.font = .xRegular(18)
    }
    
    /// 类型切换按钮
    lazy var showSegmentButton = NoHighlightButton().then { button in
        button.setImage(R.image.nc_icon_seg(), for: .normal)
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 10, right: 10)
        button.isHidden = Date.shouldExecuteNewLogic()
    }
    
    /// 展开版本选择时，覆盖其余位置
    lazy var segmentCoverView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 版本切换
    lazy var segmentView = NCCTypeSegmentView().then { view in
        view.si.viewRadius(20.fit)
        view.si.boderColor(.xWhite(0.4), boderWidth: 1)
        view.isHidden = true
    }
    
    /// 中间阅历 界面 + 假分页
    lazy var mianContentView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 阅历主界面
    lazy var mainViewVC = UIPageViewController(transitionStyle: .pageCurl, navigationOrientation: .vertical, options: nil).then { mainVC in
        mainVC.dataSource = self
        mainVC.delegate = self
        mainVC.view.addShadow(ofColor: UIColor.xBlack(0.2), radius: 2, offset: CGSize(width: 0, height: 1), opacity: 0.6)
    }
    
    /// 阅历主 下方的假分页
    lazy var mainPagingView = UIImageView(image: R.image.nc_norm_paging()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 问题反馈
    lazy var faceBackView = NCCalendarFacbackView()
    
    /// 日期进度百分比
    lazy var progressLabel = UILabel().then { label in
        label.textColor = .xWhite(1)
        label.numberOfLines = 2
        label.isHidden = true
    }
    
    /// 日期进度分割
    lazy var progressLineView = UIImageView(image: R.image.nc_progress_line()).then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.clipsToBounds = true
    }
    
    /// 底部固定 描述
    lazy var progressMarkLabel = UILabel().then { label in
        label.textColor = .xWhite(0.6)
        label.font = .xRegular(8.fit)
        label.numberOfLines = 2
        label.textAlignment = .right
        label.attributedText = NSMutableAttributedString(string: "每日一问、一书摘、一唠叨\n引发思考，触发感动，与你相伴")
    }
    
    /// 日历弹窗
    lazy var calendarSelectorView: CherishCalendarSelectorView = {
        let calendarSelectorView = CherishCalendarSelectorView()
        calendarSelectorView.dissBlock = { [weak self] in
            guard let self = self else { return }
            self.isShowCalendar = false
            self.setNeedsStatusBarAppearanceUpdate()
        }
        calendarSelectorView.selectDateBlock = { [weak self] (date) in
            guard let self = self else { return }
            self.updateTodayButtonState(date: date)
            DispatchQueue.main.asyncAfter(deadline: .now()+0.55) {
                self.selectDate = date
                self.skipCardDate(date: date)
            }
        }
        return calendarSelectorView
    }()
    
    /// 底部bottomSheet
    lazy var bottomSheet: NCCalendarCommentSheetView = {
        let bottomSheet = NCCalendarCommentSheetView.initJXBottomSheetView()
        bottomSheet.displayMinAndScrollToTop()
        return bottomSheet
    }()
    
    /// 评论上滑时 显示的问题头部
    lazy var minTopHeader = NCCalendarMinTopView().then { view in
        view.isHidden = true
    }
    
    /// 日历选择的日期
    var selectDate: Date?
    /// 是否已经弹出日历
    private var isShowCalendar: Bool = false
    
    /// 主页列表
    lazy var allViewControllers: [NCCalendarMainVC] = {
        var array = [NCCalendarMainVC]()
        return array
    }()
    
    /// 当前 翻页完成将要显示的 VC index  用于获取当前显示的数据 - 指定滚动后不准确
    lazy var currentMainIndex: Int = 0
    
    /// 当前显示的阅历主页
    lazy var currentMainVC = NCCalendarMainVC() {
        didSet{
            if oldValue.dataModel.currentDate != currentMainVC.dataModel.currentDate {
                updateCurrentMain()
            }
        }
    }
    
    /// 分享kit
    var shareKit: ImageViewShareCollectKit?
    
    ///引导小精灵-lottie
    lazy var guideLottieView = LottieAnimationView().then { view in
        view.contentMode = .scaleAspectFit
        view.loopMode = .loop
        view.isHidden = true
    }
    
    ///引导小精灵-gif
    lazy var guideGifView = IndexAnimatedImageView().then { imgView in
        imgView.isHidden = true
        imgView.contentMode = .scaleAspectFit
        imgView.backgroundColor = .clear
    }
    
    /// 骨架屏
    lazy var placeView = UIImageView(image: R.image.nc_place()).then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.backgroundColor = .white
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.isShowCalendar {
            return .default
        }
        return .lightContent
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        IQKeyboardManager.shared.enable = false
        
        var pointDate = QSign.shared.getSystemTime().si.stringIOS15_4(withFormat: "yyyy-MM-dd")
        if let date = selectDate {
            pointDate = date.si.stringIOS15_4(withFormat: "yyyy-MM-dd")
        }
        Tracker.track(event: QBuryPoint.CalendarPageView, properties: ["CalendarDate": pointDate])
        
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        IQKeyboardManager.shared.enable = true
        guideLottieView.isHidden = true
        guideGifView.isHidden = true
    }
    
    var observer: NSKeyValueObservation?
    
    override func viewDidLoad() {
        super.viewDidLoad()
 
        customTitle = ""
        view.backgroundColor = themeColor
        customNavBarView.backgroundColor = themeColor
        customNavBarView.tintColor = .white
        viewLayout()
        bind()
        ///活动
        viewModel.queryGuideActivityConfig()
        view.bringSubviewToFront(customNavBarView)
        view.bringSubviewToFront(guideLottieView)
        view.bringSubviewToFront(guideGifView)
        view.bringSubviewToFront(calendarSelectorView)
        
        observer = bottomSheet.contentView.observe(\.frame, options: [.new], changeHandler: { [weak self] (view, change) in
            if let rect = change.newValue {
                self?.handleFrameChange(rect)
            }
        })
        ///禁用点击手势
        mainViewVC.gestureRecognizers.forEach { gesture in
            if gesture is UITapGestureRecognizer {
                gesture.isEnabled = false
            }
        }
        
        ///开宝箱领奖励
        QNotification.addObserver(self, selector: #selector(openShowChestView(_:)), name: QNotificationKey.CalendarOpenChestNoti.name, object: nil)
        ///龙字点击
        QNotification.addObserver(self, selector: #selector(dragClickPressedNoti(_:)), name: QNotificationKey.CalendarDragClickPressedNoti.name, object: nil)
        ///特殊播放完成
        QNotification.addObserver(self, selector: #selector(playGuideLottieLittle), name: QNotificationKey.CalendarDateLottieComepleteNoti.name, object: nil)
        ///正在开启宝箱 - 关闭翻页
        QNotification.addObserver(self, selector: #selector(isOpenChestCancelPan(_:)), name: QNotificationKey.CalendarOpenChestCancelPanNoti.name, object: nil)
        ///今天点亮
        QNotification.addObserver(self, selector: #selector(updateDragLight), name: QNotificationKey.CalendarDragLightNoti.name, object: nil)
        
        if isSweep {
            if calendarType == .zodiac {
                ///扫龙版
                chestViewModel.currentCalendarRealy.accept(2)
            }
            viewModel.sweepCheckActivityConfit(date: selectDate ?? QSign.shared.getSystemTime(), type: calendarType)
        } else {
            viewModel.sweepCanGuide.accept(.can)
        }
        
    }
    
    /// 布局
    private func viewLayout() {
        ///导航栏
        customNavBarView.addSubviews([shareButton, calendarButton, giftButton, todayButton, titleLalbel, showSegmentButton])
        shareButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.centerY.equalTo(customNavBarView.titleLabel.snp.centerY)
            maker.width.height.equalTo(24)
        }
        
        calendarButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(shareButton.snp.left).offset(-16)
            maker.width.height.top.equalTo(shareButton)
        }
         
        giftButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(calendarButton.snp.left).offset(-16)
            maker.width.height.top.equalTo(shareButton)
        }
        
        todayButton.snp.makeConstraints { (maker) in
            if Date.shouldExecuteNewLogic() {
                maker.right.equalTo(calendarButton.snp.left).offset(-16)
            } else {
                maker.right.equalTo(giftButton.snp.left).offset(-16)
            }
            maker.width.height.top.equalTo(shareButton)
        }
        
        titleLalbel.snp.makeConstraints { make in
            make.centerY.equalTo(shareButton)
            if Date.shouldExecuteNewLogic() {
                make.centerX.equalToSuperview()
            } else {
                make.left.equalToSuperview().offset(44)
            }
        }
        
        showSegmentButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16))
            make.centerY.equalTo(titleLalbel)
            make.left.equalTo(titleLalbel.snp.right).offset(4)
        }
        
        ///
        addChild(mainViewVC)
        view.addSubviews([segmentView, mianContentView, faceBackView, calendarSelectorView, progressLabel, progressLineView, progressMarkLabel])
        mianContentView.addSubview(mainPagingView)
        mianContentView.addSubviews([mainViewVC.view])
        segmentView.snp.makeConstraints { make in
            make.height.equalTo(40.fit)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalToSuperview().offset(NavBarHeight - 40.fit - 4)
        }
        
        mianContentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(segmentView.snp.bottom).offset(12)
        }
        
        mainViewVC.view.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(mainViewVC.view.snp.width).multipliedBy(526.0/343.0)
        }
        
        mainPagingView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().inset(8)
            make.top.equalTo(mainViewVC.view.snp.bottom)
            make.height.equalTo(mainPagingView.snp.width).multipliedBy(10.0/327.0)
            make.bottom.equalToSuperview()
        }
        
        faceBackView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(38)
            make.top.equalTo(mainPagingView.snp.bottom)
        }
        
        progressLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(34)
            make.right.equalToSuperview().inset(34)
            make.top.equalTo(mainPagingView.snp.bottom).offset(38)
        }
        
        progressLineView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(progressLabel.snp.bottom).offset(16)
            make.size.equalTo(CGSize(width: 312.fit, height: 0.5))
        }
        
        progressMarkLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(31)
            make.top.equalTo(progressLineView.snp.bottom).offset(10)
        }
        
        calendarSelectorView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        view.addSubview(guideLottieView)
        guideLottieView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100.fit, height: 20.fit))
            make.top.left.equalToSuperview()
        }
        
        view.addSubview(guideGifView)
        guideGifView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100.fit, height: 20.fit))
            make.top.left.equalToSuperview()
        }
        
        view.addSubview(minTopHeader)
        minTopHeader.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(QHeightStatus)
            make.height.equalTo(93.fit)
        }
        
        view.addSubview(bottomSheet)
        bottomSheet.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.size.equalTo(CGSize(width: QWidthScreen, height: QHeightScreen))
        }
        
        mianContentView.addSubview(placeView)
        placeView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(mainViewVC.view.snp.width).multipliedBy(526.0/343.0)
        }
    }
    
    ///版本选择时的覆盖
    private func setupSegmentCoverSnp() {
        view.addSubview(segmentCoverView)
        segmentCoverView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight + 40.fit + 4, left: 0, bottom: 0, right: 0))
        }
    }
    
    /// 事件
    private func bind() {
        
        if !Date.shouldExecuteNewLogic() {
            /// 标题点击
            titleLalbel.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                guard let `self` = self else { return }
                self.toggleCctypeExchange()
            }).disposed(by: rx.disposeBag)
            
            /// 显示segment
            showSegmentButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
                guard let `self` = self else { return }
                self.toggleCctypeExchange()
            }).disposed(by: rx.disposeBag)
        }
        
        /// 显示版本切换时 其他区域的覆盖
        segmentCoverView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleCctypeExchange()
        }).disposed(by: rx.disposeBag)
        
        segmentCoverView.rx.panGesture().when(.began).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleCctypeExchange()
        }).disposed(by: rx.disposeBag)
        
        /// 类型切换
        segmentView.selectedCalendarType = { [weak self] ctype in
            guard let `self` = self else { return }
            self.calendarType = ctype
            //有活动 执行动画
            if self.viewModel.calendarGuideModel.value.canApply && viewModel.calendarGuideDelay.value <= 0 {
                self.currentMainVC.updateAnimate()
            }
            ///切换后福利为标准
            self.chestViewModel.currentCalendarRealy.accept(1)
        }
        
        /// 类型切换- 背景色
        segmentView.selectedCalendarTypeColor = { [weak self] ctcolor in
            guard let `self` = self else { return }
            self.view.backgroundColor = ctcolor
            self.customNavBarView.backgroundColor = ctcolor
        }
        
        /// 领取记录
        giftButton.rx.tap.throttle(RxTimeInterval.milliseconds(200), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            if self.showSegmentButton.isSelected {
                self.toggleCctypeExchange()
            } else {
                if QLink.hasJumpLogin() {
                    routeToURL(URLPathMap.routeNewCherishCalendarClaimRecordVC)
                }
            }
        }).disposed(by: rx.disposeBag)
        
        /// 日历按钮
        calendarButton.rx.tap.throttle(RxTimeInterval.milliseconds(200), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            if self.showSegmentButton.isSelected {
                self.toggleCctypeExchange()
            } else {
                self.calendarSelectorView.show()
                self.isShowCalendar = true
                self.setNeedsStatusBarAppearanceUpdate()
            }
        }).disposed(by: rx.disposeBag)
        
        /// 跳转到今日
        todayButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            if self.showSegmentButton.isSelected {
                self.toggleCctypeExchange()
            } else {
                self.skipCardDate()
            }
        }).disposed(by: rx.disposeBag)
        
        /// 阅历分享
        shareButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            if self.showSegmentButton.isSelected {
                self.toggleCctypeExchange()
            } else {
                self.showShareSheet()
            }
        }).disposed(by: rx.disposeBag)
        
        ///评论展示 时顶部分享按钮
        minTopHeader.shareButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.showShareSheet()
        }).disposed(by: rx.disposeBag)
        
        ///将评论收回到最小态
        minTopHeader.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.bottomSheet.displayMinAndScrollToTop()
        }).disposed(by: rx.disposeBag)
        
        ///明天见的数据
        viewModel.calendarTomorrowModel.asDriver().skip(1).drive(onNext: { [weak self] (model) in
            guard let `self` = self else { return }
            self.setProgressLabelTextAtt()
        }).disposed(by: rx.disposeBag)
        viewModel.fetchSeeYouTomorrow()
        
        ///用户反馈
        faceBackView.clickBlock = { [weak self] refId in
            guard let `self` = self else { return }
            self.dateList.forEach { item in
                if item.refId == refId {
                    item.hasShowFeedback = false
                }
            }
            ///更改当前mainVC的模型数据
            self.getCurrentMainVC().dataModel.hasShowFeedback = false
        }
        ///反馈移除
        faceBackView.dismissBlock = { [weak self] in
            guard let `self` = self else { return }
            ///设置评论间距
            self.bottomSheet.updateSheetMinHeight(height: QHeightScreen - NavBarHeight - 8 - 24 - mainHeight)
        }
        
        ///活动引导 区域动画
        viewModel.calendarGuideModel.asDriver().skip(1).drive(onNext: { [weak self] (model) in
            guard let `self` = self else { return }
            if model.canApply {
                self.updateActivityGuideFrame()
                if self.viewModel.calendarGuideDelay.value == -1 && (!self.guideLottieView.isHidden || !self.guideGifView.isHidden) {
                    ///进入时
                    self.playGuideLottieLittle()
                }
            }
            
        }).disposed(by: rx.disposeBag)
        
        ///活动引导 延迟时间显示
        viewModel.calendarGuideDelay.asDriver().skip(1).drive(onNext: { [weak self] (model) in
            guard let `self` = self else { return }
            if !self.viewModel.calendarGuideModel.value.canApply || bottomSheet.displayState == .maxDisplay {
                return
            }
            if self.viewModel.calendarGuideModel.value.guideConfig.effectFileType == 1 {
                ///gif
                self.playGifGuide()
            } else {
                ///lottie
                self.playLottieGuide()
            }
            if self.viewModel.calendarGuideDelay.value == -2 {
                //无配置小精灵
                self.currentMainVC.updateAnimate()
            }
        }).disposed(by: rx.disposeBag)
        
        //点击龙字
        self.chestViewModel.findDragonRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            let dataModel = currentMainVC.dataModel
            let isLitUp = dataModel.isLitUp
            let calendarDate = dataModel.shareCalendarDate ?? ""
            let today =  Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.currentMainVC.dataModel.currentDate)
            model.isToday = today
            model.currentTime = calendarDate
            model.fromPage = .main
            // 处理初始位置
            if calendarType == .norm {
                let normFrame = currentMainVC.normView.bottomView.convert(currentMainVC.normView.bottomView.dragImgView.frame, to: currentMainVC.normView)
                let dragFrame = currentMainVC.normView.convert(normFrame, to: self.view)
                model.orginRect = dragFrame
            } else {
                let zodFrame = currentMainVC.zodView.bottomView.convert(currentMainVC.zodView.bottomView.dragImgView.frame, to: currentMainVC.zodView)
                let dragFrame = currentMainVC.zodView.convert(zodFrame, to: self.view)
                model.orginRect = dragFrame
            }

            if !SiSYPHEAuth.isSignIn {
                if today {
                    DargLightAlertView().show(model: model, type: .nologin) { [weak self] in
                        self?.showDragImage()
                    }
                } else {
                    DargLightAlertView().show(model: model, type: .otherNologin) { [weak self] in
                        self?.showDragImage()
                    }
                }
                
            } else {
                if today {
                    DargLightAlertView().show(model: model, type: .light) { [weak self] in
                        self?.showDragImage()
                    }
                } else {
                    if isLitUp {
                        DargLightAlertView().show(model: model, type: .otherLight) { [weak self] in
                            self?.showDragImage()
                        }
                    } else {
                        DargLightAlertView().show(model: model, type: .nolight) { [weak self] in
                            self?.showDragImage()
                        }
                    }
                }
                
            }
            ///隐藏龙字
            if calendarType == .norm {
                currentMainVC.normView.bottomView.dragImgView.isHidden = true
            } else {
                currentMainVC.zodView.bottomView.dragImgView.isHidden = true
            }

        }).disposed(by: rx.disposeBag)
        
        ///扫码
        viewModel.sweepCanGuide.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            switch model {
            case .zoda:
                self.isErrorShow = true
                DispatchQueue.main.asyncAfter(deadline: .now() + 1 ){
                    CalendarWelcomeAlertView().show(type: .drag) {
                        self.isErrorShow = false
                        self.currentMainVC.playCurrentDateLottie()
                        self.viewModel.calendarGuideModel.accept(self.viewModel.calendarBeforGuideModel.value)
                    }
                }
                self.refreshData()
            case .norg:
                self.isErrorShow = true
                DispatchQueue.main.asyncAfter(deadline: .now() + 1 ){
                    CalendarWelcomeAlertView().show(type: .normal) {
                        self.isErrorShow = false
                        self.currentMainVC.playCurrentDateLottie()
                        self.viewModel.calendarGuideModel.accept(self.viewModel.calendarBeforGuideModel.value)
                    }
                }
                self.refreshData()
            case .past:
                self.isErrorShow = true
                self.selectDate = nil
                CalendarCurrentAlertView().show(type: .past) {
                    self.isErrorShow = false
                    self.currentMainVC.playCurrentDateLottie()
                    self.viewModel.calendarGuideModel.accept(self.viewModel.calendarBeforGuideModel.value)
                }
                self.refreshData()
            case .futer:
                self.isErrorShow = true
                self.selectDate = nil
                CalendarCurrentAlertView().show(type: .future) {
                    self.isErrorShow = false
                    self.currentMainVC.playCurrentDateLottie()
                    self.viewModel.calendarGuideModel.accept(self.viewModel.calendarBeforGuideModel.value)
                }
                self.refreshData()
            case .can:
                self.refreshData()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        ///空视图点击回调
        view.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.refreshData()
        }
        
    }
    
    //MARK: - 刷新数据
    /// 刷新显示数据
    func refreshData() {
        guard let currentDate = self.selectDate else {
            self.fetchData(date: QSign.shared.getSystemTime())
            return
        }
        self.fetchData(date: currentDate)
    }
    
    /// 选中 设置日期
    /// - Parameter date: 日期
    func skipCardDate(date: Date = QSign.shared.getSystemTime()) {
        self.fetchDatgaAttribute = .normal
        self.fetchData(date: date)
    }
    
    /// 获取当前日期详情
    /// - Parameter date: 日期
    func fetchData(date: Date = QSign.shared.getSystemTime(), _ refrsh: Bool = false) {
        self.viewModel.fetchDateList(selectDate: date, attribute: self.fetchDatgaAttribute) { [weak self] (list) in
            guard let `self` = self else { return }
            ///获取福利
            if self.viewModel.sweepCanGuide.value == .can || self.viewModel.sweepCanGuide.value == .def {
                ///获取活动信息
//                self.viewModel.queryGuideActivityConfig()
                self.viewModel.calendarGuideModel.accept(self.viewModel.calendarBeforGuideModel.value)
            }
            ///处理初始事件
            self.placeView.removeFromSuperview()
            self.giftButton.isEnabled = true
            self.calendarButton.isEnabled = true
            if !currentMainVC.isTomorrow {
                self.shareButton.isEnabled = true
            }
            
            if list.count <= 0 { return }
            switch self.fetchDatgaAttribute {
            case .normal:
                SILoading.loading()
                self.dateList = list
            case .last:
                self.lastDataSource = list
            case .next:
                self.nextDataSource = list
            }
            self.updateDateList(date: date, refrsh)
            self.view.si.removeEmptyView()
        } failBlock: { [weak self] (model) in
            guard let `self` = self else { return }
            self.view.emptyView.backgroundColor = .color_background_gray_1
            self.view.si.reloadEmptyView(.faild)
        }
    }
    
    /// 跳转到固定日期
    /// - Parameter date: 日期
    func updateDateList(date: Date, _ refrsh: Bool = false) {
        switch fetchDatgaAttribute {
        case .normal:
            progressLabel.isHidden = false
            allViewControllers.removeAll()
            allViewControllers.append(contentsOf: forEachAppendMianVC(dataSource: dateList))
            let targetDate = dateList.last?.currentDate ?? Date()
            let isToday = checkLastDayIsTodayAddTomorrow(targetDate: targetDate)
            if let date = self.selectDate {
                // 跳转选中
                if let index = dateList.firstIndex(where: {$0.currentDate.si.stringIOS15_4(withFormat: self.calendarSelectorView.dateWithFormat) ==  date.si.stringIOS15_4(withFormat: calendarSelectorView.dateWithFormat)}) {
                    skipSelectedDateMainVC(mainVcIndex: index, refrsh)
                }
                selectDate = nil
            } else {
                // 设置初始引导页
                if isToday {
                    ///如果是发现进入
                    if fromType == .find || fromType == .personalComment {
                        fromType = .none
                        skipSelectedDateMainVC(mainVcIndex: allViewControllers.count - 2, refrsh)
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                            self.bottomSheet.displayMax()
                        }
                    } else {
                        //其他
                        if viewModel.recordFirstAnimat.value {
                            //当天首次
                            viewModel.recordFirstAnimat.accept(false)
                            updateCurrentMainVC(mainVc: allViewControllers[allViewControllers.count - 3], refrsh)
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                                self.skipSelectedDateMainVC(mainVcIndex: self.allViewControllers.count - 2, refrsh)
                            }
                        } else {
                            skipSelectedDateMainVC(mainVcIndex: allViewControllers.count - 2, refrsh)
                        }
                    }
                } else {
                    skipSelectedDateMainVC(mainVcIndex: allViewControllers.count - 1, refrsh)
                }
            }
            updateTodayButtonState(date: date)
            
        case .last:
            if let dataSource = lastDataSource {
                if dateList.contains(where: { return $0.currentDate == dataSource.first?.currentDate }) {
                    lastDataSource = nil
                } else {
                    dateList.insert(contentsOf: dataSource, at: 0)
                    allViewControllers.insert(contentsOf: forEachAppendMianVC(dataSource: dataSource), at: 0)
                    lastDataSource = nil
                }
            }
        case .next:
            if let dataSource = nextDataSource {
                
                if dateList.contains(where: { return $0.currentDate == dataSource.first?.currentDate }) {
                    nextDataSource = nil
                } else {
                    dateList.append(contentsOf: dataSource)
                    allViewControllers.append(contentsOf: forEachAppendMianVC(dataSource: dataSource))
                    let targetDate = dataSource.last?.currentDate ?? Date()
                    checkLastDayIsTodayAddTomorrow(targetDate: targetDate)
                    nextDataSource = nil
                }
                
            }
        }
    }
    
    ///跳转选中日期
    private func skipSelectedDateMainVC(mainVcIndex: Int, _ refrsh: Bool = false) {
        let goalVC = allViewControllers[mainVcIndex]
        ///明天见->当前 bottomSheet
        if currentMainVC.isTomorrow {
            resertBottomSheetSnp(show: true)
        }
        updateCurrentMainVC(mainVc: goalVC, refrsh)
        currentMainIndex = mainVcIndex
        ///更新评论小条
        minTopHeader.questionLalbel.text = goalVC.dataModel.ask
        faceBackView.setupData(model: goalVC.dataModel)
        ///设置评论间距
        bottomSheet.updateSheetMinHeight(height: QHeightScreen - NavBarHeight - 8 - (goalVC.dataModel.hasShowFeedback ? 38 : 24) - mainHeight)
    }
    
    /// 循环创建mainVC 并添加到allVC
    /// - Parameter dataSource: model列表
    /// - Returns: mainVC列表
    private func forEachAppendMianVC(dataSource: [FocusConfigCalendarModel]) -> [NCCalendarMainVC] {
        var vcSource = [NCCalendarMainVC]()
        dataSource.forEach { item in
            let vc = NCCalendarMainVC()
            vc.calendarType = calendarType
            vc.dataModel = item
            vc.activityModel = viewModel.calendarGuideModel.value
            vcSource.append(vc)
        }
        return vcSource
    }
    
    ///判断是否添加明天见
    @discardableResult
    private func checkLastDayIsTodayAddTomorrow(targetDate: Date) -> Bool {
        if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: targetDate) {
            ///添加明天
            let lastVC = NCCalendarMainVC()
            lastVC.calendarType = calendarType
            lastVC.isTomorrow = true
            allViewControllers.append(lastVC)
            return true
        }
        return false
    }
    
    //MARK: - 分享
    private func showShareSheet() {
        lazy var shareKit = ImageViewShareCollectKit().then { kit in
            kit.shareViewStyle = .calendarCardShareChannal
        }
        self.shareKit = shareKit
        let shareModel = ShareModel()
        shareModel.calendarModel = self.currentMainVC.dataModel
        shareModel.calendarModel?.commentCount = self.bottomSheet.commentView?.viewModel.totalVariable.value ?? 0
        shareModel.calendarModel?.commentList = self.bottomSheet.commentView?.commentList ?? [CommentListModel]()
        shareModel.calendarModel?.calendarType = self.calendarType
        self.shareKit?.shareModel = shareModel
        self.shareKit?.showCardType(cardType: .cardCalendar)
    }
    
    //MARK: - 滚动观察
    func handleFrameChange(_ newContentFrame: CGRect) {
        if newContentFrame.minY < 93.fit {
            return
        }
        
        let maxH = NCCalendarCommentSheetView.sheetMaxHeight
        let minH = bottomSheet.defaultMininumDisplayHeight
        let totalH = maxH - minH
        var scale = ((QHeightScreen - newContentFrame.minY) - minH) / totalH
        ///当进行上滑滚动时，需要隐藏小精灵 , 显示延迟时间小于1
        if viewModel.calendarGuideModel.value.canApply && viewModel.calendarGuideDelay.value == 0 {
//                guideLottieView.isHidden = scale > 0.01
            if scale > 0.01 && guideLottieView.isAnimationPlaying {
                guideLottieView.stop()
            }
            if scale > 0.01 && guideGifView.isPlaying {
                guideGifView.stopAnimate()
            }
        }
        scale = scale > 1 ? 1 : scale
        
        ///主界面宽度
        let scaleW = (1.0-scale) < mainScaleW ? mainScaleW : (1.0-scale)
        ///主界面高度
        let scaleH = (1.0-scale) < mainScaleH ? mainScaleH : (1.0-scale)
        if (1.0-scale) < mainScaleH {
            currentMainVC.updateMinHidden(hidden: false)
        } else {
            currentMainVC.updateMinHidden(hidden: true)
        }
        ///导航栏背景
        if scale < 0.11 {
            customNavBarView.backgroundColor = themeColor
        } else {
            customNavBarView.backgroundColor = .clear
        }
        mianContentView.transform = CGAffineTransform(translationX: -(QWidthScreen/2.0-16.0)*(1.0-scaleW), y: -(mainHeight/2.0 + 42.fit)*(1.0-scaleH)).scaledBy(x: scaleW, y: scaleH)
        customNavBarView.alpha = (1.0-scale*2.0)
        
        ///更新评论上滑后 问题头部的透明度
        if (140.fit + QHeightStatus) > newContentFrame.minY {
            minTopHeader.isHidden = false
            minTopHeader.updateAllAlphaValue(pha: ((140.fit + QHeightStatus) - newContentFrame.minY) / (140.fit - 93.fit) )
        } else {
            minTopHeader.isHidden = true
        }
    }
    
    //MARK: - 设置底部显示
    /// 设置日期进度 text
    private func setProgressLabelTextAtt() {
//        let progrssStr = viewModel.calendarTomorrowModel.value.yearPassedPercentage
        let textFirst = "今天是\(Date().year)年第 \(viewModel.calendarTomorrowModel.value.dayOfYear) 天"
        let firstAtt = NSMutableAttributedString(string: textFirst, attributes: [.font:UIFont.xRegular(14.fit), .foregroundColor:UIColor.xWhite(0.6)])
        firstAtt.addAttributes([.font:UIFont.xMedium(24.fit), .foregroundColor:UIColor.white], range: NSRange(location: 10, length: viewModel.calendarTomorrowModel.value.dayOfYear.count))
        progressLabel.attributedText = firstAtt
    }
    
    /// 更新今天按钮显示状态
    /// - Parameter date: 当前时间
    func updateTodayButtonState(date: Date?) {
        if let date = date {
            let isToday = date.si.stringIOS15_4(withFormat: self.calendarSelectorView.dateWithFormat) == QSign.shared.getSystemTime().si.stringIOS15_4(withFormat: self.calendarSelectorView.dateWithFormat)
            self.todayButton.isHidden = isToday
        } else {
            self.todayButton.isHidden = false
        }
    }
    
    /// 翻页到传入阅历页
    /// - Parameter mainVc: 阅历主页
    func updateCurrentMainVC(mainVc: NCCalendarMainVC, _ refrsh: Bool = false) {
        if Calendar.current.compare(currentMainVC.dataModel.currentDate, to: mainVc.dataModel.currentDate, toGranularity: .day) == .orderedAscending {
            mainViewVC.setViewControllers([mainVc], direction: .forward, animated: !refrsh, completion: nil)
        } else {
            mainViewVC.setViewControllers([mainVc], direction: .reverse, animated: !refrsh, completion: nil)
        }
        currentMainVC = mainVc
    }
    
    //MARK: - 显示版本切换
    func toggleCctypeExchange() {
        showSegmentButton.isSelected = !showSegmentButton.isSelected
        if showSegmentButton.isSelected {
            setupSegmentCoverSnp()
            segmentView.isHidden = false
            UIView.animate(withDuration: 0.3) {
                self.showSegmentButton.transform = CGAffineTransform(rotationAngle: CGFloat(Double.pi))
                self.segmentView.snp.updateConstraints { make in
                    make.top.equalToSuperview().offset(NavBarHeight + 4)
                }
                self.view.layoutIfNeeded()
            }
        } else {
            segmentCoverView.removeFromSuperview()
            UIView.animate(withDuration: 0.3) {
                self.showSegmentButton.transform = .identity
                self.segmentView.snp.updateConstraints { make in
                    make.top.equalToSuperview().offset(NavBarHeight - 40.fit - 4)
                }
                self.view.layoutIfNeeded()
            } completion: { finish in
                self.segmentView.isHidden = true
            }
        }
    }
    
    //MARK: - 引导小精灵
    /// 更新显示小精灵 位置 大小
    func updateActivityGuideFrame() {
        let sizeW = (375.0*viewModel.calendarGuideModel.value.guideConfig.guideSizeWide).fit
        let sizeH = (375.0*viewModel.calendarGuideModel.value.guideConfig.guideSizeHeight).fit
        let offsetX = (375.0*viewModel.calendarGuideModel.value.guideConfig.guideSizeXOffset).fit
        let offsetY = (375.0*viewModel.calendarGuideModel.value.guideConfig.guideSizeXOffset).fit + 4
        if viewModel.calendarGuideModel.value.guideConfig.effectFileType == 1 {
            ///gif
            guideGifView.loopRepeatCount = viewModel.calendarGuideModel.value.guideConfig.guideEffectLoopTimes.float
            guideGifView.snp.remakeConstraints { make in
                make.size.equalTo(CGSize(width: sizeW, height: sizeH))
                make.left.equalToSuperview().offset(offsetX)
                make.top.equalTo(segmentView.snp.bottom).offset(offsetY)
            }
        } else {
            ///lottie
            guideLottieView.loopMode = LottieLoopMode.repeat(viewModel.calendarGuideModel.value.guideConfig.guideEffectLoopTimes.float)
            guideLottieView.snp.remakeConstraints { make in
                make.size.equalTo(CGSize(width: sizeW, height: sizeH))
                make.left.equalToSuperview().offset(offsetX)
                make.top.equalTo(segmentView.snp.bottom).offset(offsetY)
            }
        }
        
        ///如果活动后请求
        allViewControllers.forEach { calVC in
            calVC.activityModel = viewModel.calendarGuideModel.value
        }
        if viewModel.sweepCanGuide.value == .norg || viewModel.sweepCanGuide.value == .zoda {
            ///扫码 -》自动开
            currentMainVC.startFastClickAnimate(area: viewModel.calendarGuideModel.value.clickConfig.triggerArea)
        }
        ///设置动画
        setupGuideAnimation()
    }
    
    //登录成功通知
    override func baseLoginSucessDataRefresh() {
        //查询当前龙字是否已经点亮 - 刷新数据
        fetchDatgaAttribute = .normal
        selectDate = currentMainVC.dataModel.currentDate
        fetchData(date: currentMainVC.dataModel.currentDate, true)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
    
}

