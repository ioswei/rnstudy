//
//  QAuthView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import RxSwift
import UIKit

class QAuthView: UIView {

    let viewModel = QAuthVModel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bindViewModel()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - bindViewModel
    func bindViewModel() {
        let input = QAuthVModel.Input(
            mobile: mobileField.rx.text.orEmpty.asObservable(),
            password: passwordField.rx.text.orEmpty.asObservable(),
            repeatPassword: repeatField.rx.text.orEmpty.asObservable(),
            code: codeField.rx.text.orEmpty.asObservable(),
            codeButtonTap: codeField.visiButton.rx.tap.asObservable(),
            confirmButtonTap: confirmButton.rx.tap.asObservable()
        )

        let output = viewModel.transform(input)
        (mobileField.rx.textInput <-> viewModel.mobile).disposed(by: self.rx.disposeBag)
        (passwordField.rx.textInput <-> viewModel.password).disposed(by: self.rx.disposeBag)
        (repeatField.rx.textInput <-> viewModel.repeatPassword).disposed(by: self.rx.disposeBag)
        (codeField.rx.textInput <-> viewModel.code).disposed(by: self.rx.disposeBag)
        output.codeButtonEnable.bind(to: codeField.visiButton.rx.isEnabled).disposed(by: rx.disposeBag)
        self.viewModel.codeButtonTitle.bind(to: codeField.visiButton.rx.title(for: .normal)).disposed(by: rx.disposeBag)
        output.confirmButtonEnable.bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        output.passwordEqual.subscribe(onNext: { (equal) in
            if !equal {
                QToast(message: "两次密码输入不一致，请您重新输入！")
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.response.asObservable().subscribe(onNext: { (result, message) in
            if result {
                QLink.dismiss()
                QToast(message: "重置密码成功，请重新登录!")
            }
        }).disposed(by: self.rx.disposeBag)
        viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            switch action {
            case .toast(let message):
                self?.toast(message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.passwordField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            let visible = self.passwordField.visiButton.isSelected
            self.passwordField.visiButton.isSelected = !visible
            self.passwordField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle(self.passwordField)
        }).disposed(by: self.rx.disposeBag)
        self.passwordField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.updatePasswordTextFiledStyle(self.passwordField)
        }).disposed(by: self.rx.disposeBag)

        self.repeatField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            let visible = self.repeatField.visiButton.isSelected
            self.repeatField.visiButton.isSelected = !visible
            self.repeatField.isSecureTextEntry = !visible
            self.updatePasswordTextFiledStyle(self.repeatField)
        }).disposed(by: self.rx.disposeBag)
        self.repeatField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.updatePasswordTextFiledStyle(self.repeatField)
        }).disposed(by: self.rx.disposeBag)
    }

    func updatePasswordTextFiledStyle(_ textFiled: QTextField) {
        if let passwordStr = textFiled.text {
            let passwordAttStr = NSMutableAttributedString.init(string: passwordStr)
            passwordAttStr.addAttributes([.kern: (textFiled.visiButton.isSelected ? 5 : 0)], range: NSMakeRange(0, passwordAttStr.length))
            passwordAttStr.addAttributes([.font: (textFiled.visiButton.isSelected ? UIFont.xLight(10) : UIFont.xRegular(14))], range: NSMakeRange(0, passwordAttStr.length))
            textFiled.attributedText = passwordAttStr
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.backgroundColor = .white

        self.addSubview(self.backgroundScrollView)
        self.backgroundScrollView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.backgroundScrollView.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
            maker.width.equalTo(self)
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(25)
            maker.top.equalToSuperview().offset(27)
            maker.height.equalTo(30)
        }

        self.contentView.addSubview(self.areaCodeView)
        self.areaCodeView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(25)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(38)
            maker.height.equalTo(42)
            maker.width.equalTo(self.areaCodeView.displayWidth())
        }

        self.contentView.addSubview(self.mobileField)
        self.mobileField.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.areaCodeView.snp.right)
            maker.trailing.equalToSuperview().offset(-25)
            maker.top.bottom.equalTo(self.areaCodeView)
        }

        self.contentView.addSubview(self.passwordField)
        self.passwordField.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.areaCodeView)
            maker.top.equalTo(self.areaCodeView.snp.bottom).offset(18)
            maker.right.equalTo(self.mobileField)
            maker.height.equalTo(42)
        }

        self.contentView.addSubview(self.repeatField)
        self.repeatField.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.passwordField)
            maker.top.equalTo(self.passwordField.snp.bottom).offset(18)
            maker.height.equalTo(42)
        }

        self.contentView.addSubview(self.codeField)
        self.codeField.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.repeatField)
            maker.top.equalTo(self.repeatField.snp.bottom).offset(18)
            maker.height.equalTo(42)
        }

        self.contentView.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.codeField)
            maker.top.equalTo(self.codeField.snp.bottom).offset(20)
            maker.height.equalTo(50)
            maker.bottom.equalToSuperview().offset(-100)
        }
    }

    // MARK: - Properties lazy load
    lazy var backgroundScrollView = UIScrollView().then({ $0.showsVerticalScrollIndicator = false })

    private lazy var contentView = UIView()

    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .xBlack(0.85)
        label.font = .sBold24
        label.text = Rlocalizable.resetNavigationTitle()
    }

    lazy var mobileField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.placeholder = Rlocalizable.loginMobileFieldPlaceholder()
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.isPhoneText = true
        textField.keyboardType = .numberPad
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 30)
        textField.rightViewMode = .whileEditing
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.btnTextFieldClear(), for: .normal)
    }

    lazy var passwordField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.placeholder = Rlocalizable.commonPassWordFieldPlaceholder()
        textField.returnKeyType = .next
        textField.tintColor = .black
        textField.isSecureTextEntry = true
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 30)
        textField.rightViewMode = .always
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.iconPasswordInvisiable(), for: .selected)
        textField.visiButton.setImage(R.image.iconPasswordVisiable(), for: .normal)
        textField.visiButton.isSelected = true
        textField.enablesReturnKeyAutomatically = true
    }

    lazy var repeatField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.tintColor = .black
        textField.placeholder = Rlocalizable.commonPassWordFieldAgainPlaceholder()
        textField.returnKeyType = .next
        textField.isSecureTextEntry = true
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 30)
        textField.rightViewMode = .always
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        textField.visiButton.setImage(R.image.iconPasswordInvisiable(), for: .selected)
        textField.visiButton.setImage(R.image.iconPasswordVisiable(), for: .normal)
        textField.visiButton.isSelected = true
        textField.enablesReturnKeyAutomatically = true
    }

    lazy var codeField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.tintColor = .black
        textField.placeholder = Rlocalizable.commonCodeFieldPlaceholder()
        textField.keyboardType = .numberPad
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 150)
        textField.rightViewMode = .always
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 150, height: 30)
        textField.visiButton.titleLabel?.font = .xRegular(14)
        textField.visiButton.setTitleColor(.xDFA450, for: .normal)
        textField.visiButton.setTitleColor(.xCACACA, for: .disabled)
        textField.visiButton.setTitle(Rlocalizable.commonCodeButtonTitle(), for: .normal)
        textField.visiButton.contentHorizontalAlignment = .right
        if #available(iOS 12.0, *) {
            textField.textContentType = .oneTimeCode
        }
    }

    lazy var confirmButton = QButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(16)
        button.setTitleColor(.white, for: .normal)
        button.jk_backgroundColor(.x187641, for: .normal)
        button.jk_backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
        button.setTitle("确 定", for: .normal)
    }

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.lineColor = .xBlack(0.08)
        view.lineWidth = 0.5
        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            self?.viewModel.areaCode = code
        }).disposed(by: self.rx.disposeBag)
    }

}
