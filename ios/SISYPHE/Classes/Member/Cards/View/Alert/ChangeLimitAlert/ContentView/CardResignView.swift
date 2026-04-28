//
//  CardResignView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


class CardResignView: UIView {
    lazy var topImageView = UIImageView().then { imageView in
        imageView.image = R.image.top_alert_top_title_bg()
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "温馨提示", fontColor: .x333333)
    }
    
    lazy var contentLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .x333333
        let desString = "注销操作完成后，该亲情卡将无法再使用，且无法恢复，请谨慎操作；\n注销操作有次数限制，每张阅读卡每年可注销3次亲情卡；\n确定要注销这张亲情卡吗？"
        label.attributedText = desString.masString(masString: "该亲情卡将无法再使用，且无法恢复", lineSpace: 8,color: .x333333, font: .xMedium(14))
        label.numberOfLines = 0
    }
    
    lazy var leftButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
        button.setTitle("取消", for: .normal)
        button.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
    }
    
    lazy var rightButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("继续注销", for: .normal)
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
