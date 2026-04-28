//
//  CardFilterAlert.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

class CardFilterAlert: QModalView {
    var clickAction: ((Int) -> Void)?
    
    var selIndex = 0
    
    var titleArr:[String] = [String]() {
        didSet {
            backView.removeSubviews()
            backViewHeight = CGFloat(47*titleArr.count)+QHeightBottom
            for (index, item) in titleArr.enumerated() {
                let cellBtn = UIButton.init(type: .custom)
                cellBtn.frame = CGRect(x: 0, y: 47*index, width: Int(QWidthScreen), height: 47)
                
                backView.addSubview(cellBtn)
                cellBtn.addTarget(self, action: #selector(clickBindAction), for: .touchUpInside)
                cellBtn.tag = index
                
                let titleLabel = UILabel()
                titleLabel.qk.setProperty(font: .xRegular(14), title: item, fontColor: .black)
                cellBtn.addSubview(titleLabel)
                titleLabel.snp.makeConstraints { make in
                    make.center.equalToSuperview()
                }
                
                let imageView = UIImageView.init(image: UIImage.init(named: "card_list_check_right"))
                cellBtn.addSubview(imageView)
                imageView.snp.makeConstraints { make in
                    make.left.equalTo(titleLabel.snp.right).offset(3)
                    make.centerY.equalToSuperview()
                }
                imageView.isHidden = true
                
                if index == selIndex {
                    imageView.isHidden = false
                }
                
                if index != titleArr.count - 1 {
                    let lineView = UIView()
                    lineView.backgroundColor = .adapterColor("#F0F0F0")
                    backView.addSubview(lineView)
                    lineView.snp.makeConstraints { make in
                        make.left.equalTo(16)
                        make.right.equalTo(-16)
                        make.height.equalTo(0.5)
                        make.bottom.equalTo(cellBtn)
                    }
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
    }
    
    @objc func clickBindAction(sender: UIButton) {
        self.selIndex = sender.tag
        self.clickAction?(sender.tag)
        self.dismiss()
    }
}
