//
//  ChildrenFullCategoryRightCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/10.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChildrenFullCategoryRightCell: UICollectionViewCell {
    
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
        label.backgroundColor = UIColor(hex: 0xF0F0F0)
        label.textColor = UIColor.black
        label.font = .xRegular(14)
        label.text = "三级分类"
        label.layer.borderColor = UIColor(hex: 0xF0F0F0)?.cgColor
        label.layer.borderWidth = 0.5
    }
    
    override var isSelected: Bool {
        didSet {
            if self.isSelected {
                self.titleLabel.textColor = UIColor(hex: 0x9A5913)
                self.titleLabel.backgroundColor = UIColor(hex: 0xFFE9C7)
                self.titleLabel.layer.borderColor = UIColor(hex: 0x9A5913)!.cgColor
            } else {
                self.titleLabel.backgroundColor = UIColor(hex: 0xF0F0F0)
                self.titleLabel.layer.borderColor = UIColor(hex: 0xF0F0F0)?.cgColor
                self.titleLabel.textColor = UIColor.black
            }
        }
    }
}

