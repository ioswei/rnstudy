//
//  SendCardInfoModuleView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class SendCardInfoModuleView: UIView {
    var reGiftFamilyAction: ((CardListModel,CardGiftRecordModel) -> Void)?
    /// 赠卡下一步
    var preGiftVertificationSuccess: Function?
    
    @objc func switchClick(sender: UIButton) {
        sender.isSelected = !sender.isSelected
        setupLimitAction(sender: sender)
    }
    
    var viewModel: CardGiftViewModel = CardGiftViewModel()
    
    lazy var contentView = UIScrollView().then { view in
        view.showsVerticalScrollIndicator = false
        view.contentSize = CGSize(width: QWidthScreen, height: 560)
    }

    lazy var cardCell = FamilyCardListCell.init(frame:CGRect(x: 32, y: 16, width: QWidthScreen-64, height: (QWidthScreen-64.0)*(197.0/311.0)))
    
    lazy var infoLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "该卡还能赠送 1 张亲情卡", fontColor: .x999999)
    }
    
    lazy var giftRecordButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(11), title: "赠送记录", fontColor: .x999999)
        button.setImage(UIImage.init(named: "card_gift_arrow"), for: .normal)
        button.addTarget(self, action: #selector(giftRecordClick), for: .touchUpInside)
    }
    
    var cardListModel: CardListModel = CardListModel() {
        didSet {
            cardCell.cardListModel = cardListModel
            infoLabel.attributedText = "该卡还能赠送 \(cardListModel.availableFamilyQuantity) 张亲情卡".masString(masString: "\(cardListModel.availableFamilyQuantity)", color: .x046626, font: .xSemibold(11))
        }
    }
    /// 从开卡记录过来填充信息
    var cardGiftRecordModel: CardGiftRecordModel = CardGiftRecordModel() {
        didSet {
            mobileField.text = cardGiftRecordModel.phone
            if cardGiftRecordModel.dailyLimitAmount > 0 {
                switchButton.isSelected = true
                if let formattedNumber = formatNumber("\(cardGiftRecordModel.dailyLimitAmount)") {
                    limitField.text = formattedNumber
                }
            } else {
                switchButton.isSelected = false
            }
            setupLimitAction(sender: switchButton)
            areaCodeView.areaCode = SiSYPHEAuth.PhoneAreaCode.init(rawValue: cardGiftRecordModel.phoneAreaCode) ?? .mainland
        }
    }
    
    func setupLimitAction(sender: UIButton) {
        if sender.isSelected == true  {
            limitViewZone.snp.updateConstraints { make in
                make.height.equalTo(90)
            }
            self.moneyPerLabel.isHidden = false
            self.limitField.isHidden = false
        } else {
            limitViewZone.snp.updateConstraints { make in
                make.height.equalTo(50)
            }
            self.moneyPerLabel.isHidden = true
            self.limitField.isHidden = true
        }
        checkEnableButton()
    }
    
    /// 错误view
    lazy var errorView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FBF5EF")
        view.cornerRadius = 4
        view.borderColor = .adapterColor("#D7A462")
        view.borderWidth = 1
        
        view.addSubview(errorLabel)
        errorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(8)
            make.bottom.equalTo(-8)
        }
        
        let iconView = UIImageView().then { imageView in
            imageView.image = R.image.notice_card_icon()
        }
        view.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.top.equalToSuperview().offset(9)
            make.width.height.equalTo(14)
        }
    }

    let errorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "", fontColor: .adapterColor("#D98D23"))
        label.numberOfLines = 0
        // 图片
        let attachment = NSTextAttachment()
        attachment.image = UIImage()
        attachment.bounds = CGRect(x: 0, y: -3, width: 16, height: 10)
        // 图文string
        let imageString = NSAttributedString(attachment: attachment)
        let attributeString = NSMutableAttributedString()
        attributeString.append(imageString)
        attributeString.append(NSMutableAttributedString(string: "温馨提示：赠卡成功后，对方的亲情卡将与你的这张卡余额共享，对方使用卡消费时将扣除这张卡的余额。"))
        label.attributedText = attributeString
    }
    
    lazy var phoneTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(18), title: "请输入TA的手机号", fontColor: .black)
    }
    lazy var inputZone = UIView()
    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland

        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            guard let self = self else { return }
