//
//  ChangeLimiteModuleView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChangeLimiteModuleView: AlertBaseContentModule {
    
    @objc func switchClick(sender: UIButton) {
        sender.isSelected = !sender.isSelected
        self.limitField.isHidden = !sender.isSelected
        self.moneyPerLabel.isHidden = !sender.isSelected
        checkEnableButton()
    }
    
    lazy var limitTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "设置每日消费限额", fontColor: .black)
    }
    lazy var limitNoticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "* 限额修改后，限额即时生效，亲情卡用户将收到限额修改的消息通知。", fontColor: .x999999)
        label.numberOfLines = 0
    }
    lazy var switchButton = NoHighlightButton().then { button in
        button.setImage(UIImage.init(named: "card_switch_off"), for: .normal)
        button.setImage(UIImage.init(named: "card_switch_on"), for: .selected)
        button.addTarget(self, action: #selector(switchClick), for: .touchUpInside)
        button.isSelected = true
    }
    
    lazy var moneyPerLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12), title: "￥", fontColor: .black)
    }
    lazy var limitField = QTextField().then { (textField) in
        textField.font = .xRegular(16)
        textField.keyboardType = .numberPad
        textField.returnKeyType = .next
        let placeholder = "请输入1~5000的整数"
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.keyboardType = .phonePad
        textField.textInsets = UIEdgeInsets(top: 0, left: 15, bottom: 0, right: 30)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .never
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.btnTextFieldClear(), for: .normal)
        textField.delegate = self
        textField.addTarget(self, action: #selector(textFieldDidChange), for: .editingChanged)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        self.setupUIConfig(title: "修改每日消费限额", rightButtonType: .theme, hasBack: false, rightBUttonTitle: "确定")
        addSubviews([limitTitleLabel,limitNoticeLabel,switchButton,moneyPerLabel,limitField])
        
        limitTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(65)
            make.height.equalTo(24)
        }
        
        switchButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-12)
            make.centerY.equalTo(limitTitleLabel)
            make.height.width.equalTo(32)
        }
        
        
        moneyPerLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(12)
            maker.top.equalTo(limitTitleLabel.snp.bottom).offset(20)
            maker.height.width.equalTo(12)
        }
        
        limitField.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(moneyPerLabel).offset(7.5)
            maker.left.equalTo(self.moneyPerLabel)
            maker.height.equalTo(30)
            maker.trailing.equalToSuperview().offset(-12)
        }
        moneyPerLabel.isHidden = false
        limitField.isHidden = false
        limitNoticeLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-53)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    @objc func textFieldDidChange() {
        if let text = limitField.text {
            // 移除千分符号
            let cleanText = text.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
            // 格式化文本并设置回textField
            if let formattedNumber = formatNumber(cleanText) {
                limitField.text = formattedNumber
            }
        }
        checkEnableButton()
    }
    
    @objc func phoneTextFieldDidChange() {
        checkEnableButton()
    }
    
    @objc func comfirmClick() {
        var dailyLimitAmount: String? = nil
        if self.switchButton.isSelected {
            if let text = limitField.text {
                let cleanText = text.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
                dailyLimitAmount = cleanText
            }
        }
    }
    
    func fetchLimitMoney() -> String {
        if self.switchButton.isSelected {
            if let text = limitField.text {
                let cleanText = text.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
                return cleanText
            }
            return ""
        }else {
            return ""
        }
    }
    
    /// 检测确认按钮是否可以点击
    func checkEnableButton() {
        if switchButton.isSelected {
            if !(limitField.text?.isEmpty ?? true) {
                rightButton.isEnabled = true
            } else {
                rightButton.isEnabled = false
            }
        }else{
            rightButton.isEnabled = true
        }
    }
    
    // 格式化数字
    func formatNumber(_ number: String) -> String? {
        guard let doubleValue = Double(number) else {
            return nil
        }
        let numberFormatter = NumberFormatter()
        numberFormatter.numberStyle = .decimal
        numberFormatter.maximumFractionDigits = 0 // 设置小数部分最多0位，以避免显示小数点
        return numberFormatter.string(from: NSNumber(value: doubleValue))
    }
    
}

extension ChangeLimiteModuleView: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        guard let currentText = textField.text else {
            return true
        }
        
        let newText = (currentText as NSString).replacingCharacters(in: range, with: string)
        // 移除千分符号
        let cleanText = newText.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
        return cleanText.count <= 4
    }
    
    func textFieldDidEndEditing(_ textField: UITextField) {
        if let text = limitField.text {
            // 移除千分符号
            let cleanText = text.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
            let money = cleanText.int ?? 0
            if money < 1 {
                QToast(message: "每日消费限额不能低于 1 元")
            } else if money > 5000 {
                QToast(message: "每日消费限额不能超过 5000 元")
            }
        }
    }
}

