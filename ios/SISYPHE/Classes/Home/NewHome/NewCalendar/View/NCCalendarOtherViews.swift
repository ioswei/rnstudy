//
//  NCCalendarOtherViews.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import Lottie



/// 阅历主界 底部反馈
class NCCalendarFacbackView: UIView {
    
    var clickBlock: ((String) -> Void)?
    var dismissBlock: Function?
    /// 数据请求
    private let viewModel = CherishCalendarViewModel()
    /// 当前model
    private var dataModel: FocusConfigCalendarModel?
    /// 停止动画
    private var endAnimate: Bool = false
    /// 描述
    lazy var titleLabel = UILabel().then { label in
        label.text = "喜欢今天的阅历内容吗？告诉我们吧"
        label.font = .xRegular(10)
        label.textColor = .white
        label.alpha = 0.62
        label.isHidden = true
    }
    
    /// 点击提示
    lazy var thanksLabel = UILabel().then { label in
        label.text = "谢谢你的反馈"
        label.font = .xRegular(10)
        label.textColor = .white
        label.alpha = 0.62
        label.isHidden = true
        label.transform = CGAffineTransform(translationX: 0, y: 20)
    }
    
    /// 还可以
    lazy var okButton = NoHighlightButton().then { button in
        button.setTitle("还可以", for: .normal)
        button.setTitleColor(.xWhite(0.5), for: .normal)
        button.titleLabel?.font = .xRegular(8)
        button.si.boderColor(.xWhite(0.62), boderWidth: 0.5)
        button.si.viewRadius(7.0)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 3)
        button.isHidden = true
    }
    
    /// 不行
    lazy var noButton = NoHighlightButton().then { button in
        button.setTitle("要加油", for: .normal)
        button.setTitleColor(.xWhite(0.5), for: .normal)
        button.titleLabel?.font = .xRegular(8)
        button.si.boderColor(.xWhite(0.62), boderWidth: 0.5)
        button.si.viewRadius(7.0)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 3, right: 10)
        button.isHidden = true
    }
    
    /// 关闭
    lazy var closeButton = NoHighlightButton().then { button in
        button.setImage(R.image.nc_back_close(), for: .normal)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = true
        viewLayout()
        bind()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([titleLabel, thanksLabel, okButton, noButton, closeButton])
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(16)
        }
        
        okButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 38, height: 14))
            make.centerY.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right).offset(7)
        }
        
        noButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 38, height: 14))
            make.centerY.equalToSuperview()
            make.left.equalTo(okButton.snp.right).offset(7)
        }
        
        thanksLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right).offset(7)
        }
        
        closeButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 8, height: 8))
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(16)
        }
        
    }
    
    private func bind() {
        okButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.okButton.setTitleColor(.xWhite(0.8), for: .normal)
            self.okButton.si.boderColor(.xWhite(0.8), boderWidth: 0.5)
            ///还可
            if QLink.hasJumpLogin() {
                viewModel.fetchCalendarFeedBack(id: self.dataModel?.refId ?? "", type: "1") {
                    
                }
                self.clickBlock?(self.dataModel?.refId ?? "")
                self.setupFeedBackTips()
            }
        }).disposed(by: rx.disposeBag)
        
        noButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.noButton.setTitleColor(.xWhite(0.8), for: .normal)
            self.noButton.si.boderColor(.xWhite(0.8), boderWidth: 0.5)
            ///加油
            if QLink.hasJumpLogin() {
                viewModel.fetchCalendarFeedBack(id: self.dataModel?.refId ?? "", type: "2") {
                    
                }
                self.clickBlock?(self.dataModel?.refId ?? "")
                self.setupFeedBackTips()
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    /// 设置反馈成功样式
    private func setupFeedBackTips() {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            if self.endAnimate {
                return
            }
            UIView.animate(withDuration: 0.5) {
                self.thanksLabel.isHidden = false
                self.thanksLabel.transform = .identity
            }
            
            UIView.animate(withDuration: 0.5, delay: 0.15) {
                if !self.endAnimate {
                    self.okButton.transform = CGAffineTransform(translationX: 0, y: -34)
                    self.noButton.transform = CGAffineTransform(translationX: 0, y: -34)
                }
            } completion: { finish in
                if !self.endAnimate {
                    self.okButton.isHidden = true
                    self.noButton.isHidden = true
                }
            }
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                ///主页需要改变间距
                if !self.endAnimate {
                    self.titleLabel.isHidden = true
                    self.thanksLabel.isHidden = true
                    self.dismissBlock?()
                }
            }
        }
        self.endAnimate = false
    }
    
    /// 设置数据
    /// - Parameter model: 数据
    public func setupData(model: FocusConfigCalendarModel) {
        dataModel = model
        endAnimate = true
        if model.hasShowFeedback {
            resertAnimateStaute()
            titleLabel.text = model.feedbackContent.isEmpty ? "喜欢今天的阅历内容吗？告诉我们吧" : model.feedbackContent
            okButton.setTitle(model.feedbackButtonOne.isEmpty ? "还可以" : model.feedbackButtonOne, for: .normal)
            noButton.setTitle(model.feedbackButtonTwo.isEmpty ? "要加油" : model.feedbackButtonTwo, for: .normal)
        }
        thanksLabel.isHidden = !model.hasShowFeedback
        titleLabel.isHidden = !model.hasShowFeedback
        okButton.isHidden = !model.hasShowFeedback
        noButton.isHidden = !model.hasShowFeedback
    }
    
    /// 重置状态
    private func resertAnimateStaute() {
        okButton.setTitleColor(.xWhite(0.5), for: .normal)
        okButton.si.boderColor(.xWhite(0.65), boderWidth: 0.5)
        noButton.setTitleColor(.xWhite(0.5), for: .normal)
        noButton.si.boderColor(.xWhite(0.65), boderWidth: 0.5)
        okButton.layer.removeAllAnimations()
        noButton.layer.removeAllAnimations()
        thanksLabel.layer.removeAllAnimations()
        okButton.transform = .identity
        noButton.transform = .identity
        thanksLabel.transform = CGAffineTransform(translationX: 0, y: 34)
    }
    
}