//            if self.viewModel.areaCode != code {
//                self.viewModel.areaCode = code
//                self.viewModel.mobileInput.accept("")
//            }
        }).disposed(by: self.rx.disposeBag)
    }
    lazy var mobileField = QTextField().then { (textField) in
        textField.font = .xRegular(16)
        textField.keyboardType = .numberPad
        textField.returnKeyType = .next
        let placeholder = R.string.localizable.loginMobileFieldPlaceholder()
        textField.attributedPlaceholder = NSAttributedString(string: placeholder,
                                                             attributes: [.font: UIFont.xRegular(14),
                                                                          .foregroundColor: UIColor.xCACACA])
        textField.keyboardType = .phonePad
        textField.textInsets = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 30)
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.bottomBorderHeight = 1
        textField.rightViewMode = .whileEditing
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.btnTextFieldClear(), for: .normal)
        textField.addTarget(self, action: #selector(phoneTextFieldDidChange), for: .editingChanged)
    }
    
    lazy var limitViewZone = UIView()
    lazy var limitTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "设置每日消费限额", fontColor: .black)
    }
    lazy var limitNoticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "* 赠送成功后，你可以随时在「我的卡包」修改亲情卡限额", fontColor: .x999999)
    }
    lazy var switchButton = NoHighlightButton().then { button in
        button.setImage(UIImage.init(named: "card_switch_off"), for: .normal)
        button.setImage(UIImage.init(named: "card_switch_on"), for: .selected)
        button.addTarget(self, action: #selector(switchClick), for: .touchUpInside)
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
    
    lazy var confirmButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xSemibold(16)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("同意协议并赠卡", for: .normal)
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.adapterColor("#C1C1C1"), for: .disabled)
        button.isEnabled = false
        button.addTarget(self, action: #selector(comfirmClick), for: .touchUpInside)
    }

    lazy var agreeView = UIView().then { (view) in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.centerY.equalToSuperview()
            maker.width.height.equalTo(20)
        }

        let label = UILabel()
        label.font = .xLight(12)
        label.textColor = .black
        label.text = "勾选表示已阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right)
        }

        let protocolButton = UIButton()
        protocolButton.titleLabel?.font = .xLight(12)
        protocolButton.setTitle("《西西弗亲情卡服务协议》", for: .normal)
        protocolButton.setTitleColor(.adapterColor("#DFA450"), for: .normal)
        protocolButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            let webVC = QWebVC()
            webVC.urlString = QWebUrl.familyUserProtocol
            webVC.naviTitle = "西西弗亲情卡服务协议"
            QLink.link(webVC)
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(protocolButton)
        protocolButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(label.snp.right)
            maker.right.equalToSuperview()
            maker.firstBaseline.equalTo(label)
        }
    }
    
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.card_chose_unselected(), for: .normal)
        button.setImage(R.image.card_chose_selected(), for: .selected)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubview(contentView)
        addSubview(agreeView)
        addSubview(confirmButton)
        agreeView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.centerX.equalToSuperview()
            make.height.equalTo(20)
        }
        
        confirmButton.snp.makeConstraints { make in
            make.bottom.equalTo(agreeView.snp.top).offset(-8)
            make.centerX.equalToSuperview()
            make.height.equalTo(48)
            make.width.equalTo(QWidthScreen-64)
        }
        
        contentView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(confirmButton.snp.top).offset(-10)
        }
        contentView.addSubview(cardCell)
        
        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.top.equalTo(cardCell.snp.bottom).offset(8)
        }
        
        contentView.addSubview(giftRecordButton)
        giftRecordButton.snp.makeConstraints { make in
            make.right.equalTo(self.snp.right).offset(-30)
            make.centerY.equalTo(infoLabel)
            make.height.equalTo(26)
        }
        giftRecordButton.si.imagePosition(at: .right, space: 0)
        
        contentView.addSubview(errorView)
        errorView.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.width.equalTo(QWidthScreen-64)
            make.top.equalTo(infoLabel.snp.bottom).offset(12)
        }
        
        contentView.addSubview(self.inputZone)
        inputZone.addSubview(self.areaCodeView)
        inputZone.addSubview(self.mobileField)
        contentView.addSubview(self.phoneTitleLabel)
        phoneTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.top.equalTo(errorView.snp.bottom).offset(20)
        }
        
        self.inputZone.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(phoneTitleLabel.snp.bottom).offset(10)
            make.width.equalTo(QWidthScreen)
        }

        self.areaCodeView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(32)
            maker.top.bottom.equalToSuperview()
            maker.height.equalTo(30)
            maker.width.equalTo(self.areaCodeView.displayWidth())
        }

        self.mobileField.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(self.areaCodeView)
            maker.left.equalTo(self.areaCodeView.snp.right)
            maker.trailing.equalToSuperview().offset(-32)
        }

        contentView.addSubview(limitViewZone)
        limitViewZone.snp.makeConstraints { make in
            make.top.equalTo(inputZone.snp.bottom).offset(27)
            make.left.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(50)
        }
        
        limitViewZone.addSubview(switchButton)
        limitViewZone.addSubview(limitTitleLabel)
        limitViewZone.addSubview(limitNoticeLabel)
        limitViewZone.addSubview(limitField)
        limitViewZone.addSubview(moneyPerLabel)
        switchButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-32)
            make.top.equalToSuperview()
            make.height.width.equalTo(32)
        }
        
        limitTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.centerY.equalTo(switchButton)
            
        }
        
        moneyPerLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(32)
            maker.top.equalTo(limitTitleLabel.snp.bottom).offset(20)
            maker.height.width.equalTo(12)
        }
        
        limitField.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(moneyPerLabel).offset(7.5)
            maker.left.equalTo(self.moneyPerLabel)
            maker.height.equalTo(30)
            maker.trailing.equalToSuperview().offset(-32)
        }
        moneyPerLabel.isHidden = true
        limitField.isHidden = true
        limitNoticeLabel.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.bottom.equalToSuperview()
        }
        
        bind()
    }
    
    func bind () {
        self.mobileField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.mobileField.clear()
//            self.viewModel.mobileInput.accept("")
        }).disposed(by: self.rx.disposeBag)

        self.checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.checkbox.isSelected = !self.checkbox.isSelected
            checkEnableButton()
