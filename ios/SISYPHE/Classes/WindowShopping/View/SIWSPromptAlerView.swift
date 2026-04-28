//
//  SIWSPromptAlerView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/27.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class SIWSPromptAlerView: UIView {
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "识别你附近有西西弗门店"
        return label
    }()
    
    private lazy var subTitleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_01_500()
        label.textColor = .color_text_icon_black_1
        label.text = "已自动进入逛店模式"
        return label
    }()
    
    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "* 可在通用设置中关闭「自动进入逛店模式」"
        label.numberOfLines = 0
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([titleLabel,
                     subTitleLabel,
                     desLabel])
        
        titleLabel.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(subTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
