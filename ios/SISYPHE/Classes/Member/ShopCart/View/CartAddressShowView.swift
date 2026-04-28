//
//  CartAddressShowView.swift
//  SISYPHE
//
//  Created by Link on 2023/5/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class CartAddressShowView: UIView {

    lazy var localIcon = UIImageView().then { imageView in
        imageView.image = UIImage.kitIcon(.local_line).withTintColor(.color_text_icon_black_4)
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_label_03_400(), title: "配送至：请点击选择地址", fontColor: .color_text_icon_black_4)
    }
    
    lazy var arrowIcon = UIImageView().then { imageView in
        imageView.image = EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 12)
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(localIcon)
        addSubview(titleLabel)
        addSubview(arrowIcon)
        
        localIcon.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_xxs)
            make.width.height.equalTo(16.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(localIcon.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalTo(localIcon)
        }
        
        arrowIcon.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.width.height.equalTo(12.sfit)
            make.centerY.equalTo(localIcon)
            make.right.lessThanOrEqualTo(-16)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
