//
//  RegistrationOptionCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import SwifterSwift
import Then
import UIKit

class RegistrationOptionCell: UITableViewCell {
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    let contentLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    let icon = UIImageView().then { imageView in
        let image = EFIconFontSisyphe.iconArrowDown.image(
            size: 16, foregroundColor: .x999999, backgroundColor: .clear
        )
        imageView.image = image
    }

    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        contentView.backgroundColor = .clear
        contentView.addSubviews([titleLabel, contentLabel, icon, separator])
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20)
            make.centerY.equalToSuperview()
            make.width.equalTo(28)
        }
        icon.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-31)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(16)
        }
        separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20)
            make.trailing.equalToSuperview().offset(-20)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(20)
            make.right.equalTo(self.icon.snp.left).offset(-20)
            make.centerY.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
