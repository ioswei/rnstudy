//
//  RankGoodsView.swift
//  SISYPHE
//
//  Created by Link on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class RankGoodsView: UIView {

    lazy var bookImage: ImageShadowBaseView = ImageShadowBaseView().then({ imageView in
        imageView.style = ImageShadowBaseViewStyle.rank.shadowLayerType
    })
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "人间失格", fontColor: .white)
        label.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([bookImage, titleLabel])
        self.layoutIfNeeded()
        bookImage.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(self.snp.width).multipliedBy(133.0/88.0)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImage.snp.bottom).offset(10.fit)
            make.centerX.equalTo(bookImage)
            make.left.equalTo(-6.fit)
            make.right.equalTo(6.fit)
            make.height.equalTo(20.fit)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
