//
//  BindComfirmContentView.swift
//  SISYPHE
//
//  Created by Link on 2022/7/4.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit

class BindConfirmContentView: UIView {
    var topBackgroundImageView = UIImageView.init(image: R.image.top_alert_top_title_bg())
    
    var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "温馨提示", fontColor: .x333333)
    }
    
    var contentLabel = UILabel().then { label in
        label.numberOfLines = 0
        label.qk.setProperty(font: .xLight(14), title: "绑定后无法解绑，也无法再赠送给他\n人，确认立即绑定到当前账户？", fontColor: .x333333)
    }
    
    lazy var cancelButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "取消", fontColor: .x046626)
        button.cornerRadius = 4
        button.borderWidth = 0.5
        button.borderColor = .x046626
        button.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
    }
    
    lazy var confrimButton = UIButton().then { button in
        button.qk.setProperty(font: .xMedium(14), title: "确认绑定", fontColor: .white)
        button.cornerRadius = 4
        button.backgroundColor = .x046626
        button.addTarget(self, action: #selector(rightClick), for: .touchUpInside)
    }
    
    var leftBlock: Function?
    var rightBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.cornerRadius = 8
        layoutView()
        
    }
    
    func layoutView() {
        addSubviews([topBackgroundImageView, titleLabel, contentLabel, cancelButton, confrimButton])
        topBackgroundImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(50)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(18)
            make.centerX.equalToSuperview()
        }
        
        contentLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(73)
            make.centerX.equalToSuperview()
        }
        
        cancelButton.snp.makeConstraints { make in
            make.height.equalTo(44)
            make.left.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(-16)
        }
        
        confrimButton.snp.makeConstraints { make in
            make.height.equalTo(44)
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-16)
            make.left.equalTo(cancelButton.snp.right).offset(17)
            make.width.equalTo(cancelButton)
        }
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
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
