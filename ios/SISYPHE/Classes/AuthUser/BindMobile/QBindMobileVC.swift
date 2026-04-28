//
//  QBindMobileVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import SiSYPHEUrlRoutes

import UIKit
import RxCocoa
import OneLoginSDK

import Then

class QBindMobileVC: SignInBaseVC {

    lazy var mobileField = QPhoneField().then { (textField) in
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

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.isNOWidthView = true
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.titleLabel.font = .xRegular(14.fit)
        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            guard let self = self else { return }
            if self.viewModel.areaCode != code {
                self.viewModel.areaCode = code
                self.viewModel.mobileInput.accept("")
            }
            self.mobileField.isChina = code == .mainland
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var confirmButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(16)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
    }
    
    lazy var mobileErrorLabel = UILabel().then { label in
        label.textColor = .adapterColor("#F43434")
        label.font = .xRegular(12.fit)
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        viewModel.startTimer()
        self.si.hiddenNavBar(true)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        styleEnum = .loginCode
//        customNavBarView.isHidden = true
        titleLabel.text = "绑定手机号"
        descLabel.text = "首次使用微信登录需绑定手机号，便于相关功能正常使用"
        viewLayout()
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.view.endEditing(true)
    }
    
    override func viewLayout() {
        super.viewLayout()
        view.addSubview(areaCodeView)
        view.addSubview(mobileField)

        areaCodeView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(40)
            maker.top.equalTo(descLabel.snp.bottom).offset(56)
            maker.height.equalTo(17)
//            maker.width.equalTo(areaCodeView.displayWidth()+12)
        }
 
        mobileField.snp.makeConstraints { (maker) in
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
        
        view.addSubview(confirmButton)
        confirmButton.snp.makeConstraints { (maker) in
            maker.right.equalToSuperview().inset(40)
            maker.left.equalToSuperview().offset(40)
            maker.height.equalTo(48)
            maker.top.equalTo(mobileField.snp.bottom).offset(32)
        }
        
    }
    
    override func bindViewModel() {
        super.bindViewModel()
        
        ///输入框清空按钮
        mobileField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.mobileField.clear()
            self.viewModel.mobileInput.accept("")
            self.mobileField.rightViewMode = .never
        }).disposed(by: rx.disposeBag)
        
        ///手机号输入框 值绑定
        (mobileField.rx.textInput <-> viewModel.mobileInput).disposed(by: rx.disposeBag)
        
        ///输入后 获取验证码按钮状态变化
        viewModel.mobileInput.map({ $0.count > 0 }).bind(to: confirmButton.rx.isEnabled).disposed(by: rx.disposeBag)
        
        ///按钮状态
        Observable.combineLatest(
            self.viewModel.mobileInput.map({ ($0.withoutSpacesAndNewLines.count == 11 && self.viewModel.areaCode == .mainland) || (self.viewModel.areaCode != .mainland && $0.withoutSpacesAndNewLines.count > 0) }),
            self.viewModel.countDownTitle.map({ !$0.contains("秒") })
        ).map({ $0 && $1 }).bind(to: confirmButton.rx.isEnabled).disposed(by: rx.disposeBag)

        ///倒计时
        viewModel.countDownTitle.bind(to: confirmButton.rx.title()).disposed(by: rx.disposeBag)

        ///获取验证码点击
        self.confirmButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.view.endEditing(true)
            self.viewModel.checkPhone(scene: .bindPhone)
        }).disposed(by: rx.disposeBag)
        
        ///获取验证码结果
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let `self` = self else { return }
            switch action {
            case .next(let result):
                guard let signInAction = result as? SignInAction else { return }
                switch signInAction {
                case .smsCode(let success, _):
                    if success {
                        self.showCodeVC()
                    }
                default:
                    break
                }
            case .toast(let message):
                ///错误
                self.showMobileErrorPressed(error: message)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        ///清除错误样式
        mobileField.focusAction = { [weak self] in
            guard let `self` = self else { return }
            self.dismissMobileError()
        }
        
    }

    override func initializeConstant() {
        super.initializeConstant()
        
        ///手机号缓存
        if self.areaCodeView.areaCode == .mainland {
            viewModel.mobileInput.accept(mobileField.isPhone(SiSYPHEAuth.mobile))
        }
        
        let areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        viewModel.areaCode = areaCode
        areaCodeView.areaCode = areaCode
    }

    func showCodeVC() {
        ///跳转验证码
        routeToURL(URLPathMap.routeSignInCodeVC, ["mobileInput": viewModel.mobileInput.value, "areaCode": viewModel.areaCode, "relCode": viewModel.relCode, "thirdParty": viewModel.thirdParty], context: SignInCodeVC.SignCodeType.bind.rawValue)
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
    
    
}
