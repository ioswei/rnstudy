//
//  NoCardPopModuleView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


class NoCardPopModuleView: UIView {
    var addCardAction: Function?

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "你需要先绑定一张西西弗阅读卡，才能办理亲情卡：", fontColor: .adapterColor("#585858"))
    }
    
    lazy var addCardButton = UIButton().then { button in
        button.cornerRadius = 8
        button.borderWidth = 1
        button.borderColor = .x046626
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xSemibold(14), title: "我有一张阅读卡，去绑定", fontColor: .x046626)
        button.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.centerY.equalToSuperview()
        }
        
        let iconImageView = UIImageView.init(image: UIImage.init(named: "card_add_more"))
        button.addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.width.height.equalTo(20)
            make.centerY.equalToSuperview()
        }
        
        button.addTarget(self, action: #selector(addCardClick), for: .touchUpInside)
    }
    
    lazy var noCardView = UIView().then { view in
        view.backgroundColor = .adapterColor("#F0F0F0")
        view.cornerRadius = 8
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xMedium(14), title: "我还没有阅读卡", fontColor: .x333333)
        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
            make.height.equalTo(20)
        }
        
        let subTitleLabel = UILabel()
        subTitleLabel.qk.setProperty(font: .xRegular(12), title: "西西弗APP暂未开通阅读卡办理业务，如有需要可去西西弗全国任意线下门店办理。", fontColor: .adapterColor("#666666"))
        subTitleLabel.numberOfLines = 0
        view.addSubview(subTitleLabel)
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(36)
            make.bottom.equalTo(-12)
            make.centerY.equalToSuperview()
        }
        subTitleLabel.si.lineHeight(20)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubviews([titleLabel, addCardButton, noCardView])
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(32)
            make.left.equalTo(16)
        }
        
        addCardButton.snp.makeConstraints { make in
            make.top.equalTo(64)
            make.left.equalTo(16)
            make.height.equalTo(62)
            make.right.equalTo(-16)
        }
        
        noCardView.snp.makeConstraints { make in
            make.top.equalTo(addCardButton.snp.bottom).offset(12)
            make.left.equalTo(16)
            make.right.equalTo(-16)
        }
    }
    
    @objc func addCardClick() {
        self.addCardAction?()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
