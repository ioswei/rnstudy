//
//  ReceiveSuccessView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ReceiveSuccessView: UIView {
    var completeBlock: (() -> Void)?
    
    lazy var backView = UIView().then { view in
        view.cornerRadius = 12
        view.backgroundColor = .white
    }
    
    lazy var coverView = UIImageView().then { view in
        view.image = UIImage.init(named: "success_card_half_cornor")
    }
    
    lazy var cardCornorView = UIImageView().then { view in
        view.image = UIImage.init(named: "receive_success_card")
    }
    
    lazy var cardImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 8
    }
    
    lazy var successIcon = UIImageView().then { imageView in
        imageView.image = UIImage.init(named: "check_right_icon")
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(18), title: "领取成功", fontColor: .x333333)
    }
    
    var iconUrl: String = "" {
        didSet {
            cardImageView.si.loadImagePath(path: iconUrl, placeholder: R.image.cards_list_preload())
        }
    }
    
    lazy var checkButton = UIButton().then { (button) in
        button.cornerRadius = 20
        button.titleLabel?.font = .xSemibold(16)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("去查看", for: .normal)
        button.si.backgroundColor(.x046626, for: .normal)
        button.addTarget(self, action: #selector(checkClick), for: .touchUpInside)
    }
    
    @objc func checkClick() {
        self.completeBlock?()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubviews([backView, cardImageView, cardCornorView, coverView, successIcon, titleLabel,checkButton])
        backView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(41)
        }
        
        cardImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 241, height: 153))
        }
        
        cardCornorView.snp.makeConstraints { make in
            make.right.equalTo(cardImageView).offset(6)
            make.top.equalTo(cardImageView).offset(12)
            make.size.equalTo(CGSize(width: 55, height: 29))
        }
        
        coverView.snp.makeConstraints { make in
            make.top.equalTo(51)
            make.left.right.equalToSuperview()
        }
        
        successIcon.snp.makeConstraints { make in
            make.left.equalTo(78)
            make.bottom.equalTo(-100)
            make.width.height.equalTo(16)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(successIcon)
            make.left.equalTo(successIcon.snp.right).offset(8)
        }
        
        checkButton.snp.makeConstraints { make in
            make.bottom.equalTo(-20)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 139, height: 40))
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
