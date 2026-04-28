//
//  WinWillNewBookSubjectTypeCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class WinWillNewBookSubjectTypeCell: UICollectionViewCell {
    
    let typeLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.cornerRadius = 16
        label.borderWidth = 0.5
    }
    
    public override init(frame: CGRect) {
        super.init(frame: frame)
        commonInit()
    }
    
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        commonInit()
    }
    
    func commonInit() {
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
    var toolBarStyle: StoreToolBarStyle = .concept
    var select: Bool = false {
        didSet {
            if select == true {
                if self.toolBarStyle == .concept {
                    self.typeLabel.backgroundColor = UIColor.xD7A462.withAlphaComponent(0.1)
                    self.typeLabel.textColor = .xD7A462
                    self.typeLabel.borderColor = .xD7A462
                } else {
                    self.typeLabel.backgroundColor = UIColor(hex: 0xECF4F0)!
                    self.typeLabel.textColor = .x046626
                    self.typeLabel.borderColor = .x046626
                }
            } else {
                if self.toolBarStyle == .store {
                    self.typeLabel.textColor = .x7A7A7A
                }else{
                    self.typeLabel.textColor = .black
                }
                self.typeLabel.backgroundColor = .xF0F0F0
                self.typeLabel.borderColor = .clear
            }
        }
    }
}
