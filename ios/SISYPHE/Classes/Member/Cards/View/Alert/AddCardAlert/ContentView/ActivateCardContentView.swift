//
//  ActivateCardContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ActivateCardContentView: AlertBaseContentModule {
    var password = ""
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = ""
    }
    
    /// 设置密码模块
    lazy var passwordModuleView = ReCardSetPasswordModule().then { _ in
        
    }
    
    func layoutView() {
        addSubviews([cardNumberView, passwordModuleView])
        
        cardNumberView.snp.makeConstraints { make in
            make.top.equalTo(57)
            make.left.right.equalToSuperview()
        }
        
        passwordModuleView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(cardNumberView.snp.bottom).offset(20)
            make.bottom.equalToSuperview().offset(-46)
        }
    }
    
    func bind() {
        passwordModuleView.rightEnableBlock = { [weak self] flag in
            self?.rightButton.isEnabled = flag
        }
    }
    
    override func backClick() {
        super.backClick()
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
        setupUIConfig(title: "激活绑定", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确认绑定并激活")
        layoutView()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
