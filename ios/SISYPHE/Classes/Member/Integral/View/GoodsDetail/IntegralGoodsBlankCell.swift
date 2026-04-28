//
//  IntegralGoodsBlankCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/10/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class IntegralGoodsBlankCell: UITableViewCell {
    
    let defaultImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.integralDetail_noGift()
    }
    
    let defaultTitleLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = UIColor(hex: 0x000000)
        label.text = "该礼品暂无详细介绍"
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        
        self.contentView.addSubview(defaultImageView)
        self.contentView.addSubview(defaultTitleLabel)
        
        defaultImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(42)
            make.width.equalTo(93)
            make.height.equalTo(85)
        }
        
        defaultTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(defaultImageView.snp.bottom).offset(15)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

