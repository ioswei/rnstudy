//
//  RealNameSubmitView.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen

import RxCocoa
import RxKeyboard
import SnapKit
import SwifterSwift
import TTTAttributedLabel
import Then
import UIKit


class RealNameSubmitView: UIView {
    
    private let contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 12
    }
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(16)
        label.textColor = .x333333
        label.textAlignment = .center
        label.text = "实名认证"
    }
    let tipLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        label.numberOfLines = 2
        label.text = "*为了您的财务安全，首次使用卡包功能前需进行实名认证"
    }
    lazy var cancellButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x999999, for: .normal)
        button.setTitle("取消", for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    lazy var submitButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitleColor(.x999999, for: .disabled)
        button.setTitle("添加", for: .normal)
        button.isEnabled = false
        button.addTarget(self, action: #selector(submit), for: .touchUpInside)
    }
    
    lazy var typeButton = UIButton().then { button in
        self.addBorder(to: button)
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.contentHorizontalAlignment = .leading
        button.titleEdgeInsets = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 32)
        button.setTitleColor(.black, for: .normal)
        button.setTitle("身份证", for: .normal)
        let image = EFIconFontSisypheTool.arrowDown(color: .black, size: 16)
        let arrow = UIImageView(image: image)
        button.addSubview(arrow)
        arrow.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-12)
            make.centerY.equalToSuperview()
        }
    }
    lazy var nameField = UITextField().then { textField in
        self.addBorder(to: textField)
        self.config(textField: textField, placeholder: "输入姓名")
        textField.returnKeyType = .next
        textField.delegate = self
    }
    lazy var numberField = UITextField().then { textField in
        self.addBorder(to: textField)
        self.config(textField: textField, placeholder: "输入证件号")
        textField.keyboardType = .asciiCapable
        textField.returnKeyType = .done
        textField.autocapitalizationType = .none
        textField.delegate = self
    }
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.applier_manager_agree_nor(), for: .normal)
        button.setImage(R.image.applier_manager_agree_sel(), for: .selected)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }
    lazy var protocolLabel = TTTAttributedLabel(frame: .zero).then { label in
        label.font = .xLight(12)
        label.textColor = .black
        label.numberOfLines = 2
        label.text = "勾选表示已阅读并同意《西西弗APP实名须知》"
        label.linkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xDFA450]
        label.activeLinkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xDFA450]
        label.addLink(to: URL(string: "agreement://")!, with: NSRange(location: 10, length: 12))
        label.delegate = self
    }
    
    lazy var tableView = UITableView().then { tableView in
        self.addBorder(to: tableView)
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: RealNameTypeCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.alpha = 0
    }
    
    let typeArray: [SiSYPHEAuth.RealName.Method] = [.identity, .inland, .tw, .passport]
    private var method = SiSYPHEAuth.RealName.Method.identity {
        didSet {
            self.typeButton.setTitle(self.method.description, for: .normal)
            self.typeButton.isSelected = false
        }
    }
    
    var submitClosure: ((SiSYPHEAuth.RealName.Method, String, String) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.5)
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 270, height: 364))
        }
        let separator = self.addSeparator()
        self.contentView.addSubviews([self.titleLabel, self.tipLabel, separator])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(16)
            make.height.equalTo(22)
        }
        self.tipLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            make.height.equalTo(45)
        }
        separator.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.tipLabel.snp.bottom).offset(8)
            make.height.equalTo(0.5)
        }
        self.assembleInputContent(blow: separator)
        self.assembleButtons()
        self.bind()
        self.alpha = 0
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func assembleButtons() {
        let bottomSeparator = self.addSeparator()
        let verticalSeparator = self.addSeparator()
        self.contentView.addSubviews([
            self.cancellButton, self.submitButton, bottomSeparator, verticalSeparator,
        ])
        self.cancellButton.snp.makeConstraints { make in
            make.leading.bottom.equalToSuperview()
            make.height.equalTo(44)
        }
        verticalSeparator.snp.makeConstraints { make in
            make.left.equalTo(self.cancellButton.snp.right)
            make.height.centerY.equalTo(self.cancellButton)
            make.width.equalTo(0.5)
        }
        self.submitButton.snp.makeConstraints { make in
            make.left.equalTo(verticalSeparator.snp.right)
            make.trailing.equalToSuperview()
            make.height.width.bottom.equalTo(self.cancellButton)
        }
        bottomSeparator.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.bottom.equalTo(self.cancellButton.snp.top)
            make.height.equalTo(0.5)
        }
    }
    
    private func assembleInputContent(blow separator: UIView) {
        let typeLabel = self.addTitleLabel(text: "证件类型")
        let nameLabel = self.addTitleLabel(text: "真实姓名")
        let numberLabel = self.addTitleLabel(text: "证件号")
        self.contentView.addSubviews([
            typeLabel, nameLabel, numberLabel,
            self.typeButton, self.nameField, self.numberField,
            self.checkbox, self.protocolLabel, self.tableView
        ])
        typeLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(13)
            make.top.equalTo(separator.snp.bottom).offset(24)
            make.size.equalTo(CGSize(width: 56, height: 22))
        }
        nameLabel.snp.makeConstraints { make in
            make.left.right.height.equalTo(typeLabel)
            make.top.equalTo(typeLabel.snp.bottom).offset(25)
        }
        numberLabel.snp.makeConstraints { make in
            make.left.right.height.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom).offset(28)
        }
        self.typeButton.snp.makeConstraints { make in
            make.left.equalTo(typeLabel.snp.right).offset(8)
            make.trailing.equalToSuperview().offset(-19)
            make.height.equalTo(36)
            make.centerY.equalTo(typeLabel)
        }
        self.nameField.snp.makeConstraints { make in
            make.left.right.height.equalTo(self.typeButton)
            make.centerY.equalTo(nameLabel)
        }
        self.numberField.snp.makeConstraints { make in
            make.left.right.height.equalTo(self.nameField)
            make.centerY.equalTo(numberLabel)
        }
        self.checkbox.snp.makeConstraints { make in
            make.left.equalTo(numberLabel)
            make.top.equalTo(numberLabel.snp.bottom).offset(22)
            make.width.height.equalTo(14)
        }
        self.protocolLabel.snp.makeConstraints { make in
            make.left.equalTo(self.checkbox.snp.right).offset(4)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(self.checkbox).offset(-1)
        }
        self.tableView.snp.makeConstraints { make in
            make.left.right.equalTo(self.typeButton)
            make.top.equalTo(self.typeButton.snp.bottom).offset(4)
            make.height.equalTo(150)
        }
    }
    
    private func addSeparator() -> UIView {
        let separator = UIView()
        separator.backgroundColor = .xF0F0F0
        return separator
    }
    
    private func addTitleLabel(text: String) -> UILabel {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = text
        return label
    }
    
    private func addBorder(to view: UIView) {
        view.borderColor = .xC1C1C1
        view.borderWidth = 0.5
        view.cornerRadius = 2
    }
    
    private func config(textField: UITextField, placeholder: String) {
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.leftView = leftView
        textField.leftViewMode = .always
        let rightView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.rightView = rightView
        textField.rightViewMode = .always
        textField.enablesReturnKeyAutomatically = true
        textField.tintColor = .x046626
        textField.font = .xRegular(14)
        textField.textColor = .black
        textField.attributedPlaceholder = NSAttributedString(
            string: placeholder,
            attributes: [.font: UIFont.xLight(14), .foregroundColor: UIColor.x7A7A7A]
        )
    }
    
    private func bind() {
        RxKeyboard.instance.visibleHeight.skip(1).drive(onNext: { [weak self] visibleHeight in
            guard let `self` = self else { return }
            if visibleHeight > 0 {
                let contentBottom = (QHeightScreen - 364) * 0.5
                let bottomSpace = contentBottom - visibleHeight
                if bottomSpace < 16 {
                    self.contentView.transform.ty = -(16 - bottomSpace)
                }
            } else {
                self.contentView.transform.ty = 0
            }
        }).disposed(by: self.rx.disposeBag)
        self.checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.submitButton.isEnabled = self.checkbox.isSelected
        }).disposed(by: self.rx.disposeBag)
        self.typeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.typeButton.isSelected = !self.typeButton.isSelected
            UIView.animate(withDuration: 0.2) {
                self.tableView.alpha = self.typeButton.isSelected ? 1 : 0
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    func show(`in` view: UIView) {
        view.addSubview(self)
        self.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    @objc func submit() {
        if self.nameField.isEmpty {
            QToast(message: "请输入姓名")
            return
        }
        
        if self.numberField.isEmpty {
            QToast(message: "请输入证件号")
            return
        }
        
        let numberCount = self.numberField.text?.count ?? 0
        if numberCount != self.method.validNumberCount {
            QToast(message: "请输入正确位数的证件号")
            return
        }
        self.endEditing(true)
        self.submitClosure?(self.method, self.nameField.text ?? "", self.numberField.text ?? "")
    }
}

extension RealNameSubmitView: TTTAttributedLabelDelegate {
    func attributedLabel(_ label: TTTAttributedLabel!, didSelectLinkWith url: URL!) {
        if url.absoluteString == "agreement://" {
            let webVC = QWebVC()
            webVC.naviTitle = "《西西弗APP实名须知》"
            webVC.urlString = QWebUrl.realName
            
            self.dismiss()
            QLink.link(webVC)
            
        }
    }
}

extension RealNameSubmitView: UITextFieldDelegate {
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == self.nameField {
            self.numberField.becomeFirstResponder()
        } else {
            self.numberField.resignFirstResponder()
        }
        return true
    }
    
    func textField(
        _ textField: UITextField, shouldChangeCharactersIn range: NSRange,
        replacementString string: String
    ) -> Bool {
        if textField == self.numberField {
            let characterSet = CharacterSet.alphanumerics.inverted
            let filterd = string.components(separatedBy: characterSet).joined(separator: "")
            return string == filterd
        }
        return true
    }
}

extension RealNameSubmitView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.typeArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: RealNameTypeCell.self)
        cell.titleLabel.text = self.typeArray[indexPath.row].description
        cell.separator.isHidden = indexPath.row == self.typeArray.count - 1
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        self.method = self.typeArray[indexPath.row]
        UIView.animate(withDuration: 0.2) {
            tableView.alpha = 0
        }
    }
    
}

class RealNameTypeCell: UITableViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 2
    }
    
    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.separator])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.top.equalToSuperview().offset(11)
            make.bottom.equalToSuperview().offset(-11)
            make.trailing.equalToSuperview().offset(-12)
        }
        self.separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.trailing.equalToSuperview().offset(-12)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
