//
//  WinWillFullTagTopicCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class WinWillFullTagTopicCell:  UICollectionViewCell {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.cornerRadius = 16
        label.textAlignment = .center
        label.backgroundColor =  .xF0F0F0
        label.textColor = .xBlack(0.75)
        label.font = .xLight(14)
        label.text = "三级分类"
        label.borderWidth = 0.5
    }
    
    override var isSelected: Bool {
        didSet {
            if self.isSelected {
                self.titleLabel.backgroundColor = UIColor.xD7A462.withAlphaComponent(0.1)
                self.titleLabel.textColor =  UIColor.xD7A462
                self.titleLabel.borderColor = UIColor.xD7A462
                self.titleLabel.borderWidth = 0.5
            } else {
                self.titleLabel.backgroundColor = UIColor(hex: 0xF0F0F0)
                self.titleLabel.textColor = .xBlack(0.75)
                self.titleLabel.borderColor = .clear
                self.titleLabel.borderWidth = 0
            }
        }
    }
    
}
