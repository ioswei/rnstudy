//
//  ReceiveCardAlert.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QNotification
import UIKit

class ReceiveCardAlert: AlertBackModule {
    var model:FamilyWaitReceiveModel = FamilyWaitReceiveModel()
    lazy var receiveNoticPop = ReceiveCardNoticeView()
    
    var viewModel: CardGiftViewModel = CardGiftViewModel()
    
    lazy var setPasswordPop = SetFamilyCardPasswordView().then { view in
        view.isHidden = true
        self.addSetPasswordLayoutBind(setPasswordPop: view)
    }
    
    lazy var receiveSuccessView = ReceiveSuccessView().then { view in
        view.isHidden = true
        self.addSuccessLayoutBind(receiveSuccessView: view)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        currentShowView = receiveNoticPop
        addNoticeLayoutBind(receiveNoticPop: receiveNoticPop)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 确认密码
    func confirmPassword(password: String) {
        self.endEditing(true)
        self.viewModel.receiveFamilyCard(inviteId: model.inviteId, password: password) { [weak self] model in
            guard let self = self else { return }
            self.receiveSuccessView.iconUrl = model.frontImgAddr
            self.popToAlertBase(view: self.receiveSuccessView)
            QNotification.post(name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
        }
    }
}

extension ReceiveCardAlert {
    /// 领卡提示
    func addNoticeLayoutBind(receiveNoticPop: ReceiveCardNoticeView) {
        addSubview(receiveNoticPop)
        receiveNoticPop.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-20)
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(350)
        }
        
        receiveNoticPop.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        receiveNoticPop.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.popToAlert(view: self.setPasswordPop)
            self.setPasswordPop.passwordModuleView.toggleResponseText()
        }
    }
    
    /// 设置密码提示
    func addSetPasswordLayoutBind(setPasswordPop: SetFamilyCardPasswordView) {
        addSubview(setPasswordPop)
        setPasswordPop.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-80)
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(314)
        }
        
        setPasswordPop.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        setPasswordPop.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.confirmPassword(password: self.setPasswordPop.fetchPassword())
        }
    }
    
    /// 设置成功弹窗
    func addSuccessLayoutBind(receiveSuccessView: ReceiveSuccessView) {
        addSubview(receiveSuccessView)
        receiveSuccessView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-20)
            make.height.equalTo(247)
            make.width.equalTo(269)
        }
        receiveSuccessView.completeBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
            QNotification.post(name: QNotificationKey.giftCardsSuccessRefresh.name, object: nil)
        }
    }
}
