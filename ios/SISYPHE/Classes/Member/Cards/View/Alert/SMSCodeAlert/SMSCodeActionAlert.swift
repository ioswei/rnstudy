//
//  SMSCodeActionAlert.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QNotification
import UIKit

/// 设置密码UI类型
enum SendSmsTopType: Int {
    case normal = 0 // 普通
    case cardNumber  // 顶部阅读卡卡号
    case describe  // 顶部详情
}

class SMSCodeActionAlert: AlertBackModule {
    /// 阅读卡卡号
    var cardNumber: String = ""
    var accountType: CardAccountType = .ACCOUNT_PREPAID_CARD
    
    var cardDetailPopType: CardDetailPopType = .changePwd {
        didSet {
            switch cardDetailPopType {
            case .forgetPwd,.changePwd:
                self.verifySMSCodeView.sendSMSType = .MODIFY_PASSWORD
            case .unlock:
                self.verifySMSCodeView.sendSMSType = .CANCEL_LOCK
            case .loss:
                self.verifySMSCodeView.sendSMSType = .LOSS
                self.verifySMSCodeView.smsCodeLayoutType = .describe
            case .unloss:
                self.verifySMSCodeView.sendSMSType = .CANCEL_LOSS
            case .unbound:
                self.verifySMSCodeView.sendSMSType = .UNBIND_CERTIFICATE
            case .checkNumber:
                self.verifySMSCodeView.sendSMSType = .CHECK_NUMBER
            case .reSign:
                self.verifySMSCodeView.sendSMSType = .FAMILY_CANCEL_VERIFICATION_SMS
            default:
                break
            }
            self.verifySMSCodeView.rightButtonType = .theme
            self.verifySMSCodeView.title = cardDetailPopType.alertTitle
            if cardDetailPopType == .checkNumber { // 查看完整卡号
                self.verifySMSCodeView.rightButton.setTitle("确认", for: .normal)
                self.verifySMSCodeView.rightButtonType = .normal
            }else if cardDetailPopType == .forgetPwd || cardDetailPopType == .changePwd {
                self.verifySMSCodeView.rightButton.setTitle("下一步", for: .normal)
                self.verifySMSCodeView.rightButtonType = .normal
            }else{
                self.verifySMSCodeView.rightButton.setTitle("确认\(cardDetailPopType.alertTitle)", for: .normal)
            }
            
            if cardDetailPopType == .unbound && self.accountType == .ACCOUNT_PREPAID_CARD {
                currentShowView = self.cardUnbindView
                self.cardUnbindView.isHidden = false
            } else if cardDetailPopType == .reSign {
                self.verifySMSCodeView.title = "注销亲情卡"
                currentShowView = self.cardResignView
                self.cardResignView.isHidden = false
            } else {
                currentShowView = self.verifySMSCodeView
                self.verifySMSCodeView.isHidden = false
            }
        }
    }
    
    lazy var verifySMSCodeView = VerifySMSCodeContentView().then { view in
        view.isHidden = true
        self.verifySMSCodeLayoutBind(verifySMSCodeView: view)
    }
    /// 验证码
    var smsCode: String = ""
    
    /// 重置密码弹框
    lazy var setPasswordView = SetPasswordContentView().then { view in
        view.isHidden = true
        view.title = "设置新密码"
        self.setPasswordLayoutBind(setPasswordView: view)
    }
    
    lazy var cardUnbindView = CardUnbindContentView().then { view in
        view.isHidden = true
        self.cardUnbindLayoutBind(cardUnbindView: view)
    }
    
    lazy var cardResignView = CardResignView().then { view in
        view.isHidden = true
        self.cardResignLayoutBind(cardResignView: view)
    }
    
    /// 点击确认按钮
    func confrimAction() {
        switch cardDetailPopType {
        case .forgetPwd,.changePwd:
            self.forgetPassword()
        case .unlock:
            self.cancelLockCertificate()
        case .loss:
            self.lossCertificate()
        case .unloss:
            self.cancelLossCertificate()
        case .unbound:
            self.valueCardUnbindCertificate()
        case .checkNumber:
            self.appValueCardVerificationCode()
        case .reSign:
            self.resignCardFamily()
        default:
            break
        }
    }
    
