//
//  HistoryTopCalendarView.swift
//  SISYPHE
//
//  Created by Link on 2022/5/9.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class HistoryTopCalendarView: UIView {
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(16), title: "2022年4月", fontColor: .x333333)
    }
    
    lazy var leftButton = NoHighlightButton().then { button in
        button.backgroundColor = .xF0F0F0
        button.cornerRadius = 12
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowLeft, 16, .black), for: .normal)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowLeft, 16, .adapterColor("#CDCDCD")), for: .disabled)
        button.borderColor = UIColor.adapterColor("#E7E7E7")
        button.borderWidth = 0.5
    }
    
    lazy var rightButton = NoHighlightButton().then { button in
        button.backgroundColor = .xF0F0F0
        button.cornerRadius = 12
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowRight, 16, .black), for: .normal)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowRight, 16, .adapterColor("#CDCDCD")), for: .disabled)
        button.borderColor = UIColor.adapterColor("#E7E7E7")
        button.borderWidth = 0.5
    }

    func layoutUI() {
        addSubviews([titleLabel,leftButton,rightButton])
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(24)
            make.centerX.equalToSuperview()
            make.height.equalTo(24)
        }
        
        leftButton.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.left.equalToSuperview().offset(16)
            make.width.height.equalTo(24)
        }
        
        rightButton.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.right.equalToSuperview().offset(-16)
            make.width.height.equalTo(24)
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