/// 标准 和 生肖切换
class NCCTypeSegmentView: UIView {
    
    var animationStartTime: TimeInterval = 0.0
    var animationDuration: TimeInterval = 0.3
    var displayLink: CADisplayLink?
    
    var startColor: UIColor = NCCalendarType.norm.getCalendarThemeColor()
    var endColor: UIColor = NCCalendarType.zodiac.getCalendarThemeColor()
    
    /// 切换阅历类型回调
    var selectedCalendarType: ((NCCalendarType) -> Void)?
    /// 切换阅历类型回调 - 替换背景颜色
    var selectedCalendarTypeColor: ((UIColor) -> Void)?
    /// 当前选择的类型
    var currentType: NCCalendarType = .norm {
        didSet{
            if currentType == .norm {
                setupdNormType()
            } else {
                setupdZodiacType()
            }
        }
    }
    
    /// 标准
    lazy var normButton = NoHighlightButton().then { button in
        button.setTitle("标准版", for: .normal)
        button.setTitleColor(.xWhite(0.75), for: .normal)
        button.setTitleColor(.x046626, for: .selected)
    }
    
    /// 生肖版
    lazy var zodiacButton = NoHighlightButton().then { button in
        button.setTitle("生肖版", for: .normal)
        button.setTitleColor(.xWhite(0.75), for: .normal)
        button.setTitleColor(.adapterColor("#0B0708"), for: .selected)
    }
    
