//
//  GoodsDetailInvalidView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/10/9.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class GoodsDetailInvalidView: UIView {
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xFAFAFA
        
        addSubview(icon)
        addSubview(label)
        
        icon.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(140)
            make.width.equalTo(155)
            make.height.equalTo(140)
        }
        
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(icon.snp.bottom).offset(20)
        }
    }
    
    private let icon = UIImageView.init(image: R.image.goodsDetail_invalid())
    
    private let label = UILabel.label(.xLight(14), textColor: .x7A7A7A, text: "商品已失效")
}
