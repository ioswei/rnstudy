//
//  SKUNewPropertyNameView.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class SKUNewPropertyNameView: UICollectionReusableView {
    
    static let size = CGSize(width: QWidthScreen, height: UIFont.font_title_04_500().slineHeight + SpacingMacro.spacing_l)

    let titleLabel = UILabel().then { label in
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_l)
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
        
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
