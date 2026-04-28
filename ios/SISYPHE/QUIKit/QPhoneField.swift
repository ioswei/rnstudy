//
//  QPhoneField.swift
//  SISYPHE
//
//  Created by sy.best on 2024/3/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QPhoneField: QTextField {
    var isChina = true {
        didSet {
            if isChina, #available(iOS 13.0, *) {
                /// 86
                phoneFormat(self)
            } else {
                text = text?.replacingOccurrences(of: " ", with: "")
            }
        }
    }
    
//    /// 是否是密码登陆，只有密码登陆不适用改逻辑（086地区下，输入11位手机号按钮才高亮（“验证码登录 ，修改密码 ，绑定手机号”页面）
//    var isPasswordLogin = false {
//        didSet {
//            super.dismissFocusUpdateProgressBorder()
//        }
//    }
    
    /// 更改前字符串
    var phoneContent = ""
    var targetPosition = 0 // 光标位置
    /// 是否在中间删除，破坏了格式
    var isCenterChange = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.delegate = self
        addTarget(self, action: #selector(textDidChange), for: .editingChanged)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func focusUpdateProgressBorder() {
        if let text = text {
            if text.withoutSpacesAndNewLines.count > 0 {
                rightViewMode = .always
            } else {
                rightViewMode = .never
            }
        }
        super.focusUpdateProgressBorder()
//        if isPasswordLogin || !isChina {
//            super.focusUpdateProgressBorder()
//        } else {
//            jugeFocusUpdateProgressBorder(text: self.text ?? "")
//        }
    }

    override func dismissFocusUpdateProgressBorder() {
        rightViewMode = .never
        super.dismissFocusUpdateProgressBorder()
    }
    
//    /// 判断是否关闭弹窗
//    func jugeFocusUpdateProgressBorder(text: String) {
//        if !isPasswordLogin && isChina{
//            if text.withoutSpacesAndNewLines.count == 11 {
//                super.focusUpdateProgressBorder()
//            } else {
//                super.dismissFocusUpdateProgressBorder()
//            }
//        }
//    }
    
    @objc func textDidChange(textFiled: UITextField) {
        if let text = textFiled.text {
            if text.withoutSpacesAndNewLines.count > 0 {
                rightViewMode = .always
            } else {
                rightViewMode = .never
            }
//            jugeFocusUpdateProgressBorder(text: text)
        }
    }
}

extension QPhoneField: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if self == textField && isChina {
            let text = textField.text ?? ""
            phoneContent = text
            let result = (text as NSString).replacingCharacters(in: range, with: string)
            isCenterChange = !isFormart(result)
            if text.count >= 13 && string.count > 0 {
                return false
            }
        }
        return true
    }
    
    func textFieldDidChangeSelection(_ textField: UITextField) {
        if isChina {
            if !isFormart(textField.text ?? "") {
                /// 获取当前光标位置
                if let start = textField.selectedTextRange?.start {
                    targetPosition = textField.offset(from: textField.beginningOfDocument, to: start)
                }
                textField.text = isPhone(textField.text ?? "")
                return
            }
            phoneFormat(textField)
            phoneContent = textField.text ?? ""
            isCenterChange = false
        }
    }
    
    func phoneFormat(_ textField: UITextField) {
        let text = textField.text ?? ""
        if text.isEmpty {
            return
        }
        var editFlag = false // 是否执行删除操作
        if text.count < phoneContent.count {
            editFlag = true
        }
        
        if !isCenterChange {
            if let start = textField.selectedTextRange?.start {
                targetPosition = textField.offset(from: textField.beginningOfDocument, to: start)
            }
        }
        
        if !isFormart(text) {
            textField.text = isPhone(text)
        }
        var currentPosition = targetPosition
        if editFlag {
            if currentPosition == 4 || currentPosition == 9 {
                currentPosition -= 1
            }
        } else {
            if currentPosition == 4 || currentPosition == 9 {
                currentPosition += 1
            }
        }
        if currentPosition == targetPosition && !isCenterChange {
            return
        }
        let nowPosition = textField.position(from: textField.beginningOfDocument, offset: currentPosition)
        
        if let beginPosition = nowPosition {
            textField.selectedTextRange = textField.textRange(from: beginPosition, to: beginPosition)
        } // 设置光标位置
    }
    
    /// 将字符串格式化344
    /// - Parameter str: 字符串
    /// - Returns: 格式化结果
    func isPhone(_ str: String) -> String {
        var phone = str.replacingOccurrences(of: " ", with: "")
        switch phone.count {
        case 4 ... 7:
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 3))
        case 8 ... 11:
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 7))
            phone.insert(" ", at: phone.index(phone.startIndex, offsetBy: 3))
        default:
            break
        }
        return phone
    }
    
    /// 判断是否为正常344
    /// - Parameter str: 字符串
    /// - Returns: 结果
    func isFormart(_ str: String) -> Bool {
        let strs = str.components(separatedBy: " ")
        if strs.count == 1 {
            return strs.first?.count ?? 0 < 4
        }
        if strs.count == 2 {
            return strs.first?.count == 3 && (strs.last?.count ?? 0) < 5
        }
        if strs.count == 3 {
            return strs.first?.count == 3 && strs[1].count == 4
        }
        return true
    }
}
