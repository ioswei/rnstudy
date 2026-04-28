//
//  QModifyMobileVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import UIKit
import RxCocoa



class QModifyMobileVC: SBaseViewController {

    private var viewModel = QModedifyMobileVModel()
    ///更换新手机是否需要输入
    var isNew = false

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
    }

    // MARK: - bindViewModel
    func bindViewModel() {
        viewModel.isNew = isNew
        self.viewModel.mobile.accept(self.isNew ? "" : SiSYPHEAuth.encryptedMobile)

        let input = QModedifyMobileVModel.Input(
            mobile: mobileField.rx.text.orEmpty.asObservable(),
            code: codeField.rx.text.orEmpty.asObservable(),
            codeButtonTap: codeField.visiButton.rx.tap.asObservable(),
            registButtonTap: confirmButton.rx.tap.asObservable()
        )

        let output = viewModel.transform(input)
        (mobileField.rx.textInput <-> viewModel.mobile).disposed(by: self.rx.disposeBag)
        (codeField.rx.textInput <-> viewModel.code).disposed(by: self.rx.disposeBag)
        output.codeButtonEnable.bind(to: codeField.visiButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        self.viewModel.codeButtonTitle.bind(to: codeField.visiButton.rx.title(for: .normal)).disposed(by: rx.disposeBag)
        output.registButtonEnable.bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        viewModel.toastObject.subscribe(onNext: { (message) in
            QToast(message: message)
        }).disposed(by: rx.disposeBag)

        viewModel.refreshObject.asObservable().subscribe { [weak self] (_) in
            guard let self = self else { return }
            if self.isNew {
                let phone = self.viewModel.mobile.value.withoutSpacesAndNewLines
                SiSYPHEAuth.userModel?.accountResponse?.phone = phone
                SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode = self.viewModel.areaCode
                SiSYPHEAuth.save()
                let safeVC = self.navigationController?.viewControllers.first(where: { $0.isKind(of: QSafeVC.self) })
                self.navigationController?.popToViewController(safeVC!, animated: true)
            } else {
                DispatchQueue.main.async {
                    let modifyVC = QModifyMobileVC()
                    modifyVC.isNew = true
                    modifyVC.viewModel.codeSign = self.viewModel.codeSign
                    QLink.link(modifyVC)
                }
            }
        }.disposed(by: rx.disposeBag)

    }

    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .white
        self.areaCodeView.isUserInteractionEnabled = self.isNew
        self.view.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(25)
            maker.top.equalToSuperview().offset(NavBarHeight+22)
        }

        self.view.addSubview(self.areaCodeView)
        self.areaCodeView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(36)
            maker.leading.equalToSuperview().offset(24)
            maker.height.equalTo(42)
            maker.width.equalTo(self.areaCodeView.displayWidth())
        }

        self.view.addSubview(self.mobileField)
        self.mobileField.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.areaCodeView.snp.right)
            maker.trailing.equalToSuperview().offset(-24)
            maker.top.bottom.equalTo(self.areaCodeView)
        }

        self.view.addSubview(self.codeField)
        self.codeField.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.mobileField.snp.bottom).offset(14)
            maker.left.equalTo(self.areaCodeView)
            maker.right.equalTo(self.mobileField)
            maker.height.equalTo(42)
        }

        self.view.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.codeField)
            maker.top.equalTo(self.codeField.snp.bottom).offset(20)
            maker.height.equalTo(50)
        }
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .xBlack(0.85)
        label.font = .sBold24
        label.text = R.string.localizable.safeModifyMobile()
    }

    lazy var mobileField = QTextField().then { (textField) in
        textField.isPhoneText = self.isNew
        textField.placeholder = R.string.localizable.loginMobileFieldPlaceholder()
        textField.setPlaceHolderTextColor(.xBlack(0.25))
        textField.textColor = .xBlack(0.85)
        textField.font = .xRegular(14)
        textField.keyboardType = .numberPad
        textField.textInsets = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 30)
        textField.returnKeyType = .next
        textField.clearButtonMode = .whileEditing
        textField.bottomBorder.backgroundColor = .xBlack(0.08)
        textField.bottomBorderHeight = 0.5
        textField.isUserInteractionEnabled = self.isNew
    }

    lazy var areaCodeView = PhoneAreaCodeView().then { (view) in
        view.areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland
        view.titleLabel.font = .xRegular(14.fit)
        view.lineColor = .xBlack(0.08)
        view.lineWidth = 0.5
        view.codeChangeSubject.subscribe(onNext: { [weak self] (code) in
            guard let self = self else { return }
            if self.viewModel.areaCode != code {
                self.viewModel.areaCode = code
                self.viewModel.mobile.accept("")
            }
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var codeField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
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
        button.si.backgroundColor(.x187641, for: .normal)
        button.si.backgroundColor(UIColor.x187641.withAlphaComponent(0.5), for: .disabled)
        let buttonTitle = self.isNew ? R.string.localizable.commonConfirmButtonTitle() : R.string.localizable.mobileNextButtonTitle()
        button.setTitle(buttonTitle, for: .normal)
    }
}
