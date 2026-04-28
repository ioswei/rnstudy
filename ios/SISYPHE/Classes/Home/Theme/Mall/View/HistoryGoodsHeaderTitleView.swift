//
//  HistoryGoodsHeaderTitleView.swift
//  SISYPHE
//
//  Created by Link on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class HistoryGoodsHeaderTitleView: UICollectionReusableView {
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(18), title: "4月11日", fontColor: .black)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(16)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
