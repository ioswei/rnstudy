//
//  PersonBriefVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import UIKit

class PersonBriefVC: SBaseViewController {
    let contentMaxLenth: Int = 30
    lazy var briefTextView = UITextView().then { (textView) in
        textView.backgroundColor = .xFAFAFA
        textView.borderColor = UIColor(hex: 0xC1C1C1)!
        textView.borderWidth = 0.5
        textView.cornerRadius = 8
        textView.font = .xRegular(14)
        textView.textContainerInset = UIEdgeInsets(top: 10, left: 14, bottom: 10, right: 14)
        textView.returnKeyType = .done
        textView.delegate = self
        textView.text = PersonalInfo.instance.displayMessage
        textView.rx.text.orEmpty.subscribe(onNext: { [weak self] (text) in
            guard let self = self else { return }
            self.placeholderLabel.isHidden = text.count > 0
            var content = text.trimmingCharacters(in: .whitespaces)
            content = content.replacingOccurrences(of: "\n", with: "")
            if content.isEmpty || PersonalInfo.instance.displayMessage == content {
                self.customNavBarView.rightButton.isEnabled = false
            } else {
                self.customNavBarView.rightButton.isEnabled = text.count > 0
            }
        }).disposed(by: self.rx.disposeBag)

        textView.addSubview(self.placeholderLabel)
        self.placeholderLabel.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(10)
            maker.leading.equalToSuperview().offset(14)
            maker.trailing.equalToSuperview().offset(-14)
        }
    }

    lazy var placeholderLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = UIColor(hex: 0xC1C1C1)!
        label.text = "有趣的个人简介会更吸引更多粉丝哦…"
        label.isHidden = PersonalInfo.instance.displayMessage.count > 0
    }

    lazy var amountLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = UIColor.x999999
        label.text = "\(PersonalInfo.instance.displayMessage.count)/30"
    }

    let viewModel = QPersonVModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.briefTextView.resignFirstResponder()
    }

    override func rightAction() {
        let content = self.briefTextView.text.trimmingCharacters(in: .whitespaces)
        self.viewModel.updateUserBrief(content)
    }
    
    func viewLayout() {
        self.customNavBarView.rightTitle = "保存"
        self.customTitle = "修改个人简介"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.briefTextView)
        self.briefTextView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalTo(NavBarHeight+16)
            maker.height.equalTo(150)
        }

        self.view.addSubview(self.amountLabel)
        self.amountLabel.snp.makeConstraints { (maker) in
            maker.right.equalTo(self.briefTextView)
            maker.top.equalTo(self.briefTextView.snp.bottom).offset(4)
        }
    }

    func bind() {
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self =  self else { return }
            switch action {
            case .next:
                self.leftAction()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
}

extension PersonBriefVC: UITextViewDelegate {
    func textViewDidChange(_ textView: UITextView) {
        // 过滤高亮
        let markedTextRange = textView.markedTextRange
        if markedTextRange != nil {
            return
        }
        guard let text = textView.text else { return }
        
        
        let len = text.utf16.count
        if len > contentMaxLenth {
            self.amountLabel.text = "30/30"
            textView.text = String(text.prefix(contentMaxLenth))
        } else {
            self.amountLabel.text = "\(len)" + "/30"
        }
        
        self.placeholderLabel.isHidden = textView.hasText
        
    }


}
