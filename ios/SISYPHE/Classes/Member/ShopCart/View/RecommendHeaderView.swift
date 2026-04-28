//
//  RecommendHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class RecommendHeaderView: UICollectionReusableView {

    static let size = CGSize(width: QWidthScreen, height: 60)

    override init(frame: CGRect) {
        super.init(frame: frame)
        let titleLabel = UILabel()
        titleLabel.font = .xRegular(14)
        titleLabel.textColor = .black
        titleLabel.text = "为您推荐"
        let leftLine = UIImageView(image: R.image.left_line())
        leftLine.alpha = 0.6
        let rightLine = UIImageView(image: R.image.right_line())
        rightLine.alpha = 0.6
        self.addSubviews([titleLabel, leftLine, rightLine])
        titleLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
            maker.width.equalTo(56)
        }
        leftLine.snp.makeConstraints { maker in
            maker.centerY.equalTo(titleLabel)
            maker.leading.equalToSuperview().offset(16)
            maker.right.equalTo(titleLabel.snp.left).offset(-26)
        }
        rightLine.snp.makeConstraints { maker in
            maker.centerY.equalTo(titleLabel)
            maker.left.equalTo(titleLabel.snp.right).offset(26)
            maker.trailing.equalToSuperview().offset(-16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
