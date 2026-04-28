//
//  CulturalDetailAdvertiseCell.swift
//  SISYPHE
//
//  Created by awl on 2023/6/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulturalDetailAdvertiseCell: UITableViewCell {
    
    var url = "" {
        didSet {
            advertiseImageView.si.loadImagePath(path: url, placeholder: R.image.mall_banner_placeholder(), true)
        }
    }
    
    lazy var advertiseImageView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.cornerRadius = 4.0
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var tipLabel = UILabel.label(.sBold16, textColor: UIColor.black, text: "文章回顾")
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.clipsToBounds = true
        self.selectionStyle = .none
        
        backgroundColor = .color_background_gray_1
        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true
        
        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        groupView.addSubview(advertiseImageView)
        groupView.addSubview(tipLabel)
        
        tipLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(22)
        }
        
        advertiseImageView.snp.makeConstraints { make in
            make.top.equalTo(tipLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo((QWidthScreen - SpacingMacro.spacing_s * 4) * 9 / 16)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
}
