//
//  QOrderDetailAddressCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit

class MyOrderDetailAddressCell: UITableViewCell {

    var changeAddressBlock: Function?
    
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
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    /// 修改地址
    @objc func changeAddressClick() {
        self.changeAddressBlock?()
    }
    
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubviews([self.nameLabel, self.mobileLabel, self.addressLabel, self.bottomImageView, self.changeAddressButton])
        self.nameLabel.snp.makeConstraints { maker in
            maker.top.leading.equalToSuperview().offset(kMargin)
            maker.height.equalTo(22)
        }
        self.mobileLabel.snp.makeConstraints { maker in
            maker.centerY.height.equalTo(self.nameLabel)
            maker.left.equalTo(self.nameLabel.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-kMargin)
        }
        self.addressLabel.snp.makeConstraints { maker in
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(8)
            maker.left.equalTo(self.nameLabel)
            maker.right.equalTo(self.mobileLabel)
            maker.bottom.equalToSuperview().offset(-16)
        }

        self.bottomImageView.snp.makeConstraints { maker in
            maker.bottom.left.right.equalToSuperview()
            maker.height.equalTo(2)
        }
        
        self.changeAddressButton.snp.makeConstraints { make in
            make.centerY.equalTo(self.mobileLabel)
            make.right.equalTo(-16)
            make.size.equalTo(CGSize(width: 46, height: 20))
        }
    }

    let bottomImageView = UIImageView.init(image: R.image.ic_orderdetail_dottedline()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let nameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    let mobileLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    let addressLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.numberOfLines = 0
    }
    
    lazy var changeAddressButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "修改", fontColor: .black)
//        button.isHidden = true
        button.borderColor = UIColor.adapterColor("#C1C1C1")
        button.borderWidth = 0.5
        button.cornerRadius = 10
        button.addTarget(self, action: #selector(changeAddressClick), for: .touchUpInside)
    }

}
