//
//  CardIntroducePopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

class CardIntroducePopView:  CardPopBaseView {
    var clickOpenAction: (() -> Void)?
    var introduceAction: (() -> Void)?
    
    lazy var openButton = UIButton().then { button in
//        button.qk.setProperty(font: .xSemibold(16), title: "开通并送给亲友", fontColor: .white)
//        button.backgroundColor = .x046626
//        button.cornerRadius = 4
        button.addTarget(self, action: #selector(openActionClick), for: .touchUpInside)
    }
    
    lazy var familyIntroduceButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "亲情卡使用说明", fontColor: .x046626)
        button.addTarget(self, action: #selector(introduceClick), for: .touchUpInside)
    }
    
    lazy var introduceImageView = UIImageView()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = QHeightScreen-100.fit + QHeightStatus
        closeButton.isHidden = false
        titleLabel.isHidden = true
        
        var height = backViewHeight
        
        backView.insertSubview(introduceImageView, at: 0)
        introduceImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(height)
        }
        
        backView.addSubview(familyIntroduceButton)
        familyIntroduceButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(37)
            make.width.equalTo(100)
            make.bottom.equalTo(10-QHeightBottom)
        }
        
        backView.addSubview(openButton)
        openButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(315.6.fit)
            make.height.equalTo(180.fit)
        }
        
        introduceImageView.si.setOSSImage("card_introduce_back_info") { [weak self] result in
            guard let `self` = self else { return }
            switch result {
            case .success(let resultImg):
                let size = resultImg.image.size
                height = QWidthScreen*(size.height/size.width)
                self.introduceImageView.snp.updateConstraints { make in
                    make.height.equalTo(height)
                }
            case .failure(_):
                break
            }
        }
    }
    
    @objc func openActionClick(sender: UIButton) {
        self.clickOpenAction?()
    }

    @objc func introduceClick(sender: UIButton) {
        self.introduceAction?()
//        self.clickAction?(sender.tag)
//        self.dismiss()
    }
}
