//
//  VideoCommentTopSubjectView.swift
//  SISYPHE
//
//  Created by Link on 2022/8/31.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class VideoCommentTopSubjectView: UIView {

    let playIcon = UIImageView().then { iconImage in
        iconImage.image = R.image.home_index_video_play()
    }
    
    lazy var videoImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.mall_banner_placeholder()
        imageView.cornerRadius = 2
        
        imageView.addSubview(playIcon)
        playIcon.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview().offset(-7)
            make.width.height.equalTo(15)
        }
    }
    lazy var videoTitleLabel = UILabel().then { label in
        label.font = UIFont.xRegular(14)
        label.numberOfLines = 2
        label.textColor = .x999999
    }
    
    lazy var deleteView = UIView().then { view in
        let leftLineView = UIView().then {
            $0.backgroundColor = .xBlack(0.3)
        }

        let rightLineView = UIView().then {
            $0.backgroundColor = .xBlack(0.3)
        }

        let centerLabel = UILabel().then {
            $0.font = .xRegular(14)
            $0.textColor = .xBlack(0.3)
            $0.text = "该内容已被删除"
        }
        
        view.addSubviews([leftLineView, rightLineView, centerLabel])
        centerLabel.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.centerX.equalToSuperview()
        }

        leftLineView.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.right.equalTo(centerLabel.snp.left).offset(-4)
            $0.height.equalTo(1)
            $0.width.equalTo(10)
        }
        let rightOffset = (QWidthScreen - 222) / 2
        rightLineView.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.left.equalTo(centerLabel.snp.right).offset(4)
            $0.height.width.equalTo(leftLineView)
        }
    }
    
    lazy var videoTagLabel: PaddingLabel = {
        let view = PaddingLabel()
        view.font = .xRegular(10)
        view.text = "视频"
        view.numberOfLines = 1
        view.cornerRadius = 2
        view.borderWidth = 0.5
        view.backgroundColor = UIColor.adapterColor("#F3FBF8")
        view.textColor = UIColor.adapterColor("#026242")
        view.borderColor = UIColor.adapterColor("#026242")
        view.clipsToBounds = true
        view.textAlignment = .center
        view.textInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        return view
    }()

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        addSubviews([videoImageView,deleteView])
        videoImageView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(10)
            maker.top.equalToSuperview().offset(8)
            maker.bottom.equalToSuperview().offset(-8)
            maker.width.equalTo(121)
        }
        
        let topInfoCell = UITableViewCell()
        let topContentView = topInfoCell.contentView
        topContentView.addSubviews([videoTitleLabel, videoTagLabel])
        addSubview(topContentView)
        
        topContentView.snp.makeConstraints { (make) in
            make.centerY.equalToSuperview()
            make.left.equalTo(videoImageView.snp.right).offset(8)
            make.right.equalToSuperview().offset(-8)
        }
        
        videoTitleLabel.snp.makeConstraints { (make) in
            make.top.left.right.equalToSuperview()
        }

        videoTagLabel.snp.makeConstraints { (make) in
            make.left.equalToSuperview()
            make.top.equalTo(videoTitleLabel.snp.bottom).offset(8)
            make.height.equalTo(14)
            make.bottom.equalToSuperview()
        }
        
        deleteView.snp.makeConstraints { (make) in
            make.top.right.bottom.equalToSuperview()
            make.left.equalTo(videoImageView.snp.right)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
