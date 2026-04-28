//
//  CodePassWordView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CodePassWordView: UIView {
    var completeBlock: ((String) -> Void)?
    var lastTextChangeBlcok: (() -> Void)?
    private var inputArray = [String]()
    private var forbidden = false
    
    lazy var codeFieldArray: [QTextField] = {
        var array = [QTextField]()
        for i in 0 ..< 6 {
            let textField = QTextField()
            textField.cornerRadius = 4
            textField.borderWidth = 0.5
            textField.borderColor = .xC1C1C1
            textField.tintColor = UIColor(hex: 0x048726)
            textField.font = .xMedium(16)
            textField.textAlignment = .center
            textField.keyboardType = .numberPad
            textField.tag = i
            textField.delegate = self
            textField.preDeleteAction = { [weak self] (field) in
                self?.handleTextFieldPreDeleteAction(field)
            }
            
            if i == 5 {
                textField.addTarget(self, action: #selector(lastTextChange), for: .editingChanged)
            }
            textField.textContentType = .oneTimeCode
            array.append(textField)
        }
        
        return array
    }()
    
    var isSecureTextEntry = true {
        didSet {
            for textField in codeFieldArray {
                textField.isSecureTextEntry = isSecureTextEntry
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        self.codeFieldArray.forEach({ self.addSubview($0) })
        for (index, textField) in self.codeFieldArray.enumerated() {
            textField.snp.makeConstraints { (maker) in
                maker.height.equalTo(35)
                if index == 0 {
                    maker.leading.bottom.top.equalToSuperview()
                } else {
                    let preField = self.codeFieldArray[index - 1]
                    maker.top.bottom.equalTo(preField)
                    maker.left.equalTo(preField.snp.right).offset(5.5)
                    maker.width.equalTo(preField)
                    if index == self.codeFieldArray.count - 1 {
                        maker.trailing.equalToSuperview()
                    }
                }
            }
        }
        
        let coverView = UIButton()
        coverView.addTarget(self, action: #selector(changeTextClick), for: .touchUpInside)
        addSubview(coverView)
        coverView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
    
    @objc func changeTextClick() {
        for (index, textField) in self.codeFieldArray.enumerated() {
            if index < self.codeFieldArray.count - 1 {
                if textField.isEmpty {
                    textField.becomeFirstResponder()
                    return
                }
            } else {
                textField.becomeFirstResponder()
            }
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func handleTextFieldPreDeleteAction(_ textField: UITextField) {
        if let currentText = textField.text, currentText.count > 0 {
            self.restoration()
            return
        }
        let index = textField.tag
        if index > 0 {
            self.codeFieldArray[index - 1].clear()
            self.codeFieldArray[index - 1].becomeFirstResponder()
            self.restoration()
        }
    }
    
    func failAnimation() {
        self.codeFieldArray.forEach {
            $0.bottomBorder.backgroundColor = .red
            let animation = CAKeyframeAnimation()
            animation.keyPath = "transform.translation.x"
            let s = 2
            animation.values = [-s, 0, s, 0, -s, 0, s, 0]
            animation.duration = 0.25
            animation.repeatCount = 1
            animation.isRemovedOnCompletion = true
            $0.bottomBorder.layer.add(animation, forKey: "shake")
        }
    }
    
    @objc func lastTextChange() {
        self.lastTextChangeBlcok?()
    }
    
    func restoration() {
        self.codeFieldArray.forEach({ $0.bottomBorder.backgroundColor = .xDFDFDF })
    }
    
    func signIn() {
        var smsCode = ""
        self.codeFieldArray.forEach {
            smsCode += $0.text ?? ""
        }
        self.completeBlock?(smsCode)
    }
    
    func setEmptyText() {
        for textField in codeFieldArray {
            textField.text = ""
        }
    }
    
    func getInputTextString() -> String {
        var smsCode = ""
        self.codeFieldArray.forEach {
            smsCode += $0.text ?? ""
        }
        return smsCode
    }
    
    /// 第一个框
    func firstBecomeResponse() {
        self.codeFieldArray.first?.becomeFirstResponder()
    }
    
    /// 最后一个框
    func lastBecomeResponse() {
        self.codeFieldArray.last?.becomeFirstResponder()
    }
}

extension CodePassWordView: UITextFieldDelegate {
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if string.components(separatedBy: CharacterSet.decimalDigits).joined().count > 0 {
            // 输入不全是数字
            return false
        }
        
        let source = NSString(string: textField.text ?? "")
        let target = source.replacingCharacters(in: range, with: string)
        if target.count == 0 {
            return true
        }
        
        if self.codeFieldArray.filter({ $0.isEmpty }).count == 0 {
            // 验证码已完全填充
            return false
        }
        
        if source.length == 0 {
            if target.count == 1 {
                self.inputArray.append(target)
                if !self.forbidden {
                    self.forbidden = true
                    DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                        if let emptyIndex = self.codeFieldArray.firstIndex(where: { $0.isEmpty }) {
                            let emptyCount = self.codeFieldArray.count - emptyIndex
                            for index in 0 ..< min(emptyCount, self.inputArray.count) {
                                let field = self.codeFieldArray[index + emptyIndex]
                                field.text = self.inputArray[index]
                            }
                        }
                        if let emptyField = self.codeFieldArray.first(where: { $0.isEmpty }) {
                            emptyField.becomeFirstResponder()
                        } else {
                            self.codeFieldArray.last?.becomeFirstResponder()
                            self.signIn()
                        }
                        self.forbidden = false
                        self.inputArray.removeAll()
                    }
                }
            } else {
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(1)) {
                    for (index, codeField) in self.codeFieldArray.enumerated() {
                        codeField.clear()
                        if index < target.count {
                            let character = target.charactersArray[index]
                            codeField.text = String(character)
                        }
                    }
                    DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(5)) {
                        if target.count < self.codeFieldArray.count {
                            self.codeFieldArray[target.count].becomeFirstResponder()
                        } else {
                            self.codeFieldArray.last?.becomeFirstResponder()
                            self.signIn()
                        }
                    }
                }
            }
        }
        
        return false
    }
}

