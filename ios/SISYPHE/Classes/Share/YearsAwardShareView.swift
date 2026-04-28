//
//  YearsAwardShareView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class YearsAwardShareView: UIView {

    static let height: CGFloat = 841.fit

    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name) 获得了此勋章"
            
            if let model = shareModel.awardModel {
                bookLabel.text = model.badgeName
                tipLabel.text = model.badgeRemark
                timeLable.text = "\(model.createTime) 获得"
                descLable.text = "全国第 \(model.ranking) 位获得该勋章的西西弗书友"
                awardIMG.si.loadImagePath(path: model.badgeImage)
                footerQrView.shareDateStr = model.sharUrl
            }
 
        }
    }

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#17120F")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        addSubviews([topImageView, avatarImageView, nameLabel, awardIMG, bookLabel, tipLabel, timeLable, leftImageView, rightImageView, descLable, footerQrView])

        topImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 185.fit, height: 222.5.fit))
            make.top.equalToSuperview().offset(27.fit)
            make.centerX.equalToSuperview()
        }
        
        avatarImageView.snp.makeConstraints { (make) in
            make.width.height.equalTo(40.fit)
            make.left.equalToSuperview().offset(33.5)
            make.top.equalTo(topImageView.snp.bottom).offset(21.5.fit)
        }

        nameLabel.snp.makeConstraints { (make) in
            make.top.equalTo(avatarImageView)
            make.left.equalTo(avatarImageView.snp.right).offset(12)
        }
        
        descLable.snp.makeConstraints { make in
            make.bottom.equalTo(avatarImageView)
            make.left.equalTo(nameLabel)
        }
        
        awardIMG.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(370.fit)
            maker.width.height.equalTo(196.fit)
            maker.centerX.equalToSuperview()
        }
        
        bookLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(awardIMG.snp.bottom).offset(32.fit)
        }
        
        tipLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(bookLabel.snp.bottom).offset(8.fit)
        }
        
        
        timeLable.snp.makeConstraints { make in
            make.top.equalTo(tipLabel.snp.bottom).offset(24.fit)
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
        
        footerQrView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(YearsShareKitQrCodeView.height)
        }
        
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "years_xun_bg")

    lazy var topImageView = UIImageView().then {
        $0.image = R.image.years_entity_top()
    }
    
    lazy var avatarImageView = UIImageView().then {
        $0.cornerRadius = 20.fit
        $0.contentMode = .scaleAspectFill
        $0.si.boderColor(.white, boderWidth: 0.5)
    }

    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = UIColor.white
        $0.font = .xRegular(12.fit)
    }
    
    lazy var awardIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    lazy var bookLabel = UILabel.label(.sBold(22.fit), textColor: UIColor.adapterColor("#FEE2BE"), text: "西西弗30周年纪念")
    lazy var tipLabel = UILabel.label(.sBold(14.fit), textColor: UIColor.adapterColor("#FEE2BE"), text: "专属虚拟勋章")
    lazy var timeLable = UILabel.label(.xRegular(14.fit), textColor: UIColor.adapterColor("#FEE2BE"), text: "2023.4.23 获得")
    lazy var descLable = UILabel.label(.xRegular(12.fit), textColor: UIColor.adapterColor("#FEE2BE"), text: "全国第 138771 位获得该勋章的西西弗书友").then {
        $0.alpha = 0.8
    }
    lazy var leftImageView = UIImageView(image: R.image.award_alert_left()?.si.imageWithTintColor(color: UIColor.adapterColor("#FEE2BE")))
    lazy var rightImageView = UIImageView(image: R.image.award_alert_right()?.si.imageWithTintColor(color: UIColor.adapterColor("#FEE2BE")))
    lazy var footerQrView = YearsShareKitQrCodeView().then {
        $0.shareDateStr = ""
        $0.backgroundColor = .clear
    }
}
