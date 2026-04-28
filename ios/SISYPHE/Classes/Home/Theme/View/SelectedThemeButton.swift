//
//  SelectedThemeView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class SelectedThemeButton: UIButton {
    var isChildCategory: Bool = false {
        didSet {
            if self.isChildCategory {
                self.selectTitleLabel.textColor = UIColor(hex: 0x9A5913)
                self.selectContentLabel.textColor = UIColor(hex: 0x9A5913)
            } else {
                self.selectTitleLabel.textColor = .x046626
                self.selectContentLabel.textColor = .x046626
            }
        }
    }
    var title = "" {
        didSet {
            selectContentLabel.text = title
        }
    }
    
    override var isSelected: Bool {
        set{
            foldButton.isSelected = newValue
        }
        get{
            return foldButton.isSelected
        }
    }
    
    lazy var foldButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "展开", fontColor: .black)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 14), for: .normal)
        button.isUserInteractionEnabled = false
        button.setTitle("收起", for: .selected)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowUp, 14), for: .selected)
    }
    
    lazy var selectTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "已选择：", fontColor: .x046626)
    }
    
    lazy var selectContentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12), title: "", fontColor: .x046626)
    }
    
    func layoutUI() {
        addSubviews([foldButton, selectTitleLabel, selectContentLabel])
        foldButton.snp.makeConstraints { make in
            make.right.equalTo(-10)
            make.centerY.height.equalToSuperview()
            make.width.equalTo(42)
        }
        foldButton.si.imagePosition(at: .right, space: 4)
        
        selectTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerY.equalToSuperview()
            make.width.equalTo(48.5)
        }
        
        selectContentLabel.snp.makeConstraints { make in
            make.left.equalTo(selectTitleLabel.snp.right)
            make.right.equalTo(foldButton.snp.left).offset(-2)
            make.centerY.equalToSuperview()
        }
        
        let lineView = UIView().then { lineView in
            lineView.backgroundColor = .xF0F0F0
        }
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(0.6)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)

        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
