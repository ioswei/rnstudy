//
//  LittleKingBookShareView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/10/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


class LittleKingBookShareView: UIView {

    static let height = (QWidthScreen - 40) * (520.0 / 335.0)

    let background = UIImageView()
    
    let logo = UIImageView(image: R.image.ic_share_logo())
    
    let qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    
    let qrNameLabel = UILabel().then { label in
        label.font = .xRegular(10).fit
        label.textColor = .xBlack(1)
        label.textAlignment = .right
        label.numberOfLines = 0
        label.text = "识别二维码\n查看新书详情"
    }
    
    let topDesLabel = UILabel().then { label in
        label.font = .xRegular(15).fit
        label.textColor = .black
        label.numberOfLines = 0
    }
    
    let bottomDesLabel = UILabel().then { label in
        label.font = .xRegular(14).fit
        label.textColor = .x333333
        label.numberOfLines = 0
        label.textAlignment = .center
        label.text = "邀你参与《小王子》MINI纪念版订阅活动， \n和我一起守护小王子的童心宇宙吧！"
        label.si.lineHeight(22, .center, lineBreakMode: .byTruncatingTail)
    }
    
    lazy var userHeadView = UIImageView(image: R.image.store_share_lcation_icon()).then { view in
        view.cornerRadius = (32.fit)/2.0
        view.layer.borderColor = UIColor.xC1C1C1.cgColor
        view.layer.borderWidth = 0.5
    }
    
    lazy var userNameView = UIView().then { view in
        view.addSubviews([self.nikeNameLabel, self.nikeNameLeftDesLabel, self.nikeNameRightDesLabel])
        self.nikeNameLeftDesLabel.snp.makeConstraints { make in
            make.height.equalToSuperview()
            make.left.equalToSuperview().offset(10)
            make.centerY.equalTo(self.nikeNameLabel)
        }
        self.nikeNameLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(self.nikeNameLeftDesLabel.snp.right).offset(8)
        }
        self.nikeNameRightDesLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(self.nikeNameLabel.snp.right).offset(8)
            make.right.equalToSuperview().offset(-10)
        }
    }
    
    let nikeNameLabel = UILabel().then { label in
        label.font = .xMedium(15).fit
        label.textColor = .x046626
        label.text = "nolenolenz"
    }
    
    let nikeNameLeftDesLabel = UILabel().then { label in
        label.font = .xRegular(12).fit
        label.textColor = .black
        label.text = "来自用户"
    }
    
    let nikeNameRightDesLabel = UILabel().then { label in
        label.font = .xRegular(12).fit
        label.textColor = .black
        label.text = "的邀请函"
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.background)
        self.background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.background.addSubviews([self.logo, self.qrCodeImageView, self.qrNameLabel,
                                     self.userNameView, self.userHeadView, self.topDesLabel, self.bottomDesLabel])
        self.logo.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20.fit)
            make.bottom.equalToSuperview().offset(-20.fit)
            make.size.equalTo(CGSize(width: 80, height: 46).fit)
        }
        self.qrCodeImageView.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-20.fit)
            make.bottom.equalToSuperview().offset(-20.fit)
            make.width.height.equalTo(48.fit)
        }
        self.qrNameLabel.snp.makeConstraints { make in
            make.right.equalTo(self.qrCodeImageView.snp.left).offset(-8)
            make.bottom.equalTo(self.qrCodeImageView.snp.bottom)
        }
        self.userHeadView.snp.makeConstraints { make in
            make.top.equalTo(60.fit)
            make.centerX.equalToSuperview()
            make.height.width.equalTo(32.fit)
        }
        self.userNameView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.userHeadView.snp.bottom).offset(7.fit)
        }
        self.topDesLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.userNameView.snp.bottom).offset(26.fit)
        }
        self.bottomDesLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.topDesLabel.snp.bottom).offset(14)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            guard let model = shareModel else { return }
            self.background.si.loadImagePath(path: self.shareModel?.coverImage)
            let shareUrl = (model.shareUrl ?? "").removingPercentEncoding ?? ""
            self.qrCodeImageView.image = UIImage.createClearQRCodeImage(text: shareUrl)
            
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            self.userHeadView.si.loadImagePath(path: SiSYPHEAuth.userModel?.avatarUrl, placeholder: avatarPlaceholder)
            if SiSYPHEAuth.userModel?.nickName?.count ?? 0 >= 12 {
                self.nikeNameLabel.font = UIFont.xMedium(14).fit
            } else {
                self.nikeNameLabel.font = UIFont.xMedium(15).fit
            }
            self.nikeNameLabel.text = SiSYPHEAuth.userModel?.nickName
            let numStr = " \(model.orderRank) "
            let topSortStr = "我是第\(numStr)名 \n成功入住B612星球的居民"
            let topAttribute = NSMutableAttributedString(string: topSortStr, attributes: [.foregroundColor: UIColor.black, .font: UIFont.xRegular(15).fit])
            topAttribute.addAttributes([.font: UIFont.xbarlowBoldItalic(18).fit], range: topSortStr.si.nsRange(from: topSortStr.range(of: numStr)!))
            topAttribute.addAttributes([.foregroundColor: UIColor(red: 0.96, green: 0.30, blue: 0.09, alpha: 1.00)], range: topSortStr.si.nsRange(from: topSortStr.range(of: numStr)!))
            
            let paragraphStyle = NSMutableParagraphStyle.init()
            paragraphStyle.lineSpacing = (22 - self.topDesLabel.font!.lineHeight)
            paragraphStyle.lineBreakMode = .byTruncatingTail
            paragraphStyle.alignment = .center
            topAttribute.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSMakeRange(0, topSortStr.count))
            self.topDesLabel.attributedText = topAttribute
        }
    }
}

