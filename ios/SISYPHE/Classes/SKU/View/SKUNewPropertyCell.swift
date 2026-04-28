//
//  SKUNewPropertyCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

class SKUNewPropertyCell: BaseCollectionCell {
    
    static let height: CGFloat = 28.sfit

    let nameButton = UIButton().then { (button) in
        button.isUserInteractionEnabled = false
        button.cornerRadius = SpacingMacro.radius_s
        button.borderWidth = 1
        button.borderColor = .clear
        button.titleLabel?.font = .font_label_02_400()
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.setTitleColor(.color_text_icon_black_5, for: .disabled)
        button.si.backgroundColor(.color_background_gray_1, for: .normal)
        button.si.backgroundColor(.adapterColor("#F2F9F3"), for: .selected)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.titleEdgeInsets = UIEdgeInsets.init(top: 0, left: 8, bottom: 0, right: 8)
    }

    let statusLabel = UILabel().then { label in
        label.backgroundColor = .color_background_gray_4
        label.textColor = .color_text_icon_black_4
        label.font = .font_body_04_400()
        label.textAlignment = .center
        label.text = "缺货"
    }
    
    let saleStatusLabel = UILabel().then { label in
        label.textColor = .color_text_icon_brand_tertiary
        label.font = .font_body_04_400()
        label.backgroundColor = .color_background_brand_tertiary_1
        label.textAlignment = .center
        label.text = "即将开售"
        label.isHidden = true
    }

     var isCellSelected: Bool = false {
        didSet {
            
            nameButton.isSelected = isCellSelected
            nameButton.borderColor = isCellSelected ? .color_text_icon_brand_primary : .clear
            
        }
    }

    override func mounted() {
        clipsToBounds = false
        contentView.addSubview(nameButton)
        
        nameButton.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        contentView.addSubview(statusLabel)
        contentView.addSubview(saleStatusLabel)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        statusLabel.frame = CGRect.init(x: self.frame.size.width - 24.sfit, y: -9.sfit, width: 24.sfit, height: 16.sfit)
        statusLabel.si.roundCorners([.topRight, .bottomLeft], radius: SpacingMacro.spacing_xxs)
        
        saleStatusLabel.frame = CGRect.init(x: self.frame.size.width - 44.sfit, y: -9.sfit, width: 44.sfit, height: 16.sfit)
        saleStatusLabel.si.roundCorners([.topRight, .bottomLeft], radius: SpacingMacro.spacing_xxs)
        
    }

    class func cellSize(by name: String) -> CGSize {
        let width = name.si.widthForComment(font: .font_label_02_400())
        return CGSize(width: max(58.sfit, min(width + SpacingMacro.spacing_xl, QWidthScreen - ceil(SpacingMacro.spacing_xxl))), height: 28.sfit)
    }
    
}
