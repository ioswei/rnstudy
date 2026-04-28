//
//  FullLoadCategoryRightCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class FullLoadCategoryRightCell: UICollectionViewCell {
    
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
            if isSelected {
                if self.toolBarStyle == .concept {
                    self.titleLabel.backgroundColor = UIColor.xD7A462.withAlphaComponent(0.1)
                    self.titleLabel.textColor = .xD7A462
                    self.titleLabel.borderColor = .xD7A462
                } else {
                    self.titleLabel.textColor = .x046626
                    self.titleLabel.backgroundColor = UIColor(hex: 0xF2F7F4)
                    self.titleLabel.layer.borderColor = UIColor.x046626.cgColor
                }
            } else {
                self.titleLabel.backgroundColor = UIColor(hex: 0xF0F0F0)
                self.titleLabel.layer.borderColor = UIColor(hex: 0xF0F0F0)?.cgColor
                self.titleLabel.textColor = UIColor.black
            }
        }
    }
    ///是否是问闻书店
    var toolBarStyle: StoreToolBarStyle = .conventional
    
    func configSelected(selected: Bool) {
        if selected {
            if self.toolBarStyle == .concept {
                self.titleLabel.backgroundColor = UIColor.xD7A462.withAlphaComponent(0.1)
                self.titleLabel.textColor = .xD7A462
                self.titleLabel.borderColor = .xD7A462
            } else {
                self.titleLabel.textColor = .x046626
                self.titleLabel.backgroundColor = UIColor(hex: 0xF2F7F4)
                self.titleLabel.layer.borderColor = UIColor.x046626.cgColor
            }
        } else {
            self.titleLabel.backgroundColor = UIColor(hex: 0xF0F0F0)
            self.titleLabel.layer.borderColor = UIColor(hex: 0xF0F0F0)?.cgColor
            self.titleLabel.textColor = UIColor.black
        }
    }
    
}
