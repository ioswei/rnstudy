//
//  SIGoodsDetailBaseInfoCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit

class SIGoodsDetailInfoCell: SIGoodsDetailBaseCell {
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailTitleModel {
                nameLabel.text = model.title
                markLabel.text = model.recommendText
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.backgroundColor = contentView.backgroundColor
        containerView.addSubview(nameLabel)
        nameLabel.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
        }
        
        containerView.addSubview(markLabel)
        markLabel.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
        
    }
    
    private lazy var nameLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_title_serif_01_600(), textColor: .color_text_icon_black_1, text: "国家宝藏: 中国博物馆镇馆之宝国家宝藏: 中国博物馆镇馆之宝国家宝藏: 中国博物馆镇馆之宝国家宝藏: 中国博物馆镇馆之宝国家宝藏: 中国博物馆镇馆之宝")
        label.numberOfLines = 0
        return label
    }()
    
    private lazy var markLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_body_02_400(), textColor: .color_text_icon_black_3, text: "国家宝藏: 中国博物馆镇馆之宝")
        label.numberOfLines = 2
        return label
    }()
}