//            self.viewModel.agreement.accept(self.checkbox.isSelected)
        }).disposed(by: self.rx.disposeBag)
//        (self.mobileField.rx.textInput <-> self.viewModel.mobileInput).disposed(by: self.rx.disposeBag)
//        self.viewModel.mobileInput.map({ $0.count > 0 }).bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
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
        self.endEditing(true)
        var dailyLimitAmount: String? = nil
        if self.switchButton.isSelected {
            if let text = limitField.text {
                let cleanText = text.components(separatedBy: CharacterSet(charactersIn: "0123456789").inverted).joined()
                dailyLimitAmount = cleanText
            }
        }
        let phone = self.mobileField.text?.withoutSpacesAndNewLines
        if let phone = phone {
            SiSYPHEAuth.checkPhone(phone: phone,
                                   phoneAreaCode: self.areaCodeView.areaCode,
                                   completion: { (success, message) in
                if success {
                    self.viewModel.preGiftCardVerification(certificateCode: self.cardListModel.certificateCode, dailyLimitAmount: dailyLimitAmount, phone: phone, phoneAreaCode: self.areaCodeView.areaCode.rawValue) {[weak self]  in
                        self?.preGiftVertificationSuccess?()
                    }
                } else {
                    QToast(message: message)
                }
            })
        } else {
            QToast(message: "电话号码有误，请检查！")
        }
    }
    
    @objc func giftRecordClick() {
        let recordVc = CardGiftRecordVC()
        let model = cardListModel
        recordVc.certificateCode = model.certificateCode
        recordVc.reGiftBlock = {[weak self] item in
            guard let self = self else { return }
            self.reGiftFamilyAction?(model,item)
        }
        QLink.link(recordVc)
    }
    
    /// 检测确认按钮是否可以点击
    func checkEnableButton() {
        if self.checkbox.isSelected && !(mobileField.text?.isEmpty ?? true) {
            if switchButton.isSelected {
                if !(limitField.text?.isEmpty ?? true) {
                    confirmButton.isEnabled = true
                } else {
                    confirmButton.isEnabled = false
                }
            }else{
                confirmButton.isEnabled = true
            }
        } else {
            confirmButton.isEnabled = false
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
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension SendCardInfoModuleView: UITextFieldDelegate {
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
