//
//  SIPasswordField.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/5/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIPasswordField: QTextField {
    /// 清除按钮
    lazy var clearButton = UIButton().then {
        $0.isHidden = true
        $0.setImage(R.image.btnTextFieldClear(), for: .normal)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(clearButton)
        addTarget(self, action: #selector(textDidChange), for: .editingChanged)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func focusUpdateProgressBorder() {
        super.focusUpdateProgressBorder()
        jugeIsShowClearButton()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        clearButton.snp.remakeConstraints { make in
            make.right.equalTo(-26)
            make.top.bottom.equalToSuperview()
            make.width.equalTo(26)
        }
    }
    
    override func dismissFocusUpdateProgressBorder() {
        super.dismissFocusUpdateProgressBorder()
        clearButton.isHidden = true
    }
    
    @objc func textDidChange(textFiled: UITextField) {
        jugeIsShowClearButton()
    }
    
    func jugeIsShowClearButton() {
        if let text = text {
            if text.withoutSpacesAndNewLines.count > 0 {
                clearButton.isHidden = false
            } else {
                clearButton.isHidden = true
            }
        }
    }
}
