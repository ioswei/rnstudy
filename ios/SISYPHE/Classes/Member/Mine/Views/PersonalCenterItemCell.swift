//
//  PersonalCenterItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import SnapKit
import Then

class PersonalCenterItemCell: UICollectionViewCell {

    lazy var iconImageView = UIImageView().then { imageView in
        imageView.isSkeletonable = true
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.isSkeletonable = true
        label.font = .xRegular(14)
        label.textColor = .x666666
        label.textAlignment = .center
    }

    lazy var badgeLabel = UILabel().then { (label) in
        label.isSkeletonable = true
        label.cornerRadius = 7.5
        label.borderWidth = 0.5
        label.borderColor = .xE91331
        label.backgroundColor = .white
        label.textColor = .xE91331
        label.font = .xSemibold(12)
        label.text = "99+"
        label.textAlignment = .center
        label.isHidden = true
    }

    var iconTopSpace: CGFloat = 20 {
        didSet {
            self.iconImageView.snp.updateConstraints { (maker) in
                maker.top.equalToSuperview().offset(self.iconTopSpace)
            }
        }
    }

    var titleBottomSpace: CGFloat = 20 {
        didSet {
            self.titleLabel.snp.updateConstraints { (maker) in
                maker.bottom.equalToSuperview().offset(-self.titleBottomSpace)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isSkeletonable = true
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.iconImageView)
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.width.height.equalTo(24)
            maker.top.equalToSuperview().offset(self.iconTopSpace)
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(iconImageView.snp.bottom).offset(5)
        }

        self.contentView.addSubview(self.badgeLabel)
        self.badgeLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.iconImageView.snp.right).offset(-10)
            maker.top.equalTo(self.iconImageView.snp.top).offset(-2)
            maker.size.equalTo(CGSize(width: 15, height: 15))
        }
    }
}
