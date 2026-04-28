//
//  RankListSmallCell.swift
//  SISYPHE
//
//  Created by Link on 2022/7/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import enum SiSYPHEBase.PFFont
import class SiSYPHEBase.BaseCell
import UIKit

class RankListSmallCell: IndexRankBaseCell {
    static let size = CGSize(width: 327, height: 81+16)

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
//        self.titleLabel.font = .sMedium(13)
        
//        boardImageView.snp.makeConstraints { make in
//            make.left.equalTo(29.7)
//            make.top.equalTo(14.7)
//            make.size.equalTo(CGSize(width: 47.5, height: 73.5))
//        }
        titleLabel.font = .sMedium(14)
        authorLabel.font = .sRegular(11)
        noticeLabel.font =  PFFont.pingFangSCRegular.of(size: 10)
        publishLabel.font = .sRegular(11)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(8)
            maker.leading.equalTo(47)
            maker.size.equalTo(CGSize(width: 54, height: 81))
        }

        self.tagImageView.snp.makeConstraints { (maker) in
            maker.left.equalTo(contentView).offset(16)
            maker.centerY.equalTo(coverImageView)
            maker.size.equalTo(CGSize(width: 18, height: 21))
        }
        
        
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(8)
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalTo(5.5)
        }
        
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(2)
        }
        
        publishLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(authorLabel.snp.bottom)
        }
    }
}

