//
//  CardInputPasswordTextField.swift
//  SISYPHE
//
//  Created by Link on 2022/5/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit

class CardInputPasswordTextField: CardInputTextField {

    let passwordEyeButton = UIButton().then { button in
        button.setImage(R.image.password_not_view(), for: .normal)
        button.setImage(R.image.password_view(), for: .selected)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.textField.isSecureTextEntry = true
        
        addSubview(passwordEyeButton)
        passwordEyeButton.snp.makeConstraints { make in
            make.width.height.equalTo(30)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-5)
        }
        
        passwordEyeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.passwordEyeButton.isSelected = !self.passwordEyeButton.isSelected
            self.textField.isSecureTextEntry = !self.passwordEyeButton.isSelected
        }).disposed(by: rx.disposeBag)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
