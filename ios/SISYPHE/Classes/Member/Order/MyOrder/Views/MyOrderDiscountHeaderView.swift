//
//  MyOrderDiscountHeaderView.swift
//  SISYPHE
//
//  Created by AWL on 2021/7/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class MyOrderDiscountHeaderView: UITableViewHeaderFooterView {

    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    let amountLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = UIColor.xF7F7F7
        self.contentView.addSubviews([self.titleLabel, self.amountLabel, self.imageArrow, self.lineView])
        self.titleLabel.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(12)
        }
        self.amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(titleLabel)
            maker.trailing.equalToSuperview().offset(-12)
        }
        self.imageArrow.snp.makeConstraints { maker in
            maker.left.equalTo(titleLabel.snp.right).offset(6)
            maker.width.height.equalTo(kMargin)
            maker.centerY.equalTo(titleLabel)
        }
        self.lineView.snp.makeConstraints { maker in
            maker.bottom.equalTo(self.titleLabel.snp.top).offset(-16)
            maker.left.equalTo(12)
            maker.right.equalTo(-12)
            maker.height.equalTo(0.5)
        }
        self.contentView.clipsToBounds = true
    }

    var isFold = false {
        didSet {
            if isFold {
                UIView.animate(withDuration: 0.2) {
                    self.imageArrow.transform = CGAffineTransform.init(rotationAngle: CGFloat(Double.pi))
                }
            } else {
                UIView.animate(withDuration: 0.2) {
                    self.imageArrow.transform = CGAffineTransform.identity
                }
            }
        }
    }

    lazy var imageArrow = UIImageView().then {
        $0.image = EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 16, UIColor.x333333, nil)
        $0.isUserInteractionEnabled = true
    }

    lazy var lineView = UIView().then {
        $0.backgroundColor = UIColor(hex: 0xD9D9D9)
    }

    var model: (section: Int, price: Double, payInfoArrayCount: Int) = (0, 0.0, 0) {

        didSet {

            lineView.isHidden = (model.section == 0)

            if model.section == 0 && model.price > 0.0 && model.payInfoArrayCount > 0 {
                imageArrow.isHidden = false
            } else {
                imageArrow.isHidden = true
            }

            amountLabel.textColor = .black
            if model.section == 0 {
                titleLabel.text = "商品优惠金额"
            } else if model.section == 1 {
                titleLabel.text = "商品专享优惠金额"
            } else if model.section == 2 {
                titleLabel.text = "运费专享优惠金额"
            } else if model.section == 3 {
                titleLabel.text = "优惠金额总计"
            }

            var priceFont: UIFont
            if model.section == 3 {
                titleLabel.font = .xMedium(16)
                titleLabel.textColor = .black
                amountLabel.font = .sBold(14)
                amountLabel.textColor = .xC50000
                priceFont =  .sBold(12)
            } else {
                titleLabel.font = .xRegular(14)
                titleLabel.textColor = .x333333
                amountLabel.font = .xSemibold(12)
                amountLabel.textColor = .black
                priceFont =  .xSemibold(10)
            }

            let amount = "-¥" + model.price.priceString
            let attributedAmount = NSMutableAttributedString(string: amount)
            attributedAmount.addAttributes([.font: priceFont], range: NSRange(location: 0, length: 2))
            amountLabel.attributedText = attributedAmount

        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
