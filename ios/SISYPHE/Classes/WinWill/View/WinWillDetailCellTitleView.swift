//
//  WinWillDetailCellTitleView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class WinWillDetailCellTitleView: UIView {
    
    let imageView = UIImageView().setWinWillImage("winwill-cell-title")
    let titleLabel = UILabel().then { label in
        label.font = .sBold(16)
        label.textColor = UIColor(hex: 0xFFF8DD)
        label.text = "「主题探索」"
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.addSubviews([self.imageView, self.titleLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(36)
            make.trailing.equalToSuperview()
            make.bottom.equalTo(self.imageView).offset(-1)
        }
        self.imageView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.height.equalTo(38)
            make.left.equalTo(self.titleLabel).offset(-36)
            make.width.equalTo(160)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
