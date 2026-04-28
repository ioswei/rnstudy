//
//  IndexRankGoodsCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class IndexRankGoodsCell: IndexRankBaseCell {
    
    static let size = CGSize(width: QWidthScreen - 32, height: 81.fit+16.fit)
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    override func viewLayout() {
        super.viewLayout()
        
//        boardImageView.snp.makeConstraints { make in
//            make.left.equalTo(31)
//            make.top.equalTo(16)
//            make.size.equalTo(CGSize(width: 51.fit, height: 77.fit))
//        }
        
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(8.fit)
            maker.leading.equalTo(47.fit)
            maker.size.equalTo(CGSize(width: 54.fit, height: 81.fit))
        }

        self.tagImageView.snp.makeConstraints { (maker) in
            maker.left.equalTo(contentView).offset(16.fit)
            maker.centerY.equalTo(coverImageView)
            maker.size.equalTo(CGSize(width: 18.fit, height: 21.fit))
        }
        
        
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(8.fit)
            maker.trailing.equalToSuperview().offset(-12.fit)
            maker.top.equalTo(5.5.fit)
        }
        
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(2.fit)
        }
        
        publishLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(authorLabel.snp.bottom)
        }
    }
}
