//
//  PersonCulturalCell.swift
//  SISYPHE
//
//  Created by Link on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import class SiSYHEBase.BaseCollectionCell
import UIKit

class PersonCulturalCell: BaseCollectionCell {
    lazy var videoImageView = ImageShadowBaseView().then { imageView in
        imageView.style = .high
    }

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14), title: "洛神赋 :叶露盈西西弗书店读者…", fontColor: .xBlack(0.9))
        label.numberOfLines = 2
    }
    
//    lazy var timeLabel = UILabel().then { label in
//        label.qk.setProperty(font: .xRegular(12), title: "2022.08.10", fontColor: .x999999)
//    }
//
//    lazy var playLabel = UILabel().then { label in
//        label.qk.setProperty(font: .xRegular(12), title: "1.1w次播放", fontColor: .x999999)
//    }
    
    var culturalItem: MyActivityModel? {
        didSet{
            if let item = culturalItem {
                titleLabel.text = item.activityName
                videoImageView.loadImagePath(path: item.placardImg, placeholder: R.image.pld_book(), true)
            }
        }
    }
    
    func layoutUI() {
        contentView.addSubviews([videoImageView, titleLabel])
        
        videoImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(160)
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
