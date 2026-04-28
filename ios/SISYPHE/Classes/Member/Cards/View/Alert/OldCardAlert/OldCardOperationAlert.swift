//
//  OldCardOperationAlert.swift
//  SISYPHE
//
//  Created by Link on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QNotification
import UIKit

class OldCardOperationAlert: AlertBackModule {
    
    /// 阅读卡密码验证框
    lazy var verifyPasswordView = VerifyPasswordContentView()
    /// 重置密码弹框
    lazy var resetPasswordView = ResetPasswordContentView().then { view in
        view.isHidden = true
        self.resetPasswordLayoutBind(resetPasswordView: view)
    }
    
    /// 未设置密码验证手机号设置密码
    lazy var verifySMSCodeView = VerifySMSCodeContentView().then { view in
        view.smsCodeLayoutType = .cardNumber
        view.sendSMSType = .MODIFY_PASSWORD
        self.verifySMSCodeLayoutBind(verifySMSCodeView: view)
    }
    /// 未设置密码-设置密码
    lazy var setPasswordView = SetPasswordContentView().then { view in
        view.isHidden = true
        view.smsCodeLayoutType = .cardNumber
        self.setPasswordLayoutBind(setPasswordView: view)
    }
    
    /// 阅读卡卡号
    var cardNumber: String = ""
    /// 验证码
    var smsCode: String = ""
    /// 老密码
    var oldPassword = ""
    /// 密码
    var password = ""
    /// 是否有密码
    var signHadPwd = false
    
    /// 完成回调
    var finishBlock:(() -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 弹出弹框
    /// - Parameters:
    ///   - signHadPwd: 是否有密码
    ///   - cardNumber: 当前卡号
    func show(signHadPwd: Bool, cardNumber: String, finishBlock: (() -> Void)? = nil) {
        self.cardNumber = cardNumber
        self.finishBlock = finishBlock
        self.signHadPwd = signHadPwd
        if signHadPwd {
            currentShowView = verifyPasswordView
            verifyPasswordView.cardNumberView.cardNumberString = cardNumber
            verifyPasswordLayoutBind(verifyPasswordView: verifyPasswordView)
        }else{
            currentShowView = verifySMSCodeView
            verifySMSCodeView.cardNumberView.cardNumberString = cardNumber
            verifySMSCodeLayoutBind(verifySMSCodeView: verifySMSCodeView)
        }
        self.show()
    }
}

/// 网络请求相关
extension OldCardOperationAlert {
    // 验证验证码
    func verifySmsCode() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过后解绑
            guard let self = self else { return }
            //            self.setPasswordView.smsCode = self.smsCode
            self.setPasswordView.cardNumberView.cardNumberString = self.cardNumber
            self.popToAlert(view: self.setPasswordView)
        }
    }
    
    /// 卡密校验
    func verifyPassword() {
        alertViewModel.verifyPassword(certificateCode: self.cardNumber, newPassword: self.password) { [weak self] model in
            guard let self = self else { return }
            if model.verifyPassed == true {
                if model.badPassword == true { // 弱密码
                    self.resetPasswordView.cardNumberView.cardNumberString = self.cardNumber
                    self.popToAlert(view: self.resetPasswordView)
                } else{
                    QToast(message: "验证成功")
                    self.dismiss()
                    self.finishBlock?()
                }
            }else{ // 密码验证失败
                if model.leftVerifyTimes <= 0 {
                    self.verifyPasswordView.noticeString = "24小时内密码错误5次，该卡已被锁定，点击忘记密码重新设置密码解锁"
                }else{
                    self.verifyPasswordView.noticeString = "密码错误，24小时内还能输入\(model.leftVerifyTimes)次"
                }
            }
        }
    }
    
    /// 设置密码
    func modifyPassword(changePasswordType: ChangePasswordType = .SMS_MODIFY, oldPassword:String = "",errorBack :((String) -> Void)? = nil) {
        self.alertViewModel.modifyPassword(certificateCode: self.cardNumber, newPassword: self.password, oldPassword: oldPassword, passwordModifyType: changePasswordType) { [weak self] resultModel in
            guard let self = self else { return }
            if resultModel.badPassword == true { // 弱密码
                errorBack?(resultModel.badPasswordReason)
                return
            }
            if resultModel.isModifyPassword == true{
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                QToast(message: "设置密码成功")
                self.dismiss()
                self.finishBlock?()
            }else{
                QToast(message: "设置密码失败，请稍后再试")
            }
        }
    }
}

/// 初始化不同弹窗方法
extension OldCardOperationAlert {
    /// 阅读卡密码验证框
    func verifyPasswordLayoutBind(verifyPasswordView: VerifyPasswordContentView) {
        addSubview(verifyPasswordView)
        verifyPasswordView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(333)
        }
        
        verifyPasswordView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        verifyPasswordView.rightBlock = { [weak self] in
            guard let self = self else { return }
            //            self.verifyPasswordView.rightButton.isEnabled = false
            self.oldPassword = self.verifyPasswordView.inputTextField.text ?? ""
            self.password = self.oldPassword
            if self.password.count < 6 || self.password.count > 24 {
                self.verifyPasswordView.noticeString = "请输入正确位数密码"
                return
            }
            self.verifyPassword()
        }
        
        // 跳转忘记密码页面
        verifyPasswordView.forgetBlock = { [weak self] in
            guard let self = self else { return }
            self.verifySMSCodeView.title = "设置新密码"
            self.setPasswordView.title = "设置新密码"
            self.verifySMSCodeView.smsCodeLayoutType = .normal
            self.setPasswordView.smsCodeLayoutType = .normal
            self.verifySMSCodeView.backButton.isHidden = false
            self.popToAlert(view: self.verifySMSCodeView)
        }
    }
    
    /// 重置密码弹框
    func resetPasswordLayoutBind(resetPasswordView: ResetPasswordContentView) {
        addSubview(resetPasswordView)
        resetPasswordView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        resetPasswordView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        resetPasswordView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.password = self.resetPasswordView.password
            self.modifyPassword(changePasswordType: .OLD_PASSWORD_MODIFY, oldPassword: self.oldPassword) { errorString in
                self.resetPasswordView.passwordModuleView.setPassworErrorString(errorString: errorString)
            }
        }
        resetPasswordView.passwordModuleView.toggleResponseText()
    }
    
    /// 未设置密码验证手机号设置密码
    func verifySMSCodeLayoutBind(verifySMSCodeView: VerifySMSCodeContentView) {
        addSubview(verifySMSCodeView)
        verifySMSCodeView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        
        /// 忘记密码-返回密码验证
        verifySMSCodeView.backBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.verifyPasswordView)
            self.verifyPasswordView.resetInfo()
            self.verifySMSCodeView.resetInfo()
        }
        
        verifySMSCodeView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        verifySMSCodeView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.smsCode = self.verifySMSCodeView.smsCode ?? ""
            self.verifySmsCode()
        }
    }
    
    /// 激活阅读卡-绑定设置密码弹框
    func setPasswordLayoutBind(setPasswordView: SetPasswordContentView) {
        addSubview(setPasswordView)
        setPasswordView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        
        setPasswordView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        setPasswordView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.password = self.setPasswordView.password
            self.modifyPassword(){ errorString in
                self.setPasswordView.passwordModuleView.setPassworErrorString(errorString: errorString)
            }
        }
    }
}

