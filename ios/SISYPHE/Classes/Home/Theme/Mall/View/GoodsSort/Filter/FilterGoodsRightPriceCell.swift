//
//  FilterGoodsRightPriceCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit

class FilterGoodsRightPriceCell: UICollectionViewCell {
    
    var editLowAccomplishBlock: FunctionParam?

    var editHighLowAccomplishBlock: FunctionParam?

    let kFilterNumberInputAllow = "0123456789"

    let limitation = 8
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        
        contentView.backgroundColor = UIColor.adapterColor("#FFFFFF")
        contentView.addSubview(lowerTextField)
        contentView.addSubview(lineView)
        contentView.addSubview(highTextField)
        
        lowerTextField.snp.makeConstraints {make in
            make.left.top.bottom.equalTo(contentView)
        }
        
        lineView.snp.makeConstraints {make in
            make.centerY.equalTo(lowerTextField)
            make.left.equalTo(lowerTextField.snp.right).offset(18)
            make.size.equalTo(CGSize(width: 16, height: 1))
        }
        
        highTextField.snp.makeConstraints {make in
            make.centerY.equalTo(lowerTextField)
            make.left.equalTo(lineView.snp.right).offset(18)
            make.right.equalTo(contentView.snp.right).offset(-16)
            make.size.equalTo(lowerTextField.snp.size)
        }
        
    }
    
    lazy var lineView  = UIView().then { view in
        view.backgroundColor = .x999999
    }
    
    lazy var highTextField  = UITextField().then { textField in
        textField.font = .xRegular(11.fit)
        textField.backgroundColor = .xF0F0F0
        textField.textColor = .black
        textField.placeholder = "最高价"
        textField.layer.cornerRadius = 14
        textField.textAlignment = .center
        textField.delegate = self
        textField.keyboardType = .numberPad
    }
    
    lazy var lowerTextField = UITextField().then { textField in
        textField.font = .xRegular(11.fit)
        textField.backgroundColor = .xF0F0F0
        textField.textColor = .black
        textField.placeholder = "最低价"
        textField.layer.cornerRadius = 14
        textField.textAlignment = .center
        textField.delegate = self
        textField.keyboardType = .numberPad
    }
   
}

extension FilterGoodsRightPriceCell: UITextFieldDelegate {
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        var canEnable = false
        let currentLength = textField.text?.count ?? 0 // 当前长度
        if (range.length + range.location > currentLength) {
            canEnable = false
        } else {
            let newLength = currentLength + string.count - range.length
            // 加上输入的字符之后的长度
            canEnable = newLength <= limitation ? true : false
        }
        // 只能输数字
        let filterCharacter = CharacterSet(charactersIn: kFilterNumberInputAllow)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == "" && canEnable
    }
    
    func textFieldDidEndEditing(_ textField: UITextField) {
        
        if Int(lowerTextField.text ?? "") ?? 0 > Int(highTextField.text ?? "") ?? 0 && !(highTextField.text ?? "").isEmpty && !(lowerTextField.text ?? "").isEmpty {
            let high = highTextField.text
            let lower = lowerTextField.text
            lowerTextField.text = high
            highTextField.text = lower
        }
        
        self.editLowAccomplishBlock?(lowerTextField.text ?? "")
        self.editHighLowAccomplishBlock?(highTextField.text ?? "")
    }
    
}
