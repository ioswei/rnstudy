//
//  VideoDetailVideoCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class VideoDetailVideoCell: UITableViewCell {
    
    static let cellHeight = 96
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
    
        contentView.addSubview(videoIcon)
        videoIcon.addSubview(bottomShadowIcon)
        videoIcon.addSubview(durationLabel)
        videoIcon.addSubview(videoPlayIcon)
        contentView.addSubview(titleLabel)
        contentView.addSubview(timeLabel)
        contentView.addSubview(playCountLabel)
    }
    
    func configData(model: MoreRecommendVideo) {
        videoIcon.si.loadImagePath(path: model.videoImgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
        durationLabel.text = QTools.dealDurationTime(time: model.videoDuration)
        titleLabel.text = model.videoTitle
        timeLabel.text = model.firstReleaseTime
        playCountLabel.text = model.displayViewCount + "次播放"
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        videoIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(10)
            make.width.equalTo(153)
            make.height.equalTo(86)
        }
        
        videoPlayIcon.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 32.fit, height: 32.fit))
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(videoIcon.snp.right).offset(12)
            make.top.equalTo(videoIcon.snp.top).offset(5)
            make.right.equalToSuperview().offset(-16)
        }
        
        bottomShadowIcon.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(24)
        }
        
        durationLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.bottom.equalToSuperview().offset(-4)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.bottom.equalTo(videoIcon.snp.bottom).offset(-1)
        }
     
        playCountLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLabel.snp.right).offset(6)
            make.centerY.equalTo(timeLabel)
        }
    }
    
    //MARK: 控件
    private let videoIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.activityListicon()
        imgView.layer.cornerRadius = 4
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    private let videoPlayIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.pub_video_play()
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(14)
        label.textColor = .black
        label.numberOfLines = 2
        return label
    }()
    
    private let durationLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(10)
        label.textColor = .white
        return label
    }()
    
    private let bottomShadowIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.videoDetail_videoShadow()
        return imgView
    }()
    
    private let timeLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .lightGray
        return label
    }()
    
    private let playCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .lightGray
        return label
    }()

}
