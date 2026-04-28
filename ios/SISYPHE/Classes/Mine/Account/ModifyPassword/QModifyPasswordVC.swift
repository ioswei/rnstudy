//
//  QModifyPasswordVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import UIKit
import RxCocoa
import SiSYPHEUIKit


class QModifyPasswordVC: SBaseViewController {
    
    var passwordSetted = true
    
    private let viewModel = QModedifyPasswordVModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    // MARK: - bindViewModel
    func bindViewModel() {
        self.mobileField.text = "\(SiSYPHEAuth.encryptedMobile)"
        self.areaCodeView.areaCode = SiSYPHEAuth.areaCode

        let input = QModedifyPasswordVModel.Input(
            password: passwordField.rx.text.orEmpty.asObservable(),
            repetPassword: repeatField.rx.text.orEmpty.asObservable(),
            code: codeField.rx.text.orEmpty.asObservable(),
            codeButtonTap: codeField.visiButton.rx.tap.asObservable(),
            registButtonTap: confirmButton.rx.tap.asObservable()
        )

        let output = viewModel.transform(input)
        (passwordField.rx.textInput <-> viewModel.password).disposed(by: self.rx.disposeBag)
        (repeatField.rx.textInput <-> viewModel.repetPassword).disposed(by: self.rx.disposeBag)
        (codeField.rx.textInput <-> viewModel.code).disposed(by: self.rx.disposeBag)
        output.codeButtonEnable.bind(to: codeField.visiButton.rx.isEnabled).disposed(by: rx.disposeBag)
        self.viewModel.codeButtonTitle.bind(to: self.codeField.visiButton.rx.title()).disposed(by: self.rx.disposeBag)

        output.registButtonEnable.subscribe { [weak self] (valid) in
            self?.confirmButton.isUserInteractionEnabled = valid.element!
            self?.confirmButton.backgroundColor = valid.element! ? UIColor.x046626 : .xD9D9D9
        }.disposed(by: rx.disposeBag)
        output.passwordEqual.subscribe({ (show) in
            if !show.element! {
                SIToast.makeToast("两次输入的密码不一致", .warning)
            }
        }).disposed(by: rx.disposeBag)
        viewModel.toastObject.subscribe(onNext: { (message) in
            QToast(message: message)
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] (_) in
            SiSYPHEAuth.logoutClearConfig()
            DispatchQueue.main.async {
                self?.navigationController?.popToRootViewController(animated: true)
            }
        }).disposed(by: self.rx.disposeBag)

        self.mobileField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.navigationController?.pushViewController(QModifyMobileVC())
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
        self.view.backgroundColor = .white
        self.view.addSubview(self.backgroundScrollView)
        self.backgroundScrollView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }

        self.backgroundScrollView.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
            maker.width.equalTo(self.view)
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
        label.text = self.passwordSetted ? R.string.localizable.safeModifyPassword() : R.string.localizable.safeSetPassword()
    }

    lazy var mobileField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.placeholder = R.string.localizable.loginMobileFieldPlaceholder()
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.keyboardType = .numberPad
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 150)
        textField.rightViewMode = .always
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 150, height: 30)
        textField.visiButton.titleLabel?.font = .xRegular(14)
        textField.visiButton.setTitleColor(.xDFA450, for: .normal)
        textField.visiButton.setTitle(R.string.localizable.safeModifyMobile(), for: .normal)
        textField.delegate = self
    }

    lazy var passwordField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.tintColor = .black
        textField.placeholder = R.string.localizable.commonPassWordFieldPlaceholder()
        textField.returnKeyType = .next
        textField.isSecureTextEntry = true
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 30)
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
        textField.placeholder = R.string.localizable.commonPassWordFieldAgainPlaceholder()
        textField.returnKeyType = .next
        textField.isSecureTextEntry = true
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 30)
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
        textField.placeholder = R.string.localizable.commonCodeFieldPlaceholder()
        textField.keyboardType = .numberPad
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 150)
        textField.rightViewMode = .always
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 150, height: 30)
        textField.visiButton.titleLabel?.font = .xRegular(14)
        textField.visiButton.setTitleColor(.xDFA450, for: .normal)
        textField.visiButton.setTitleColor(.xCACACA, for: .disabled)
        textField.visiButton.setTitle(R.string.localizable.commonCodeButtonTitle(), for: .normal)
        textField.visiButton.contentHorizontalAlignment = .right
        if #available(iOS 12.0, *) {
            textField.textContentType = .oneTimeCode
        }
    }

    lazy var confirmButton = QButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xSemibold(14)
        button.setTitleColor(.white, for: .normal)
        button.si.backgroundColor(.x3B895E, for: .normal)
        button.si.backgroundColor(.xD8D8D8, for: .disabled)
        button.setTitle(R.string.localizable.safeModifyConfirm(), for: .normal)
    }

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.lineColor = .xBlack(0.08)
        view.lineWidth = 0.5
        view.isUserInteractionEnabled = false
    }

}

extension QModifyPasswordVC: UITextFieldDelegate {

    func textFieldShouldBeginEditing(_ textField: UITextField) -> Bool {
        return false
    }
}