    /// 解除锁定
    func cancelLockCertificate() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过后解绑
            guard let self = self else { return }
            self.alertViewModel.cancelLockCertificate(certificateCode: self.cardNumber) {
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
                self.dismiss()
            }
        }
    }
    
    /// 解除绑定
    func valueCardUnbindCertificate() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过后解绑
            guard let self = self else { return }
            self.unbindAction()
            //            if self.accountType == .ACCOUNT_PREPAID_CARD {
            //                // 弹出确认弹框
            //                self.verifySMSCodeView.isHidden = true
            //                self.cardUnbindView.isHidden = false
            //            }else{
            //                self.unbindAction()
            //            }
        }
    }
    
    func unbindAction() {
        self.alertViewModel.valueCardUnbindCertificate(certificateCode: self.cardNumber) {
            QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
            QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
            self.dismiss()
        }
    }
    
    /// 挂失
    func lossCertificate() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过
            guard let self = self else { return }
            self.alertViewModel.lossCertificate(certificateCode: self.cardNumber) {
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
                self.dismiss()
            }
        }
    }
    
    /// 解除挂失
    func cancelLossCertificate() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过
            guard let self = self else { return }
            self.alertViewModel.cancelLossCertificate(certificateCode: self.cardNumber) {
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
                self.dismiss()
            }
        }
    }
    
    /// 查看完整卡号
    func appValueCardVerificationCode() {
        self.alertViewModel.appValueCardVerificationCode(verificationCode: self.smsCode) {
            QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
            self.dismiss()
        }
    }
    
    // 忘记密码
    func forgetPassword() {
        self.verifySMSCodeView.smsCodeModuleView.verifySmsCode {[weak self] in // 验证通过后解绑
            guard let self = self else { return }
            // 弹出修改密码
            self.verifySMSCodeView.isHidden = true
            //            self.setPasswordView.smsCode = self.smsCode
            self.popToAlert(view: self.setPasswordView)
        }
    }
    
    /// 注销
    func resignCardFamily() {
        self.alertViewModel.resignCardFamily(certificateCode: self.cardNumber, verificationCode: self.smsCode) {
            QToast(message: "亲情卡已注销")
            QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
            self.dismiss()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension SMSCodeActionAlert {
    ///
    func verifySMSCodeLayoutBind(verifySMSCodeView: VerifySMSCodeContentView) {
        addSubview(verifySMSCodeView)
        verifySMSCodeView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        verifySMSCodeView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        verifySMSCodeView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.smsCode = self.verifySMSCodeView.smsCode ?? ""
            self.confrimAction()
        }
    }
    
    /// 解绑确认弹窗
    func cardUnbindLayoutBind(cardUnbindView: CardUnbindContentView) {
        addSubview(cardUnbindView)
        cardUnbindView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(283)
        }
        
        cardUnbindView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        cardUnbindView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.verifySMSCodeView)
        }
    }
    
    /// 注销确认弹窗
    func cardResignLayoutBind(cardResignView: CardResignView) {
        addSubview(cardResignView)
        cardResignView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(283)
        }
        
        cardResignView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        cardResignView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.verifySMSCodeView)
        }
    }
    
    /// 设置密码弹框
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
            self.alertViewModel.modifyPassword(certificateCode: self.cardNumber, newPassword: self.setPasswordView.password, oldPassword: "", passwordModifyType: .SMS_MODIFY) { [weak self] resultModel in
                guard let self = self else { return }
                if resultModel.badPassword == true { // 弱密码
                    self.setPasswordView.passwordModuleView.setPassworErrorString(errorString: resultModel.badPasswordReason)
                    return
                }
                if resultModel.isModifyPassword == true{
                    QToast(message: "设置密码成功")
                    QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                    QNotification.post(name: QNotificationKey.cardDetailOperationFinish.name, object: self.cardDetailPopType)
                    self.dismiss()
                }else{
                    QToast(message: "设置密码失败，请稍后再试")
                }
            }
        }
    }
}
