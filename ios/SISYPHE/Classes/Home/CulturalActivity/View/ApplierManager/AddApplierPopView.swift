//
//  AddApplierPopView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import UIKit

class AddApplierPopView: UIView {
    func show() {
        guard let key = UIWindow.key else {
            return
        }
        /// add to key window center with a background view
        let backgroundView = UIView(frame: key.bounds)
        backgroundView.backgroundColor = .clear
        key.addSubview(backgroundView)
        backgroundView.addSubview(self)
        self.center = backgroundView.center
        self.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
        UIView.animate(withDuration: 0.25, animations: {
            backgroundView.backgroundColor = UIColor.black.withAlphaComponent(0.5)
            self.transform = CGAffineTransform(scaleX: 1, y: 1)
        })
    }

    @objc func hide() {
        UIView.animate(withDuration: 0.25, animations: {
            self.superview?.backgroundColor = .clear
            self.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
        }) { _ in
            self.clearContenInfo()
            self.superview?.removeFromSuperview()
            self.removeFromSuperview()
        }
    }

    let idTitleArray = ["身份证", "港澳居民往来内地通行证", "台胞证", "护照"]
    let filterNumber = [18, 11, 10, 9] /// id位数
    var selectedIndex: Int = 0

    var addApplierBlock: FunctionParam?

    /// 添加静态标题label
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "新增报名人", fontColor: .x333333)
    }

    lazy var noticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xLight(14), title: "* 实名认证", fontColor: .x7A7A7A)
        label.numberOfLines = 0
        label.textAlignment = .center
    }

    lazy var identityTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "证件类型", fontColor: .black)
    }

    lazy var nameTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "真实姓名", fontColor: .black)
    }

    lazy var idNumberTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "证件号", fontColor: .black)
    }

    /// 证件类型TextField
    lazy var identityTextField = UITextField().then { textField in
        textField.frame = CGRect(x: 77.fit, y: 79.5, width: 174.fit, height: 36)
        textField.text = idTitleArray[0]

        let rightView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36)).then { view in
            let imageView = UIImageView(frame: CGRect(x: 10, y: 10, width: 16, height: 16))
            imageView.image = EFIconFontSisypheTool.arrowDown(color: .black, size: 16)
            view.addSubview(imageView)
        }
        textField.rightViewMode = .always
        textField.rightView = rightView
        textField.font = .xRegular(14)
        textField.textColor = .black
        textField.leftViewMode = .always
        textField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.borderColor = .adapterColor("#C1C1C1", 0.9)
        textField.borderWidth = 1
        textField.cornerRadius = 2
    }

    /// 证件类型点击按钮
    lazy var identityTypeActionButton = UIButton()

    /// 姓名类型TextField
    lazy var nameTextField = UITextField().then { textField in
        textField.frame = CGRect(x: identityTextField.x, y: identityTextField.bottom + 12.0, width: identityTextField.width, height: identityTextField.height)
        textField.placeholder = "输入姓名"
        textField.font = .xRegular(14)
        textField.textColor = .black
        textField.leftViewMode = .always
        textField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.borderColor = .adapterColor("#C1C1C1", 0.9)
        textField.borderWidth = 1
        textField.cornerRadius = 2
    }

    /// 证件号TextField
    lazy var idNumberField = UITextField().then { textField in
        textField.frame = CGRect(x: identityTextField.x, y: identityTextField.bottom + 60.0, width: identityTextField.width, height: identityTextField.height)
        textField.placeholder = "输入证件号"
        textField.font = .xRegular(14)
        textField.textColor = .black
        textField.leftViewMode = .always
        textField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.borderColor = .adapterColor("#C1C1C1", 0.9)
        textField.borderWidth = 1
        textField.cornerRadius = 2
        textField.delegate = self
        textField.keyboardType = .asciiCapable
    }

    /// action button
    lazy var cancelButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "取消", fontColor: .x999999, frame: CGRect(x: 0, y: 281.5, width: self.width * 0.5, height: 42))
        button.addTarget(self, action: #selector(hide), for: .touchUpInside)
    }

    lazy var addButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "添加", fontColor: .adapterColor("#1B8649"), frame: CGRect(x: self.width * 0.5, y: cancelButton.y, width: self.width * 0.5, height: 42))
        button.setTitleColor(.x999999, for: .disabled)
        button.isEnabled = false
    }

    // 身份类型popView
    lazy var idTypePopView = IdTypePopView(frame: CGRect(x: identityTextField.x, y: identityTextField.bottom + 4, width: identityTextField.width, height: 150)).then { view in
        view.cornerRadius = 2
        view.borderColor = .adapterColor("#C1C1C1")
        view.borderWidth = 0.5
        view.backgroundColor = .white
    }

    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.applier_manager_agree_nor(), for: .normal)
        button.setImage(R.image.applier_manager_agree_sel(), for: .selected)
    }

    lazy var protocolButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("《实名须知》", for: .normal)
        button.setTitleColor(UIColor(red: 215, green: 164, blue: 98), for: .normal)
    }

    lazy var agreeView = UIView().then { view in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.centerY.equalToSuperview()
            maker.width.height.equalTo(30)
        }

        let label = UILabel()
        label.font = .xLight(12)
        label.textColor = .black
        label.text = "勾选表示已阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right).offset(3)
        }

        view.addSubview(protocolButton)
        protocolButton.snp.makeConstraints { maker in
            maker.left.equalTo(label.snp.right)
            maker.firstBaseline.equalTo(label)
        }
    }

    func bind() {
        // 默认身份证上报一次
        let params = ["type": "1"]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_type.rawValue, properties: params)
        idTypePopView.selectRowBlock = { [weak self] index in
            self?.selectedIndexCard(index: index as! Int)
            let params = ["type": "\((self?.selectedIndex ?? 0) + 1)"]
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_type.rawValue, properties: params)
        }

        idTypePopView.dataArray = idTitleArray
        identityTypeActionButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.idTypePopView.show(toView: self!)
        }).disposed(by: rx.disposeBag)

        addButton.rx.tap.subscribe(onNext: { [weak self] _ in

            if self?.nameTextField.text?.count == 0 {
                QToast(message: "请输入姓名")
                return
            }

            if self?.idNumberField.text?.count == 0 {
                QToast(message: "请输入证件号")
                return
            }

            /**
             ）身份证：18位数校验
                 2）港澳居民往来内地通行证：11位数校验
                 3）台胞证：10位数校验
                 4）护照：9位数校验
             */
            if self?.idNumberField.text?.count != self?.filterNumber[self?.selectedIndex ?? 0] {
                QToast(message: "请输入正确位数的证件号")
                return
            }

            if self?.checkbox.isSelected != true {
                QToast(message: "请先阅读并同意《实名须知》")
                return
            }

            // 设置新增报名人参数
            let params = ["name": self?.nameTextField.text ?? "", "credentialsNo": self?.idNumberField.text ?? "", "credentialsType": self?.fetchIdType().rawValue ?? ""] as [String: Any]
            self?.addApplierBlock?(params)

//            self?.clearContenInfo()
        }).disposed(by: rx.disposeBag)

        checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.addButton.isEnabled = self.checkbox.isSelected
        }).disposed(by: rx.disposeBag)
    }

    /// 清楚弹窗内容
    func clearContenInfo() {
        nameTextField.text = ""
        idNumberField.text = ""
        checkbox.isSelected = false
        addButton.isEnabled = false
        selectedIndexCard(index: 0)
    }

    func selectedIndexCard(index: Int) {
        selectedIndex = index
        identityTextField.text = idTitleArray[index]
    }

    func layoutView() {
        // 添加静态标题label
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(self).offset(17)
            make.centerX.equalTo(self)
        }
        addSubview(noticeLabel)
        noticeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
        }
        addSubview(identityTitleLabel)

