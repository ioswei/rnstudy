//
//  ConfirmOrderRemarkView.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class ConfirmOrderRemarkView: QModalView {
    
    private lazy var confirmButton = UIButton().then { button in
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.xCCCCCC, for: .disabled)
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确 定", for: .normal)
        button.isEnabled = true
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.resultClosure?(self.textView.text)
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var dismissButton = UIButton().then { button in
        let image = EFIconFontSisypheTool.imageIconFont(.iconDelete, 24, .black)
        button.setImage(image, for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    
    private let placeholderLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .xCCCCCC
        label.text = "选填，付款后商家可见"
    }
    
    private lazy var textView = UITextView().then { textView in
        textView.borderColor = .xCCCCCC
        textView.borderWidth = 0.5
        textView.cornerRadius = 4
        textView.font = .xLight(14)
        textView.textColor = .black
        textView.tintColor = .x046626
        textView.textContainerInset = UIEdgeInsets(top: 12, left: 6, bottom: 12, right: 6)
        
    }
    
    private let countLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.text = "0/100"
    }
    
    var resultClosure: ((String) -> Void)?
    
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 330 + (QiPhoneX ? 40 : 16)
        self.titleLabel.text = "订单备注"
        self.titleLabel.snp.remakeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(14)
            make.height.equalTo(24)
        }
        self.backView.addSubviews([
            self.dismissButton, self.confirmButton,
            self.textView, self.placeholderLabel, self.countLabel
        ])
        self.dismissButton.snp.makeConstraints { make in
            make.top.trailing.equalToSuperview()
            make.size.equalTo(CGSize(width: 46, height: 54))
        }
        self.textView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(24)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(124)
        }
        self.placeholderLabel.snp.makeConstraints { make in
            make.left.top.equalTo(self.textView).offset(12)
            make.height.equalTo(20)
        }
        self.countLabel.snp.makeConstraints { make in
            make.right.equalTo(self.textView)
            make.top.equalTo(self.textView.snp.bottom).offset(4)
            make.height.equalTo(17)
        }
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
            make.height.equalTo(44)
        }
        self.bind()
    }

    private func bind() {
        QNotification.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: self.rx.deallocating)
            .subscribe(onNext: { [weak self] notification in
                guard let value = notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey],
                      let rect = (value as? NSValue)?.cgRectValue
                else { return }
                let ty: CGFloat = {
                    if rect.origin.y < QHeightScreen {
                        return QiPhoneX ? -rect.height + 24 : -rect.height
                    }
                    return 0
                }()
                self?.backView.transform.ty = ty
            }).disposed(by: self.rx.disposeBag)
        self.textView.rx.text.orEmpty
            .subscribe(onNext: { [weak self] text in
                guard let `self` = self else { return }
//                self.confirmButton.isEnabled = !text.isEmpty
                self.placeholderLabel.isHidden = !text.isEmpty
                if text.utf16.count > 100 {
                    if self.textView.selectedRange.length == 0 {
                        self.textView.text = String(text.prefix(100))
                    }
                }
                self.countLabel.text = "\(min(100, text.utf16.count))/100"
            }).disposed(by: self.rx.disposeBag)
    }
    
}
