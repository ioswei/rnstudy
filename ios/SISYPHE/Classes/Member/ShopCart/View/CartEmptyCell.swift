//
//  CartEmptyCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class CartEmptyCell: UICollectionViewCell {

    static let size = CGSize(width: QWidthScreen - 32, height: 278)

    let imageView = UIImageView(image: R.image.no_shopOrderList())
    let describeLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .xBlack(0.25)
        label.text = "购物车是空的，再去逛逛吧"
    }

    var state: QResp = .success {
        didSet {
            if self.state == .success {
                self.imageView.image = R.image.no_shopOrderList()
                self.describeLabel.text = "购物车是空的，再去逛逛吧"
            } else {
                self.imageView.image = R.image.no_contentList()
                self.describeLabel.text = "系统错误，请稍后再试"
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xFAFAFA
        self.contentView.addSubviews([self.imageView, self.describeLabel])
        self.imageView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.centerY.equalToSuperview().offset(-24)
        }
        self.describeLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(self.imageView.snp.bottom).offset(16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