//        let titleBottomLine = UIView()
//        titleBottomLine.backgroundColor = kLineColor
//        addSubview(titleBottomLine)
//        titleBottomLine.snp.makeConstraints { make in
//            make.top.equalToSuperview().offset(83)
//            make.left.right.equalToSuperview()
//            make.height.equalTo(kLineWith)
//        }

        identityTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(self).offset(87.5)
            make.left.equalTo(self).offset(13.fit)
        }
        addSubview(nameTitleLabel)
        nameTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(self).offset(13.fit)
            make.top.equalTo(self).offset(134.5)
        }
        addSubview(idNumberTitleLabel)
        idNumberTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(self).offset(13.fit)
            make.top.equalTo(self).offset(184.5)
        }

        // 添加TextField
        addSubview(identityTextField)
        identityTypeActionButton.frame = identityTextField.frame
        addSubview(identityTypeActionButton)
        addSubview(nameTextField)
        addSubview(idNumberField)

        // 添加button以及line
        addSubview(cancelButton)
        addSubview(addButton)
        cancelButton.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.width.equalToSuperview().multipliedBy(0.5)
            make.height.equalTo(42)
        }
        addButton.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalTo(cancelButton.snp.right)
            make.width.equalToSuperview().multipliedBy(0.5)
            make.height.equalTo(42)
        }

        let horizontalLine = UIView()
        horizontalLine.backgroundColor = kLineColor

        let verticalLine = UIView()
        verticalLine.backgroundColor = kLineColor
        addSubview(horizontalLine)
        addSubview(verticalLine)

        horizontalLine.snp.makeConstraints { make in
            make.bottom.equalTo(cancelButton.snp.top)
            make.left.right.equalToSuperview()
            make.height.equalTo(kLineWith)
        }

        verticalLine.snp.makeConstraints { make in
            make.top.bottom.equalTo(cancelButton)
            make.left.equalTo(cancelButton.snp.right)
            make.width.equalTo(kLineWith)
        }

        addSubview(agreeView)
        agreeView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(23.fit)
            make.right.equalToSuperview()
            make.top.equalToSuperview().offset(218)
            make.height.equalTo(35)
        }
    }

    // 获取有效证件类型
    func fetchIdType() -> IdCardType {
        switch selectedIndex {
        case 0:
            return .idcard
        case 1:
            return .hk_card
        case 2:
            return .tw_card
        case 3:
            return .passport
        default:
            return .idcard
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        cornerRadius = 12

        layoutView()
        bind()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension AddApplierPopView: UITextFieldDelegate {
    /// 只能输入字母和数字
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let filterCharacter = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789")
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
}
