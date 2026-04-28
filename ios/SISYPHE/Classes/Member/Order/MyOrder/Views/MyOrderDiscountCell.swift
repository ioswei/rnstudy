//
//  MyOrderDiscountCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/7/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class MyOrderDiscountCell: UITableViewCell {

    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.textAlignment = .justified
    }

    let amountLabel = UILabel().then { label in
        label.font = .xSemibold(12)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleLabel, self.amountLabel])

        self.amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(titleLabel)
            maker.trailing.equalToSuperview().offset(-12)
        }

        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(16)
            maker.height.greaterThanOrEqualTo(20)
            maker.left.equalToSuperview().offset(12)
            maker.right.equalTo(self.amountLabel.snp.left).offset(-kMargin)
            maker.bottom.equalToSuperview().offset(0)
        }

        self.amountLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

    }

    var model:(isLastRow: Bool, infoModel: OrderDiscountInfo) = (false, OrderDiscountInfo()) {

        didSet {

            titleLabel.text = model.infoModel.discountDesc
            let amount = "-¥" + model.infoModel.discountAmount.priceString
            let attributedAmount = NSMutableAttributedString(string: amount)
            attributedAmount.addAttributes([.font: UIFont.xSemibold(10)], range: NSRange(location: 0, length: 2))
            amountLabel.attributedText = attributedAmount
//            if model.isLastRow {
//                self.titleLabel.snp.updateConstraints { maker in
//                    maker.bottom.equalToSuperview().offset(-16)
//                }
//            } else {
//                self.titleLabel.snp.updateConstraints { maker in
//                    maker.bottom.equalToSuperview().offset(0)
//                }
//            }
        }

    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
