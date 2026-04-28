//
//  AddNewCardContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class AddNewCardContentView: AlertBaseContentModule {
    /// 错误提示
    var noticeString = "" {
        didSet {
            if noticeString.count == 0 {
                errorView.isHidden = true
            }else{
                errorView.isHidden = false
            }
            errorLabel.text = noticeString
        }
    }
    
    lazy var noticeTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "请输入您此次绑定的卡号：", fontColor: .black)
    }
    
    /// 输入框
    lazy var inputTextField = CardInputTextField().then { textField in
        textField.textField.placeholder = "请输入2-18位卡号"
        textField.text = ""
        textField.textField.keyboardType = .phonePad
        textField.textField.addTarget(self, action: #selector(endInputAction), for: .editingDidEnd)
        textField.textField.addTarget(self, action: #selector(textBeginAction), for: .editingDidBegin)
    }
    
    /// 错误view
    lazy var errorView = UIView().then { view in
        self.addSubview(view)
        let iconView = UIImageView().then { imageView in
            imageView.image = R.image.error_notice_icon()
        }
        view.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(15.5)
            make.top.equalToSuperview().offset(5)
            make.width.height.equalTo(11)
        }
        
        view.addSubview(errorLabel)
        errorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(30)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(iconView).offset(-1.3)
            make.bottom.equalToSuperview()
        }
        view.isHidden = true
    }
    
    let errorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "该卡号不存在，请确认卡号信息", fontColor: .adapterColor("#E91231"))
        label.numberOfLines = 0
    }
    
    func resetInfo() {
        inputTextField.text = ""
        noticeString = ""
        rightButton.isEnabled = false
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUIConfig(title: "卡号绑定")
        layoutView()
    }
    
    func layoutView() {
        addSubviews([titleLabel, noticeTitleLabel, inputTextField, errorView])
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.centerX.equalToSuperview()
        }
        
        noticeTitleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(60)
            make.left.equalToSuperview().offset(16)
        }
        
        inputTextField.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(95)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(40)
        }
        
        errorView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(inputTextField.snp.bottom).offset(4)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

/// textField Action
extension AddNewCardContentView {
    /// 文本开始输入
    @objc func textBeginAction(textFiled: UITextField) {
        errorView.isHidden = true
    }
    
    /// 文本停止输入
    @objc func endInputAction(textFiled: UITextField) {
        rightButton.isEnabled = textFiled.text?.count ?? 0 > 0
    }
}
