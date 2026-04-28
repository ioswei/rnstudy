//
//  SignInMobileVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import SiSYPHEUrlRoutes

import SnapKit
import Then
import UIKit

class SignInMobileVC: SignInBaseVC {
    /// 登录类型 验证码/账号密码
    public enum MobileVCType {
        case code
        case password
    }
    
    /// 当前页面类型
    var signInType: MobileVCType = .code {
        didSet {
            //            self.view.endEditing(true)
            self.otherView.viewModel.isPasswordLogin = signInType == .password
            if signInType == .password {
                //                mobileField.isPasswordLogin = true
                /// 切换到密码
                UIView.animate(withDuration: 0.2) {
                    self.signPasswordView.alpha = 1
                    self.rightButton.alpha = 1
                    self.dismissMobileError()
                }
            } else {
                //                mobileField.isPasswordLogin = false
                rightButton.alpha = 0
            }
        }
    }
    
    lazy var passwordButton = QButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black.withAlphaComponent(0.6), for: .normal)
        button.setTitle("密码登录", for: .normal)
        button.setImage(R.image.icon_login_pass(), for: .normal)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.signInType = .password
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var areaCodeView = PhoneAreaCodeView().then { view in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.titleLabel.font = .xRegular(14.fit)
        view.codeChangeSubject.subscribe(onNext: { [weak self] code in
            guard let self = self else { return }
            if self.viewModel.areaCode != code {
                self.viewModel.areaCode = code
                self.viewModel.mobileInput.accept("")
            }
            self.mobileField.isChina = code == .mainland
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var mobileField = QPhoneField().then { textField in
        textField.showPhoneAnimat = true
        textField.font = .xRegular(14.fit)
        textField.keyboardType = .numberPad
        textField.returnKeyType = .next
        let placeholder = R.string.localizable.loginMobileFieldPlaceholder()
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14.fit),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.keyboardType = .phonePad
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 30)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .whileEditing
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.btnTextFieldClear(), for: .normal)
    }
    
    lazy var mobileErrorLabel = UILabel().then { label in
        label.textColor = .adapterColor("#F43434")
        label.font = .xRegular(12.fit)
    }
    
    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(16)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
    }
    
    lazy var agreeView = UIView().then { view in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.top.equalTo(1.fit)
            maker.height.width.equalTo(16.fit)
        }
        
        let label = SignInMobileLabel()
        label.contentString = "未注册的手机号验证通过后将自动为你注册，我已\n阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.top.right.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right).offset(5)
            maker.bottom.equalToSuperview()
        }
       
        
        //        let protocolButton = UIButton()
        //        protocolButton.titleLabel?.font = .xRegular(12.fit)
        //        protocolButton.setTitle("《用户协议》", for: .normal)
        //        protocolButton.setTitleColor(.x046626, for: .normal)
        //        protocolButton.rx.tap.subscribe(onNext: { [weak self] _ in
        //                    let webVC = QWebVC()
        //                    webVC.urlString = QWebUrl.userProtocol
        //                    webVC.naviTitle = R.string.localizable.userProtocolTitle()
        //                    self?.navigationController?.pushViewController(webVC, animated: true)
        //        }).disposed(by: self.rx.disposeBag)
        //        view.addSubview(protocolButton)
        //
        //        let commaLabel = UILabel()
        //        commaLabel.font = .xRegular(12.fit)
        //        commaLabel.textColor = .x999999
        //        commaLabel.text = "、"
        //        view.addSubview(commaLabel)
        //        commaLabel.snp.makeConstraints { maker in
        //            maker.left.equalTo(protocolButton.snp.right)
        //            maker.bottom.equalToSuperview()
        //        }
        //
        //
        //        let widthFont = "阅读并同意".si.widthForComment(font: .xRegular(12.fit))
        //        protocolButton.snp.makeConstraints { maker in
        //            maker.left.equalTo(label).offset(widthFont)
        //            maker.centerY.equalTo(commaLabel)
        //        }
        //
        //        let privacyButton = UIButton()
        //        privacyButton.titleLabel?.font = .xRegular(12.fit)
        //        privacyButton.setTitle("《隐私政策》", for: .normal)
        //        privacyButton.setTitleColor(.x046626, for: .normal)
        //        privacyButton.rx.tap.subscribe(onNext: { [weak self] _ in
        //                    let webVC = QWebVC()
        //                    webVC.urlString = QWebUrl.userPrivacy
        //                    webVC.naviTitle = R.string.localizable.userPrivacyTitle()
        //                    self?.navigationController?.pushViewController(webVC, animated: true)
        //        }).disposed(by: self.rx.disposeBag)
        //        view.addSubview(privacyButton)
        //        privacyButton.snp.makeConstraints { maker in
        //            maker.left.equalTo(commaLabel.snp.right)
        //            maker.centerY.equalTo(commaLabel)
        //        }
        //
        //        let andLabel = UILabel()
        //        andLabel.font = .xRegular(12.fit)
        //        andLabel.textColor = .x999999
        //        andLabel.text = "和"
        //        view.addSubview(andLabel)
        //
        //        andLabel.snp.makeConstraints { maker in
        //            maker.left.equalTo(privacyButton.snp.right)
        //            maker.bottom.equalToSuperview()
        //        }
        //
        //        let vipButton = UIButton()
        //        vipButton.titleLabel?.font = .xRegular(12.fit)
        //        vipButton.setTitle("《25版会员协议》", for: .normal)
        //        vipButton.setTitleColor(.x046626, for: .normal)
        //        vipButton.rx.tap.subscribe(onNext: { [weak self] _ in
        ////            let webVC = QWebVC()
        ////            webVC.urlString = QWebUrl.userPrivacy
        ////            webVC.naviTitle = R.string.localizable.userPrivacyTitle()
        ////            QLink.link(webVC)
        //        }).disposed(by: self.rx.disposeBag)
        //        view.addSubview(vipButton)
        //        vipButton.snp.makeConstraints { maker in
        //            maker.left.equalTo(andLabel.snp.right)
        //            maker.firstBaseline.equalTo(andLabel)
        //        }
    }
    
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.check_cricle_empty(), for: .normal)
        button.setImage(R.image.check_cricle_filled(), for: .selected)
    }
    
    /// 账号密码登录
    var signPasswordView = SignInPasswordView().then {
        $0.backgroundColor = .white
        $0.alpha = 0
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        passwordButton.si.imagePosition(at: .left, space: 4)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        styleEnum = .loginPhone
        self.navigationController?.setNavigationBarHidden(true, animated: false)
        self.viewModel.startTimer()
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        mobileField.becomeFirstResponder()
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        if self.navigationController?.viewControllers.count ?? 0 == 1 {
            /// 如果当前是第一页
            backButton.setImage(R.image.sw_close(), for: .normal)
        }
        
        view.addSubview(areaCodeView)
        view.addSubview(mobileField)
        
        areaCodeView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(40)
            maker.top.equalTo(titleLabel.snp.bottom).offset(56)
            maker.height.equalTo(17)
            maker.width.equalTo(areaCodeView.displayWidth())
        }
        
        mobileField.snp.makeConstraints { maker in
            maker.top.equalTo(areaCodeView.snp.bottom)
            maker.left.equalToSuperview().offset(40)
            maker.right.equalToSuperview().inset(40)
            maker.height.equalTo(40)
        }
        
        view.addSubview(mobileErrorLabel)
        mobileErrorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(mobileField)
            make.top.equalTo(mobileField.snp.bottom).offset(8)
        }
        
        view.addSubview(agreeView)
        agreeView.snp.makeConstraints { maker in
            maker.left.right.equalTo(mobileField)
            maker.top.equalTo(mobileErrorLabel.snp.bottom).offset(16)
        }
        
        view.addSubview(confirmButton)
        confirmButton.snp.makeConstraints { maker in
            maker.right.equalToSuperview().inset(40)
            maker.size.equalTo(CGSize(width: 128.fit, height: 48))
            maker.top.equalTo(agreeView.snp.bottom).offset(32)
        }
        
        view.addSubview(passwordButton)
        passwordButton.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(42)
            maker.centerY.equalTo(confirmButton)
        }
        
        view.addSubview(signPasswordView)
        signPasswordView.snp.makeConstraints { make in
            make.left.right.equalTo(mobileField)
            make.top.equalTo(mobileField.snp.bottom).offset(12)
        }
        signPasswordView.viewModel = self.viewModel
        //        signPasswordView.outCheckbox = self.checkbox
    }
    
    override func bindViewModel() {
        super.bindViewModel()
        
        /// 输入框清空按钮
        self.mobileField.visiButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.mobileField.rightViewMode = .never
            self.mobileField.clear()
            self.viewModel.mobileInput.accept("")
        }).disposed(by: self.rx.disposeBag)
        
        /// 选中协议
        self.checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            //            self.signPasswordView.checkbox.isSelected = !self.checkbox.isSelected
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.viewModel.agreement.accept(self.checkbox.isSelected)
        }).disposed(by: self.rx.disposeBag)
        
        /// 手机号输入框 值绑定
        (self.mobileField.rx.textInput <-> self.viewModel.mobileInput).disposed(by: self.rx.disposeBag)
        
        (signPasswordView.passwordField.rx.textInput <-> self.viewModel.passwordInput).disposed(by: rx.disposeBag)
        
        /// 手机号输入框 值绑定
        mobileField.rx.text.orEmpty.bind(to: signPasswordView.viewModel.mobileInput).disposed(by: rx.disposeBag)
        
        /// 输入后 获取验证码按钮状态变化
        viewModel.mobileInput.map({ $0.count > 0 }).bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        
        /// 按钮状态
        Observable.combineLatest(
            self.viewModel.mobileInput.map({ ($0.withoutSpacesAndNewLines.count == 11 && self.viewModel.areaCode == .mainland) || (self.viewModel.areaCode != .mainland && $0.withoutSpacesAndNewLines.count > 0) }),
            self.viewModel.countDownTitle.map({ !$0.contains("秒") })
        ).map({ $0 && $1 }).bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        
        Observable.combineLatest(
            self.viewModel.mobileInput.map({ ($0.withoutSpacesAndNewLines.count == 11 && self.viewModel.areaCode == .mainland) || (self.viewModel.areaCode != .mainland && $0.withoutSpacesAndNewLines.count > 0) }),
            self.viewModel.passwordInput.map({ $0.count > 5 })
        ).map({ $0 && $1 }).bind(to: signPasswordView.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        
        /// 倒计时
        self.viewModel.countDownTitle.bind(to: self.confirmButton.rx.title()).disposed(by: self.rx.disposeBag)
        
        /// 获取验证码点击
        self.confirmButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.view.endEditing(true)
            /// 判断协议
            if !self.viewModel.agreement.value {
                SignInBaseVC.failAnimation(view: self.agreeView)
            } else {
                self.viewModel.checkPhone(scene: .codeSignIn)
            }
        }).disposed(by: self.rx.disposeBag)
        
        /// 登录按钮
        signPasswordView.confirmButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.endEditing(true)
            /// 判断协议
            if !self.viewModel.passwordAgreement.value {
                SignInBaseVC.failAnimation(view: signPasswordView.agreeView)
            } else {
                self.viewModel.checkPhone(scene: .passwordSignIn)
            }
        }).disposed(by: self.rx.disposeBag)
        
        /// 获取验证码结果
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let `self` = self else { return }
            switch action {
            case let .next(result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case let .smsCode(success, _):
                    if success {
                        self.showCodeVC()
                    }
                case let .passwordSignIn(success, message):
                    if !success {
                        QToast(message: message)
                    } else {
                        self.navigationController?.dismiss(animated: true)
                    }
                default:
                    break
                }
            case let .toast(message):
                /// 错误
                self.showMobileErrorPressed(error: message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        /// 清除错误样式
        mobileField.focusAction = { [weak self] in
            guard let `self` = self else { return }
            self.dismissMobileError()
        }
        
        /// 切换至验证码登录，隐藏右上角忘记密码按钮
        signPasswordView.hiddenSignPasswordBlock = { [weak self] in
            guard let `self` = self else { return }
            self.signInType = .code
        }
        
        otherView.viewModel.errorAgreeBlock.subscribe(onNext: { [weak self] flag in
            if flag {
                if self?.signInType == .code {
                    SignInBaseVC.failAnimation(view: self?.agreeView ?? UIView())
                } else {
                    SignInBaseVC.failAnimation(view: self?.signPasswordView.agreeView ?? UIView())
                }
            }
        }).disposed(by: rx.disposeBag)
    }
    
    override func initializeConstant() {
        super.initializeConstant()
        
        let areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        self.viewModel.areaCode = areaCode
        self.areaCodeView.areaCode = areaCode
        
        /// 手机号缓存
        if viewModel.areaCode == .mainland {
            viewModel.mobileInput.accept(formatPhoneNumber(SiSYPHEAuth.mobile))
        } else {
            viewModel.mobileInput.accept(SiSYPHEAuth.mobile)
        }
        signPasswordView.viewModel.mobileInput.accept(SiSYPHEAuth.mobile)
    }
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        //        self.navigationController?.dismiss(animated: true)
    }
    
    func showCodeVC() {
        /// 跳转验证码
        routeToURL(URLPathMap.routeSignInCodeVC, ["mobileInput": viewModel.mobileInput.value, "areaCode": viewModel.areaCode.rawValue])
    }
    
    /// 手机号显示🙅错误信息
    /// - Parameter error: 错误提示
    func showMobileErrorPressed(error: String) {
        mobileErrorLabel.text = error.isEmpty ? "请输入有效手机号" : error
        mobileErrorLabel.snp.updateConstraints { make in
            make.top.equalTo(mobileField.snp.bottom).offset(8)
        }
        mobileField.bottomBorder.backgroundColor = .adapterColor("#F43434")
    }
    
    /// 移除手机号显示的错误信息
    /// - Parameter bottomColor: 收入框底部线显示颜色
    func dismissMobileError(bottomColor: UIColor = .xF0F0F0) {
        mobileErrorLabel.text = ""
        mobileErrorLabel.snp.updateConstraints { make in
            make.top.equalTo(mobileField.snp.bottom).offset(0)
        }
        mobileField.bottomBorder.backgroundColor = bottomColor
    }
    
    /// 导航栏右侧按钮 - 忘记密码
    override func rightNavButtonPressed() {
        /// 忘记密码
        routeToURL(URLPathMap.routeForgetPhoneVC)
    }
    
   
}

