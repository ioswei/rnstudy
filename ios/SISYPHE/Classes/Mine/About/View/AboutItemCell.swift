//
//  AboutItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/1/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class AboutItemCell: UITableViewCell {
    
    static let height: CGFloat = 62

    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }
    let disclosure = UIImageView(image: R.image.ic_setting_arrow())
    let dot = UIView().then { view in
        view.backgroundColor = .xE91331
        view.cornerRadius = 6
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .x333333
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleLabel, self.disclosure, self.dot, self.descriptionLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.centerY.equalToSuperview()
        }
        self.disclosure.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(16)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.equalToSuperview()
        }
        self.dot.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.centerY.equalToSuperview()
            make.right.equalTo(self.descriptionLabel.snp.left).offset(-16)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
