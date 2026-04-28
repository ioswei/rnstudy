//
//  SignInCodeVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import SiSYPHEUrlRoutes
import UIKit

fileprivate let CodeTagConstant = 1000

class SignInCodeVC: SignInBaseVC {
    /// 输入验证码页面类型 验证码登录/重置密码/绑定手机号
    enum SignCodeType: String, Codable {
        case signIn
        case forget
        case bind
    }

    /// 页面类型
    public var styleType: SignCodeType = .signIn

    /// 验证码输入
    lazy var codeFieldArray: [QTextField] = {
        var array = [QTextField]()
        for i in 0 ..< 6 {
            let textField = QTextField()
            textField.showPhoneAnimat = false
            textField.bottomBorderHeight = 1
            textField.bottomBorder.backgroundColor = .xE6E6E6
            textField.tintColor = .black // UIColor(hex: 0x048726)
            textField.font = .xRegular(20)
            textField.textAlignment = .center
            textField.keyboardType = .numberPad
            textField.tag = CodeTagConstant + i
            textField.delegate = self
            textField.preDeleteAction = { [weak self] field in
                self?.handleTextFieldPreDeleteAction(field)
            }
            textField.textContentType = .oneTimeCode
            array.append(textField)
        }

        return array
    }()

    /// 重新发送验证码
    lazy var resendButton = QButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(UIColor.x046626, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            switch self.styleType {
            case .signIn:
                self.viewModel.registerCaptcha(scene: .signIn)
            case .forget:
                self.viewModel.registerCaptcha(scene: .retrievePassword)
            case .bind:
                self.viewModel.registerCaptcha(scene: .bind)
            }
        }).disposed(by: self.rx.disposeBag)
    }

    private var inputArray = [String]()
    private var forbidden = false

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        self.codeFieldArray.first?.becomeFirstResponder()
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.view.endEditing(true)
    }

    override func viewLayout() {
        super.viewLayout()

        titleLabel.text = "请输入验证码"
        styleEnum = .loginCode
        let formatPhone = viewModel.areaCode == .mainland ? formatPhoneNumber(viewModel.mobileInput.value.withoutSpacesAndNewLines) : viewModel.mobileInput.value.withoutSpacesAndNewLines
        let phoneString = "\(viewModel.areaCode.displayText.replacingOccurrences(of: "+", with: "0")) \(formatPhone)"
//        descLabel.text = "短信验证码已发送至 \(phoneString)"
        descLabel.attributedText = "短信验证码已发送至 \(phoneString)".masString(masString: phoneString, color: .black, font: .xRegular(14.fit))

        codeFieldArray.forEach({ view.addSubview($0) })
        for (index, textField) in codeFieldArray.enumerated() {
            textField.snp.makeConstraints { maker in
                maker.height.equalTo(36)
                if index == 0 {
                    maker.top.equalTo(descLabel.snp.bottom).offset(56)
                    maker.left.equalToSuperview().offset(40)
                } else {
                    let preField = codeFieldArray[index - 1]
                    maker.top.bottom.equalTo(preField)
                    maker.left.equalTo(preField.snp.right).offset(12)
                    maker.width.equalTo(preField)
                    if index == codeFieldArray.count - 1 {
                        maker.trailing.equalToSuperview().offset(-40)
                    }
                }
            }
        }

        let coverView = UIView()
        coverView.backgroundColor = .clear
        coverView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            for (index, textField) in self.codeFieldArray.enumerated() {
                if index < self.codeFieldArray.count - 1 {
                    if textField.isEmpty {
                        textField.becomeFirstResponder()
                        return
                    }
                } else {
                    textField.becomeFirstResponder()
                }
            }
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(coverView)
        coverView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        view.addSubview(resendButton)
        resendButton.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(40)
            maker.top.equalTo(descLabel.snp.bottom).offset(108)
        }

        view.bringSubviewToFront(customNavBarView)
    }

    override func bindViewModel() {
        super.bindViewModel()

//        self.viewModel.countDownTitle.bind(to: self.resendButton.rx.title()).disposed(by: self.rx.disposeBag)
        self.viewModel.countDownTitle.map({ !$0.contains("秒") }).bind(to: self.resendButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        viewModel.countDownTitle.subscribe(onNext: { [weak self] titleString in
            guard let `self` = self else { return }
            print(titleString)
            if "重新获取验证码" == titleString {
                self.resendButton.setAttributedTitle(nil, for: .normal)
                self.resendButton.setTitle(titleString, for: .normal)
            } else {
                let fullString = titleString
                let attributedString = NSMutableAttributedString(string: fullString)
                let greenRange = NSRange(location: 0, length: 3)
                attributedString.addAttribute(.foregroundColor, value: UIColor.x046626, range: greenRange)
                let grayRange = NSRange(location: 3, length: fullString.count - 3)
                attributedString.addAttribute(.foregroundColor, value: UIColor.x999999, range: grayRange)

//                let attTitleString = titleString.masString(masString: "后重新获取", color: .x999999, font: resendButton.titleLabel?.font ?? .sBold14)
                self.resendButton.setAttributedTitle(attributedString, for: .normal)
            }
        }).disposed(by: rx.disposeBag)

        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.restoration()
            switch action {
            case let .next(result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case let .smsCode(result, message):
                    if !result {
                        QToast(message: message)
                    } else {
                        if self.styleType == .forget {
                            /// 忘记密码
                            routeToURL(URLPathMap.routeForgetPasswordVC, ["areaCode": self.viewModel.areaCode, "mobile": self.viewModel.mobileInput.value, "token": message])
                        }
                    }
                case let .codeSignIn(result, message):
                    if !result {
                        QToast(message: message)
                        // self.failAnimation()
                    }
                case let .userInfo(result, firstTime, message):
                    if result {
                        QLink.loginSucceeded(firstTime)
                    } else {
                        QToast(message: message)
                        // self.failAnimation()
                    }
                default:
                    break
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.startTimer()
    }

    override func initializeConstant() {
        super.initializeConstant()
    }

    func handleTextFieldPreDeleteAction(_ textField: UITextField) {
        if let currentText = textField.text, currentText.count > 0 {
            //            self.restoration()
            return
        }
        let index = textField.tag - CodeTagConstant
        if index > 0 {
            self.codeFieldArray[index - 1].clear()
            self.codeFieldArray[index - 1].becomeFirstResponder()
            //            self.restoration()
        }
    }

    func failAnimation() {
        self.codeFieldArray.forEach {
            $0.bottomBorder.backgroundColor = .red
            let animation = CAKeyframeAnimation()
            animation.keyPath = "transform.translation.x"
            let s = 2
            animation.values = [-s, 0, s, 0, -s, 0, s, 0]
            animation.duration = 0.25
            animation.repeatCount = 1
            animation.isRemovedOnCompletion = true
            $0.bottomBorder.layer.add(animation, forKey: "shake")
        }
    }

    func restoration() {
        self.codeFieldArray.forEach({ $0.text = "" })
        self.codeFieldArray.forEach({ $0.bottomBorder.backgroundColor = .xE6E6E6 })
        codeFieldArray[0].becomeFirstResponder()
    }

    func signIn() {
        var smsCode = ""
        self.codeFieldArray.forEach {
            smsCode += $0.text ?? ""
        }
        self.viewModel.codeInput.accept(smsCode)
        /// 如果是忘记密码 绑定 不需要登录
        if styleType == .signIn {
            self.viewModel.codeSignIn()
        } else if styleType == .forget {
            self.viewModel.forgetCodeValidation()
        } else if styleType == .bind {
            /// 三方登录 绑定手机号
            self.viewModel.bindPhone()
        }
    }
}

extension SignInCodeVC: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if string.components(separatedBy: CharacterSet.decimalDigits).joined().count > 0 {
            // 输入不全是数字
            return false
        }

        let source = NSString(string: textField.text ?? "")
        let target = source.replacingCharacters(in: range, with: string)
        if target.count == 0 {
            return true
        }

        if codeFieldArray.filter({ $0.isEmpty }).count == 0 {
            // 验证码已完全填充
            return false
        }

        if source.length == 0 {
            if target.count == 1 {
                inputArray.append(target)
                if !forbidden {
                    forbidden = true
                    DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                        if let emptyIndex = self.codeFieldArray.firstIndex(where: { $0.isEmpty }) {
                            let emptyCount = self.codeFieldArray.count - emptyIndex
                            for index in 0 ..< min(emptyCount, self.inputArray.count) {
                                let field = self.codeFieldArray[index + emptyIndex]
                                field.text = self.inputArray[index]
                            }
                        }
                        if let emptyField = self.codeFieldArray.first(where: { $0.isEmpty }) {
                            emptyField.becomeFirstResponder()
                        } else {
                            self.codeFieldArray.last?.becomeFirstResponder()
                            self.signIn()
                        }
                        self.forbidden = false
                        self.inputArray.removeAll()
                    }
                }
            } else {
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(1)) {
                    for (index, codeField) in self.codeFieldArray.enumerated() {
                        codeField.clear()
                        if index < target.count {
                            let character = target.charactersArray[index]
                            codeField.text = String(character)
                        }
                    }
                    DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(5)) {
                        if target.count < self.codeFieldArray.count {
                            self.codeFieldArray[target.count].becomeFirstResponder()
                        } else {
                            self.codeFieldArray.last?.becomeFirstResponder()
                            self.signIn()
                        }
                    }
                }
            }
        }

        return false
    }
}
