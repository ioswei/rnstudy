//
//  SIWSMembershipCodeSheetView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import protocol RxSwift.Disposable
import let SiSYPHEBase.QNotification
import typealias RxSwift.RxTimeInterval
import class RxSwift.MainScheduler
import class RxSwift.Observable
import let SiSYPHEBase.QWidthScreen

class SIWSMembershipCodeSheetView: SIActionSheetView {
    
    private let background = UIImageView(image: R.image.bg_s_pop())

    private lazy var memberCodeView = SIMemberCodeView().then { _ in
    }
    
    private lazy var popView: SIMemberCodePopView = {
        let view = SIMemberCodePopView()
        return view
    }()
    
    private var timerDisposable: Disposable?
    
    ///获取当前屏幕亮度
    private let screenBrightness = UIScreen.main.brightness
    
    private let backgroundImage = UIImageView(image: R.image.bg_s_pop())
    
    private let viewModel = MemberCodeViewModel.instance
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        isHandleBar = true
        //监听截屏通知
        NotificationCenter.default.addObserver(self, selector: #selector(screenShots), name: UIApplication.userDidTakeScreenshotNotification, object: nil)
        //登录成功通知
        QNotification.addObserver(self, selector: #selector(refreshData),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        QNotification.addObserver(self, selector: #selector(resignActive), name: UIApplication.willResignActiveNotification, object: nil)
        QNotification.addObserver(self, selector: #selector(becomeActive), name: UIApplication.didBecomeActiveNotification, object: nil)
    }
    
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewLayout() {
        super.viewLayout()
        handView.backgroundColor = .clear
        mainView.backgroundColor = UIColor.color_text_icon_brand_primary
        contentView.backgroundColor = UIColor.color_text_icon_brand_primary
        backgroundImage.contentMode = .scaleToFill
        contentView.addSubview(backgroundImage)
        backgroundImage.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            //1170 1995
            make.height.equalTo(QWidthScreen * ((R.image.bg_s_pop()?.size.height ?? 0) / (R.image.bg_s_pop()?.size.width ?? 0)))
        }
        contentView.addSubview(memberCodeView)
        memberCodeView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xl - 21.sfit)
        }
        
        memberCodeView.agreementBlock = { [weak self] in
            guard let self = self else { return }
            /// 协议跳转
            if let model = self.viewModel.memberCodeModelRelay.value {
                self.popView.model = model
            }
            self.popView.show()
        }
        
        memberCodeView.refreshBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshData()
        }
        
        mainView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.mainView.si.addHud()
            self.refreshData()
        }
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }
    // MARK: bind
    
    override func bind() {
        super.bind()
        viewModel.memberCodeModelRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self, let model = model else { return }
            self.mainView.si.removeEmptyView()
            self.mainView.si.dismissHud()
            self.memberCodeView.model = model
            self.refreshQrCode()
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let `self` = self else { return }
            self.mainView.si.dismissHud()
            switch action {
            case .failed:
                self.mainView.si.reloadEmptyView(.faild)
                break
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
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
    
    /// 截屏行为
    @objc private func screenShots() {
        refreshData()
        SIToast.makeToast("因发生截图行为，会员码已刷新，原会员码失效", .warning, false, .window)
    }
    
    @objc func refreshData() {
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
