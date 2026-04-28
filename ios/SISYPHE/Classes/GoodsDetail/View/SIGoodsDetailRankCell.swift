//
//  SIGoodsDetailRankCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIGoodsDetailRankCell: SIGoodsDetailBaseCell {
    class func cellHeight() -> CGFloat {
        return SpacingMacro.spacing_s + 38.sfit
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailRankModel {
                rankTitleLabel.text = model.name
                rankLabel.text = "第\(model.ranking)名"
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.addSubviews([bgImageView, leftImageView, rightImageView, rankTitleLabel, rankLabel, arrowImageView])
        bgImageView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalToSuperview()
            make.height.equalTo(38.sfit)
        }
        
        leftImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
        rankTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(leftImageView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
        }
        
        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(rankTitleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
        }
        
        rankLabel.snp.makeConstraints { make in
            make.left.equalTo(rightImageView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
        }
    }
    
    private lazy var bgImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_rank")
        return imageView
    }()
    
    private lazy var leftImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_rank_left")
        return imageView
    }()
    
    private lazy var rightImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_rank_right")
        return imageView
    }()
    
    private lazy var rankTitleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_500(), textColor: .color_text_icon_brand_secondary, text: "文学畅销榜")
        return label
    }()
    
    private lazy var rankLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_body_02_400(), textColor: .color_text_icon_brand_secondary, text: "TOP 1")
        return label
    }()
    
    private lazy var arrowImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage.kitIcon(.arrow_right).withTintColor(.color_text_icon_black_4)
        return imageView
    }()
}
