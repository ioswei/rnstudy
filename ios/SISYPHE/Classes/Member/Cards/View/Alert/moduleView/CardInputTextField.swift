//
//  CardInputTextField.swift
//  SISYPHE
//
//  Created by Link on 2022/4/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

let kNumberInputAllow = "0123456789"
let kNumberStringInputAllow = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

enum InputContentType: Int {
    case number
    case numberString
}
class CardInputTextField: UIView {
    var text: String? {
        set {
            textField.text = newValue
        }
        get {
            return textField.text
        }
    }
    
    /// 允许输入的内容
    var inputType:InputContentType = .number {
        didSet{
            if inputType == .numberString {
                allowInputCharacters = kNumberStringInputAllow
            }else{
                allowInputCharacters = kNumberInputAllow
            }
        }
    }
    
    /// 允许输入字符
    var allowInputCharacters = kNumberInputAllow
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(textField)
        textField.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var textField = UITextField().then { textField in
        textField.font = .xRegular(12)
        textField.textColor = .black
        textField.cornerRadius = 4
        textField.borderWidth = 0.5
        textField.borderColor = UIColor.xC1C1C1
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 12))
        textField.leftView = leftView
        textField.delegate = self
        textField.leftViewMode = .always
    }
    
    /// 是否可以交互样式
    /// - Parameter enable: true 可以交互       false 不可交互
    func enableTextField(enable: Bool) {
        textField.isUserInteractionEnabled = enable
        if enable == true {
            textField.textColor = .black
            textField.backgroundColor = .white
        } else {
            textField.textColor = .x999999
            textField.backgroundColor = .xFAFAFA
        }
    }
}

extension CardInputTextField: UITextFieldDelegate {
    /// 只能输数字
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let filterCharacter = CharacterSet(charactersIn: allowInputCharacters)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
}
