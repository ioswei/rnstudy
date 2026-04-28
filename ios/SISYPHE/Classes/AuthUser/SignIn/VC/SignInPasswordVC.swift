//
//  SignInPasswordVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeight
import RxSwift
import UIKit
import SiSYPHEBase

class SignInPasswordVC: SignInBaseVC {

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            guard let self = self else { return }
            if self.viewModel.areaCode != code {
                self.viewModel.areaCode = code
                self.viewModel.mobileInput.accept("")
            }
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var mobileField = QTextField().then { (textField) in
        textField.font = .xLight(18)
        textField.tintColor = .black
        textField.keyboardType = .numberPad
        let placeholder = Rlocalizable.loginMobileFieldPlaceholder()
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.keyboardType = .phonePad
        textField.textInsets = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 30)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .whileEditing
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.btnTextFieldClear(), for: .normal)
        textField.enablesReturnKeyAutomatically = true
        textField.delegate = self
    }

    lazy var passwordField = SignInPasswordVC.generatePasswordField().then { (textField) in
        textField.returnKeyType = .go
        textField.delegate = self
        textField.returnKeyDelegate = self
    }

    lazy var forgetButton = QButton().then { (button) in
        button.titleLabel?.font = .xRegular(12)
        button.setTitle(Rlocalizable.loginForgetButtonTitle(), for: .normal)
        button.setTitleColor(.xD7A462, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.navigationController?.pushViewController(QForgetPasswordVC(), animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var errorLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .red
        label.isHidden = true
    }

    lazy var confirmButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(16)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
    }

    lazy var agreeView = UIView().then { (view) in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.centerY.equalToSuperview()
            maker.width.height.equalTo(20)
        }

        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "我已阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right).offset(8)
        }

        let protocolButton = UIButton()
        protocolButton.titleLabel?.font = .xRegular(12)
        protocolButton.setTitle("《用户协议》", for: .normal)
        protocolButton.setTitleColor(.xD7A462, for: .normal)
        protocolButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            let webVC = QWebVC()
            webVC.urlString = QWebUrl.userProtocol
            webVC.naviTitle = Rlocalizable.userProtocolTitle()
            self?.navigationController?.pushViewController(webVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(protocolButton)
        protocolButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(label.snp.right)
            maker.firstBaseline.equalTo(label)
        }

        let andLabel = UILabel()
        andLabel.font = .xRegular(12)
        andLabel.textColor = .x999999
        andLabel.text = "和"
        view.addSubview(andLabel)
        andLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(protocolButton.snp.right)
            maker.firstBaseline.equalTo(protocolButton)
        }

        let privacyButton = UIButton()
        privacyButton.titleLabel?.font = .xRegular(12)
        privacyButton.setTitle("《隐私政策》", for: .normal)
        privacyButton.setTitleColor(.xD7A462, for: .normal)
        privacyButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            let webVC = QWebVC()
            webVC.urlString = QWebUrl.userPrivacy
            webVC.naviTitle = Rlocalizable.userPrivacyTitle()
            self?.navigationController?.pushViewController(webVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(privacyButton)
        privacyButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(andLabel.snp.right)
            maker.firstBaseline.equalTo(andLabel)
        }
    }

    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.signInCheckboxNormal(), for: .normal)
        button.setImage(R.image.signInCheckboxSelected(), for: .selected)
    }

    override var deltaFactor: CGFloat {
        return QHeightScreen < QSmallScreenThreshold ? 3.0 : 1.7
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.view.endEditing(true)
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "密码登录"
        self.confirmButton.setTitle(Rlocalizable.loginLoginButtonTitle(), for: .normal)

        self.inputZone.addSubview(self.areaCodeView)
        self.inputZone.addSubview(self.mobileField)
        self.inputZone.addSubview(self.errorLabel)
        self.inputZone.addSubview(self.passwordField)
        self.areaCodeView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(24)
            maker.top.equalToSuperview()
            maker.height.equalTo(42)
            maker.width.equalTo(self.areaCodeView.displayWidth())
        }

        self.mobileField.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(self.areaCodeView)
            maker.left.equalTo(self.areaCodeView.snp.right)
            maker.trailing.equalToSuperview().offset(-24)
        }

        self.errorLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.areaCodeView)
            maker.right.equalTo(self.mobileField)
            maker.top.equalTo(self.areaCodeView.snp.bottom)
            maker.height.equalTo(20)
        }

        self.passwordField.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.errorLabel)
            maker.top.equalTo(self.errorLabel.snp.bottom)
            maker.height.equalTo(42)
            maker.bottom.equalToSuperview()
        }

        self.confirmZone.addSubview(self.forgetButton)
        self.confirmZone.addSubview(self.confirmButton)
        self.forgetButton.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(7.5)
            maker.trailing.equalToSuperview().offset(-20)
        }

        self.confirmButton.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(24)
            maker.trailing.equalToSuperview().offset(-24)
            maker.height.equalTo(50)
            if QHeightStatus < QSmallScreenThreshold {
                maker.top.equalToSuperview().offset(48)
            } else {
                maker.centerY.equalToSuperview().offset(-36).priority(.medium)
                maker.top.greaterThanOrEqualToSuperview().offset(38).priority(.required)
            }
        }
        self.confirmZone.addSubview(self.agreeView)
        self.agreeView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.confirmButton)
            maker.top.equalTo(self.confirmButton.snp.bottom)
            maker.height.equalTo(35)
        }
    }

    override func bindViewModel() {
        super.bindViewModel()

        self.mobileField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.mobileField.clear()
            self.viewModel.mobileInput.accept("")
        }).disposed(by: self.rx.disposeBag)
        (self.mobileField.rx.textInput <-> self.viewModel.mobileInput).disposed(by: self.rx.disposeBag)

        self.passwordField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            let visible = self.passwordField.visiButton.isSelected
            self.passwordField.visiButton.isSelected = !visible
            self.passwordField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle()
        }).disposed(by: self.rx.disposeBag)
        (self.passwordField.rx.textInput <-> self.viewModel.passwordInput).disposed(by: self.rx.disposeBag)
        self.passwordField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.updatePasswordTextFiledStyle()
        }).disposed(by: self.rx.disposeBag)
        self.passwordField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            if self.viewModel.mobileInput.value.withoutSpacesAndNewLines.count > 0 {
                self.view.endEditing(true)
                self.viewModel.checkPhone(scene: .passwordSignIn)
            } else {
                self.mobileField.becomeFirstResponder()
            }
        }).disposed(by: self.rx.disposeBag)

        self.checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.viewModel.agreement.accept(self.checkbox.isSelected)
        }).disposed(by: self.rx.disposeBag)

        Observable.combineLatest(
            self.viewModel.mobileInput.map({ $0.withoutSpacesAndNewLines.count > 0 }),
            self.viewModel.passwordInput.map({ $0.withoutSpacesAndNewLines.count > 0 }),
            self.viewModel.agreement
        ).map({ $0 && $1 && $2}).bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        self.confirmButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.view.endEditing(true)
            self?.viewModel.checkPhone(scene: .passwordSignIn)
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .next(let result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case .passwordSignIn(let result, let message):
                    if !result {
                        self.errorLabel.text = message
                        self.errorLabel.isHidden = false
                        self.errorLabel.snp.updateConstraints { (maker) in
                            maker.height.equalTo(30)
                        }
                        self.passwordField.snp.updateConstraints { (maker) in
                            maker.top.equalTo(self.errorLabel.snp.bottom).offset(-10)
                        }
                        self.failAnimation()
                    }

                case .userInfo(let result, let firstTime, let message):
                    if result {
                        QLink.loginSucceeded(firstTime)
//                        if firstTime {
//                            let infoVC = RegistrationInfoVC()
//                            self.navigationController?.setViewControllers([infoVC], animated: true)
//                        } else {
//                            if SiSYPHEAuth.userCode.count == 0 || SiSYPHEAuth.userCode == SiSYPHEAuth.userModel?.userCode {
//                                self.navigationController?.dismiss(animated: true)
//                            } else {
//                                QLink.linkHome()
//                            }
//                            SiSYPHEAuth.userCode = SiSYPHEAuth.userModel?.userCode ?? ""
//                            ShareData.instance.afterLoginHandly()
//                        }
                    } else {
                        self.errorLabel.text = message
                        self.errorLabel.isHidden = false
                        self.errorLabel.snp.updateConstraints { (maker) in
                            maker.height.equalTo(30)
                        }
                        self.passwordField.snp.updateConstraints { (maker) in
                            maker.top.equalTo(self.errorLabel.snp.bottom).offset(-10)
                        }
                    }
                default:
                    break
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }

    override func initializeConstant() {
        super.initializeConstant()
        let rect = self.view.convert(self.confirmButton.frame, from: self.confirmZone)
        self.visibleBottom = rect.maxY
        self.viewModel.mobileInput.accept(SiSYPHEAuth.mobile)
    }

    func updatePasswordTextFiledStyle() {
        if let passwordStr = self.passwordField.text {
            let passwordAttStr = NSMutableAttributedString.init(string: passwordStr)
            passwordAttStr.addAttributes([.kern: (self.passwordField.visiButton.isSelected ? 5 : 0)], range: NSMakeRange(0, passwordAttStr.length))
            passwordAttStr.addAttributes([.font: (self.passwordField.visiButton.isSelected ? UIFont.xLight(10) : UIFont.xLight(18))], range: NSMakeRange(0, passwordAttStr.length))
            self.passwordField.attributedText = passwordAttStr
        }
    }

    func failAnimation() {
        let animation = CAKeyframeAnimation()
        animation.keyPath = "transform.translation.x"
        let s = 4
        animation.values = [-s, 0, s, 0, -s, 0, s, 0]
        animation.duration = 0.25
        animation.repeatCount = 1
        animation.isRemovedOnCompletion = true
        self.passwordField.bottomBorder.backgroundColor = .red
        self.passwordField.bottomBorder.layer.add(animation, forKey: "shake")
    }

}

extension SignInPasswordVC: UITextFieldDelegate, ReturnKeyDelegate {

    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let source = NSString(string: textField.text ?? "")
        let target = source.replacingCharacters(in: range, with: string)
        if String(source) != target {
            self.passwordField.bottomBorder.backgroundColor = .xDFDFDF
            self.errorLabel.isHidden = true
            self.errorLabel.snp.updateConstraints { (maker) in
                maker.height.equalTo(20)
            }
            self.passwordField.snp.updateConstraints { (maker) in
                maker.top.equalTo(self.errorLabel.snp.bottom)
            }
        }
        return true
    }
    
    func textFieldShouldEnableReturnKey(_ textField: UITextField) -> Bool {
        if let text = textField.text {
            return !text.isEmpty && self.checkbox.isSelected
        }
        return false
    }
    
}
