//
//  SIBLPartnerShareView.swift
//  SISYPHE
//
//  Created by awl on 2024/7/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SiSYPHEUIKit
import SiSYPHEBase

class SIBLPartnerShareView: UIView {

    static let height: CGFloat = 1067
    
    static let bgHeight: CGFloat = 981
    
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            
            guard let model = shareModel.partnerModel else { return }
            guard let rankModel = model.rankData else { return }

            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name)"
           
            self.qrCodeView.shareDateStr = shareModel.shareUrl
            
            if rankModel.roleInfo.count >= 2 {
                roleLeftImageView.si.loadImagePath(path: rankModel.roleInfo[0].img)
                roleRightImageView.si.loadImagePath(path: rankModel.roleInfo[1].img)
                leftRoleLabel.text = rankModel.roleInfo[0].name
                rightRoleLabel.text = rankModel.roleInfo[1].name
            }
            
            centerVoteLabel.text = "\(rankModel.myRankNum)"
            voteNumberLabel.text = QTools.formatWithCommas(numberString: "\(rankModel.num)")
            
            let attributedPrice = NSMutableAttributedString(string: "NO.\(rankModel.rankNum)")
            attributedPrice.addAttribute(.font, value: UIFont.xbarlowBoldItalic(18.sfit), range: NSMakeRange(1, 1))
            rankNumberLabel.attributedText = attributedPrice

            updateRankUI(model: model)

            self.layoutIfNeeded()

        }
    }
    
    var lastView: SIBLPatnerRankItemView?
    
    func updateRankUI(model: SISharePartnerModel) {
        
        if let list = model.rankList {
            for (index, item) in list.enumerated() {
                if index == 3 {
                    break
                }
                let itemView = SIBLPatnerRankItemView()
                itemView.setupModel(item)
                itemView.setupIndex(index + 1)
                addSubview(itemView)
                itemView.snp.makeConstraints { make in
                    make.left.equalToSuperview().offset(40.sfit)
                    make.right.equalToSuperview().inset(44.sfit)
                    make.height.equalTo(48.sfit)
                    if let last = lastView {
                        make.top.equalTo(last.snp.bottom).offset(-2)
                    } else {
                        make.top.equalTo(voteTipLabel.snp.bottom).offset(10.sfit)
                    }
                }
                lastView = itemView
            }
        }

    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(bgImageView)
        addSubview(qrCodeView)
        bgImageView.snp.makeConstraints { (make) in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(SIBLPartnerShareView.bgHeight.sfit)
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height.sfit)
        }
        
        addSubviews([topTextImageView, roleLeftImageView, roleRightImageView,
                                 leftRoleLabel, rightRoleLabel, avatarView, nameLabel, leftVoteLabel, centerVoteLabel,
                                 rightVoteLabel, tipVoteLabel, rankTipLabel, rankNumberLabel, voteTipLabel, voteNumberLabel,
                                 bottomTipLabel])
        
        topTextImageView.snp.makeConstraints { make in
//            48/SIBLPartnerShareView.height * SIBLPartnerShareView.height.sfit
            make.top.equalTo(48.sfit)
            make.centerX.equalToSuperview()
            make.width.equalTo(355.sfit)
            make.height.equalTo(201.sfit)
        }
        
        roleLeftImageView.snp.makeConstraints { make in
            make.right.equalTo(bgImageView.snp.centerX).offset(6)
            make.width.equalTo(148.sfit)
            make.height.equalTo(210.sfit)
            make.top.equalTo(303.sfit)
        }
        
        roleRightImageView.snp.makeConstraints { make in
            make.left.equalTo(bgImageView.snp.centerX).offset(-6)
            make.width.height.top.equalTo(roleLeftImageView)
        }
        
        leftRoleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(roleLeftImageView)
            make.bottom.equalTo(roleLeftImageView).offset(4)
        }
        
        rightRoleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(roleRightImageView)
            make.bottom.equalTo(roleRightImageView).offset(4)
        }

        avatarView.snp.makeConstraints { make in
            make.height.width.equalTo(24)
//            556/SIBLPartnerShareView.height * SIBLPartnerShareView.height.sfit
            make.top.equalTo(556.sfit)
            make.left.equalTo(44.sfit)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(avatarView)
            make.left.equalTo(avatarView.snp.right).offset(7)
        }
        
        leftVoteLabel.snp.makeConstraints { make in
            make.left.equalTo(avatarView)
            make.top.equalTo(avatarView.snp.bottom).offset(10.sfit)
        }
        
        centerVoteLabel.snp.makeConstraints { make in
            make.centerY.equalTo(leftVoteLabel).offset(-2)
            make.left.equalTo(leftVoteLabel.snp.right).offset(7)
        }
        
        rightVoteLabel.snp.makeConstraints { make in
            make.centerY.equalTo(leftVoteLabel)
            make.left.equalTo(centerVoteLabel.snp.right).offset(7)
        }
        
        tipVoteLabel.snp.makeConstraints { make in
            make.top.equalTo(leftVoteLabel.snp.bottom).offset(2)
            make.left.equalTo(leftVoteLabel)
        }
        
        rankTipLabel.snp.makeConstraints { make in
//            676/SIBLPartnerShareView.height * SIBLPartnerShareView.height.sfit
            make.top.equalTo(676.sfit)
            make.left.equalTo(avatarView)
        }
        
        rankNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(rankTipLabel.snp.right).offset(10)
            make.centerY.equalTo(rankTipLabel).offset(-2)
        }
        
        voteTipLabel.snp.makeConstraints { make in
            make.left.equalTo(avatarView)
            make.top.equalTo(rankTipLabel.snp.bottom).offset(5)
        }
        
        voteNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(voteTipLabel.snp.right).offset(10)
            make.centerY.equalTo(voteTipLabel).offset(-2)
        }
        
        //==============排行榜前三

        bottomTipLabel.snp.makeConstraints { make in
//            -115/SIBLPartnerShareView.height * SIBLPartnerShareView.height.sfit
            make.bottom.equalTo(-120.sfit)
            make.centerX.equalToSuperview()
        }
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Getter
    lazy var bgImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
