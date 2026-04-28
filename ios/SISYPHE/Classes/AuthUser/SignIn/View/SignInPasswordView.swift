//
//  SignInPasswordView.swift
//  SISYPHE
//
//  Created by sy.best on 2024/3/14.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit

class SignInPasswordView: UIView {
    /// 返回验证码的回调
    var hiddenSignPasswordBlock: Function?

    var viewModel = SignInViewModel()

    lazy var passwordField = SignInBaseVC.generatePasswordField().then { textField in
//        textField.returnKeyType = .go
        textField.showPhoneAnimat = true
        textField.delegate = self
        textField.returnKeyDelegate = self
    }

    lazy var confirmButton = UIButton().then { button in
        button.setTitle("登录", for: .normal)
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(16)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
    }

    lazy var agreeView = UIView().then { view in
        view.addSubview(checkbox)
        let label = SignInMobileLabel()
        label.contentString = "我已阅读并同意"
        view.addSubview(label)
        
        checkbox.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.height.width.equalTo(16.fit)
            maker.top.equalTo(label)
        }

        label.snp.makeConstraints { maker in
            maker.right.equalToSuperview()
            maker.top.equalTo(14)
            maker.bottom.equalTo(-14)
            maker.left.equalTo(checkbox.snp.right).offset(4)
            maker.height.greaterThanOrEqualTo(0)
        }
        
//        let label = UILabel()
//        label.font = .xRegular(12.fit)
//        label.textColor = .x999999
//        label.text = "我已阅读并同意"
//        view.addSubview(label)
//        label.snp.makeConstraints { maker in
//            maker.centerY.equalToSuperview()
//            maker.left.equalTo(checkbox.snp.right).offset(4)
//        }
//
//        let protocolButton = UIButton()
//        protocolButton.titleLabel?.font = .xRegular(12.fit)
//        protocolButton.setTitle("《用户协议》", for: .normal)
//        protocolButton.setTitleColor(.x046626, for: .normal)
//        protocolButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            let webVC = QWebVC()
//            webVC.urlString = QWebUrl.userProtocol
//            webVC.naviTitle = R.string.localizable.userProtocolTitle()
//            QLink.link(webVC)
//        }).disposed(by: self.rx.disposeBag)
//        view.addSubview(protocolButton)
//        protocolButton.snp.makeConstraints { maker in
//            maker.left.equalTo(label.snp.right)
//            maker.firstBaseline.equalTo(label)
//        }
//        
//        let commaLabel = UILabel()
//        commaLabel.font = .xRegular(12.fit)
//        commaLabel.textColor = .x999999
//        commaLabel.text = "、"
//        view.addSubview(commaLabel)
//        commaLabel.snp.makeConstraints { maker in
//            maker.left.equalTo(protocolButton.snp.right)
//            maker.firstBaseline.equalTo(protocolButton)
//        }
//        
//        let privacyButton = UIButton()
//        privacyButton.titleLabel?.font = .xRegular(12.fit)
//        privacyButton.setTitle("《隐私政策》", for: .normal)
//        privacyButton.setTitleColor(.x046626, for: .normal)
//        privacyButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            let webVC = QWebVC()
//            webVC.urlString = QWebUrl.userPrivacy
//            webVC.naviTitle = R.string.localizable.userPrivacyTitle()
//            QLink.link(webVC)
//        }).disposed(by: self.rx.disposeBag)
//        view.addSubview(privacyButton)
//        privacyButton.snp.makeConstraints { maker in
//            maker.left.equalTo(commaLabel.snp.right)
//            maker.firstBaseline.equalTo(commaLabel)
//        }
//        
//        let andLabel = UILabel()
//        andLabel.font = .xRegular(12.fit)
//        andLabel.textColor = .x999999
//        andLabel.text = "和"
//        view.addSubview(andLabel)
//        andLabel.snp.makeConstraints { maker in
//            maker.left.equalTo(protocolButton.snp.right)
//            maker.firstBaseline.equalTo(protocolButton)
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

//
//    /// 记录外部的协议按钮
//    var outCheckbox = UIButton()

    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.check_cricle_empty(), for: .normal)
        button.setImage(R.image.check_cricle_filled(), for: .selected)
    }

    lazy var passwordButton = QButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black.withAlphaComponent(0.6), for: .normal)
        button.setTitle("验证码登录/注册", for: .normal)
        button.setImage(R.image.icon_login_pass(), for: .normal)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            /// 切换到验证码登录
            UIView.animate(withDuration: 0.2) {
                self.alpha = 0
                self.hiddenSignPasswordBlock?()
            }
        }).disposed(by: rx.disposeBag)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        passwordButton.si.imagePosition(at: .left, space: 4)
    }

    func viewLayout() {
        addSubviews([passwordField, confirmButton, agreeView, passwordButton])
        passwordField.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(44)
        }

        agreeView.snp.makeConstraints { maker in
            maker.left.right.equalTo(passwordField)
            maker.top.equalTo(passwordField.snp.bottom)
//            maker.height.equalTo(46)
        }

        confirmButton.snp.makeConstraints { make in
            make.top.equalTo(agreeView.snp.bottom).offset(16)
            make.bottom.right.equalToSuperview()
            make.size.equalTo(CGSize(width: 120.fit, height: 48))
        }

        passwordButton.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(2)
            maker.centerY.equalTo(confirmButton)
        }
    }

    func bind() {
        /// 是否可见密码
        passwordField.visiButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let visible = self.passwordField.visiButton.isSelected
            self.passwordField.visiButton.isSelected = !visible
            self.passwordField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle()
        }).disposed(by: rx.disposeBag)

        passwordField.clearButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.passwordField.clear()
            self.viewModel.passwordInput.accept("")
            self.passwordField.clearButton.isHidden = true
        }).disposed(by: rx.disposeBag)

        /// 协议选中
        checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
//            self.outCheckbox.isSelected = !self.checkbox.isSelected
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.viewModel.passwordAgreement.accept(self.checkbox.isSelected)
        }).disposed(by: rx.disposeBag)
        
    }

    /// 更新密码样式
    func updatePasswordTextFiledStyle() {
        if let passwordStr = self.passwordField.text {
            let passwordAttStr = NSMutableAttributedString(string: passwordStr)
            passwordAttStr.addAttributes([.kern: self.passwordField.visiButton.isSelected ? 5 : 0], range: NSMakeRange(0, passwordAttStr.length))
            passwordAttStr.addAttributes([.font: self.passwordField.visiButton.isSelected ? UIFont.xLight(10) : UIFont.xLight(18)], range: NSMakeRange(0, passwordAttStr.length))
            self.passwordField.attributedText = passwordAttStr
        }
    }
}

extension SignInPasswordView: UITextFieldDelegate, ReturnKeyDelegate {
    func textFieldShouldEnableReturnKey(_ textField: UITextField) -> Bool {
        if let text = textField.text {
            return !text.isEmpty && self.checkbox.isSelected
        }
        return false
    }
}
