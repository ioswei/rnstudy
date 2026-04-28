//
//  SelectedThemeView.swift
//  SISYPHE
//
//  Created by Link on 2022/4/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SelectedThemeView: UIView {
    
    var title = "" {
        didSet {
            selectContentLabel.text = title
        }
    }
    
    lazy var foldButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "展开", fontColor: .black)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowUp, 12), for: .normal)
        
        button.setTitle("收起", for: .selected)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 12), for: .selected)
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
        foldButton.imagePosition(at: .right, space: 4)
        
        selectTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerY.equalToSuperview()
        }
        
        selectContentLabel.snp.makeConstraints { make in
            make.left.equalTo(selectTitleLabel.snp.right)
            make.right.equalTo(foldButton.snp.left).offset(4)
            make.centerY.equalToSuperview()
        }
        
        let lineView = UIView().then { lineView in
            lineView.backgroundColor = .xC1C1C1
        }
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xF5F5F5
        self.cornerRadius = 20
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
