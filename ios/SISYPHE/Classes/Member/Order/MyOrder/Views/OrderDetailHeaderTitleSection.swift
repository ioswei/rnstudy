//
//  OrderDetailHeaderTitleSection.swift
//  SISYPHE
//
//  Created by Link on 2023/1/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class OrderDetailHeaderTitleSection: UIView {

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .black)
    }
    
    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = true
        
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.height.equalTo(22)
            make.bottom.equalTo(-12)
        }
        
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(6)
            make.height.equalTo(1)
            make.centerY.equalTo(titleLabel)
            make.right.equalToSuperview().offset(-16)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