    /// 选中的白色背景
    lazy var selectedView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(20.fit - 4)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
//        selectedNormType()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        addSubviews([normButton, zodiacButton, selectedView])
        sendSubviewToBack(selectedView)
        normButton.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: QWidthScreen/2.0 - 16.0))
        }
        
        zodiacButton.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: QWidthScreen/2.0 - 16.0, bottom: 0, right: 0))
        }
        
        selectedView.snp.makeConstraints { make in
            make.width.equalTo(QWidthScreen/2.0 - 20 - 4)
            make.left.top.equalToSuperview().offset(4)
            make.bottom.equalToSuperview().inset(4)
        }
        
    }
    
    private func bind() {
        
        normButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            self?.selectedNormType()
        }).disposed(by: rx.disposeBag)
        
        zodiacButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            self?.selectedZodiacType()
        }).disposed(by: rx.disposeBag)
        
    }
    
    /// 选中标准
    private func selectedNormType() {
        normButton.isSelected = true
        zodiacButton.isSelected = false
        normButton.titleLabel?.font = .xMedium(14.fit)
        zodiacButton.titleLabel?.font = .xRegular(14.fit)
        UIView.animate(withDuration: animationDuration, delay: 0, options: .curveEaseOut) {
            self.selectedView.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(4)
            }
            self.layoutIfNeeded()
        }
        setupDisplayLink(type: .norm)
        selectedCalendarType?(.norm)
    }
    
    private func setupdNormType() {
        normButton.isSelected = true
        zodiacButton.isSelected = false
        normButton.titleLabel?.font = .xMedium(14.fit)
        zodiacButton.titleLabel?.font = .xRegular(14.fit)
        self.selectedView.snp.updateConstraints { make in
            make.left.equalToSuperview().offset(4)
        }
    }
    
    /// 选中生肖
    private func selectedZodiacType() {
        normButton.isSelected = false
        zodiacButton.isSelected = true
        normButton.titleLabel?.font = .xRegular(14.fit)
        zodiacButton.titleLabel?.font = .xMedium(14.fit)
        UIView.animate(withDuration: animationDuration, delay: 0, options: .curveEaseOut) {
            self.selectedView.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(QWidthScreen/2.0 - 12)
            }
            self.layoutIfNeeded()
        }
        setupDisplayLink(type: .zodiac)
        selectedCalendarType?(.zodiac)
    }
    
    private func setupdZodiacType() {
        normButton.isSelected = false
        zodiacButton.isSelected = true
        normButton.titleLabel?.font = .xRegular(14.fit)
        zodiacButton.titleLabel?.font = .xMedium(14.fit)
        self.selectedView.snp.updateConstraints { make in
            make.left.equalToSuperview().offset(QWidthScreen/2.0 - 12)
        }
    }
    
    func setupDisplayLink(type: NCCalendarType) {
        if type == .norm {
            startColor = NCCalendarType.zodiac.getCalendarThemeColor()
            endColor = type.getCalendarThemeColor()
        } else {
            startColor = NCCalendarType.norm.getCalendarThemeColor()
            endColor = type.getCalendarThemeColor()
        }
        
        displayLink?.invalidate()
        displayLink = nil
        animationStartTime = CACurrentMediaTime()
        displayLink = CADisplayLink(target: self, selector: #selector(updateAnimation))
        displayLink?.add(to: .current, forMode: .default)
    }
    
    @objc func updateAnimation() {
        let currentTime = CACurrentMediaTime()
        let elapsed = currentTime - animationStartTime
        let progress = min(elapsed / animationDuration, 1.0)
        // 在这里可以使用 progress 做一些相应的操作
        let color = UIColor.interpolationColor(from: startColor, to: endColor, percent: progress)
        selectedCalendarTypeColor?(color ?? .x046626)
        if elapsed >= animationDuration {
            displayLink?.invalidate()
            displayLink = nil
        }
    }
    
}

/// 评论上滑到顶部时 的头部 除去 阅历
class NCCalendarMinTopView: UIView {
    
    /// 点击移除
    var clickDismisBlock: Function?
    
    /// 标签
    lazy var markLalbel = UILabel().then { label in
        label.text = "阅历问答"
        label.textColor = .xWhite(0.75)
        label.font = .xRegular(12.fit)
        label.alpha = 0
    }
    
    /// 问题
    lazy var questionLalbel = UILabel().then { label in
        label.text = "新的一年，你希望遇见怎样的自样的自"
        label.textColor = .xWhite(1)
        label.font = .xMedium(16.fit)
        label.numberOfLines = 2
        label.alpha = 0
    }
    
    /// 分享
    lazy var shareButton = QButton().then {
        $0.setImage(R.image.nc_icon_share(), for: .normal)
        $0.setImage(R.image.nc_icon_share()?.si.imageWithTintColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
        $0.si.setEnlargeEdge(top: 14, bottom: 14, left: 14, right: 14)
        $0.alpha = 0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([markLalbel, questionLalbel, shareButton])
        markLalbel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(76)
            make.top.equalToSuperview().offset(14)
        }
        
        questionLalbel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(76)
            make.top.equalToSuperview().offset(34)
            make.right.equalToSuperview().inset(56)
        }
        
        shareButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24, height: 24))
            make.top.equalToSuperview().offset(10)
            make.right.equalToSuperview().inset(16)
        }
        
    }
    
    func bind() {
        
        
        
    }
    
    /// 设置全元素透明度
    /// - Parameter pha: 透明度
    public func updateAllAlphaValue(pha: CGFloat) {
        markLalbel.alpha = pha
        questionLalbel.alpha = pha
        shareButton.alpha = pha
    }
    
}

