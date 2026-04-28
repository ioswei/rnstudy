//
//  OfflineStoreNameSectionHeader.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class OfflineStoreNameSectionHeader: UIView {
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .black)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layer.masksToBounds = true
        
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.height.equalTo(22)
            make.bottom.equalTo(-12)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