//        $0.image = R.image.bl_pr_bg()
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .blueLockRank
    }
    
    lazy var topTextImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
//        $0.image = R.image.bl_pr_top_text()
    }
    
    lazy var roleLeftImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
    }
    
    lazy var roleRightImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
    }
    
    lazy var leftRoleLabel = UILabel.label(.xMedium(20.sfit), textColor: UIColor.white, text: "凪诚士郎")
    lazy var rightRoleLabel = UILabel.label(.xMedium(20.sfit), textColor: UIColor.white, text: "御影玲王")
    
    lazy var avatarView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.cornerRadius = 12
        view.addSubview(self.avatarImageView)
        self.avatarImageView.snp.makeConstraints { make in
            make.height.width.equalTo(22)
            make.centerX.centerY.equalToSuperview()
        }
    }
    
    lazy var avatarImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 11
        imageView.borderColor = UIColor.white
        imageView.borderWidth = 0.5
        
    }
    
    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .left
        $0.textColor = UIColor.adapterColor("#FFFFFF", 0.8)
        $0.font = .xRegular(14.sfit)
    }
    
    lazy var leftVoteLabel = UILabel.label(.xMedium(14.sfit), textColor: UIColor.white, text: "我为他们投过")
    lazy var centerVoteLabel = UILabel.label(.xbarlowBoldItalic(32.sfit), textColor: UIColor.adapterColor("#EAFF00"), text: "2")
    lazy var rightVoteLabel = UILabel.label(.xMedium(14.sfit), textColor: UIColor.white, text: "票！")
    lazy var tipVoteLabel = UILabel.label(.xMedium(20.sfit), textColor: UIColor.white, text: "来为这组搭档投票助力吧！")
    
    lazy var rankTipLabel = UILabel.label(.xRegular(16.sfit), textColor: UIColor.white, text: "当前人气")
    lazy var rankNumberLabel = UILabel.label(.xbarlowBoldItalic(24.sfit), textColor: UIColor.adapterColor("#5785DE"), text: "NO.20")
    
    lazy var voteTipLabel = UILabel.label(.xRegular(16.sfit), textColor: UIColor.white, text: "当前票数")
    lazy var voteNumberLabel = UILabel.label(.xbarlowBoldItalic(24.sfit), textColor: UIColor.adapterColor("#5785DE"), text: "19,987,638")
    
    
    lazy var bottomTipLabel = UILabel.label(.xRegular(14.sfit), textColor: UIColor.white, text: "长按识别二维码为搭档投票助力")


}

