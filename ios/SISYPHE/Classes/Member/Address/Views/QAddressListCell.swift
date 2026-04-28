//
//  QAddressListCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit
import SnapKit
import SwifterSwift
import Then


class QAddressListCell: UITableViewCell {
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    var disposeBag = DisposeBag()
        
    lazy var checkbox = NoHighlightButton().then { button in
        button.setImage(R.image.ic_selected_n(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.ic_selected_d(), for: .disabled)
        button.imageEdgeInsets = UIEdgeInsets(top: 0, left: 5.fit, bottom: 0, right: 0)
        button.isUserInteractionEnabled = false
    }
    let nameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    let phoneLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
    }
    let defaultLabel = UILabel().then { label in
        label.backgroundColor =  UIColor(hex: 0xEDF3EF)!
        label.font = .xRegular(12)
        label.textColor = .x046626
        label.cornerRadius = 8
        label.borderWidth = 0.5
        label.borderColor = .x046626
        label.textAlignment = .center
        label.font = .xRegular(12)
        label.text = "默认"
    }
    let addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
    }
    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    lazy var disclosure = UIButton().then { button in
        button.setImage(R.image.ic_setting_arrow(), for: .normal)
        button.contentHorizontalAlignment = .left
        button.addTarget(self, action: #selector(disclosureClicked), for: .touchUpInside)
    }
    
    var detailClosure: ((QAddressListCell) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.checkbox, self.nameLabel, self.phoneLabel,
                                      self.addressLabel, self.defaultLabel, self.disclosure, self.lineView])
        self.checkbox.snp.makeConstraints { make in
            make.leading.top.bottom.equalToSuperview()
            make.width.equalTo(50)
        }
        self.disclosure.snp.makeConstraints { make in
            make.top.trailing.bottom.equalToSuperview()
            make.width.equalTo(32)
        }
        self.disclosure.si.setEnlargeEdge(top: 0, bottom: 0, left: 20, right: 0)
        self.nameLabel.snp.makeConstraints { make in
            make.left.equalTo(self.checkbox.snp.right)
            make.top.equalToSuperview().offset(16)
            make.height.equalTo(22)
        }
        self.phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel.snp.right).offset(12)
            make.centerY.height.equalTo(self.nameLabel)
            make.right.equalTo(self.disclosure.snp.left)
        }
        self.defaultLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40, height: 16))
            make.left.equalTo(self.nameLabel)
            make.top.equalTo(self.nameLabel.snp.bottom).offset(10)
        }
        self.addressLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel)
            make.right.equalTo(self.phoneLabel).offset(-32)
            make.top.equalTo(self.defaultLabel)
            make.bottom.equalToSuperview().offset(-16)
        }
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(needsSelection: Bool, address: QAddressModel) {
        if needsSelection {
            self.checkbox.isHidden = false
            self.checkbox.snp.updateConstraints { make in
                make.width.equalTo(50)
            }
        } else {
            self.checkbox.isHidden = true
            self.checkbox.snp.updateConstraints { make in
                make.width.equalTo(16)
            }
        }
        self.nameLabel.text = address.addressee ?? ""
        self.phoneLabel.text = "\(address.newAreaCode.displayText) \(address.secPhone)"
        self.defaultLabel.isHidden = !address.isDefault
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 22 - UIFont.xRegular(12).lineHeight
        paragraphStyle.firstLineHeadIndent = address.isDefault ? 44 : 0
        let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
        self.addressLabel.attributedText = NSAttributedString(
            string: address.allAddress, attributes: attributes
        )
    }
    
    @objc func disclosureClicked() {
        self.detailClosure?(self)
    }
}

class QChangeAddressListCell: UITableViewCell {
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    var disposeBag = DisposeBag()
    
    /// 底部是否有圆角
    var hasCornor = false
//    {
//        didSet {
//            layoutIfNeeded()
//            layoutSubviews()
//            if hasCornor {
//                backView.si.roundCorners([.bottomLeft, .bottomRight], radius: 4)
//            } else {
//                backView.layer.mask = nil
//            }
//        }
//    }
    
    var detailClosure: ((QChangeAddressListCell) -> Void)?
    
