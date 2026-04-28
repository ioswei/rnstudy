//
//  AddNewCardAlert.swift
//  SISYPHE
//
//  Created by Link on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QNotification
import SwiftUI
import UIKit

class AddNewCardAlert: AlertBackModule {
    /// 新增阅读卡UI
    lazy var addCardView = AddNewCardContentView()
    /// 输入密码弹框UI
    lazy var inputPasswordView = InputPasswordContentView().then { view in
        view.isHidden = true
        self.inputPasswordLayoutBind(inputPasswordView: view)
    }
    
    /// 未激活时弹窗- 激活阅读卡激活码弹框UI
    lazy var activateCardCodeView = ActivateCardCodeContentView().then { view in
        view.isHidden = true
        self.activateCardCodeLayoutBind(activateCardCodeView: view)
    }
    
    /// 激活阅读卡绑定设置密码弹框
    lazy var activateCardView = ActivateCardContentView().then { view in
        view.isHidden = true
        self.activateCardLayoutBind(activateCardView: view)
    }
    
    /// 阅读卡卡号
    var cardNumber: String = ""
    /// 阅读卡激活码
    var cardActivateCode: String = ""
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
    
    /// 验证阅读卡
    func verifyCardNumber() {
        alertViewModel.valueCardVerify(certificateCode: cardNumber) {[weak self] certificateStatusEnum in
            guard let self = self else { return }
            switch certificateStatusEnum {
            case .normal: // 已经激活弹出弹窗
                self.inputPasswordView.cardNumberView.cardNumberString = self.addCardView.inputTextField.text ?? ""
                self.popToAlert(view: self.inputPasswordView)
            case .waitActive: // 未激活，弹出弹窗
                self.activateCardCodeView.cardNumberView.cardNumberString = self.cardNumber
                self.popToAlert(view: self.activateCardCodeView)
                //            case .invalid:
            default: break
            }
        }
    }
    
    /// 激活码验证
    func verifyActivateNumber() {
        alertViewModel.verifyActivationCode(activationCode: cardActivateCode, certificateCode: cardNumber) {[weak self] in
            guard let self = self else { return }
            //            self.activateCardView.activateCodeTextField.text = self.cardActivateCode
            self.activateCardView.cardNumberView.cardNumberString = self.cardNumber
            self.popToAlert(view: self.activateCardView)
        }
    }
    
    /// 阅读卡激活且绑定
    func valueCardActivateAndBind() {
        alertViewModel.valueCardActivateAndBind(activationCode: self.cardActivateCode, certificateCode: self.cardNumber, newPassword: self.password) { [weak self] resultModel in
            guard let self = self else { return }
            if resultModel.badPassword == true { // 弱密码
                self.activateCardView.passwordModuleView.setPassworErrorString(errorString: resultModel.badPasswordReason)
                return
            }
            if resultModel.badValueCard == false{
                QToast(message: "激活绑定成功")
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                self.dismiss()
            }else{
                QToast(message: "激活绑定失败，请稍后再试")
            }
        }
    }
    
    /// 储值卡绑定
    func valueCardBinding() {
        alertViewModel.valueCardBinding(certificateCode: self.cardNumber, password: self.password) { model in
            if model.badValueCard == false{
                QToast(message: "绑定成功")
                QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
                self.dismiss()
            }else if model.verifyPassed == false { // 密码验证失败
                if model.leftVerifyTimes <= 0 {
                    self.inputPasswordView.noticeString = "24小时内密码错误5次，该卡已被锁定，请前往线下门店进行解锁"
                }else{
                    self.inputPasswordView.noticeString = "密码错误，24小时内还能输入\(model.leftVerifyTimes)次"
                }
            }else{
                QToast(message: "绑定失败")
            }
        }
    }
}

/// 初始化不同弹窗方法
extension AddNewCardAlert {
    /// 新增阅读卡弹窗
    func addCardLayoutBind(addCardView: AddNewCardContentView) {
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
            self.cardNumber = self.addCardView.inputTextField.text ?? ""
            if self.cardNumber.count < 2 || self.cardNumber.count > 18 {
                self.addCardView.noticeString = "请输入正确位数卡号"
                return
            }
            self.verifyCardNumber()
        }
        
        /// 错误信息返回
        alertViewModel.failedVerify.skip(1).subscribe(onNext: { [weak self] errorString in
            self?.addCardView.noticeString = errorString
        }).disposed(by: rx.disposeBag)
    }
    
    /// 输入阅读卡密码弹窗
    func inputPasswordLayoutBind(inputPasswordView: InputPasswordContentView) {
        addSubview(inputPasswordView)
        inputPasswordView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(291)
        }
        inputPasswordView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        inputPasswordView.backBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.addCardView)
            self.addCardView.resetInfo()
            self.inputPasswordView.resetInfo()
        }
        inputPasswordView.rightBlock = { [weak self] in
            guard let self = self else { return }
            //            self.inputPasswordView.rightButton.isEnabled = false
            self.password = self.inputPasswordView.inputTextField.text ?? ""
            if self.password.count < 6 || self.password.count > 24 {
                self.inputPasswordView.noticeString = "请输入正确位数密码"
                return
            }
            self.valueCardBinding()
        }
    }
    
    /// 阅读卡未激活，激活阅读卡激活码弹窗
    func activateCardCodeLayoutBind(activateCardCodeView: ActivateCardCodeContentView) {
        addSubview(activateCardCodeView)
        activateCardCodeView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(331)
        }
        activateCardCodeView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        activateCardCodeView.backBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.addCardView)
            self.addCardView.resetInfo()
            self.activateCardCodeView.resetInfo()
        }
        
        activateCardCodeView.rightBlock = { [weak self] in
            guard let self = self else { return }
            /// 激活码
            self.cardActivateCode = self.activateCardCodeView.inputTextField.text ?? ""
            self.verifyActivateNumber()
        }
        
        /// 错误信息返回
        alertViewModel.failedActivateVerify.skip(1).subscribe(onNext: { [weak self] errorString in
            self?.activateCardCodeView.noticeString = errorString
        }).disposed(by: rx.disposeBag)
    }
    
    /// 激活阅读卡-绑定设置密码弹框
    func activateCardLayoutBind(activateCardView: ActivateCardContentView) {
        addSubview(activateCardView)
        activateCardView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
        }
        activateCardView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        activateCardView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.password = self.activateCardView.password
            self.valueCardActivateAndBind()
        }
    }
}
