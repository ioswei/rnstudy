//
//  ChildrenAgeCategoryCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChildrenAgeCategoryCell: UICollectionViewCell {
    
    let typeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.cornerRadius = 16
        label.borderWidth = 0.5
    }
    
    public override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.contentView.addSubview(self.typeLabel)
        self.typeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    var title: String? {
        didSet {
            self.typeLabel.text = title
        }
    }
    
    var select: Bool = false {
        didSet {
            if select == true {
                self.typeLabel.backgroundColor = UIColor(hex: 0xFFE9C7)!
                self.typeLabel.textColor = UIColor(hex: 0x9A5913)
                self.typeLabel.borderColor = UIColor(hex: 0x9A5913)
            } else {
                self.typeLabel.textColor = .black
                self.typeLabel.backgroundColor = .xF0F0F0
                self.typeLabel.borderColor = .clear
            }
        }
    }
}

