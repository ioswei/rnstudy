//
//  CulturalCommentCell.swift
//  SISYPHE
//
//  Created by Link on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.kMargin
import UIKit

class CulturalCommentCell: BaseCell, WriteOffLblProtocol {
    let viewModel = CommentListViewModel()
    var timeSetp: CGFloat = 0

    override func viewLayout() {
        contentView.addSubview(nameLabel)
        contentView.addSubview(contentLabel)
        contentView.addSubview(iconView)
        contentView.addSubview(writeOffLbl)
        contentView.addSubview(lineView)
        addCons()
    }

    var commentItem = CommentListModel() {
        didSet {
            nameLabel.text = commentItem.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: commentItem.isOfficialAccount, logoUrlString: commentItem.officialIdentityImageUrl)
//            contentLabel.text = commentItem.content
            contentLabel.attributedText = commentItem.contentAttributedString
            publishTimeLabel.text = QDate.timeTransRule(timeStamp: commentItem.createTimeLong)
            ipAddressLabel.text = commentItem.showIpAddress

            likeLbl.text = commentItem.likeStr
            if commentItem.hasThumbsUp == 1 { // 未点赞
                selectedLike = false
                likeAnimationImageView.currentProgress = 0
                likeLbl.textColor = UIColor.x999999
            } else {
                selectedLike = true
                likeAnimationImageView.currentProgress = 1
                likeLbl.textColor = UIColor.adapterColor("#C20000")
            }

            if commentItem.status == .writeOff {
                self.iconView.image = R.image.ic_writeoff()
                self.nameLabel.text = commentItem.userCode
                self.writeOffLbl.isHidden = false
            } else {
                iconView.si.loadImagePath(path: commentItem.avatarUrl, placeholder: commentItem.deaultImage, true)
                self.writeOffLbl.isHidden = true
            }
        }
    }

    @objc func zanClick() {
        let timeOff = Date().timeIntervalSince1970 - timeSetp
        if timeOff < 0.25 {
            return
        }
        timeSetp = Date().timeIntervalSince1970
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        let listModel = commentItem
        if listModel.hasThumbsUp == 0 { // 是否点赞 0点赞 1未点赞 -> 需要取消点赞
            // 假数据
            listModel.hasThumbsUp = 1
            listModel.thumbsUp = listModel.thumbsUp - 1
            let number = listModel.thumbsUp
            likeLbl.textColor = UIColor.x999999
            likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
            selectedLike = false
            self.viewModel.commentThumbup(listModel.commentCode, 2)
        } else {
            // 假数据
            listModel.hasThumbsUp = 0
            listModel.thumbsUp = listModel.thumbsUp + 1
            let number = listModel.thumbsUp
            likeLbl.textColor = UIColor.adapterColor("#C20000")
            likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
            self.viewModel.commentThumbup(listModel.commentCode, 1)
            selectedLike = true
            listModel.isJudgeLikeAnimation = false
            likeAnimationImageView.play { _ in
            }
        }
    }

    var selectedLike: Bool = false {
        didSet {
            if selectedLike != oldValue {
                if selectedLike == true {
                    if upSelectedDelay == false {
                        likeAnimationImageView.currentProgress = 1
                    } else {
                        upSelectedDelay = false
                    }
                } else {
                    likeAnimationImageView.currentProgress = 0
                }
            }
        }
    }

    var upSelectedDelay = false

    func addCons() {
        iconView.snp.makeConstraints { make in
            make.top.equalTo(15.5)
            make.left.equalTo(kMargin)
            make.width.height.equalTo(28)
        }

        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(8)
            make.centerY.equalTo(iconView)
        }

//        contentLabel.snp.makeConstraints { (make) in
//            make.left.equalTo(iconView)
//            make.right.equalTo(-kMargin)
//            make.top.equalTo(51.5)
//            make.bottom.equalTo(-15.5)
//        }

        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel)
            make.trailing.equalToSuperview().offset(-kMargin)
            make.top.equalToSuperview().offset(51.5)
            make.bottom.equalToSuperview().offset(-44)
        }

        writeOffLbl.snp.makeConstraints { maker in
            maker.left.equalTo(nameLabel.snp.right).offset(5)
            maker.centerY.equalTo(nameLabel)
        }

        lineView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
            make.height.equalTo(0.5)
        }
        contentView.addSubviews([publishTimeLabel, ipAddressLabel, likeButton, likeLbl, likeAnimationImageView])

        publishTimeLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(contentLabel.snp.bottom).offset(12)
        }

        ipAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(publishTimeLabel.snp.right).offset(4)
            make.centerY.equalTo(publishTimeLabel)
        }

        likeButton.snp.makeConstraints { make in
            make.right.equalTo(likeLbl.snp.left).offset(-3)
            make.width.height.equalTo(16)
            make.centerY.equalTo(publishTimeLabel).offset(-2)
        }
        likeButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 20, right: 5)

        likeLbl.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-kMargin)
            make.centerY.equalTo(publishTimeLabel).offset(-1)
        }

        likeAnimationImageView.snp.makeConstraints { make in
            make.edges.equalTo(likeButton)
        }
    }

    lazy var lineView = UIView().then { view in
        view.backgroundColor = .adapterColor("#F0F0F0")
    }

    lazy var writeOffLbl = self.getWriteOffLbl()

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.image = R.image.ic_order_integral()
        view.cornerRadius = 14
        view.clipsToBounds = true
        view.tag = 0
//        view.isUserInteractionEnabled = true
        view.si.addHeaderBorder()
        return view
    }()

    lazy var nameLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.x7A7A7A
        view.text = ""
        view.tag = 1
//        view.isUserInteractionEnabled = true
        return view
    }()

    lazy var contentLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(14)
        view.textAlignment = .justified
        view.textColor = UIColor.x333333
        view.text = ""
        view.numberOfLines = 5
        return view
    }()

    lazy var likeLbl = UILabel().then { label in
        label.text = ""
        label.textColor = .x999999
        label.font = .xLight(12)
    }

    lazy var likeButton = UIButton().then { button in
        button.addTarget(self, action: #selector(zanClick), for: .touchUpInside)
    }

    lazy var likeAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.loopMode = .playOnce
        imageView.animation = LottieAnimation.named("like_data")
        imageView.isUserInteractionEnabled = false
        return imageView
    }()

    lazy var publishTimeLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.text = ""
        return view
    }()

    lazy var ipAddressLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.text = ""
        return view
    }()
}
