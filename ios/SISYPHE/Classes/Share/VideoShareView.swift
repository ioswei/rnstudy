//
//  VideoShareView.swift
//  SISYPHE
//
//  Created by Link on 2022/8/31.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import Then
import UIKit


internal class VideoShareView: UIView {
    lazy var viewHight: CGFloat = 0.0
    /// title
    let titleLabel = UILabel().then { label in
        label.text = "和日食记的一天：森林君子,美丽的竹子精灵在这里…"
        label.font = .sBold(20)
        label.textColor = .black
        label.numberOfLines = 0
    }
    
    /// 描述
    let briefLabel = UILabel().then { label in
        label.text = "随着罗马帝国打遍天下的拉丁文，曾经是西方文明的重要源头。虽然罗马帝国瓦解了，但拉丁…"
        label.font = .xRegular(12)
        label.numberOfLines = 0
        label.textColor = .x666666
    }

    lazy var posterImageView = UIImageView().then { imageView in
        imageView.image = R.image.mall_banner_placeholder()
    }
    
    /// 头部渐变背景
    lazy var jianImageView = UIImageView().then { imageView in
        imageView.image = R.image.pub_share_lin()
    }
    
    /// 播放按钮
    lazy var playView = UIImageView().then { imageView in
        imageView.image = R.image.pub_share_play()
    }

    /// 视频时长
    let playTimeLabel = UILabel().then { label in
        label.text = "04:49"
        label.font = .xRegular(12)
        label.textColor = .white
    }
    
    lazy var lineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#F0F0F0")
    }
    
    /// 底部footer
    lazy var qrCodeView = ShareKitQrCodeView().then { footer in
        footer.type = .video
    }
    
    /// 固定头部
    lazy var headerView = ShareKitHeaderView()
    
    var shareModel: ShareModel? {
        didSet {
            guard let shareModel = self.shareModel else { return }
            titleLabel.text = shareModel.title
            briefLabel.text = shareModel.desc
            playTimeLabel.text = shareModel.duration
//            titleLabel.si.lineHeight(28)
//            briefLabel.si.lineHeight(20)
            posterImageView.image = shareModel.videoImage

            DispatchQueue.main.async {
                self.qrCodeView.shareDateStr = shareModel.shareUrl
            }
//            titleLabel.lineBreakMode = .byCharWrapping
//            briefLabel.lineBreakMode = .byCharWrapping
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        initViews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        self.addSubviews([
            posterImageView, self.titleLabel, self.briefLabel, lineView,qrCodeView,headerView
        ])
        
        headerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(ShareKitHeaderView.height)
        }
        
        posterImageView.snp.makeConstraints { make in
            make.top.equalTo(headerView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(210.fit)
        }

        posterImageView.addSubviews([playView,playTimeLabel,jianImageView])
        posterImageView.sendSubviewToBack(jianImageView)
        jianImageView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(80.fit)
        }
        
        playView.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(16)
            make.bottom.equalToSuperview().inset(32)
            make.size.equalTo(CGSize(width: 40.fit, height: 40.fit))
        }
        
        playTimeLabel.snp.makeConstraints { make in
            make.centerX.equalTo(playView)
            make.top.equalTo(playView.snp.bottom).offset(4)
        }

        self.titleLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().inset(24)
            maker.top.equalTo(posterImageView.snp.bottom).offset(24)
        }
        
        self.briefLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(12)
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.bottom.equalTo(qrCodeView.snp.top)
            make.height.equalTo(1)
        }
    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        if briefLabel.frame.maxY > 0.0 {
            if briefLabel.frame.maxY - ShareKitHeaderView.height + 40 <= 383.fit {
                self.viewHight = 383.fit + ShareKitHeaderView.height + ShareKitQrCodeView.height
            } else {
                self.viewHight = briefLabel.frame.maxY + ShareKitQrCodeView.height + 40
            }
        }
    }
    
}

