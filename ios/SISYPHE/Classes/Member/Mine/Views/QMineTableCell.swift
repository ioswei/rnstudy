//
//  QMineTableCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/5.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class QMineTableCell: UITableViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }
    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    let describeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.textAlignment = .right
    }
    
    private let arrowImageView = UIImageView(image: R.image.ic_setting_arrow())

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white
        self.contentView.addSubviews([self.titleLabel, self.separator, self.arrowImageView, self.describeLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.centerY.equalToSuperview()
        }
        self.separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        self.arrowImageView.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.width.height.equalTo(16)
            make.centerY.equalToSuperview()
        }
        self.describeLabel.snp.makeConstraints { make in
            make.centerY.equalTo(self.arrowImageView)
            make.right.equalTo(self.arrowImageView.snp.left)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
