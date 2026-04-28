//
//  ExchangeCodeAlert.swift
//  SISYPHE
//
//  Created by Link on 2022/7/4.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit

class ExchangeCodeAlert: AlertBackModule {
    /// 兑换码绑定
    lazy var addCardView = ExchangeBindContentView().then { view in
        view.inputTextField.textField.keyboardType = .default
    }
    
    /// 绑定确认弹窗（已购电子卡入口绑定）
    lazy var bindConfirmView = BindConfirmContentView()
    
    /// 设置密码弹框
    lazy var bindSetPasswordView = SetPasswordContentView().then { view in
        view.isHidden = true
        view.setupUIConfig(title: "兑换码绑定", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确认绑定")
        self.bindSetPasswordViewLayoutBind(bindSetPasswordView: view)
    }
    
    var successBlock: Function?
    
    /// 兑换码
    var exchangeCode: String = ""
    /// 凭证码
    var certificateCode: String = ""
    /// 密码
    var password: String = ""
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        currentShowView = addCardView
        addCardLayoutBind(addCardView: addCardView)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 绑定电子卡确认弹窗
    func alertBindConfirm(certificateCode: String, successBlock: (() -> Void)? = nil) {
        self.successBlock = successBlock
        self.certificateCode = certificateCode
        currentShowView.isHidden = true
        currentShowView = bindConfirmView
        bindConfrimLayout(bindConfirmView: bindConfirmView)
        self.show()
    }
    
    /// 验证兑换码
    func verifyExchangeCode() {
        alertViewModel.validityElectronicsCardCode(exchangeCode: exchangeCode){[weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.bindSetPasswordView)
        }
    }
    
    //    /// 激活码验证
    //    func verifyActivateNumber() {
    //        alertViewModel.verifyActivationCode(activationCode: cardActivateCode, certificateCode: cardNumber) {[weak self] in
    //            guard let self = self else { return }
    ////            self.activateCardView.activateCodeTextField.text = self.cardActivateCode
    //            self.activateCardView.cardNumberView.cardNumberString = self.cardNumber
    //            self.popToAlert(view: self.activateCardView)
    //        }
    //    }
    //
    /// 电子卡绑定
    func exchangCodeBind() {
        var parameters = ["newPassword": password]
        if exchangeCode.count > 0 {
            parameters["exchangeCode"] = exchangeCode
        }
        if certificateCode.count > 0 {
            parameters["certificateCode"] = certificateCode
        }
        alertViewModel.electronicsCardBind(parameters: parameters) { [weak self] resultModel in
            guard let self = self else { return }
            if resultModel.badPassword == true { // 弱密码
                self.bindSetPasswordView.passwordModuleView.setPassworErrorString(errorString: resultModel.badPasswordReason)
                return
            }
            if resultModel.badValueCard == false{
                QToast(message: "绑定成功")
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                self.successBlock?()
                self.dismiss()
            }else{
                QToast(message: "绑定失败，请稍后再试")
            }
        }
    }
    
    //    /// 储值卡绑定
    //    func valueCardBinding() {
    //        alertViewModel.valueCardBinding(certificateCode: self.cardNumber, password: self.password) { model in
    //            if model.badValueCard == false{
    //                QToast(message: "绑定成功")
    //                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
    //                self.dismiss()
    //            }else if model.verifyPassed == false { // 密码验证失败
    //                if model.leftVerifyTimes <= 0 {
    //                    self.inputPasswordView.noticeString = "24小时内密码错误5次，该卡已被锁定，请前往线下门店进行解锁"
    //                }else{
    //                    self.inputPasswordView.noticeString = "密码错误，24小时内还能输入\(model.leftVerifyTimes)次"
    //                }
    //            }else{
    //                QToast(message: "绑定失败")
    //            }
    //        }
    //    }
}

/// 初始化不同弹窗方法
extension ExchangeCodeAlert {
    /// 新增阅读卡弹窗
    func addCardLayoutBind(addCardView: ExchangeBindContentView) {
        addSubview(addCardView)
        addCardView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(235)
        }
        
        addCardView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        addCardView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.exchangeCode = self.addCardView.inputTextField.text ?? ""
            self.bindSetPasswordView.backButton.isHidden = false
            self.verifyExchangeCode()
        }
        
        /// 错误信息返回
        alertViewModel.failedVerify.skip(1).subscribe(onNext: { [weak self] errorString in
            self?.addCardView.noticeString = errorString
        }).disposed(by: rx.disposeBag)
    }
    
    /// 绑定确认弹窗（已购电子卡入口绑定）
    func bindConfrimLayout(bindConfirmView: BindConfirmContentView) {
        addSubview(bindConfirmView)
        bindConfirmView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(235)
        }
        
        bindConfirmView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        bindConfirmView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.bindSetPasswordView)
        }
    }
    
    /// 绑定设置密码
    func bindSetPasswordViewLayoutBind(bindSetPasswordView: SetPasswordContentView) {
        addSubview(bindSetPasswordView)
        bindSetPasswordView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        bindSetPasswordView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        bindSetPasswordView.backBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.addCardView)
            /// 情况两个页面数据，还原到最初状态
            self.addCardView.inputTextField.text = ""
            self.addCardView.noticeString = ""
            self.addCardView.rightButton.isEnabled = false
            self.bindSetPasswordView.passwordModuleView.clearInfo()
            self.bindSetPasswordView.rightButton.isEnabled = false
        }
        
        bindSetPasswordView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.password = self.bindSetPasswordView.password
            self.exchangCodeBind()
        }
    }
}
