//
//  QAfterRepalcePriceCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import class RxSwift.DisposeBag
import UIKit
import SnapKit
import SwifterSwift

import Then
import RxCocoa


let kPriceNumberInputAllow = "0123456789."
/// 售后退款预计金额
class QAfterRepalcePriceCell: UITableViewCell {
    var afterRefundTypes:  OrderAfterRefundTypes = .singleRefund
    var disposeBag = DisposeBag()
    var viewModel = QSaleAfterVModel() {
        didSet {
//            bind()
            self.price = viewModel.predictRefundAmount.priceString
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.clipsToBounds = true
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(20)
            make.left.equalTo(16)
            make.bottom.equalTo(-20)
        }
        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.width.equalTo(200)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
    }

    var price: String = "" {
        didSet {
            let priceText = "¥ " + price
            let attr = NSMutableAttributedString(string: priceText)
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange.init(location: 0, length: 1))
            titleLabel.text = "预计退款金额"
            priceLabel.attributedText = attr
        }
    }

    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        view.text = "预计退款金额"
        return view
    }()
    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xC50000
        view.numberOfLines = 0
        view.textAlignment = .right
        return view
    }()
}

/// 售后退款预计金额
class QAfterRepalceEditPriceCell: UITableViewCell {
    var afterRefundTypes:  OrderAfterRefundTypes = .singleRefund
    var disposeBag = DisposeBag()
    var isTextEditing: Bool = false
    
    /// 退款金额修改
    var didChangeRefundBlock: ((Double) -> Void)?
    
    var viewModel = QSaleAfterVModel() {
        didSet {
            priceLabel.text = "请填写与客服协商一致的金额（本次最高可退\(viewModel.predictRefundAmount.priceString)元）"
            editTextField.text = "\(viewModel.changeRefundAmount.priceString)"
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    @objc func editButtonAction() {
        self.editTextField.becomeFirstResponder()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.clipsToBounds = true
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        contentView.addSubview(editButton)
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(8)
            make.left.equalTo(16)
            make.height.equalTo(22)
        }
        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-6)
        }
        
        contentView.addSubview(editImageView)
        editImageView.snp.makeConstraints { make in
            make.right.equalTo(-14)
            make.height.width.equalTo(16)
            make.top.equalTo(8)
        }
        
        contentView.addSubview(editTextField)
        editTextField.snp.makeConstraints { make in
            make.right.equalTo(editImageView.snp.left).offset(-4)
            make.centerY.equalTo(editImageView).offset(1)
            make.height.equalTo(30)
            make.width.greaterThanOrEqualTo(20)
        }
        
        contentView.addSubview(priceTagLabel)
        priceTagLabel.snp.makeConstraints { make in
            make.right.equalTo(editTextField.snp.left)
            make.centerY.equalTo(editTextField).offset(1)
        }
        editButton.snp.makeConstraints { make in
            make.right.bottom.top.equalToSuperview()
            make.width.equalTo(88)
        }
    }

    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        let attr = NSMutableAttributedString(string: "*申请退款金额")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.attributedText = attr
        return view
    }()
    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.numberOfLines = 0
        view.textAlignment = .right
        return view
    }()
    
    lazy var editImageView = UIImageView().then { imageView in
        imageView.image = R.image.order_detail_edit()
    }
    
    lazy var editTextField = UITextField().then { textField in
        textField.textAlignment = .right
        textField.textColor = .xC50000
        textField.font = .xSemibold(14)
        textField.keyboardType = .decimalPad
        textField.delegate = self
    }
    
    lazy var priceTagLabel = UILabel().then { label in
        label.qk.setProperty(font: .xSemibold(12), title: "¥", fontColor: .xC50000)
    }
    
    lazy var editButton = UIButton().then { button in
        button.addTarget(self, action: #selector(editButtonAction), for: .touchUpInside)
    }
}

extension QAfterRepalceEditPriceCell: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let filterCharacter = CharacterSet(charactersIn: kPriceNumberInputAllow)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
    
    func textFieldDidEndEditing(_ textField: UITextField) {
        var price = textField.text?.double() ?? 0
        let hightPrice = self.viewModel.predictRefundAmount
        if price < 0 {
            price = 0
        } else if price > hightPrice {
            price = hightPrice
            let alertView = CommonAlertView(title: "申请退款金额大于最高可退金额，请修改", message: nil)
            let confirmAction = CommonAlertAction(title: "确定")
            alertView.actions = [confirmAction]
            alertView.show()
        }
        textField.text = price.priceString
        didChangeRefundBlock?(price)
    }
}
