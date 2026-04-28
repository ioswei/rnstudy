//
//  VideoDetailPlayVideoCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class VideoDetailPlayVideoCell: UITableViewCell {
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
    
        contentView.addSubview(titleLabel)
        contentView.addSubview(infoLabel)
        contentView.addSubview(timeLabel)
        contentView.addSubview(playCountLabel)
        contentView.addSubview(userInfoView)
    }
    
    func configData(model: VideoBaseInfo) {
        titleLabel.text = model.videoTitle
        infoLabel.text = model.videoDescribe
        playCountLabel.text = model.displayViewCount + "次播放"
        timeLabel.text = model.firstReleaseTime
    }
    
    func configUserData(model: FollowUserModel) {
        userInfoView.userInfo = model
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-16)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.right.equalToSuperview().offset(-16)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(infoLabel.snp.bottom).offset(8)
        }
        
        playCountLabel.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel)
            make.left.equalTo(timeLabel.snp.right).offset(8)
        }
        
        userInfoView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(timeLabel.snp.bottom).offset(14)
            make.height.equalTo(36)
        }

        
    }
    
    //MARK: 控件
    lazy var userInfoView = UGCUserInfoHeaderView().then { info in
        info.isVideo = true
    }
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(20)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byTruncatingTail
        label.text = "她比诗歌更有诗意，对话一个奇妙的人"
        return label
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(14)
        label.textColor = .adapterColor("#7A7A7A", 0.8)
        label.numberOfLines = 0
        label.lineBreakMode = .byTruncatingTail
        label.text = "她的诗作具有自然力般的作用，复苏了一个大陆的命运与梦想"
        return label
    }()
 
    private let timeLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .adapterColor("#989898")
        label.text = "2022-11-01"
        return label
    }()
    
    private let playCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .adapterColor("#989898")
        label.text = "1.5w次播放"
        return label
    }()
}
