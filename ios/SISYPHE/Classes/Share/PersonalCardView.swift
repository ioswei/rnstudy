//
//  PersonalCardView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit
import DynamicBlurView


class PersonalCardView: UIView {

    static let height = (QWidthScreen - 40) * (498.0 / 335.0)

    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            self.avatarImageView.image = shareModel.avatarImage
            self.nameLabel.text = shareModel.name
            //self.nameLabel.si.nikeNameOfficialLogo(isAdd: shareModel.isOfficialAccount)
            let brief = shareModel.brief
            let textSize = NSString(string: brief).boundingRect(with: CGSize(width: QWidthScreen-140,
                                                                            height: CGFloat.greatestFiniteMagnitude),
                                                               options: [.usesFontLeading, .usesLineFragmentOrigin],
                                                               attributes: [.font: UIFont.xLight(12).fit], context: nil).size
            let count: CGFloat = textSize.height/detailLabel.font.lineHeight
            self.detailLabel.text = brief
            if count.int <= 1 {
                self.detailLabel.text = brief
                self.detailLabel.textAlignment = .center
                self.detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(nameLabel.snp.bottom).offset(8)
                    make.width.equalTo(cardView.snp.width).offset(-48)
                    make.height.equalTo(20)
                    make.centerX.equalToSuperview()
                }

            } else {
                self.detailLabel.textAlignment = .center
                self.detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(nameLabel.snp.bottom).offset(8)
                    make.width.equalTo(cardView.snp.width).offset(-48)
                    make.height.equalTo(40)
                    make.centerX.equalToSuperview()
                }
            }
            let shareUrl = (shareModel.shareUrl ?? "").removingPercentEncoding ?? ""
            self.qrCodeImageView.image = UIImage.createClearQRCodeImage(text: shareUrl)
        }
    }

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.addSubview(self.bgImageView)
        self.bgImageView.addSubview(self.cardView)
        self.cardView.addSubview(self.avatarImageView)
        self.cardView.addSubview(self.nameLabel)
        self.cardView.addSubview(self.detailLabel)
        self.cardView.addSubview(self.qrCodeImageView)
        self.cardView.addSubview(self.qrCodeLabel)

        self.bgImageView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

        self.cardView.snp.makeConstraints { (make) in
            make.left.equalTo(26)
            make.right.equalToSuperview().offset(-26)
            make.height.equalTo(338.fit)
            make.top.equalTo(51)
        }
        self.avatarImageView.snp.makeConstraints { (make) in
            make.width.height.equalTo(60.fit)
            make.centerX.equalToSuperview()
            make.top.equalTo(cardView.snp.top).offset(7)
        }
        self.avatarImageView.si.viewRadius(60.fit/2.0)

        self.nameLabel.snp.makeConstraints { (make) in
            make.top.equalTo(avatarImageView.snp.bottom).offset(17)
            make.centerX.equalToSuperview()
        }

        self.detailLabel.snp.makeConstraints { (make) in
            make.top.equalTo(nameLabel.snp.bottom).offset(8.fit)
            make.width.equalTo(cardView.snp.width).offset(-48)
            make.centerX.equalToSuperview()
        }

        self.qrCodeImageView.snp.makeConstraints { (make) in
            make.width.height.equalTo(136)
            make.centerX.equalToSuperview()
            make.top.equalTo(detailLabel.snp.bottom).offset(12.fit)
        }

        self.qrCodeLabel.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.height.equalTo(10.fit)
            make.top.equalTo(qrCodeImageView.snp.bottom).offset(8.fit)
        }

        self.bgImageView.addSubview(self.logoTextImageView)
        self.logoTextImageView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-24)
        }
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Getter
    lazy var bgImageView = UIImageView().then {
        $0.image = R.image.personal_card_bg()
    }

    lazy var logoTextImageView = UIImageView().then {
        $0.image = R.image.personal_card_bg_text()
    }

    lazy var avatarImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
    }

    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = UIColor.black
        $0.font = .sBold18
    }

    lazy var detailLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .x666666
        $0.font = UIFont.xLight(12).fit
        $0.numberOfLines = 2
    }

    lazy var cardView = UIImageView().then {
        $0.image = R.image.person_share_white_bg()
    }

    lazy var qrCodeImageView = UIImageView()
    lazy var qrCodeLabel = SISLabel().then {
        $0.textAlignment = .center
        $0.verticalAlignment = .VerticalAlignmentTop
        $0.textColor = UIColor.black.withAlphaComponent(0.65)
        $0.font = UIFont.xRegular(10).fit
        $0.text = "打开西西弗APP  查看我的更多分享"
    }
}

