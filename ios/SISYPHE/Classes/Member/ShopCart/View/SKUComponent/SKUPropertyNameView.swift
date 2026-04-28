//
//  SKUPropertyNameView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class SKUPropertyNameView: UICollectionReusableView {

    static let size = CGSize(width: QWidthScreen, height: 48)

    let titleLabel = UILabel().then { label in
        label.font = .font_title_04_500()
        label.textColor = .black
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
