//
//  AwardShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class AwardShareView: UIView {
    //(QWidthScreen - 48) * (542.0 / 327.0) //536 + ShareKitQrCodeView.height
    static let height: CGFloat = 622

    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name) 获得了此勋章"
            
            if let model = shareModel.awardModel {
                self.qrCodeView.shareDateStr = model.sharUrl
                
                bookLabel.text = model.badgeName
                tipLabel.text = model.badgeRemark
                timeLable.text = "\(model.createTime) 获得"
                awardIMG.si.loadImagePath(path: model.badgeImage)
                
                if model.sharText.count > 0 {
                    qrCodeView.tipBottomLabel.text = model.sharText
                }
            }
 
        }
    }

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.addSubview(self.bgImageView)
        self.addSubview(self.qrCodeView)
        
        self.bgImageView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(536)
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }

        self.bgImageView.addSubviews([avatarImageView, nameLabel, awardIMG, bookLabel, tipLabel, timeLable,leftImageView, rightImageView, lineView])

        self.avatarImageView.snp.makeConstraints { (make) in
            make.width.height.equalTo(40)
            make.centerX.equalToSuperview()
            make.top.equalTo(32)
        }

        self.nameLabel.snp.makeConstraints { (make) in
            make.top.equalTo(avatarImageView.snp.bottom).offset(12)
            make.centerX.equalToSuperview()
        }
        
        awardIMG.snp.makeConstraints { maker in
            maker.top.equalTo(nameLabel.snp.bottom).offset(64)
            maker.width.height.equalTo(172)
            maker.centerX.equalToSuperview()
        }
        
        timeLable.snp.makeConstraints { make in
            make.top.equalTo(awardIMG.snp.bottom).offset(24)
            make.centerX.equalToSuperview()
        }
        
        leftImageView.snp.makeConstraints { make in
            make.right.equalTo(timeLable.snp.left).offset(-4)
            make.width.equalTo(33)
            make.height.equalTo(1)
            make.centerY.equalTo(timeLable)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(timeLable.snp.right).offset(4)
            make.width.height.centerY.equalTo(leftImageView)
        }
        
        bookLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(timeLable.snp.bottom).offset(16)
        }
        
        tipLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(bookLabel.snp.bottom).offset(16)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(23)
            make.right.equalTo(-23)
            make.height.equalTo(1)
            make.bottom.equalToSuperview()
        }
        
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "award_share_bg").then {
        $0.contentMode = .scaleAspectFill
    }

    lazy var avatarImageView = UIImageView().then {
        $0.cornerRadius = 20.0
        $0.contentMode = .scaleAspectFill
        
    }

    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = UIColor.black
        $0.font = .sBold18
    }
    
    lazy var awardIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    lazy var bookLabel = UILabel.label(.xMedium(24), textColor: UIColor.black, text: "图书推荐官")
    lazy var tipLabel = UILabel.label(.xRegular(14), textColor: UIColor.black, text: "西西弗2023年阅读月活动专属勋章")
    lazy var timeLable = UILabel.label(.xRegular(14), textColor: .x7A7A7A, text: "2023.4.23 获得")
    
    lazy var leftImageView = UIImageView(image: R.image.award_alert_left())
    lazy var rightImageView = UIImageView(image: R.image.award_alert_right())
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#F0F0F0")
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .goods
    }

}
