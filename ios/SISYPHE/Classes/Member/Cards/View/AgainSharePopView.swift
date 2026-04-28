//
//  AgainSharePopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class AgainSharePopView: QModalView {
    var shareUrl: String = ""
    var userName: String = ""
    
    @objc func wxClickAction() {
        CardGiftViewModel.shareToFamily(shareUrl: shareUrl, userName: userName) { falg in
            if falg {
                QToast(message: "分享成功!")
                self.dismiss()
            } else {
                QToast(message: "分享失败!")
            }
        }
    }
    
    @objc func linkClickAction() {
        UIPasteboard.general.string = shareUrl
        QToast(message: "链接已复制")
        self.dismiss()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = 172
        titleLabel.isHidden = false
        titleLabel.qk.setProperty(font: .xRegular(14), title: "将亲情卡赠送链接分享给亲友", fontColor: .black)
        titleLabel.snp.remakeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(12)
            maker.height.equalTo(22)
        }
        
        let wxIconButton = ShareIconTitleView()
        wxIconButton.iconImageView.image = UIImage.init(named: "weChat")
        wxIconButton.textLabel.text = "微信好友"
        backView.addSubview(wxIconButton)
        wxIconButton.snp.makeConstraints { make in
            make.left.equalTo(101.fit)
            make.top.equalTo(50.fit)
            make.width.equalTo(54.fit)
            make.height.equalTo(80.fit)
        }
        wxIconButton.addTarget(self, action: #selector(wxClickAction), for: .touchUpInside)
        
        let linkButton = ShareIconTitleView()
        linkButton.iconImageView.image = UIImage.init(named: "shareLink")
        linkButton.textLabel.text = "复制链接"
        backView.addSubview(linkButton)
        linkButton.snp.makeConstraints { make in
            make.right.equalTo(-101.fit)
            make.top.equalTo(50.fit)
            make.width.equalTo(54.fit)
            make.height.equalTo(80.fit)
        }
        linkButton.addTarget(self, action: #selector(linkClickAction), for: .touchUpInside)
    }
}


class ShareIconTitleView: UIButton {
    lazy var iconImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 54.0 / 2.0
    }

    lazy var textLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x333333)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        isUserInteractionEnabled = true
        addSubviews([iconImageView, textLabel])
        iconImageView.snp.makeConstraints { make in
            make.width.centerX.equalToSuperview()
            make.top.equalToSuperview()
            make.height.equalTo(iconImageView.snp.width)
        }
        
        textLabel.snp.makeConstraints { make in
            make.centerX.equalTo(iconImageView)
            make.top.equalTo(iconImageView.snp.bottom).offset(12)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
