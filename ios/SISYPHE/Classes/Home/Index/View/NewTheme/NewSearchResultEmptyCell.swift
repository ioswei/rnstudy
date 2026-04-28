//
//  NewSearchResultEmptyCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class NewSearchResultEmptyCell: UICollectionViewCell {
    
    /// 底部描述
    lazy var descLbl = UILabel().then { label in
        label.text = "没有找到与相关的主题"
        label.textColor = .x666666
        label.font = .xLight(14)
        label.textAlignment = .center
    }
    
    /// 空图
    lazy var empytImgView = UIImageView().then { imgView in
        imgView.image = R.image.new_theme_empty_icon()
    }
    
    /// 空图
    lazy var bottomTitView = UIImageView().then { imgView in
        imgView.image = R.image.new_theme_title()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    func viewLayout() {
        
        contentView.addSubviews([empytImgView,descLbl,bottomTitView])
        empytImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100, height: 100))
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(40)
        }
        
        descLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(empytImgView.snp.bottom).offset(20)
        }
        
        bottomTitView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 343.fit, height: 15.fit))
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().inset(22)
        }
        
    }
    
    func configKeyWord(text: String) {
        let desc = "没有找到与 \(text) 相关的主题"
        descLbl.attributedText = desc.masString(masString: text, color: .x666666, font: .xMedium(14))
    }
    
}
