//
//  VerifyAuthCodeContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class VerifySMSCodeContentView: AlertBaseContentModule {
    var smsCode: String? {
        set {
            smsCodeModuleView.codeField.text = newValue
        }
        get {
            return smsCodeModuleView.codeField.text
        }
    }
    
    /// 头部内容View
    let topContentView = UIView()
    
    /// 卡片号码
    lazy var cardNumberView = CardNumberView().then { view in
        view.noticeString = "系统发现该卡尚未设置密码，请先设置密码。"
    }
    
    /// 描述信息
    lazy var describeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "* 如发生实体卡丢失，避免实体卡被他人使用，或想后续补办实体卡，可以使用挂失功能。注意：挂失后该卡无法再进行消费，补办实体卡需要前往线下门店办理。", fontColor: .x7A7A7A)
        label.si.lineHeight(18)
        label.numberOfLines = 0
    }
    
    /// 验证码模块
    lazy var smsCodeModuleView = SMSCodeModule().then { view in
        view.codeField.textField.addTarget(self, action: #selector(endInputAction), for: .editingDidEnd)
    }
    
    /// 验证码类型
    var smsCodeLayoutType: SendSmsTopType = .normal {
        didSet{
            switch smsCodeLayoutType {
            case .normal:
                topContentView.removeSubviews()
            case .cardNumber:
                topContentView.addSubview(cardNumberView)
                cardNumberView.snp.makeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.right.equalToSuperview()
                    make.bottom.equalTo(topContentView).offset(-12)
                }
            case .describe:
                topContentView.addSubview(describeLabel)
                describeLabel.snp.makeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.equalToSuperview().offset(14)
                    make.right.equalToSuperview().offset(-9)
                    make.bottom.equalTo(topContentView).offset(-12)
                }
            }
        }
    }
    
    /// 验证码发送类型
    var sendSMSType:SendSMSType = .MODIFY_PASSWORD {
        didSet {
            smsCodeModuleView.sendSMSType = sendSMSType
        }
    }
    
    func resetInfo() {
        smsCodeModuleView.codeField.text = ""
        rightButton.isEnabled = false
    }
    
    func layoutView() {
        addSubviews([topContentView, smsCodeModuleView])
        
        topContentView.snp.makeConstraints { make in
            make.top.equalTo(56)
            make.left.right.equalToSuperview()
        }
        
        smsCodeModuleView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topContentView.snp.bottom).offset(8)
            make.bottom.equalToSuperview().offset(-80)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.setupUIConfig(title: "请设置密码", rightButtonType: .normal, hasBack: false, rightBUttonTitle: "下一步")
        layoutView()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    @objc func endInputAction(textFiled: UITextField){
        rightButton.isEnabled = textFiled.text?.count ?? 0 > 0
    }
}
