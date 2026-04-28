//
//  CancellationTipTitleView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then

class CancellationTipTitleView: UIView {
    
    let tipLabel = UILabel().then { label in
        label.font = .xRegular(16)
        label.textColor = .black
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        let indicator = UIView()
        indicator.backgroundColor = .x046626
        self.addSubview(indicator)
        indicator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 3, height: 16))
        }
        self.addSubview(self.tipLabel)
        self.tipLabel.snp.makeConstraints { make in
            make.left.equalTo(indicator.snp.right).offset(12)
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.equalTo(indicator)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
