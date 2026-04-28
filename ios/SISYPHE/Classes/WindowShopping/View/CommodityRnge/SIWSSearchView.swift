//
//  SIWSSearchView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

protocol SIWSSearchViewDelegate: AnyObject {
    func textFieldDidEndEditing(_ text: String)
}

class SIWSSearchView: UIView {

    public weak var delegate: SIWSSearchViewDelegate?

    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.search).si.imageWithTintColor(color: .color_text_icon_black_4)
        return view
    }()

    private lazy var textField: UITextField = {
        let textField = UITextField()
        textField.tintColor = PrimaryColor.primary_green
        textField.enablesReturnKeyAutomatically = false
        textField.attributedPlaceholder = NSAttributedString(string: "搜索活动内商品", attributes: [.foregroundColor: UIColor.color_text_icon_black_5])
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
        textField.font = .font_label_02_400()
        textField.textColor = .color_text_icon_black_1
        textField.delegate = self
        return textField
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        addSubview(textField)
        textField.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

extension SIWSSearchView: UITextFieldDelegate {
    func textFieldDidBeginEditing(_ textField: UITextField) {
        
    }
    
    func textFieldDidEndEditing(_ textField: UITextField) {
        self.delegate?.textFieldDidEndEditing(textField.text ?? "")
    }
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.resignFirstResponder()
        return true
    }
}
