//
//  SMSCodeModule.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class SMSCodeModule: UIView {
    /// 验证码发送类型
    var sendSMSType: SendSMSType = .MODIFY_PASSWORD {
        didSet{
            viewModel.startTimer(type: sendSMSType)
        }
    }
    
    var viewModel = CardSendSmsViewModel()
    
    let tipsTitleLabel = CardsAlterTipsView().then { view in
        view.titleLabel.text = "请验证你的身份"
    }
    
    let contentLabel = CardsAlterContentTitleView().then { view in
        view.titleLabel.text = "手机号"
        view.contentLabel.text = "\(SiSYPHEAuth.areaCode.displayText) \(SiSYPHEAuth.encryptedMobile)"
    }
    
    let codeTitleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.text = "输入验证码："
        label.textColor = .x333333
    }
    
    let contentScrollView = UIScrollView().then { view in
        view.showsVerticalScrollIndicator = false
    }
    
    /// 输入框
    lazy var codeField = CardInputTextField().then { textField in
        textField.textField.placeholder = R.string.localizable.commonCodeFieldPlaceholder()
        textField.textField.keyboardType = .numberPad
        //        textField.textField.addTarget(self, action: #selector(endInputAction), for: .editingDidEnd)
        if #available(iOS 12.0, *) {
            textField.textField.textContentType = .oneTimeCode
        }
    }
    
    var borderSharpLayer = CAShapeLayer().then { layer in
        let frame = CGRect(x: 0, y: 0, width: 83, height: 40)
        let path = UIBezierPath(
            roundedRect: frame,
            byRoundingCorners: [.topRight, .bottomRight],
            cornerRadii: CGSize(width: 4, height: 4))
        
        layer.frame = frame
        layer.path = path.cgPath
        layer.lineWidth = 0.5
        layer.fillColor = UIColor.clear.cgColor
        layer.strokeColor = UIColor.x046626.cgColor
    }
    
    lazy var sendCodeButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitleColor(.xC1C1C1, for: .disabled)
        button.setTitle(R.string.localizable.commonCodeButtonTitle(), for: .normal)
        button.backgroundColor = .white
        button.layer.addSublayer(borderSharpLayer)
        button.addTarget(self, action: #selector(sendSmsClick), for: .touchUpInside)
    }
    
    /// 是否可以交互样式
    /// - Parameter enable: true 可以交互       false 不可交互
    func enableTextField(enable: Bool) {
        codeField.enableTextField(enable: enable)
        sendCodeButton.isHidden = !enable
    }
    
    func bind() {
        viewModel.countDownTitle.skip(1).subscribe(onNext: { [weak self] countString in
            guard let self = self else { return }
            let count = countString.int
            if count == 0 {
                self.sendCodeButton.isEnabled = true
                self.sendCodeButton.setTitle(R.string.localizable.commonCodeButtonTitle(), for: .normal)
                self.borderSharpLayer.strokeColor = UIColor.x046626.cgColor
            } else {
                self.sendCodeButton.setTitle("\(countString)s后重发", for: .disabled)
                self.sendCodeButton.isEnabled = false
                self.borderSharpLayer.strokeColor = UIColor.xC1C1C1.cgColor
            }
        }).disposed(by: rx.disposeBag)
    }
    
    func viewLayout() {
        addSubviews([tipsTitleLabel, contentLabel, codeTitleLabel, codeField, sendCodeButton])
        tipsTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(15)
            make.top.right.equalToSuperview()
        }
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(12)
            make.right.equalToSuperview()
            make.top.equalTo(self.tipsTitleLabel.snp.bottom).offset(16)
        }
        codeTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(12)
            make.top.equalTo(self.contentLabel.snp.bottom).offset(23)
        }
        
        codeField.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerX.equalToSuperview()
            make.top.equalTo(self.codeTitleLabel.snp.bottom).offset(14)
            make.width.equalTo(QWidthScreen - 52.fit - 16 * 2)
            make.height.equalTo(40)
            make.bottom.equalToSuperview()
        }
        
        //        codeBackgroundView.addSubview(self.sendCodeButton)
        sendCodeButton.snp.makeConstraints { make in
            make.top.right.bottom.equalTo(self.codeField)
            make.width.equalTo(83)
        }
        //        self.sendCodeButton.snp.makeConstraints { make in
        //            make.edges.equalTo(codeBackgroundView)
        //        }
    }
    
    @objc func sendSmsClick() {
        if self.sendSMSType == .CHECK_NUMBER { // 查看完整卡号验证码
            viewModel.getFullCardNumberSendSMS()
        }else{
            viewModel.valueCardSendSMS(businessType: sendSMSType)
        }
    }
    
    /// 验证验证码
    func verifySmsCode(resultBlock: (() -> Void)? = nil) {
        if let smsCode = codeField.text {
            viewModel.valueCardVerifyVerificationCode(verificationCode: smsCode, businessType: self.sendSMSType.rawValue, resultBlock: resultBlock)
        }else{
            QToast(message: "验证码错误")
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
