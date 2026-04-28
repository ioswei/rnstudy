//
//  QSafeTableCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class QSafeTableCell: UITableViewCell {
    
    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.arrow, self.describeLabel, self.separator])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.centerY.equalToSuperview()
        }
        self.arrow.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(15)
        }
        self.describeLabel.snp.makeConstraints { make in
            make.centerY.equalTo(self.arrow)
            make.right.equalTo(self.arrow.snp.left)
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
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }
    
    let arrow = UIImageView(image: R.image.ic_setting_arrow())
    
    let describeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.textAlignment = .right
    }
}
