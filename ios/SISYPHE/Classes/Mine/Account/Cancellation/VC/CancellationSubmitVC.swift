//
//  CancellationSubmitVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class CancellationSubmitVC: SBaseViewController {
    
    lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.backgroundColor = .xF7F7F7
        scrollView.alwaysBounceVertical = true
        scrollView.showsVerticalScrollIndicator = false
        let reasonView = CancellationTipTitleView()
        reasonView.tipLabel.text = "请填写注销原因"
        scrollView.addSubview(reasonView)
        reasonView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(8)
            make.width.equalToSuperview()
            make.height.equalTo(38)
        }
        scrollView.addSubview(self.textView)
        self.textView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(reasonView.snp.bottom)
            make.height.equalTo(150)
        }
        scrollView.addSubview(self.countLabel)
        self.countLabel.snp.makeConstraints { make in
            make.right.equalTo(self.textView)
            make.top.equalTo(self.textView.snp.bottom).offset(4)
            make.height.equalTo(20)
        }
        let infoView = CancellationTipTitleView()
        infoView.tipLabel.text = "请验证你的身份信息"
        scrollView.addSubview(infoView)
        infoView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.textView.snp.bottom).offset(45)
            make.height.equalTo(44)
        }
        let phoneLabel = UILabel()
        phoneLabel.font = .xRegular(14)
        phoneLabel.textColor = .black
        phoneLabel.text = "\(SiSYPHEAuth.areaCode.displayText)  \(SiSYPHEAuth.encryptedMobile)"
        scrollView.addSubview(phoneLabel)
        phoneLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalTo(infoView.snp.bottom).offset(6)
            make.height.equalTo(26)
        }
        let separator = UIView()
        separator.backgroundColor = .xF0F0F0
        scrollView.addSubview(separator)
        separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(phoneLabel.snp.bottom).offset(6)
            make.height.equalTo(0.5)
        }
        scrollView.addSubview(self.codeField)
        self.codeField.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(separator.snp.bottom)
            make.height.equalTo(49)
            make.bottom.equalToSuperview().offset((QiPhoneX ? -46 : -16) - 60)
        }
    }
    lazy var textView = UITextView().then { textView in
        textView.cornerRadius = 8
        textView.borderWidth = 0.5
        textView.borderColor = UIColor(hex: 0xC1C1C1)
        textView.backgroundColor = .xF7F7F7
        textView.font = .xRegular(14)
        textView.textColor = .x333333
        textView.returnKeyType = .done
        textView.delegate = self
    }
    lazy var countLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "0/200"
    }
    lazy var codeField = QTextField().then { (textField) in
        textField.font = .xRegular(14)
        textField.tintColor = .black
        textField.placeholder = R.string.localizable.commonCodeFieldPlaceholder()
        textField.keyboardType = .numberPad
        textField.setPlaceHolderTextColor(.xCACACA)
        textField.bottomBorderHeight = 0.5
        textField.bottomBorder.backgroundColor = .xF0F0F0
        textField.textInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 150)
        textField.rightViewMode = .always
        textField.delegate = self
        textField.visiButton.frame = CGRect(x: 0, y: 0, width: 150, height: 30)
        textField.visiButton.titleLabel?.font = .xRegular(14)
        textField.visiButton.setTitleColor(.x046626, for: .normal)
        textField.visiButton.setTitleColor(.xCACACA, for: .disabled)
        textField.visiButton.setTitle(R.string.localizable.commonCodeButtonTitle(), for: .normal)
        textField.visiButton.contentHorizontalAlignment = .right
        textField.visiButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.viewModel.requestSMSCode()
        }).disposed(by: self.rx.disposeBag)
        if #available(iOS 12.0, *) {
            textField.textContentType = .oneTimeCode
        }
    }
    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确认", for: .normal)
        button.addTarget(self, action: #selector(submitCancellation), for: .touchUpInside)
    }
    
    let contentMaxLenth = 200
    let viewModel = CancellationViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.title = "注销账号"
        self.view.addSubview(self.scrollView)
        self.scrollView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.view.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -46 : -16)
            make.height.equalTo(44)
        }
        self.bind()
    }
    
    func bind() {
        Observable.combineLatest(
            self.textView.rx.text.orEmpty.map({ $0.isEmpty }),
            self.codeField.rx.text.orEmpty.map({ $0.count == 6 })
        ).map({ !$0 && $1 }).bind(to: self.confirmButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        self.viewModel.codeButtonTitle.map({ !$0.contains("s") })
            .bind(to: self.codeField.visiButton.rx.isEnabled).disposed(by: self.rx.disposeBag)
        
        self.viewModel.codeButtonTitle.bind(to: self.codeField.visiButton.rx.title()).disposed(by: self.rx.disposeBag)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .next:
                self?.viewModel.rejectionPresented = false
                guard var viewControllers = self?.navigationController?.viewControllers else { return }
                viewControllers.removeLast()
                viewControllers.removeAll(where: { $0.isKind(of: CancellationChecklistVC.self) || $0.isKind(of: CancellationRetainVC.self) })
                viewControllers.append(CancellationApplySuccessVC())
                self?.navigationController?.setViewControllers(viewControllers, animated: true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    @objc func submitCancellation() {
        self.viewModel.submitCancellation(reason: self.textView.text, smsCode: self.codeField.text ?? "")
    }

}

extension CancellationSubmitVC: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let target = NSString(string: textField.text ?? "").replacingCharacters(in: range, with: string)
        return target.count <= 6
    }
}

extension CancellationSubmitVC: UITextViewDelegate {
    func textViewDidChange(_ textView: UITextView) {
        guard let text = textView.text else { return }
        if self.contentMaxLenth > 0 && text.count > contentMaxLenth {
            let endIndex = text.index(text.startIndex, offsetBy: self.contentMaxLenth)
            textView.text = String(text[..<endIndex])
            undoManager?.removeAllActions()
            return
        }
        self.countLabel.text = "\(textView.text.count)/\(self.contentMaxLenth)"
    }

    func textView(_ textView: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
        if text == "\n" {
            textView.resignFirstResponder()
            return false
        }

        let primaryLanguage = textView.textInputMode?.primaryLanguage
        if primaryLanguage == "zh-Hans" {
            if let markedRange = textView.markedTextRange,
               textView.position(from: markedRange.start, offset: 0) != nil {
                let location = textView.offset(from: textView.beginningOfDocument, to: markedRange.start)
                return location < contentMaxLenth
            }
        }
        let target = NSString(string: textView.text).replacingCharacters(in: range, with: text)
        return target.count <= contentMaxLenth
    }
}