class SIBLPatnerRankItemView: UIView {
    
    lazy var sortNumLabel = UILabel().then { label in
        label.textColor = UIColor.adapterColor("#004099")
        label.text = "1"
        label.font = .xSemibold(28.sfit)
        label.textAlignment = .center
    }
    
    lazy var headImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var headOtherImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "凪诚士郎 & 御影玲王"
        label.textColor = .white
        label.font = .xMedium(11.sfit)
    }
    
    lazy var progressView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#EAFF00")
        view.cornerRadius = 6.sfit
    }
    
    lazy var progressLabel = UILabel().then { label in
        label.text = "1,489,844"
        label.font = .xSemibold(8.sfit)
        label.textColor = UIColor.adapterColor("#004099")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([sortNumLabel, headImgView, headOtherImgView, titleLabel, progressView])
        progressView.addSubview(progressLabel)
        sortNumLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.bottom.equalToSuperview().offset(-0.sfit)
            make.width.equalTo(18.sfit)
        }
        
        headImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24.sfit, height: 36.sfit))
            make.bottom.equalToSuperview().inset(8.sfit)
            make.left.equalTo(sortNumLabel.snp.right).offset(6.sfit)
        }
        
        headOtherImgView.snp.makeConstraints { make in
            make.size.equalTo(headImgView)
            make.bottom.equalToSuperview().inset(8.sfit)
            make.left.equalTo(headImgView.snp.right)
        }
        
        progressView.snp.makeConstraints { make in
            make.height.equalTo(12.sfit)
            make.width.equalTo(162.sfit)
            make.left.equalTo(headOtherImgView.snp.right).offset(6.sfit)
            make.bottom.equalTo(headImgView.snp.bottom)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(progressView.snp.left)
            make.top.equalTo(headImgView).offset(2.sfit)
            make.height.equalTo(20.sfit)
            make.right.equalToSuperview()
        }
        
        progressLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(6.sfit)
        }
        
    }
    
    func setupModel(_ model: SIBLRankListItemShareModel) {
        
        progressLabel.text = QTools.formatWithCommas(numberString: "\(model.num)")
        
        headImgView.si.loadImagePath(path: model.roleInfo?.first?.img ?? "")
        headOtherImgView.si.loadImagePath(path: model.roleInfo?.last?.img ?? "")
        titleLabel.text = "\(model.roleInfo?.first?.name ?? "") & \(model.roleInfo?.last?.name ?? "")"
        let progressWidth = 239.sfit * model.percentage.cgFloat / 100.0
        progressView.snp.updateConstraints { make in
            make.width.equalTo(progressWidth)
        }
    }
    
    func setupIndex(_ index: Int) {
        let attributedString = NSMutableAttributedString(string: "\(index)")
        
        // 创建文字描边属性
        let strokeTextAttributes: [NSAttributedString.Key: Any] = [
            .strokeColor: UIColor.white,      // 描边颜色
            .strokeWidth: 2            // 描边宽度，负值表示内描边
        ]
        
        // 为整个字符串添加描边属性
        attributedString.addAttributes(strokeTextAttributes, range: NSRange(location: 0, length: "\(index)".count))
        
        // 设置正常颜色
        let normalTextAttributes: [NSAttributedString.Key: Any] = [
            .foregroundColor: UIColor.adapterColor("#004099")
        ]
        
        // 为整个字符串添加正常颜色属性
        attributedString.addAttributes(normalTextAttributes, range: NSRange(location: 0, length: "\(index)".count))
        
        // 应用属性字符串到UILabel
        sortNumLabel.attributedText = attributedString
    }
    
}
