//
//  CardUnbindContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


class CardUnbindContentView: UIView {
    lazy var topImageView = UIImageView().then { imageView in
        imageView.image = R.image.top_alert_top_title_bg()
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "温馨提示", fontColor: .x333333)
    }
    
    lazy var contentLabel = UILabel().then { label in
        let style = NSMutableParagraphStyle()
        style.lineSpacing = 2
        let briefString = NSMutableAttributedString(string: "如解绑，卡片实名信息将被删除，该卡中包含的亲情卡也将作废。根据相关法律规定，余额超过1000元的储值卡必须进行实名认证，因此您前往门店充值时卡余额将无法超过1000元，如充值较大金额，届时需要绑定一个新账号作为实名认证方式。", attributes: [
            NSAttributedString.Key.font             : UIFont.xLight(14),
            NSAttributedString.Key.foregroundColor  : UIColor.x333333,
            NSAttributedString.Key.paragraphStyle   : style,
            NSAttributedString.Key.kern             : 0.4
        ])
        label.attributedText = briefString
        label.numberOfLines = 0
    }
    
    lazy var leftButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
        button.setTitle("取消解绑", for: .normal)
        button.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
    }
    
    lazy var rightButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("继续解绑", for: .normal)
        button.addTarget(self, action: #selector(rightClick), for: .touchUpInside)
    }
    
    var leftBlock: Function?
    var rightBlock: Function?
    
    func layoutUI() {
        addSubviews([topImageView, titleLabel, contentLabel, leftButton, rightButton])
        topImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(50)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(topImageView)
            make.top.equalToSuperview().offset(18)
        }
        
        contentLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-12)
            make.top.equalToSuperview().offset(65)
        }
        
        leftButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(-16)
            make.height.equalTo(44)
        }
        rightButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.size.equalTo(self.leftButton)
            make.left.equalTo(self.leftButton.snp.right).offset(17)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        cornerRadius = 12
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func leftClick() {
        if leftBlock != nil {
            leftBlock!()
        }
    }
    
    @objc func rightClick() {
        if rightBlock != nil {
            rightBlock!()
        }
    }
}
