//
//  SIIntegralConfirmOrderAddressPopView.swift
//  SISYPHE
//
//  Created by blank on 2024/7/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit

import UIKit

class SIIntegralConfirmOrderAddressPopView: UIView {
    var payBlock: Function?

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([bgView, contentView])
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalTo(32.sfit)
            make.right.equalTo(-32.sfit)
        }
        contentView.addSubviews([titleLabel, desLabel, recipientTitleLabel, recipientLabel, phoneTitleLabel, phoneLabel, areaTitleLabel, areaLabel, addressTitleLabel, addressLabel, backButton, payButton])
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_xl)
        }
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
        recipientTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(desLabel.snp.bottom).offset(SpacingMacro.spacing_m)
            make.height.equalTo(recipientTitleLabel.font.slineHeight)
        }
        recipientLabel.snp.makeConstraints { make in
            make.left.equalTo(90.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.centerY.equalTo(recipientTitleLabel.snp.centerY)
            make.height.equalTo(recipientLabel.font.slineHeight)
        }
        phoneTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(recipientTitleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(phoneTitleLabel.font.slineHeight)
        }
        phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(90.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.centerY.equalTo(phoneTitleLabel.snp.centerY)
            make.height.equalTo(phoneLabel.font.slineHeight)
        }
        areaTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(areaLabel.snp.top)
            make.height.equalTo(areaTitleLabel.font.slineHeight)
        }
        areaLabel.snp.makeConstraints { make in
            make.left.equalTo(90.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.top.equalTo(phoneTitleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
        }
        addressTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(addressLabel.snp.top)
            make.height.equalTo(addressTitleLabel.font.slineHeight)
        }
        addressLabel.snp.makeConstraints { make in
            make.left.equalTo(90.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xl)
            make.top.equalTo(areaLabel.snp.bottom).offset(SpacingMacro.spacing_s)
        }

        backButton.snp.makeConstraints { make in
            make.top.equalTo(addressLabel.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xl)
            make.left.equalTo(SpacingMacro.spacing_xl)
        }
        payButton.snp.makeConstraints { make in
            make.top.width.equalTo(backButton)
            make.left.equalTo(backButton.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_xl)
        }
        contentView.si.cornerRadius = SpacingMacro.radius_m
    }

    func setData(model: QAddressModel) {
        recipientLabel.text = model.addressee
        phoneLabel.text = "\(model.newAreaCode.displayText) \(formatPhone(model.secPhone))"
        areaLabel.text = model.proviceCityArea
        addressLabel.text = model.address
        layoutIfNeeded()
    }

    /// 手机号码分割 3 4 4
    private func formatPhone(_ str: String) -> String {
        var phone = str.replacingOccurrences(of: " ", with: "")
        switch phone.count {
        case 4 ... 7:
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 3))
        case 8 ... 11:
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 7))
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 3))
        default:
            break
        }
        return phone
    }

    func show() {
        si.getCurrentVC()?.view.addSubview(self)
        snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        layoutIfNeeded()
        alpha = 0
        contentView.alpha = 0
        UIView.animate(withDuration: 0.25) {
            self.alpha = 1
            self.contentView.transform = .identity
            self.contentView.alpha = 1
        }
    }

    func dismiss() {
        DispatchQueue.main.async {
            UIView.animate(withDuration: 0.25) {
                self.alpha = 0
                self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
                self.contentView.alpha = 0
            } completion: { _ in
                self.removeFromSuperview()
            }
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc private func backAction() {
        dismiss()
    }

    @objc private func payAction() {
        dismiss()
        payBlock?()
    }

    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .black.withAlphaComponent(0.5)
        return view
    }()

    private lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()

    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.text = "请再次确认收件人信息"
        label.textColor = .color_text_icon_black_1
        label.font = .font_title_02_500()
        return label
    }()

    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.text = "*收件人信息确认付款后无法再修改"
        label.textColor = .color_text_icon_brand_tertiary
        label.font = .font_body_03_400()
        return label
    }()

    private lazy var recipientTitleLabel: SILabel = {
        let label = SILabel()
        label.text = "收件人"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_02_400()
        return label
    }()

    private lazy var recipientLabel: SILabel = {
        let label = SILabel()
        label.text = ""
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        return label
    }()

    private lazy var phoneTitleLabel: SILabel = {
        let label = SILabel()
        label.text = "联系电话"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_02_400()
        return label
    }()

    private lazy var phoneLabel: SILabel = {
        let label = SILabel()
        label.text = ""
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        return label
    }()

    private lazy var areaTitleLabel: SILabel = {
        let label = SILabel()
        label.text = "所在地区"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_02_400()
        label.numberOfLines = 0
        label.textAlignment = .left
        return label
    }()

    private lazy var areaLabel: SILabel = {
        let label = SILabel()
        label.text = ""
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        label.numberOfLines = 0
        return label
    }()

    private lazy var addressTitleLabel: SILabel = {
        let label = SILabel()
        label.text = "详细地址"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_02_400()
        return label
    }()

    private lazy var addressLabel: SILabel = {
        let label = SILabel()
        label.text = ""
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        label.numberOfLines = 2
        return label
    }()

    private lazy var backButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .gray, size: .L)
        button.setTitle("返回修改", .normal)
        button.addTarget(self, action: #selector(backAction), for: .touchUpInside)
        return button
    }()

    private lazy var payButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L)
        button.setTitle("确认付款 ", .normal)
        button.addTarget(self, action: #selector(payAction), for: .touchUpInside)
        return button
    }()
}
