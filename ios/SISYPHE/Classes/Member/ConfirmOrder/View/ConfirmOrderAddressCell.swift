//
//  ConfirmOrderAddressCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class ConfirmOrderAddressCell: UITableViewCell {
    
    let defaultLabel = UILabel().then { label in
        label.backgroundColor = UIColor(hex: 0xEDF3EF)!
        label.font = .xRegular(12)
        label.textColor = .x046626
        label.cornerRadius = 8
        label.borderWidth = 0.5
        label.borderColor = .x046626
        label.textAlignment = .center
        label.text = "默认"
        label.isHidden = true
    }

    let nameLabel = UILabel().then { label in
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "李小贝"
        label.isHidden = true
    }

    let phoneLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "+86 150****8890"
        label.isHidden = true
    }

    let addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        label.text = "浙江省杭州市拱墅区祥福街道德胜新村31幢3单元808室"
        label.isHidden = true
    }

    let emptyLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.text = "新增收货地址"
        label.isHidden = false
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.defaultLabel, self.nameLabel,
                                      self.phoneLabel, self.addressLabel])

        self.nameLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(16)
        }
        self.phoneLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel.snp.right).offset(12)
            maker.firstBaseline.equalTo(self.nameLabel)
            maker.right.equalToSuperview().offset(-32)
        }
        self.defaultLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40, height: 16))
            make.left.equalTo(self.nameLabel)
            make.top.equalTo(self.nameLabel.snp.bottom).offset(10)
        }
        self.addressLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel)
            make.right.equalTo(self.phoneLabel)
            make.top.equalTo(self.defaultLabel)
            make.bottom.equalToSuperview().offset(-16)
        }
        let arrow = UIImageView(image: R.image.ic_more_gray())
        self.contentView.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.right.equalToSuperview().offset(-16)
        }

        self.contentView.addSubview(self.emptyLabel)
        self.emptyLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func config(_ address: QAddressModel) {
        if address.addressId > 0 {
            self.emptyLabel.isHidden = true
            self.nameLabel.isHidden = false
            self.phoneLabel.isHidden = false
            self.addressLabel.isHidden = false
            self.nameLabel.text = address.addressee ?? ""
            self.phoneLabel.text = "\(address.newAreaCode.displayText) \(address.secPhone)"
            self.addressLabel.text = address.allAddress
            self.defaultLabel.isHidden = !address.isDefault
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = 22 - UIFont.xRegular(12).lineHeight
            paragraphStyle.firstLineHeadIndent = address.isDefault ? 44 : 0
            let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
            self.addressLabel.attributedText = NSAttributedString(
                string: address.allAddress, attributes: attributes
            )

            self.emptyLabel.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.centerY.equalToSuperview()
            }

        } else {
            self.emptyLabel.isHidden = false
            self.defaultLabel.isHidden = true
            self.nameLabel.isHidden = true
            self.phoneLabel.isHidden = true
            self.addressLabel.isHidden = true

            self.emptyLabel.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.top.bottom.equalToSuperview()
                make.height.equalTo(88)
            }

        }
    }

}
