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
import SiSYPHEUIKit
import UIKit
import IQKeyboardManagerSwift

class QNicknameVC: SBaseViewController {
    
    private var viewModel: QNicknameVModel!
    
    lazy var markLabel: UILabel = {
        let label = UILabel()
        label.text = "限制1-15个字符"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_05_500()
        return label
    }()
    
    // MARK: - lazy properties
    lazy var nameField: QTextField = {
        let view = QTextField()
        view.attributedPlaceholder = NSAttributedString(string: R.string.localizable.personNickTitle(),
                                                        attributes: [.font: UIFont.xRegular(14),
                                                                     .foregroundColor: UIColor(hex: 0xc1c1c1)!])
        view.backgroundColor = .white
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.rightViewMode = .whileEditing
        view.returnKeyType = .done
        view.bottomBorder.isHidden = true
        view.tintColor = .x046626
        view.textInsets = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        view.rightInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 16)
        view.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        view.visiButton.setImage(R.image.ic_close_2(), for: .normal)
        return view
    }()
    
    // MARK: - system
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        self.nameField.becomeFirstResponder()
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.nameField.resignFirstResponder()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
        self.nameField.text = SiSYPHEAuth.userModel?.nickName
        self.view.layoutIfNeeded()
    }
    
    override func rightAction() {
        self.viewModel.applyModifyNickname()
        self.nameField.resignFirstResponder()
    }
    
    //MARK: - bindViewModel
    func bindViewModel() {
        self.viewModel = QNicknameVModel(
            nickSer: nameField.rx.textInput
        )
        
        self.viewModel.nickValid.asObservable().bind(to: self.customNavBarView.rightButton.rx.isEnabled).disposed(by: rx.disposeBag)
        self.nameField.visiButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.nameField.clear()
            self?.viewModel.nameText.accept("")
            self?.customNavBarView.rightButton.isEnabled = false
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.nameField.rx.text.orEmpty.subscribe(onNext: { [weak self] (text) in
            guard let self = self else { return }
            if text.hasPrefix(" ") || (text.hasPrefix(" ") && text.hasSuffix(" ")) {
                return
            }
            var content = text.trimmingCharacters(in: .whitespaces)
            content = content.replacingOccurrences(of: "\n", with: "")
            if content.isEmpty ||  content == SiSYPHEAuth.userModel?.nickName {
                self.customNavBarView.rightButton.isEnabled = false
            } else {
                self.customNavBarView.rightButton.isEnabled = text.count > 0
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.leftAction()
        }).disposed(by: self.rx.disposeBag)
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = R.string.localizable.personNickTitle()
        self.customNavBarView.rightTitle = "保存"
        self.view.addSubview(self.nameField)
        self.nameField.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(NavBarHeight+12)
            maker.height.equalTo(48)
        }
        
        view.addSubview(markLabel)
        markLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.top.equalTo(nameField.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
    }
    
    
}
