//
//  ReCardSetPasswordModule.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/1/8.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit

class ReCardSetPasswordModule: UIView {
    lazy var viewModel = CardPasswordViewModel()
    var badPasswordModel = CardBindResultModel() // 弱密码模型
    var rightEnableBlock: ((Bool) -> Void)?
    
    var oneErrorString = "" {
        didSet {
            if oneErrorString.count == 0 {
                oneErrorView.isHidden = true
            }else{
                self.rightEnableBlock?(false)
                oneErrorView.isHidden = false
            }
            oneErrorLabel.text = oneErrorString
        }
    }
    var twoErrorString = "" {
        didSet {
            if twoErrorString.count == 0 {
                twoErrorView.isHidden = true
            }else{
                self.rightEnableBlock?(false)
                twoErrorView.isHidden = false
            }
            twoErrorLabel.text = twoErrorString
        }
    }
    
    var isFamilySetPassword: Bool = false {
        didSet {
            tipsPwdTitleLabel.isHidden = isFamilySetPassword
            if isFamilySetPassword {
                passwordLabel.snp.makeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalToSuperview()
                }
            } else {
                passwordLabel.snp.makeConstraints { make in
                    make.top.equalTo(tipsPwdTitleLabel.snp.bottom).offset(15)
                    make.left.equalTo(16)
                }
            }
        }
    }
    
    let tipsPwdTitleLabel = CardsAlterTipsView().then { view in
        view.titleLabel.text = "设置新密码"
    }
    
    lazy var passwordLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "请输入密码：", fontColor: .x333333)
    }
    
    lazy var passWordField = CodePassWordView()
    
    lazy var rePasswordLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "再次确认密码：", fontColor: .x333333)
    }
    lazy var rePassWordField = CodePassWordView()
    
    let passwordEyeButton = UIButton().then { button in
        button.setImage(R.image.password_not_view(), for: .normal)
        button.setImage(R.image.password_view(), for: .selected)
    }
    
    let rePasswordEyeButton = UIButton().then { button in
        button.setImage(R.image.password_not_view(), for: .normal)
        button.setImage(R.image.password_view(), for: .selected)
    }
    
    /// 错误view
    lazy var oneErrorView = UIView().then { view in
        self.addSubview(view)
        let iconView = UIImageView().then { imageView in
            imageView.image = R.image.error_notice_icon()
        }
        view.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(15.5)
            make.top.equalToSuperview().offset(5)
            make.width.height.equalTo(11)
        }
        
        view.addSubview(oneErrorLabel)
        oneErrorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(30)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(iconView).offset(-1.3)
            make.bottom.equalToSuperview()
        }
        view.isHidden = true
    }
    lazy var twoErrorView = UIView().then { view in
        self.addSubview(view)
        let iconView = UIImageView().then { imageView in
            imageView.image = R.image.error_notice_icon()
        }
        view.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(15.5)
            make.top.equalToSuperview().offset(5)
            make.width.height.equalTo(11)
        }
        
        view.addSubview(twoErrorLabel)
        twoErrorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(30)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(iconView).offset(-1.3)
            make.bottom.equalToSuperview()
        }
        view.isHidden = true
    }
    let oneErrorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "", fontColor: .adapterColor("#E91231"))
        label.numberOfLines = 0
    }
    let twoErrorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "", fontColor: .adapterColor("#E91231"))
        label.numberOfLines = 0
    }
    func setPassworErrorString(errorString: String) {
        oneErrorString = errorString
    }
    
    // 清空信息
    func clearInfo() {
        oneErrorString = ""
        twoErrorString = ""
        passWordField.setEmptyText()
        rePassWordField.setEmptyText()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    /// 弹出第一个框的响应
    func toggleResponseText() {
        self.passWordField.firstBecomeResponse()
    }
    
    func layoutUI() {
        addSubviews([tipsPwdTitleLabel,passwordLabel,rePasswordLabel,passWordField,rePassWordField,passwordEyeButton,rePasswordEyeButton])
        
        tipsPwdTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(15)
            make.top.equalToSuperview()
        }
        
        passwordLabel.snp.makeConstraints { make in
            make.top.equalTo(tipsPwdTitleLabel.snp.bottom).offset(15)
            make.left.equalTo(16)
        }
        
        passwordEyeButton.snp.makeConstraints { make in
            make.right.equalTo(-9)
            make.centerY.equalTo(passwordLabel)
            make.width.height.equalTo(30)
        }
        
        passWordField.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(passwordLabel.snp.bottom).offset(9)
        }
        
        rePasswordLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(passWordField.snp.bottom).offset(33)
        }
        rePasswordEyeButton.snp.makeConstraints { make in
            make.right.equalTo(-9)
            make.centerY.equalTo(rePasswordLabel)
            make.width.height.equalTo(30)
        }
        
        rePassWordField.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(rePasswordLabel.snp.bottom).offset(9)
            make.bottom.equalTo(-33)
        }
        
        addSubviews([oneErrorView,
                     twoErrorView])
        oneErrorView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(passWordField.snp.bottom).offset(4)
        }
        
        twoErrorView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(rePassWordField.snp.bottom).offset(4)
        }
        bind()
    }
    
    /// 判断右边按钮是否可以点击
    func jugeButtonEnable() {
        let onePassword = self.passWordField.getInputTextString()
        let towPassword = self.rePassWordField.getInputTextString()
        if onePassword.count != 6 || towPassword.count != 6 {
            self.rightEnableBlock?(false)
        } else {
            if self.passWordField.getInputTextString() != self.rePassWordField.getInputTextString() {
                self.twoErrorString = "两次密码输入不一致"
                self.rightEnableBlock?(false)
            } else {
                if !oneErrorString.isEmpty {
                    self.rightEnableBlock?(false)
                } else {
                    self.rightEnableBlock?(true)
                }
            }
        }
    }
    
    func fetchPassword() -> String {
        return self.passWordField.getInputTextString()
    }
    
    func getPasswordInput() -> String? {
        let passwordString = self.passWordField.getInputTextString()
        if passwordString.isEmpty {
            return nil
        } else {
            return self.passWordField.getInputTextString()
        }
    }
    
    func bind() {
        self.passWordField.isSecureTextEntry = true
        self.rePassWordField.isSecureTextEntry = true
        passwordEyeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.passwordEyeButton.isSelected = !self.passwordEyeButton.isSelected
            self.passWordField.isSecureTextEntry = !self.passwordEyeButton.isSelected
        }).disposed(by: rx.disposeBag)
        
        rePasswordEyeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.rePasswordEyeButton.isSelected = !self.rePasswordEyeButton.isSelected
            self.rePassWordField.isSecureTextEntry = !self.rePasswordEyeButton.isSelected
        }).disposed(by: rx.disposeBag)
        
        self.passWordField.completeBlock = {[weak self] password in
            guard let self = self else { return }
            self.rePassWordField.firstBecomeResponse()
            self.viewModel.badPasswordVerify(password: password) {[weak self] passwordModel in
                guard let self = self else { return }
                self.badPasswordModel = passwordModel
                if passwordModel.badPassword {
                    self.oneErrorString = passwordModel.badPasswordReason
                }
                self.jugeButtonEnable()
            }
        }
        
        self.rePassWordField.completeBlock = {[weak self] password in
            guard let self = self else { return }
            self.jugeButtonEnable()
        }
        
        self.passWordField.lastTextChangeBlcok = { [weak self] in
            guard let self = self else { return }
            self.oneErrorString = ""
            self.jugeButtonEnable()
        }
        self.rePassWordField.lastTextChangeBlcok = { [weak self] in
            guard let self = self else { return }
            self.twoErrorString = ""
            self.jugeButtonEnable()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
