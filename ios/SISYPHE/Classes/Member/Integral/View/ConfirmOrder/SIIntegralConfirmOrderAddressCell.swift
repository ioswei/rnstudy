//
//  SIIntegralConfirmOrderAddressCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit

import UIKit

class SIIntegralConfirmOrderAddressCell: UITableViewCell {
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    let defaultLabel = UILabel().then { label in
        label.backgroundColor = .adapterColor("#E5F3E6")
        label.font = .font_title_05_400()
        label.textColor = .adapterColor("#046626")
        label.cornerRadius = UIFont.font_title_05_400().slineHeight/2
        label.borderWidth = 0.5
        label.borderColor = .x046626
        label.textAlignment = .center
        label.text = "默认"
        label.isHidden = true
    }

    let nameLabel = UILabel().then { label in
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "李小贝"
        label.isHidden = true
    }

    let phoneLabel = UILabel().then { label in
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "+86 150****8890"
        label.isHidden = true
    }

    let addressLabel = SILabel().then { label in
        label.font = .font_title_05_400()
        label.textColor = .color_text_icon_black_3
        label.numberOfLines = 0
        label.text = "浙江省杭州市拱墅区祥福街道德胜新村31幢3单元808室"
        label.isHidden = true
        label.textAlignment = .left
    }

    let emptyLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.text = "新增收货地址"
        label.isHidden = false
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        contentView.addSubviews([defaultLabel, nameLabel,
                                 phoneLabel, addressLabel])

        nameLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_m)
        }
        phoneLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel.snp.right).offset(SpacingMacro.spacing_s)
            maker.firstBaseline.equalTo(self.nameLabel)
            maker.right.equalToSuperview().offset(-32)
        }
        defaultLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 18.sfit))
            make.left.equalTo(self.nameLabel)
            make.top.equalTo(self.nameLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_title_05_400().slineHeight)
        }
        addressLabel.snp.makeConstraints { make in
            make.left.equalTo(self.defaultLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(self.phoneLabel)
            make.top.equalTo(self.defaultLabel).offset(-1.5)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        let arrow = UIImageView(image: R.image.ic_more_gray())
        contentView.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }

        contentView.addSubview(emptyLabel)
        emptyLabel.snp.makeConstraints { maker in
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
            emptyLabel.isHidden = true
            nameLabel.isHidden = false
            phoneLabel.isHidden = false
            addressLabel.isHidden = false
            nameLabel.text = address.addressee ?? ""
            phoneLabel.text = "\(address.newAreaCode.displayText) \(address.secPhone)"
            
            addressLabel.text = address.allAddress
            defaultLabel.isHidden = !address.isDefault
            if address.isDefault {
                addressLabel.snp.remakeConstraints { make in
                    make.left.equalTo(self.defaultLabel.snp.right).offset(SpacingMacro.spacing_xs)
                    make.right.equalTo(self.phoneLabel)
                    make.top.equalTo(self.defaultLabel).offset(-1.5)
                    make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
                }
            } else {
                addressLabel.snp.remakeConstraints { make in
                    make.left.equalTo(SpacingMacro.spacing_m)
                    make.right.equalTo(self.phoneLabel)
                    make.top.equalTo(self.defaultLabel).offset(-1.5)
                    make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
                }
            }
            emptyLabel.snp.removeConstraints()
        } else {
            emptyLabel.isHidden = false
            defaultLabel.isHidden = true
            nameLabel.isHidden = true
            phoneLabel.isHidden = true
            addressLabel.isHidden = true

            emptyLabel.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.top.bottom.equalToSuperview()
                make.height.equalTo(88)
            }
        }
    }
}
