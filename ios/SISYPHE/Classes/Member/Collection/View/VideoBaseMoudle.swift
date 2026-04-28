//
//  VideoBaseMoudle.swift
//  SISYPHE
//
//  Created by Link on 2022/9/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class VideoBaseMoudle: UIView {

    private lazy var videoImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.mall_banner_placeholder()
        imageView.cornerRadius = 4
    }

    private lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14), title: "和日食记的一天：森林君子,美丽的竹子…", fontColor: .xBlack(0.9))
        label.numberOfLines = 2
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "2022.08.10", fontColor: .x999999)
    }
    
    private lazy var playLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "1.1w次播放", fontColor: .x999999)
    }
    
    private let durationLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(10)
        label.textColor = .white
        label.text = "1:40:12 "
        return label
    }()
    
    private let bottomShadowIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.videoDetail_videoShadow()
        return imgView
    }()
    
    func configData(model: MoreRecommendVideo) {
        videoImageView.si.loadImagePath(path: model.videoImgUrl, placeholder: R.image.mall_banner_placeholder(), true)
        durationLabel.text = QTools.dealDurationTime(time: model.videoDuration)
        titleLabel.text = model.videoTitle
        timeLabel.text = model.operationTime
        if model.isZanList {
            playLabel.text = "赞过"
        }else{
//            playLabel.text = model.displayViewCount + "次播放"
            playLabel.text = ""
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        addSubviews([videoImageView, timeLabel, playLabel, titleLabel])
        
        videoImageView.addSubview(bottomShadowIcon)
        bottomShadowIcon.addSubview(durationLabel)
        
        videoImageView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 153.fit, height: 86.fit))
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(videoImageView.snp.right).offset(12)
            make.top.equalTo(videoImageView).offset(3)
            make.right.equalToSuperview().offset(-16)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(videoImageView.snp.right).offset(12)
            make.bottom.equalTo(videoImageView).offset(-4)
        }
        
        playLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLabel.snp.right).offset(8)
            make.bottom.equalTo(videoImageView).offset(-4)
        }
        
        bottomShadowIcon.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(24)
        }
        
        durationLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-8)
            make.bottom.equalToSuperview().offset(-8)
        }
    }
}
