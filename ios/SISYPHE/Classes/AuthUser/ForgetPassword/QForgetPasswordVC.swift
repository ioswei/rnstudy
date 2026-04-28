//
//  QForgetPasswordVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import UIKit
import IQKeyboardManagerSwift

class QForgetPasswordVC: SignInBaseVC {

    let authModel = QAuthVModel()

    // MARK: - Properties lazy load
    lazy var passwordField = SIPasswordField().then { (textField) in
        textField.font = .xLight(18)
        let placeholder = "请输入6～24位的新密码"
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14.fit),
                                                                          .foregroundColor: UIColor.xCACACA])
        
        textField.isSecureTextEntry = true
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 60)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .always
        textField.tintColor = .black
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 24, height: 30)
        textField.visiButton.setImage(R.image.account_password_close(), for: .selected)
        textField.visiButton.setImage(R.image.account_password_open(), for: .normal)
        textField.visiButton.isSelected = true
//        textField.enablesReturnKeyAutomatically = true
    }

    lazy var repeatField = SIPasswordField().then { (textField) in
        textField.font = .xLight(18)
        textField.tintColor = .black
        let placeholder = "请再次输入6～24位的新密码"
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14.fit),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.isSecureTextEntry = true
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 60)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .always
        textField.tintColor = .black
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 24, height: 30)
        textField.visiButton.setImage(R.image.account_password_close(), for: .selected)
        textField.visiButton.setImage(R.image.account_password_open(), for: .normal)
        textField.visiButton.isSelected = true
//        textField.enablesReturnKeyAutomatically = true
    }

    lazy var confirmButton = QButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(16)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(UIColor.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
        button.setTitle("确定", for: .normal)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
            
        titleLabel.text = "设置新密码"
        styleEnum = .loginCode
        let formatPhone = formatPhoneNumber(authModel.mobile.value.withoutSpacesAndNewLines)
//        descLabel.text = "设置密码的手机号：\(authModel.areaCode.displayText) \(formatPhone)"
        let desString = "\(authModel.areaCode.displayText.replacingOccurrences(of: "+", with: "0")) \(formatPhone)"
        descLabel.attributedText = "设置密码的手机号：\(desString)".masString(masString: desString, color: .black, font: .xRegular(14.fit))
        
        viewLayout()
        bindauthModel()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        passwordField.becomeFirstResponder()
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
//        view.endEditing(true)
    }
    
    override func leftAction() {
        if let vcs = self.navigationController?.children {
            for vc in vcs {
                if vc.isKind(of: QForgetPhoneVC.self) {
                    self.navigationController?.popToViewController(vc, animated: true)
                }
            }
        } else {
            super.leftAction()
        }
    }
    
    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        
        view.backgroundColor = .white
        
        view.addSubview(passwordField)
        passwordField.snp.makeConstraints { (maker) in
            maker.left.equalTo(40)
            maker.top.equalTo(descLabel.snp.bottom).offset(44)
            maker.right.equalTo(-40)
            maker.height.equalTo(44)
        }

        view.addSubview(repeatField)
        repeatField.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(passwordField)
            maker.top.equalTo(passwordField.snp.bottom).offset(20)
            maker.height.equalTo(44)
        }

        view.addSubview(confirmButton)
        confirmButton.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(passwordField)
            maker.top.equalTo(repeatField.snp.bottom).offset(32)
            maker.height.equalTo(48)
        }
    }
    
    // MARK: - bindauthModel
    func bindauthModel() {
        let input = QAuthVModel.Input(
            password: passwordField.rx.text.orEmpty.asObservable(),
            repeatPassword: repeatField.rx.text.orEmpty.asObservable(),
            confirmButtonTap: confirmButton.rx.tap.asObservable()
        )

        let output = authModel.transform(input)
        (passwordField.rx.textInput <-> authModel.password).disposed(by: self.rx.disposeBag)
        (repeatField.rx.textInput <-> authModel.repeatPassword).disposed(by: self.rx.disposeBag)
        
        output.confirmButtonEnable.bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        output.passwordEqual.subscribe(onNext: { (equal) in
            if !equal {
                QToast(message: "两次密码输入不一致，请您重新输入！")
            }
        }).disposed(by: self.rx.disposeBag)

        self.authModel.response.asObservable().subscribe(onNext: { (result, message) in
            if result {
                self.navigationController?.popToRootViewController(animated: true)
                QToast(message: "重置密码成功，请重新登录!")
            }
        }).disposed(by: self.rx.disposeBag)
        authModel.resultObject.subscribe(onNext: { (action) in
            switch action {
            case .toast(let message):
                QToast(message: message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.passwordField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            let visible = self.passwordField.visiButton.isSelected
            self.passwordField.visiButton.isSelected = !visible
            self.passwordField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle(self.passwordField)
        }).disposed(by: self.rx.disposeBag)
        passwordField.clearButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.passwordField.clear()
            self.authModel.password.accept("")
            self.passwordField.clearButton.isHidden = true
        }).disposed(by: rx.disposeBag)
        
        self.passwordField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.updatePasswordTextFiledStyle(self.passwordField)
        }).disposed(by: self.rx.disposeBag)

        self.repeatField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            let visible = self.repeatField.visiButton.isSelected
            self.repeatField.visiButton.isSelected = !visible
            self.repeatField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle(self.repeatField)
        }).disposed(by: self.rx.disposeBag)
        repeatField.clearButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.repeatField.clear()
            self.authModel.repeatPassword.accept("")
            self.repeatField.clearButton.isHidden = true
        }).disposed(by: rx.disposeBag)
        self.repeatField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.updatePasswordTextFiledStyle(self.repeatField)
        }).disposed(by: self.rx.disposeBag)
    }

    func updatePasswordTextFiledStyle(_ textFiled: QTextField) {
//        if let passwordStr = self.passwordField.text {
//            let passwordAttStr = NSMutableAttributedString.init(string: passwordStr)
//            passwordAttStr.addAttributes([.kern: (self.passwordField.visiButton.isSelected ? 5 : 0)], range: NSMakeRange(0, passwordAttStr.length))
//            passwordAttStr.addAttributes([.font: (self.passwordField.visiButton.isSelected ? UIFont.xLight(10) : UIFont.xLight(18))], range: NSMakeRange(0, passwordAttStr.length))
//            self.passwordField.attributedText = passwordAttStr
//        }
    }
    
}