///阅历活动 点击后 出现的宝箱
class NCCalendarChestView: UIImageView {
    // 提示
    lazy var tipLalbel = UILabel().then { label in
        label.text = "你发现了一个藏在今天的彩蛋！"
        label.textColor = .x046626
        label.font = .xSemibold(18.fit)
        label.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
    }
    
    /// 打开
    lazy var openButton = NoHighlightButton().then {
        $0.setTitle("开心收下", for: .normal)
        $0.setTitleColor(.white, for: .normal)
        $0.si.setEnlargeEdge(top: 14, bottom: 14, left: 14, right: 14)
        $0.backgroundColor = .x046626
        $0.titleLabel?.font = .xSemibold(16.fit)
        $0.si.viewRadius(22.fit)
        $0.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
    }
    
    lazy var lottieRedView = LottieAnimationView().then { view in
        view.loopMode = .playOnce
        LottieAnimation.loadedFrom(url: URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_gift_red.json")!, closure:  { [weak view] animation in
            view?.animation = animation
        })
        view.contentMode = .scaleAspectFill
    }
    
    lazy var lottieView = LottieAnimationView().then { view in
        view.loopMode = .playOnce
        LottieAnimation.loadedFrom(url: URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_gift_green.json")!, closure:  { [weak view] animation in
            view?.animation = animation
        })
        view.contentMode = .scaleAspectFill
    }
    
    let viewModel = CalendarPlayViewModel()
    
    init(type: NCCalendarType) {
        super.init(image: nil)
        si.setOSSImage("nc_main_bg")
        contentMode = .scaleAspectFill
        clipsToBounds = true
        backgroundColor = .white
        
        viewLayout()
        bind()
        lottieView.isHidden = type != .norm
        lottieRedView.isHidden = type == .norm
        if type == .norm {
            lottieView.play(toProgress: 0.41)
        } else {
            self.layoutIfNeeded()
            openButton.si.addGradientColor(colors: [UIColor.adapterColor("#FF0101").cgColor, UIColor.adapterColor("#FF6918").cgColor], locations: [0,1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 1, y: 0))
            tipLalbel.textColor = .adapterColor("#2C2C2C")
            lottieRedView.play(toProgress: 0.41)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([tipLalbel, openButton, lottieView, lottieRedView])
        tipLalbel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(216.fit)
        }
        
        openButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 164.fit, height: 44.fit))
            make.top.equalTo(tipLalbel.snp.bottom).offset(32.fit)
            make.centerX.equalToSuperview()
        }
        
        lottieView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        lottieRedView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    public func updateSnpZod() {
        tipLalbel.snp.remakeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(176.fit)
        }
        
        openButton.snp.remakeConstraints { make in
            make.size.equalTo(CGSize(width: 164.fit, height: 44.fit))
            make.top.equalTo(tipLalbel.snp.bottom).offset(18.fit)
            make.centerX.equalToSuperview()
        }
    }
    
    public func prepareToAniamte() {
        UIView.animate(withDuration: 0.3) {
            self.openButton.transform = .identity
            self.tipLalbel.transform = .identity
        }
    }
    
    func bind() {
        
        
    }
    
    ///更新当前选择版本
    public func updateCalendarTypeLottie(type: NCCalendarType) {
        lottieView.isHidden = type != .norm
        lottieRedView.isHidden = type == .norm
    }
    
    public func updateLottiePause() {
        if !lottieView.isHidden {
            lottieView.pause()
        } else {
            lottieRedView.pause()
        }
    }
    
    public func playLottieProgress(compBlock: (() -> Swift.Void)? = nil) {
        if !lottieView.isHidden {
            lottieView.play(fromProgress: 0.41, toProgress: 1, loopMode: .playOnce) { completed in
                compBlock?()
            }
        } else {
            lottieRedView.play(fromProgress: 0.41, toProgress: 1, loopMode: .playOnce) { completed in
                compBlock?()
            }
        }
    }
    
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        for subView in self.subviews {
            let convertedPoint = subView.convert(point, from: self)
            let hitTestView = subView.hitTest(convertedPoint, with: event)
            if hitTestView != nil {
                return hitTestView
            }
        }
        
        return nil

    }
    
}
