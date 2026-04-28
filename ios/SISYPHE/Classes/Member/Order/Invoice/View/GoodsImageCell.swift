//
//  GoodsImageCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class GoodsImageCell: UICollectionViewCell {

    /// 商品封面图片
    lazy var coverImageView = ImageShadowBaseView().then { (imageView) in
        imageView.addSubview(self.preSaleFlag)
    }

    /// 预售标识
    lazy var preSaleFlag = UILabel.advanceBuyLabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
}
