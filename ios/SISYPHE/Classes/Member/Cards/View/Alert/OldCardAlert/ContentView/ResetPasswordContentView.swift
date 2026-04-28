//
//  ResetPasswordContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ResetPasswordContentView: AlertBaseContentModule {
    var password = ""
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = "您的密码强度较弱，为了您的财物安全，请重新设置密码。密码只能是6到24位的 数字，且数字不能连续6位相同或者连续。"
    }
    
    /// 设置密码模块
    lazy var passwordModuleView = ReCardSetPasswordModule().then { view in
        view.clearInfo()
    }
    
    func layoutView() {
        addSubviews([cardNumberView, passwordModuleView])
        
        cardNumberView.snp.makeConstraints { make in
            make.top.equalTo(56)
            make.left.right.equalToSuperview()
        }
        
        passwordModuleView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(cardNumberView.snp.bottom).offset(20)
            make.bottom.equalToSuperview().offset(-46)
        }
    }
    
    func bind() {
        self.passwordModuleView.rightEnableBlock = { [weak self] flag in
            self?.rightButton.isEnabled = flag
        }
    }
    
    override func rightClick() {
        if let password = passwordModuleView.getPasswordInput() {
            self.password = password
            super.rightClick()
        } else {
            password = ""
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.setupUIConfig(title: "重新设置密码", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确认")
        layoutView()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
