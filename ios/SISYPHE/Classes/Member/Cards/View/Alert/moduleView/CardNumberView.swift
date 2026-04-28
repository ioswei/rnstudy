//
//  CardNumberView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CardNumberView: UIView {
    let titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "卡号", fontColor: .black)
    }
    
    let cardNumberLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "1234 5678 9887", fontColor: .x046626)
    }
    
    lazy var noticeView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FBF5EF")
        view.borderWidth = 0.5
        view.borderColor = .adapterColor("#D7A462")
        view.cornerRadius = 4
    }
    
    lazy var iconView = UIImageView().then { imageView in
        imageView.image = R.image.number_notice_icon()
    }
    
    lazy var errorLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .adapterColor("#D98D23"))
        label.numberOfLines = 0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xFAFAFA
        layoutUI()
    }
    
    /// 卡号
    var cardNumberString = "" {
        didSet {
            cardNumberLabel.text = cardNumberString
        }
    }
    
    /// 提示消息
    var noticeString = "" {
        didSet {
            self.errorLabel.text = noticeString
            if noticeString.count == 0 {
                noticeView.isHidden = true
                noticeView.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(cardNumberLabel.snp.bottom).offset(10)
                    make.right.equalTo(-16)
                    make.bottom.equalToSuperview()
                    make.height.equalTo(4)
                }
            } else {
                noticeView.isHidden = false
                noticeView.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.top.equalTo(cardNumberLabel.snp.bottom).offset(10)
                    make.right.equalTo(-16)
                    make.bottom.equalToSuperview().offset(-15)
                }
            }
        }
    }
    
    func layoutUI() {
        addSubviews([titleLabel, cardNumberLabel, noticeView])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(14)
        }
        
        cardNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(12)
            make.top.equalTo(14)
            make.centerY.equalTo(titleLabel)
        }
        
        noticeView.isHidden = true
        noticeView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(cardNumberLabel.snp.bottom).offset(14)
            make.right.equalTo(-16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0)
        }
        
        noticeView.addSubviews([iconView, errorLabel])
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(6)
            make.top.equalToSuperview().offset(4)
            make.width.height.equalTo(16)
        }
        
        errorLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(28)
            make.right.equalToSuperview().offset(-8)
            make.top.equalToSuperview().offset(4)
            make.bottom.equalToSuperview().offset(-4)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
