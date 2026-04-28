//
//  MemberCodeVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightStatus
import SiSYPHEUIKit
import UIKit


class MemberCodeVC: SBaseViewController {
    
    private var timerDisposable: Disposable?
    
    ///获取当前屏幕亮度
    private let screenBrightness = UIScreen.main.brightness
    
    private let background = UIImageView(image: R.image.bg_s_pop())
    
    //    private let topMargin:CGFloat = (QHeightScreen - QHeightBottom - NavBarHeight - 551) * 0.2446 + NavBarHeight
    
    private let viewModel = MemberCodeViewModel.instance
    
    //    private lazy var tableView = UITableView().then { tableView in
    //        tableView.si.tableViewDefault()
    //        tableView.backgroundColor = .clear
    //        tableView.separatorStyle = .none
    //        tableView.allowsSelection = false
    //        tableView.bounces = false
    //        tableView.rowHeight = 551
    //        let header = UIView(frame: CGRect(x: 0.0, y: 0.0, width: QWidthScreen, height: topMargin ))
    //        tableView.tableHeaderView = header
    //        tableView.register(cellWithClass: MemberCodeCell.self)
    //        tableView.dataSource = self
    //    }
    
    private lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.bounces = false
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
    }
    
    private lazy var contentView = SIMemberCodeView().then { _ in
    }
    
    private lazy var logoView = UIImageView(image: R.image.ic_s_logo())
    
    private lazy var popView: SIMemberCodePopView = {
        let view = SIMemberCodePopView()
        return view
    }()
    
    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "会员码"
        navBar.titleColor = .color_text_icon_white_1
        navBar.backgroundColor = .clear
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
    }
    
    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_white_1))
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    // MARK: - Lifecycle
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        if screenBrightness < 0.8 {
            UIScreen.main.brightness = 0.8
        }
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        UIScreen.main.brightness = screenBrightness
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        //        self.customNavBarView.backgroundColor = .clear
        //        self.customNavBarView.tintColor = .white
        //        self.customTitle = "会员码"
        //        self.view.insertSubview(self.tableView, at: 0)
        //
        //        self.tableView.snp.makeConstraints { maker in
        //            maker.edges.equalToSuperview()
        //        }
        
        viewLayout()
        bind()
        //监听截屏通知
        NotificationCenter.default.addObserver(self, selector: #selector(screenShots), name: UIApplication.userDidTakeScreenshotNotification, object: nil)
        //登录成功通知
        QNotification.addObserver(self, selector: #selector(refreshData),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        QNotification.addObserver(self, selector: #selector(resignActive), name: UIApplication.willResignActiveNotification, object: nil)
        QNotification.addObserver(self, selector: #selector(becomeActive), name: UIApplication.didBecomeActiveNotification, object: nil)
    }
    
    // MARK: viewLayout
    
    private func viewLayout() {
        view.backgroundColor = UIColor.color_text_icon_brand_primary
        background.contentMode = .scaleToFill
        view.addSubview(background)
        background.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.equalToSuperview()
            //1170 1995
            make.height.equalTo(QWidthScreen * ((R.image.bg_s_pop()?.size.height ?? 0) / (R.image.bg_s_pop()?.size.width ?? 0)))
        }
        
        view.addSubview(scrollView)
        scrollView.snp.makeConstraints { make in
            make.left.trailing.bottom.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
        
        scrollView.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(56.sfit)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.width.equalTo(view.snp.width).offset(-SpacingMacro.spacing_m*2-0.1)
            make.bottom.equalToSuperview()
        }
        
        view.addSubview(logoView)
        logoView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
//            make.top.equalTo(contentView.snp.bottom).offset(79.sfit)
            make.bottom.equalTo(-56.sfit)
        }
        
        customNavBarView.isHidden = true
        view.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.top.equalTo(QHeightStatus)
            make.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        contentView.agreementBlock = { [weak self] in
            guard let self = self else { return }
            /// 协议跳转
            if let model = self.viewModel.memberCodeModelRelay.value {
                self.popView.model = model
            }
            self.popView.show()
        }
        contentView.refreshBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshData()
        }
    }
    
    // MARK: bind
    
    private func bind() {
        
        viewModel.memberCodeModelRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self, let model = model else { return }
            self.contentView.model = model
            self.refreshQrCode()
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { action in
            switch action {
            case .failed:
                break
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        //判断是否已经有数据
        if let model = viewModel.memberCodeModelRelay.value, model.userCode.isEmpty {
            viewModel.refreshMemberCode()
        } else if viewModel.memberCodeModelRelay.value == nil {
            viewModel.refreshMemberCode()
        }
        
        if let model = self.viewModel.memberCodeModelRelay.value {
            self.contentView.model = model
        }
        //        tableView.reloadData()
    }
    
    // MARK: Method
    
    /// 屏幕亮度
    @objc private func resignActive() {
        UIScreen.main.brightness = screenBrightness
    }
    
    /// 屏幕亮度处理
    @objc private func becomeActive() {
        if screenBrightness < 0.8 {
            UIScreen.main.brightness = 0.8
        }
    }
    
    //3D 点击移除
    @objc private func removeVC() {
        self.leftAction()
    }
    
    /// 截屏行为
    @objc private func screenShots() {
        refreshData()
        SIToast.makeToast("因发生截图行为，会员码已刷新，原会员码失效", .warning, false, .window)
    }
    
    @objc private func refreshData() {
        self.viewModel.refreshMemberCode()
    }
    
    /// 刷新二维码定时器
    private func refreshQrCode() {
        timerDisposable?.dispose()
        let timer = Observable<Int>.timer(RxTimeInterval.seconds(1 * 60), period: RxTimeInterval.seconds(1 * 60), scheduler: MainScheduler.instance)
        timerDisposable = timer.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.refreshData()
        })
    }
    
    deinit {
        QNotification.removeObserver(self)
        timerDisposable?.dispose()
    }
}
//
//extension MemberCodeVC : UITableViewDataSource, UITableViewDelegate {
//    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
//        return 1
//    }
//
//    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
//        let cell = tableView.dequeueReusableCell(withClass: MemberCodeCell.self)
//        if let model = self.viewModel.memberCodeModelRelay.value {
//            cell.model = model
//        }
//        cell.actionBlock = { [weak self] in
//            guard let self = self else { return }
//            self.refreshData()
//        }
//
//        return cell
//    }
//}
