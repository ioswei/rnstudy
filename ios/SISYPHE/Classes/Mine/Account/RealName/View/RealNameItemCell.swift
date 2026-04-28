//
//  RealNameItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import SwifterSwift
import Then
import UIKit

class RealNameItemCell: UITableViewCell {
    
    let arrow = UIImageView(image: R.image.ic_setting_arrow())
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "实名人证件号"
        label.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.textAlignment = .right
        label.text = "5****************2"
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white
        self.contentView.addSubviews([self.titleLabel, self.descriptionLabel, self.arrow, self.separator])
        self.titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.leading.equalToSuperview().offset(16)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.trailing.equalToSuperview().offset(-16)
            make.left.equalTo(self.titleLabel.snp.right).offset(16)
        }
        self.arrow.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.trailing.equalToSuperview().offset(-16)
        }
        self.separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
