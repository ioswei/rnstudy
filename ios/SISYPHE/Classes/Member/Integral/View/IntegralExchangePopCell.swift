//
//  IntegralExchangePopCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell

class IntegralExchangePopCell: BaseCell {
    
    override func mounted() {
        selectionStyle = .none
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        
        contentView.addSubview(titleLabel)
        
        setUI()
    }
    
    func configData(data: String) {
        titleLabel.text = data
    }
    
    func configStatus(status: Bool) {
        titleLabel.textColor = status ? .color_text_icon_brand_primary : .color_text_icon_black_1
        titleLabel.font = status ? .font_label_02_500() : .font_label_02_400()
    }
    
    func setUI() {
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
        }
        
    }
    
    let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "默认排序"
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        return label
    }()
    
}
