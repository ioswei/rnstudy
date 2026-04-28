//
//  IntegralOrderDetailAddressCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit

class IntegralOrderDetailAddressCell: UITableViewCell {

    var model: OrderConsigneeInfoModel? {
        didSet {
            guard let model = model else { return }
            nameLabel.text = model.consignee
            if let consigneePhoneAreaCode = model.consigneePhoneAreaCode {
                mobileLabel.text = "\(consigneePhoneAreaCode) \(model.consigneePhone ?? "")"
            } else {
                mobileLabel.text = model.consigneePhone
            }

            addressLabel.text = "\(model.provinceName)\(model.cityName)\(model.districtName) \(model.addressDetail)"
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubviews([nameLabel, mobileLabel, addressLabel, bottomImageView])
        nameLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.height.equalTo(UIFont.font_label_02_500().slineHeight)
        }
        mobileLabel.snp.makeConstraints { maker in
            maker.centerY.height.equalTo(self.nameLabel)
            maker.left.equalTo(self.nameLabel.snp.right).offset(SpacingMacro.spacing_xs)
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        addressLabel.snp.makeConstraints { maker in
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            maker.left.equalTo(self.nameLabel)
            maker.right.equalTo(self.mobileLabel)
            maker.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }

        bottomImageView.snp.makeConstraints { maker in
            maker.bottom.left.right.equalToSuperview()
            maker.height.equalTo(2)
        }
    }

    let bottomImageView = UIImageView(image: R.image.ic_orderdetail_dottedline()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let nameLabel = UILabel().then { label in
        label.font = .font_body_02_500()
        label.textColor = .color_text_icon_black_1
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    let mobileLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_4
    }

    let addressLabel = SILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 0
    }
}
