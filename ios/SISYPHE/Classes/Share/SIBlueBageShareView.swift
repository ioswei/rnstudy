//
//  SIBlueBageShareView.swift
//  SISYPHE
//
//  Created by blank on 2024/7/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import SiSYPHEBase
import SiSYPHEUIKit
import SnapKit

class SIBlueBageShareView: UIView {
    static let height: CGFloat = 758.sfit

    // MARK: - Setter

    var shareModel: ShareModel = ShareModel() {
        didSet {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.contentImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name) 获得了此勋章"
            
            if let model = shareModel.infoModel, let infoModel = model as? SIBlueBageShareInfoModel {
                self.qrCodeView.shareDateStr = shareModel.shareUrl
                badgeLabel.text = infoModel.badgeName
                tipLabel.text = infoModel.badgeRemark
                timeLable.text = "\(infoModel.getTime)获得"
                awardIMG.si.loadImagePath(path: infoModel.badgeImage)
                bgImageView.si.loadImagePath(path: infoModel.badgeBgImage)
//                if model.sharText.count > 0 {
//                    qrCodeView.tipBottomLabel.text = infoModel.sharText
//                }
            }
        }
    }

    // MARK: - Lifecycle

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        addSubview(bgImageView)
        addSubview(qrCodeView)

        bgImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(-ShareKitQrCodeView.height)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }

        bgImageView.addSubviews([avatarImageView, nameLabel, awardIMG, badgeLabel, tipLabel, timeLable, leftImageView, rightImageView])

        avatarImageView.snp.makeConstraints { make in
            make.width.height.equalTo(56.sfit)
            make.centerX.equalToSuperview()
            make.top.equalTo(64.sfit)
        }

        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(avatarImageView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.centerX.equalToSuperview()
        }

        awardIMG.snp.makeConstraints { maker in
            maker.top.equalTo(nameLabel.snp.bottom).offset(48.sfit)
            maker.width.height.equalTo(228.sfit)
            maker.centerX.equalToSuperview()
        }

        badgeLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(awardIMG.snp.bottom).offset(36.sfit)
        }

        tipLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()

            maker.top.equalTo(badgeLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        timeLable.snp.makeConstraints { make in
            make.top.equalTo(tipLabel.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.centerX.equalToSuperview()
        }

        leftImageView.snp.makeConstraints { make in
            make.right.equalTo(timeLable.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.width.equalTo(33)
            make.height.equalTo(1)
            make.centerY.equalTo(timeLable)
        }

        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(timeLable.snp.right).offset(SpacingMacro.spacing_xxs)
            make.width.height.centerY.equalTo(leftImageView)
        }
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Getter

    lazy var bgImageView = UIImageView().then {
        $0.backgroundColor = .white
    }

    lazy var avatarImageView: SIAvatarView = {
        let view = SIAvatarView(sizeEnum: .custom(value: 56.sfit))
        view.contentImageView.cornerRadius = 56.sfit/2
        view.cornerImageView.backgroundColor = .clear
        return view
    }()

    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .adapterColor("#CFF2FB")
        $0.font = .xRegular(16.sfit)
    }

    lazy var awardIMG = UIImageView(image: R.image.activity_alertSuccess_success()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }

    lazy var badgeLabel = UILabel.label(.sBold(28.sfit), textColor: UIColor.adapterColor("#CFF2FB"), text: "蓝色禁区")
    lazy var tipLabel = UILabel.label(.sBold(16.sfit), textColor: UIColor.adapterColor("#CFF2FB"), text: "主题活动纪念虚拟勋章")
    lazy var timeLable = UILabel.label(.xRegular(12.sfit), textColor: UIColor.adapterColor("#E4F9FF"), text: "2023.4.23 获得")

    lazy var leftImageView = UIImageView(image: R.image.blue_bage_left())
    lazy var rightImageView = UIImageView(image: R.image.blue_bage_right())

    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.tipBottomLabel.text = "参与主题活动"
        codeView.tipTopLabel.text = "打开西西弗APP"
    }
}
