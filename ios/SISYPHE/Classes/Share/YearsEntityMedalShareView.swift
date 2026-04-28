//
//  YearsEntityMedalShareView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class YearsEntityMedalShareView: UIView {

    static let height: CGFloat = 841.fit

    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name)"
//            bookLabel.text = shareModel.title
            awardIMG.image = shareModel.thumbImage
            descLabel.text = "在 \(shareModel.desc ?? "")"
            footerQrView.shareDateStr = shareModel.shareUrl ?? ""
            if let yearsImgs = shareModel.yearsShareModels {
                for item in yearsImgs {
                    let imgView = UIImageView(image: item.medalImg)
                    entityStackView.addArrangedSubview(imgView)
                    imgView.snp.makeConstraints { make in
                        make.size.equalTo(CGSize(width: 44.fit, height: 44.fit))
                    }
                }
            }
        }
    }

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#0F1017")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        addSubviews([topImageView, centerImageView, timeLable, entityStackView, footerQrView])

        topImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 185.fit, height: 222.5.fit))
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(27.fit)
        }
        
        centerImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(408.fit)
            make.top.equalToSuperview().offset(233.fit)
        }
        
        centerImageView.addSubviews([avatarImageView, nameLabel, awardIMG, bookLabel, descLabel, bookImageView])
        
        bookLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.height.equalTo(32.fit)
            maker.bottom.equalTo(centerImageView.snp.bottom).inset(26.fit)
        }
        
        awardIMG.snp.makeConstraints { maker in
            maker.bottom.equalTo(bookLabel.snp.top)
            maker.width.height.equalTo(196.fit)
            maker.centerX.equalToSuperview()
        }
        
        avatarImageView.snp.makeConstraints { (make) in
            make.width.height.equalTo(40.fit)
            make.left.equalToSuperview().offset(48.fit)
            make.top.equalTo(39.fit)
        }

        nameLabel.snp.makeConstraints { (make) in
            make.left.equalTo(avatarImageView.snp.right).offset(12.fit)
            make.top.equalToSuperview().offset(39.fit)
            make.height.equalTo(18.fit)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom).offset(4.fit)
            make.height.equalTo(18.fit)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.fit, height: 40.fit))
            make.right.equalToSuperview().inset(48.fit)
            make.top.equalToSuperview().offset(39.fit)
        }
        
        entityStackView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 252.fit, height: 44.fit))
            make.centerX.equalToSuperview()
            make.top.equalTo(centerImageView.snp.bottom).offset(23.fit)
        }
        
        timeLable.snp.makeConstraints { make in
            make.top.equalTo(entityStackView.snp.bottom).offset(12.fit)
            make.centerX.equalToSuperview()
            make.height.equalTo(17.fit)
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
    lazy var bgImageView = UIImageView(ossImageName: "years_entity_bac")

    lazy var topImageView = UIImageView().then {
        $0.image = R.image.years_entity_top()
    }
    
    lazy var centerImageView = UIImageView().then {
        $0.image = R.image.years_entity_center()
    }
    
    lazy var avatarImageView = UIImageView().then {
        $0.cornerRadius = 20.fit
        $0.contentMode = .scaleAspectFill
        $0.si.boderColor(.white, boderWidth: 0.5)
    }

    lazy var nameLabel = UILabel().then {
        $0.textColor = UIColor.adapterColor("#FFFDEA")
        $0.font = .xRegular(12.fit)
    }
    
    lazy var descLabel = UILabel().then {
        $0.textColor = UIColor.adapterColor("#FFFDEA")
        $0.font = .xMedium(12.fit)
    }
    
    lazy var bookImageView = UIImageView().then {
        $0.image = R.image.years_entity_bs()
    }
    
    //当前勋章
    lazy var awardIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    lazy var bookLabel = UILabel.label(.sBold(16.fit), textColor: UIColor.adapterColor("#FEE2BE"), text: "西西弗三十周年纪念徽章")
    
    lazy var entityStackView: UIStackView = {
        let stack = UIStackView()
        stack.alignment = .center
        stack.distribution = .equalSpacing
        stack.spacing = 8.fit
        return stack
    }()
    
    lazy var timeLable = UILabel.label(.xMedium(12.fit), textColor: UIColor.adapterColor("#FFFDEA"), text: "【免费赠送】线上预约 · 线下门店领取（5选1）")
    lazy var footerQrView = YearsShareKitQrCodeView().then {
        $0.shareDateStr = ""
        $0.backgroundColor = .clear
    }

}
