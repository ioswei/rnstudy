//
//  PasswordVertifyModuleVIew.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class PasswordVertifyModuleVIew: UIView {
    lazy var viewModel = CardPasswordViewModel()
    var badPasswordModel = CardBindResultModel() // 弱密码模型
    
    var cardViewModel: CardGiftViewModel = CardGiftViewModel()
    
    var comfirmPasswordBlock: ((CardGiftModel) -> Void)?
    
    var oneErrorString = "" {
        didSet {
            if oneErrorString.count == 0 {
                oneErrorView.isHidden = true
            }else{
                oneErrorView.isHidden = false
            }
            oneErrorLabel.text = oneErrorString
        }
    }
    
    let oneErrorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "", fontColor: .adapterColor("#E91231"))
        label.numberOfLines = 0
    }
    
    func setPassworErrorString(errorString: String) {
        oneErrorString = errorString
    }
    
    /// 错误view
    lazy var oneErrorView = UIView().then { view in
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

        view.addSubview(oneErrorLabel)
        oneErrorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(30)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(iconView).offset(-1.3)
            make.bottom.equalToSuperview()
        }
        view.isHidden = true
    }

    lazy var cardCell = FamilyCardListCell.init(frame:CGRect(x: 32, y: 16, width: QWidthScreen-64, height: (QWidthScreen-64.0)*(197.0/311.0)))
    var cardListModel: CardListModel = CardListModel() {
        didSet {
            cardCell.cardListModel = cardListModel
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(18), title: "请输入这张卡的密码", fontColor: .black)
    }
    
    lazy var contentView = UIScrollView().then { view in
        view.showsVerticalScrollIndicator = false
        view.contentSize = CGSize(width: QWidthScreen, height: 419)
    }
    
    lazy var passwordField = CardInputPasswordTextField().then { textField in
        textField.textField.placeholder = "请输入6-24位数字"
        textField.textField.keyboardType = .phonePad
        textField.textField.isSecureTextEntry = true
        textField.textField.addTarget(self, action: #selector(passwordEndAction), for: .editingDidEnd)
        textField.textField.addTarget(self, action: #selector(passwordBeginAction), for: .editingDidBegin)
        textField.textField.addTarget(self, action: #selector(changeTextAction), for: .editingChanged)
    }
    
    lazy var confirmButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xSemibold(16)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确认", for: .normal)
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.adapterColor("#C1C1C1"), for: .disabled)
        button.isEnabled = false
        button.addTarget(self, action: #selector(comfirmClick), for: .touchUpInside)
    }
    
    @objc func comfirmClick() {
        self.oneErrorString = ""
        self.endEditing(true)
        if let text = self.passwordField.textField.text {
            self.cardViewModel.cardGifting(password: text){[weak self] (item,errrorString) in
                if errrorString.isEmpty {
                    self?.comfirmPasswordBlock?(item)
                } else {
                    self?.oneErrorString = errrorString
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        contentView.addSubview(cardCell)
        contentView.addSubview(titleLabel)
        contentView.addSubview(passwordField)
        contentView.addSubview(oneErrorView)
        contentView.addSubview(confirmButton)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(cardCell)
            make.top.equalTo(cardCell.snp.bottom).offset(16)
        }
        
        passwordField.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.width.equalTo(QWidthScreen-62)
            make.height.equalTo(40)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
        }
        
        oneErrorView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.left.equalTo(16)
            make.width.equalTo(QWidthScreen-32)
            make.top.equalTo(passwordField.snp.bottom).offset(4)
        }
        
        confirmButton.snp.makeConstraints { make in
            make.top.equalTo(passwordField.snp.bottom).offset(60)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 210, height: 48))
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func passwordBeginAction(textFiled: UITextField) {
        oneErrorString = ""
    }
    
    /// 第一个密码框结束输入事件
    @objc func passwordEndAction(textFiled: UITextField) {
        let password = passwordField.text ?? ""
        let count = password.count
        if count < 6 || count > 24 {
            self.setPassworErrorString(errorString: "密码仅支持6-24位数字")
            self.confirmButton.isEnabled = false
        } else {
            self.confirmButton.isEnabled = true
        }
    }
    
    @objc func changeTextAction(textFiled: UITextField) {
        let text = textFiled.text ?? ""
        if text.count > 24 {
            let index0 = text.index(text.startIndex, offsetBy: 0)
            let index23 = text.index(text.startIndex, offsetBy: 23)
            textFiled.text = String(text[index0 ... index23])
        }
        
        let password = passwordField.text ?? ""
        let count = password.count
        if count < 6 || count > 24 {
            self.confirmButton.isEnabled = false
        } else {
            self.confirmButton.isEnabled = true
        }
    }
}