class SignInMobileLabel: UILabel {
    var contentString = "" {
        didSet {
            if contentString == oldValue {
                return
            }
            createAttributedText()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
         isUserInteractionEnabled = true
        numberOfLines = 0
        let tapGesture = UITapGestureRecognizer(target: self, action: #selector(handleTap(_:)))
        addGestureRecognizer(tapGesture)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func createAttributedText() {
        let text = "\(contentString)《用户协议》《会员章程》和《隐私政策》"
        let highlightedTexts = ["《用户协议》", "《隐私政策》", "《会员章程》"]
        
        let attributedString = NSMutableAttributedString(string: text, attributes: [
            .font: UIFont.xRegular(12.fit),
            .foregroundColor: UIColor.x999999
        ])
        
        for highlightedText in highlightedTexts {
            if let range = text.range(of: highlightedText) {
                let nsRange = NSRange(range, in: text)
                attributedString.addAttributes([
                    .font: UIFont.xRegular(12.fit),
                    .foregroundColor: UIColor.x046626,
                ], range: nsRange)
            }
        }
        self.attributedText = attributedString
    }
    
    @objc func handleTap(_ gesture: UITapGestureRecognizer) {
        let label = gesture.view as? UILabel
        let textStorage = NSTextStorage(attributedString: label?.attributedText ?? NSAttributedString())
        let layoutManager = NSLayoutManager()
        let textContainer = NSTextContainer(size: label?.bounds.size ?? .zero)
        
        layoutManager.addTextContainer(textContainer)
        textStorage.addLayoutManager(layoutManager)
        textContainer.lineFragmentPadding = 0.0
        textContainer.lineBreakMode = label?.lineBreakMode ?? .byWordWrapping
        textContainer.maximumNumberOfLines = label?.numberOfLines ?? 0
        
        let location = gesture.location(in: label)
        let index = layoutManager.characterIndex(for: location, in: textContainer, fractionOfDistanceBetweenInsertionPoints: nil)
        
        let highlightedTexts = ["《用户协议》", "《隐私政策》", "《会员章程》"]
        let fullText = label?.attributedText?.string ?? ""
        
        for highlightedText in highlightedTexts {
            if let range = fullText.range(of: highlightedText) {
                let nsRange = NSRange(range, in: fullText)
                if NSLocationInRange(index, nsRange) {
                    if highlightedText == "《用户协议》" {
                        let webVC = QWebVC()
                        webVC.urlString = QWebUrl.userProtocol
                        webVC.naviTitle = R.string.localizable.userProtocolTitle()
                        self.si.getCurrentVC()?.navigationController?.pushViewController(webVC, animated: true)
                    } else if highlightedText == "《隐私政策》" {
                        let webVC = QWebVC()
                        webVC.urlString = QWebUrl.userPrivacy
                        webVC.naviTitle = R.string.localizable.userPrivacyTitle()
                        self.si.getCurrentVC()?.navigationController?.pushViewController(webVC, animated: true)
                    } else if highlightedText == "《会员章程》" {
                        let webVC = QWebVC()
                        webVC.urlString = QWebUrl.vipPrivacy
                        webVC.naviTitle = "会员章程"
                        self.si.getCurrentVC()?.navigationController?.pushViewController(webVC, animated: true)
                    }
                    return
                }
            }
        }
    }
}
