//
//  ActivateCardCodeContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ActivateCardCodeContentView: AlertBaseContentModule {
    /// 错误提示
    var noticeString = "" {
        didSet {
            if noticeString == "" {
                noticeLabel.textColor = .adapterColor("#999999")
                noticeLabel.text = "* 请见实体卡卡面上的激活码信息"
            }else{
                noticeLabel.textColor = .adapterColor("#E91231")
                noticeLabel.text = noticeString
            }
        }
    }
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = "此卡尚未激活，请先激活。"
    }
    
    let tipsTitleLabel = CardsAlterTipsView().then { view in
        view.titleLabel.text = "输入激活码："
    }
    
    /// 输入框
    lazy var inputTextField = CardInputTextField().then { textField in
        textField.text = ""
        textField.inputType = .numberString
        textField.textField.placeholder = "请输入激活码"
        textField.textField.keyboardType = .asciiCapable
        textField.textField.addTarget(self, action: #selector(endInputAction), for: .editingDidEnd)
        textField.textField.addTarget(self, action: #selector(textBeginAction), for: .editingDidBegin)
    }
    
    /// 提示
    let noticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "* 请见实体卡卡面上的激活码信息", fontColor: .adapterColor("#999999"))
        label.numberOfLines = 0
    }
    
    func resetInfo() {
        inputTextField.text = ""
        noticeString = ""
        rightButton.isEnabled = false
    }
    
    func layoutView() {
        addSubviews([cardNumberView, tipsTitleLabel, inputTextField, noticeLabel])
        
        cardNumberView.snp.makeConstraints { make in
            make.top.equalTo(57)
            make.left.right.equalToSuperview()
        }
        
        tipsTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(15)
            make.top.equalTo(cardNumberView.snp.bottom).offset(20)
        }
        
        inputTextField.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(40)
            make.top.equalTo(tipsTitleLabel.snp.bottom).offset(16)
        }
        
        noticeLabel.snp.makeConstraints { make in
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
        setupUIConfig(title: "激活绑定", rightButtonType: .normal, hasBack: true, rightBUttonTitle: "下一步")
        layoutView()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 文本开始输入
    @objc func textBeginAction(textFiled: UITextField) {
        noticeLabel.textColor = .adapterColor("#999999")
        noticeLabel.text = "* 请见实体卡卡面上的激活码信息"
    }
    
    @objc func endInputAction(textFiled: UITextField) {
        rightButton.isEnabled = textFiled.text?.count ?? 0 > 0
    }
}
