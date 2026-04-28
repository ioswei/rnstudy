//
//  SetPasswordContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SetPasswordContentView: AlertBaseContentModule {
    var password = ""
    
    /// 头部内容View
    let topContentView = UIView()
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = "系统发现该卡尚未设置密码，请先设置密码。"
    }
    
    /// 设置密码模块
    lazy var passwordModuleView = ReCardSetPasswordModule().then { view in
        view.clearInfo()
    }
    
    /// 验证码类型
    var smsCodeLayoutType: SendSmsTopType = .normal {
        didSet{
            if smsCodeLayoutType == .normal {
                topContentView.removeSubviews()
            }else if smsCodeLayoutType == .cardNumber {
                topContentView.addSubview(cardNumberView)
                cardNumberView.snp.makeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.right.equalToSuperview()
                    make.bottom.equalTo(topContentView).offset(-12)
                }
            }
        }
    }
    
    func layoutView() {
        addSubviews([topContentView, passwordModuleView])
        
        topContentView.snp.makeConstraints { make in
            make.top.equalTo(56)
            make.left.right.equalToSuperview()
        }
        
        passwordModuleView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topContentView.snp.bottom).offset(8)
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
        self.setupUIConfig(title: "请设置密码", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确认设置密码")
        layoutView()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
