//
//  PersonVideoSubCell.swift
//  SISYPHE
//
//  Created by Link on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import class SiSYHEBase.BaseCollectionCell
import UIKit

class PersonVideoSubCell: BaseCollectionCell {
    lazy var videoImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.mall_banner_placeholder()
        imageView.cornerRadius = 4
    }

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14), title: "和日食记的一天：森林君子,美丽的竹子…", fontColor: .xBlack(0.9))
        label.numberOfLines = 2
    }
    
//    lazy var timeLabel = UILabel().then { label in
//        label.qk.setProperty(font: .xRegular(12), title: "2022.08.10", fontColor: .x999999)
//    }
//
//    lazy var playLabel = UILabel().then { label in
//        label.qk.setProperty(font: .xRegular(12), title: "1.1w次播放", fontColor: .x999999)
//    }
    
    func layoutUI() {
        contentView.addSubviews([videoImageView, titleLabel])
        
        videoImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(100)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(videoImageView)
            make.top.equalTo(videoImageView.snp.bottom).offset(6)
        }
        
//        timeLabel.snp.makeConstraints { make in
//            make.left.equalTo(videoImageView.snp.right).offset(12)
//            make.bottom.equalTo(videoImageView).offset(-4)
//        }
//
//        playLabel.snp.makeConstraints { make in
//            make.left.equalTo(timeLabel.snp.right).offset(8)
//            make.bottom.equalTo(videoImageView).offset(-4)
//        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
