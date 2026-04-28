//
//  SKUPropertyValueCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class SKUPropertyValueCell: UICollectionViewCell {

    static let height: CGFloat = 30

    let nameButton = UIButton().then { (button) in
        button.isUserInteractionEnabled = false
        button.cornerRadius = 2
        button.borderWidth = 0.5
        button.borderColor = .clear
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(.x046626, for: .selected)
        button.setTitleColor(UIColor(hex: 0xC1C1C1), for: .disabled)
        button.si.backgroundColor(.xF5F5F5, for: .normal)
        button.si.backgroundColor(UIColor(hex: 0xECF4F0), for: .selected)
        button.si.backgroundColor(.xF5F5F5.withAlphaComponent(0.7), for: .disabled)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.titleEdgeInsets = UIEdgeInsets.init(top: 0, left: 8, bottom: 0, right: 8)
    }

    let statusLabel = UILabel().then { label in
        label.backgroundColor = .xDFDFDF
        label.textColor = .white
        label.font = .sBold(10)
        label.textAlignment = .center
        label.text = "缺货"
    }
    
    let saleStatusLabel = UILabel().then { label in
        label.textColor = .white
        label.font = .xRegular(10)
        label.backgroundColor = .xD7A462
        label.textAlignment = .center
        label.text = "即将开售"
        label.cornerRadius = 2
        label.isHidden = true
    }

    override var isSelected: Bool {
        didSet {
            self.nameButton.isSelected = self.isSelected
            self.nameButton.borderColor = self.isSelected ? .x046626 : .clear
            self.statusLabel.backgroundColor = self.isSelected ? .x046626 : .xDFDFDF
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.contentView.addSubview(self.nameButton)
        self.nameButton.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        self.contentView.addSubview(self.statusLabel)
        self.contentView.addSubview(self.saleStatusLabel)
        self.saleStatusLabel.snp.makeConstraints { make in
            make.width.equalTo(48)
            make.height.equalTo(16)
            make.top.equalTo(-11)
            make.right.equalTo(self.nameButton.snp.right).offset(12)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.statusLabel.frame = CGRect.init(x: self.frame.size.width - 22, y: -8, width: 32, height: 14)
        self.statusLabel.si.roundCorners([.topLeft, .topRight, .bottomRight], radius: 6)
    }

    class func cellSize(by name: String) -> CGSize {
        let width = name.si.widthForComment(font: .xRegular(14))
        return CGSize(width: max(80, min(width + 44, QWidthScreen-32)), height: 30)
    }
}
