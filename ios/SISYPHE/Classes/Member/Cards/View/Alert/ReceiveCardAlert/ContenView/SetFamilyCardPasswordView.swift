//
//  SetFamilyCardPasswordView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class SetFamilyCardPasswordView: AlertBaseContentModule {
    lazy var viewModel = CardPasswordViewModel()
    var badPasswordModel = CardBindResultModel() // 弱密码模型
    
    /// 设置密码模块
    lazy var passwordModuleView = ReCardSetPasswordModule().then { view in
        view.rightEnableBlock = {[weak self] flag in
            self?.rightButton.isEnabled = flag
        }
        view.isFamilySetPassword = true
    }
    
    lazy var tipsView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FBF5EF")
        view.borderColor = .adapterColor("#D7A462")
        view.borderWidth = 0.5
        view.cornerRadius = 2
        
        let tipLabel = UILabel()
        tipLabel.qk.setProperty(font: .xRegular(10), title: "使用亲情卡消费时，需输入此支付密码，请妥善保管", fontColor: .adapterColor("#D98D23"))
        view.addSubview(tipLabel)
        tipLabel.snp.makeConstraints { make in
            make.left.equalTo(6)
            make.centerY.equalToSuperview()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        self.setupUIConfig(title: "设置亲情卡支付密码", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确认")
        
        addSubviews([tipsView,passwordModuleView])
        tipsView.snp.makeConstraints { make in
            make.top.equalTo(46)
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.height.equalTo(24)
        }
        
        passwordModuleView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(tipsView.snp.bottom).offset(13)
        }
    }
    
    func fetchPassword() -> String {
        return self.passwordModuleView.passWordField.getInputTextString()
    }
}
