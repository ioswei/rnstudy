//
//  CancellationRetainItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class CancellationRetainItemCell: UITableViewCell {
    
    let container = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 8
    }
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16)
        label.textColor = .x046626
        label.text = "西西弗会员身份"
    }
    let actionLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xDFA450
        label.text = "去兑换"
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.text = "1. 每周三、生日当天，门店购买图书、文创享八折；\n2. 每日自制饮品享9折；\n3. 指定华夫饼每日享8折"
    }
    let disclosure = UIImageView().then { imageView in
        let image = EFIconFontSisypheTool.imageArrowRight(
            color: .xDFA450, size: 15
        )
        imageView.image = image
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubview(self.container)
        self.container.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview().offset(-12)
        }
        self.container.addSubviews([self.titleLabel, self.descriptionLabel,
                                    self.disclosure, self.actionLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.top.equalToSuperview().offset(16)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.trailing.equalToSuperview().offset(-4)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(4)
            make.bottom.equalToSuperview().offset(-16)
        }
        self.disclosure.snp.makeConstraints { make in
            make.width.height.equalTo(15)
            make.trailing.equalToSuperview().offset(-8)
            make.top.equalToSuperview().offset(19)
        }
        self.actionLabel.snp.makeConstraints { make in
            make.right.equalTo(self.disclosure.snp.left)
            make.centerY.equalTo(self.disclosure).offset(0.25)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
