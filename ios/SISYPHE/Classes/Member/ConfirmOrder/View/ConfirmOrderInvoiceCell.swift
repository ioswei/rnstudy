//
//  ConfirmOrderInvoiceCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class ConfirmOrderInvoiceCell: UITableViewCell {

    static let height: CGFloat = 60

    let stateLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
        label.textAlignment = .right
        label.text = "不需要"
    }
    
    let titleLabel = UILabel().then { label in
        label.textColor = .black
        label.text = "发票"
        label.font = .xRegular(14)
    }
    
    let separator = UIView().then { view in
        view.backgroundColor = .xE5E5E5
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        let arrow = UIImageView(image: R.image.ic_more_gray())
        self.contentView.addSubviews([self.titleLabel, self.stateLabel, self.separator, arrow])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.width.equalTo(28)
            maker.centerY.equalToSuperview()
        }
        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
            maker.width.height.equalTo(15)
        }
        self.separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        self.stateLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(arrow)
            maker.right.equalTo(arrow.snp.left).offset(-4)
            maker.left.equalTo(self.titleLabel.snp.right).offset(16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
