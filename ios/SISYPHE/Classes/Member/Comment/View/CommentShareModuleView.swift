//
//  CommentShareModuleView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class CommentShareModuleView: UIView, WriteOffLblProtocol {
    let kLikeBtnMagin = 5.0

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var ipAddressLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.text = ""
        return view
    }()

    var type: CommentListType = .all
    var model: CommentListModel = CommentListModel() {
        didSet {
            replayButton.isHidden = true
            if model.parentCode == "0" {
                replayButton.text = "共\(model.allReply)条回复"
            } else {
                if model.parentOneLevelItem != nil {
                    replayButton.text = "共\(model.parentOneLevelItem!.allReply)条回复"
                }
            }
            nameLabel.text = model.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount, logoUrlString: model.officialIdentityImageUrl)
            ipAddressLabel.isHidden = false
            if model.showStatus == 1 {
                ipAddressLabel.isHidden = true
                contentLabel.text = model.hideReason
                contentLabel.textColor = UIColor.adapterColor("#999999", 0.4)
            } else {
                contentLabel.textColor = UIColor.x333333
                contentLabel.text = model.content
            }

            if model.hasThumbsUp == 1 {
                likeButton.isSelected = false
                likeLbl.textColor = UIColor.adapterColor("#000000", 0.3)
            } else {
                likeButton.isSelected = true
                likeLbl.textColor = UIColor.adapterColor("#C20000")
            }

            ipAddressLabel.text = model.showIpAddress
            if model.refType == .shareWinWill {
                likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeSelected, 16, .xDFA450), for: .selected)
                if model.hasThumbsUp != 1 {
                    likeLbl.textColor = UIColor.adapterColor("#DFA450")
                }
            }

            likeLbl.text = model.likeStr

            if model.showMore { // 有回复
                replayButton.isHidden = false
                upConsDisplayRepaly()
            } else {
                replayButton.isHidden = true
                upConsHiddenRepaly()
            }
            setupNameTitle()
        }
    }

    var levelType: CommentLevelType? {
        didSet {
            if levelType == .one {
                iconView.snp.remakeConstraints { make in
                    make.left.top.equalToSuperview()
                    make.width.height.equalTo(36)
                }
                iconView.cornerRadius = 18
                nameLabel.snp.remakeConstraints { make in
                    make.top.equalTo(iconView)
                    make.left.equalTo(iconView.snp.right).offset(12)
                    make.height.equalTo(22)
                    make.right.equalToSuperview()
                }
                nameLabel.font = .xRegular(14)
            } else {
                iconView.snp.remakeConstraints { make in
                    make.left.top.equalToSuperview()
                    make.width.height.equalTo(22)
                }
                iconView.cornerRadius = 11
                nameLabel.snp.remakeConstraints { make in
                    make.top.equalTo(iconView)
                    make.left.equalTo(iconView.snp.right).offset(12)
                    make.height.equalTo(20)
                    make.right.equalToSuperview()
                }
                nameLabel.font = .xRegular(12)
            }
        }
    }

    /// 额外增加高度
    func upConsDisplayRepaly() {
        likeButton.snp.updateConstraints { make in
            make.bottom.equalTo(-38)
        }
    }

    func upConsHiddenRepaly() {
        likeButton.snp.updateConstraints { make in
            make.bottom.equalTo(-kCommentModuleMargin)
        }
    }

    func viewLayout() {
        addSubview(nameLabel)
        addSubview(contentLabel)
        addSubview(iconView)
        addSubview(replayButton)
        addSubview(likeButton)
        addSubview(likeLbl)
        addSubview(timeLbl)
        addSubview(writeOffLbl)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(10)
            make.width.height.equalTo(36)
        }
        nameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.height.equalTo(22)
            make.right.equalToSuperview()
        }

        writeOffLbl.snp.makeConstraints { maker in
            maker.left.equalTo(nameLabel).offset(80)
            maker.centerY.equalTo(nameLabel)
        }

        contentLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(8)
            make.left.equalTo(nameLabel)
            make.right.equalToSuperview()
        }

        // 确定控件总高
        likeButton.snp.makeConstraints { make in
            make.top.equalTo(contentLabel.snp.bottom).offset(10)
            make.width.height.equalTo(16)
            make.right.equalTo(likeLbl.snp.left).offset(-5)
            make.bottom.equalTo(-4)
        }
        likeLbl.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalTo(likeButton).offset(2)
        }
        timeLbl.snp.makeConstraints { make in
            make.left.equalTo(contentLabel)
            make.centerY.equalTo(likeButton).offset(2)
        }

        replayButton.snp.makeConstraints { make in
            make.top.equalTo(likeButton.snp.bottom).offset(2)
            make.left.equalTo(contentLabel)
            make.right.equalTo(contentLabel).offset(-80)
            make.height.equalTo(30).priority(.high)
        }

        addSubview(twoLevelNameContentView)
        twoLevelNameContentView.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(12)
            make.centerY.equalTo(nameLabel)
            make.height.equalTo(26)
            make.right.equalToSuperview()
        }
        
        addSubview(ipAddressLabel)
        ipAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLbl.snp.right).offset(4)
            make.centerY.equalTo(timeLbl)
        }
    }

    func setupNameTitle() {
        twoLevelNameContentView.isHidden = true

        var font = UIFont.xMedium(14)
        if levelType != .one {
            font = UIFont.xMedium(14)
        }

        nameLabel.isHidden = true
        twoLevelNameContentView.levelType = levelType ?? .one
        if model.status == .writeOff { // 用户已经注销的情况
            iconView.image = R.image.ic_writeoff()
//            self.nameLabel.text = model.userCode

            twoLevelNameContentView.isHidden = false
            twoLevelNameContentView.model = model
        } else {
            iconView.si.loadImagePath(path: model.avatarUrl, placeholder: model.deaultImage, true)
            writeOffLbl.isHidden = true

            if model.parentDTO.commentLevel == "2" {
                if model.parentDTO.status == .writeOff { // 当回复人被注销时，不显示名称
                    twoLevelNameContentView.isHidden = false
                    twoLevelNameContentView.model = model
                } else {
                    let attstring = NSMutableAttributedString(string: "\(model.name) 回复 \(model.parentDTO.name)", attributes: [.foregroundColor: UIColor.adapterColor("#7A7A7A"), .font: font])
                    attstring.setAttributes([.foregroundColor: UIColor.adapterColor("#000000"), .font: font], range: NSRange(location: model.name.count + 1, length: 2))
                    nameLabel.attributedText = attstring
                    nameLabel.lineBreakMode = .byTruncatingTail
                    nameLabel.isHidden = false
                }
            } else {
                nameLabel.text = model.name
                nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount, logoUrlString: model.officialIdentityImageUrl)
                nameLabel.font = font
                nameLabel.isHidden = false
            }
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    // MARK: - lazy propertiesQOrderDetailInfoCell

    lazy var nameLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textColor = .x999999
        view.text = ""

        return view
    }()

    lazy var contentLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textAlignment = .justified
        view.textColor = UIColor.adapterColor("#333333")
        view.text = ""
        view.numberOfLines = 5
        return view
    }()

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.image = R.image.ic_order_integral()
        view.cornerRadius = 18
        view.si.addHeaderBorder()
        view.clipsToBounds = true
        return view
    }()

    /// 二级评论，有注销用户的情况下，逻辑View
    lazy var twoLevelNameContentView = CommentSubNameModleView().then { view in
//        view.backgroundColor = .xFAFAFA
        view.isHidden = true
    }

    lazy var replayButton = UILabel().then {
        $0.textColor = .adapterColor("#048726")
        $0.font = .xRegular(12)
    }

    lazy var likeButton = UIButton().then { btn in
        btn.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeunSelected, 16, .x999999), for: .normal)
        btn.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeSelected, 16, .xE91331), for: .selected)
    }

    lazy var likeLbl = UILabel().then { label in
        label.text = ""
        label.textColor = UIColor.adapterColor("#000000", 0.3)
        label.font = .xRegular(11)
    }

    lazy var timeLbl = UILabel().then { label in
        label.textColor = UIColor.adapterColor("#999999")
        label.font = .xRegular(12)
        label.text = ""
    }

    lazy var writeOffLbl = self.getWriteOffLbl()
}