    lazy var backView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var editButton = NoHighlightButton().then { button in
        button.setImage(R.image.order_detail_edit(), for: .normal)
        button.addTarget(self, action: #selector(disclosureClicked), for: .touchUpInside)
    }
    
    lazy var checkbox = NoHighlightButton().then { button in
        button.setImage(R.image.ic_selected_n(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.ic_selected_d(), for: .disabled)
//        button.imageEdgeInsets = UIEdgeInsets(top: 0, left: 5.fit, bottom: 0, right: 0)
        button.isUserInteractionEnabled = false
    }
    let nameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    let phoneLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
    }
    let defaultLabel = UILabel().then { label in
        label.backgroundColor =  UIColor(hex: 0xEDF3EF)!
        label.font = .xRegular(12)
        label.textColor = .x046626
        label.cornerRadius = 8
        label.borderWidth = 0.5
        label.borderColor = .x046626
        label.textAlignment = .center
        label.font = .xRegular(12)
        label.text = "默认"
    }
    let addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
    }
    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            if self.hasCornor {
                self.backView.si.roundCorners([.bottomLeft, .bottomRight], radius: 4)
            } else {
                self.backView.layer.mask = nil
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubview(backView)
        
        backView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.bottom.equalToSuperview()
        }
        backView.addSubviews([self.checkbox, self.nameLabel, self.phoneLabel,
                                      self.addressLabel, self.defaultLabel, self.lineView, editButton])
        self.checkbox.snp.makeConstraints { make in
            make.centerY.equalTo(self.nameLabel)
            make.left.equalTo(12)
            make.width.height.equalTo(14)
        }

        self.nameLabel.snp.makeConstraints { make in
            make.left.equalTo(self.checkbox.snp.right).offset(8)
            make.top.equalToSuperview().offset(12)
            make.height.equalTo(22)
        }
        self.phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel.snp.right).offset(12)
            make.centerY.height.equalTo(self.nameLabel)
            make.right.equalTo(-16)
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
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }
        self.editButton.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.width.height.equalTo(40)
            make.centerY.equalTo(nameLabel)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(needsSelection: Bool, address: QAddressModel) {
        self.checkbox.isHidden = false
        self.nameLabel.text = address.addressee ?? ""
        self.phoneLabel.text = "\(address.newAreaCode.displayText) \(address.secPhone)"
        self.defaultLabel.isHidden = !address.isDefault
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 22 - UIFont.xRegular(12).lineHeight
        paragraphStyle.firstLineHeadIndent = address.isDefault ? 44 : 0
        let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
        self.addressLabel.attributedText = NSAttributedString(
            string: address.allAddress, attributes: attributes
        )
    }

    @objc func disclosureClicked() {
        self.detailClosure?(self)
    }
}

class QDisableAddressListCell: UITableViewCell {
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    var disposeBag = DisposeBag()
        
//    lazy var checkbox = NoHighlightButton().then { button in
//        button.setImage(R.image.ic_selected_d(), for: .normal)
//        button.isUserInteractionEnabled = false
//    }
    let nameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .x999999
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    let phoneLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .x999999
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
    }
    let defaultLabel = UILabel().then { label in
        label.backgroundColor =  UIColor(hex: 0xEDF3EF)!
        label.font = .xRegular(12)
        label.textColor = .x046626
        label.cornerRadius = 8
        label.borderWidth = 0.5
        label.borderColor = .x046626
        label.textAlignment = .center
        label.font = .xRegular(12)
        label.text = "默认"
        label.alpha = 0.25
    }
    let addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.numberOfLines = 0
//        label.alpha = 0.25
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.nameLabel, self.phoneLabel,
                                      self.addressLabel, self.defaultLabel])
//        self.checkbox.snp.makeConstraints { make in
//            make.centerY.equalTo(self.nameLabel)
//            make.left.equalTo(16)
//            make.width.height.equalTo(14)
//        }
        
        self.nameLabel.snp.makeConstraints { make in
//            make.left.equalTo(self.checkbox.snp.right).offset(10)
            make.left.equalTo(16)
            make.top.equalToSuperview().offset(12)
            make.height.equalTo(22)
        }
        self.phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel.snp.right).offset(12)
            make.centerY.height.equalTo(self.nameLabel)
            make.right.equalTo(-16)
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
            make.bottom.equalToSuperview().offset(-12)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(needsSelection: Bool, address: QAddressModel) {
//        self.checkbox.isHidden = false
        self.nameLabel.text = address.addressee ?? ""
        self.phoneLabel.text = "\(address.newAreaCode.displayText) \(address.secPhone)"
        self.defaultLabel.isHidden = !address.isDefault
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 22 - UIFont.xRegular(12).lineHeight
        paragraphStyle.firstLineHeadIndent = address.isDefault ? 44 : 0
        let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
        self.addressLabel.attributedText = NSAttributedString(
            string: address.allAddress, attributes: attributes
        )
    }
}
