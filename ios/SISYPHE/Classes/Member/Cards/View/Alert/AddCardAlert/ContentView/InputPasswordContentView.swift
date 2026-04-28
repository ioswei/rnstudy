//
//  InputPasswordContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class InputPasswordContentView: AlertBaseContentModule {
    /// 错误提示
    var noticeString = "" {
        didSet{
            errorLabel.isHidden = false
            errorLabel.text = noticeString
        }
    }
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = ""
    }
    
    let tipsTitleLabel = CardsAlterTipsView().then { view in
        view.titleLabel.text = "输入卡密码："
    }
    
    /// 输入框
    lazy var inputTextField = CardInputPasswordTextField().then { textField in
        textField.textField.placeholder = "请输入6-24位数字"
        textField.textField.keyboardType = .phonePad
        textField.textField.addTarget(self, action: #selector(endInputAction), for: .editingDidEnd)
        textField.textField.addTarget(self, action: #selector(beginInputAction), for: .editingDidBegin)
    }
    
    let errorLabel = UILabel().then { label in
        label.isHidden = true
        label.qk.setProperty(font: .xRegular(10), title: "密码错误，24小时内还能输入3次", fontColor: .adapterColor("#E91231"))
        label.numberOfLines = 0
    }
    
    func resetInfo() {
        inputTextField.text = ""
        noticeString = ""
        rightButton.isEnabled = false
    }
    
    func layoutView() {
        addSubviews([cardNumberView, tipsTitleLabel, inputTextField, errorLabel])
        
        cardNumberView.snp.makeConstraints { make in
            make.top.equalTo(63)
            make.left.right.equalToSuperview()
        }
        
        tipsTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(15)
            make.top.equalTo(cardNumberView.snp.bottom).offset(18)
        }
        
        inputTextField.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(40)
            make.top.equalTo(tipsTitleLabel.snp.bottom).offset(16)
        }
        
        errorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(inputTextField)
            make.top.equalTo(inputTextField.snp.bottom).offset(8)
        }
    }
    
    override func backClick() {
        super.backClick()
        inputTextField.text = ""
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.setupUIConfig(title: "输入密码", rightButtonType: .theme, hasBack: true, rightBUttonTitle: "确认绑定")
        layoutView()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    @objc func beginInputAction(textFiled: UITextField){
        self.errorLabel.isHidden = true
    }
    
    @objc func endInputAction(textFiled: UITextField){
        rightButton.isEnabled = textFiled.text?.count ?? 0 > 0
    }
    
}
