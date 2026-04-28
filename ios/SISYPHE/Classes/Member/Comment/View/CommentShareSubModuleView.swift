//
//  CommentShareSubModuleView.swift
//  SISYPHE
//
//  Created by Link on 2022/3/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import CJLabel
import UIKit
import Lottie
import SnapKit
import let SiSYPHEBase.kMargin


class CommentShareSubModuleView: CommentBaseModuleView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 点击开更多按钮
    var showMoreBlock: Function?
    
    var isPersonResign = false // 当条评论用户是否注销
    var isReplyPersonResign = false // 回复当条评论用户是否注销

    var type: CommentListType = .all
    var model: CommentListModel = CommentListModel() {
        didSet {

            likeButton.isHidden = false
            likeAnimationImageView.isHidden = true
            replayButton.isHidden = true

            if model.parentCode == "0" {
                replayCountLbl.text = "共\(model.allReply)条回复"
            } else {
                if model.parentOneLevelItem != nil {
                    replayCountLbl.text = "共\(model.parentOneLevelItem!.allReply)条回复"
                }
            }

            self.setupContent()

            if model.isJudgeLikeAnimation {
                if model.refType == .winWill {
                    likeAnimationImageView.animation = LottieAnimation.named("like_data_gold")
                } else {
                    likeAnimationImageView.animation = LottieAnimation.named("like_data")
                }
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
//            if model.hasThumbsUp == 1 { // 未点赞
//                selectedLike = false
//                likeAnimationImageView.currentProgress = 0
//                likeLbl.textColor = UIColor.x999999
//
//            } else {
//                selectedLike = true
//                likeAnimationImageView.currentProgress = 1
//                likeLbl.textColor = UIColor.adapterColor("#C20000")
//            }

            if model.showMore { // 有回复
                replayButton.isHidden = false
                upConsDisplayRepaly(likeButton)
            } else {
                replayButton.isHidden = true
                upConsHiddenRepaly(likeButton)
            }
//            if type == .all {
//                showMoreLoadView(false)
//
//            } else if type == .detail {
//                showMoreLoadView(model.hasLoadMore)
//            }
        }
    }

    func upConsDelete() {
//        moreButton.isHidden = true
//        likeButton.isHidden = true
        likeLbl.isHidden = true
        timeLbl.isHidden = true
        contentLabel.snp.remakeConstraints { make in
            make.top.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-10)
            make.bottom.equalTo(-kMargin)
        }
    }
    
    var isFirstSubComment: Bool = false {
        didSet {
            if isFirstSubComment {
                topMarginCorner.snp.updateConstraints { make in
                    make.height.equalTo(8)
                }
            }else{
                topMarginCorner.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
            }
        }
    }
    
    var isLastSubComment: Bool = false {
        didSet {
            if isLastSubComment {
                bottomMarginCorner.snp.updateConstraints { make in
                    make.height.equalTo(10)
                }
            }else{
                bottomMarginCorner.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
            }
        }
    }

    func setupContent() {
        // 评论内容
        var contentString = NSMutableAttributedString(string: model.content, attributes: [.foregroundColor: UIColor.adapterColor("#666666", 1.0)] )
        if model.showStatus == 1 {
            contentString = NSMutableAttributedString(string: model.hideReason)
            if type == .detail {
                upConsDelete()
                contentString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#999999", 1.0), range: NSMakeRange(0, contentString.string.count))
            }
        }
        contentString.addAttribute(.font, value: UIFont.xLight(14), range: NSMakeRange(0, contentString.string.count))

        // 昵称
        let nameString = NSMutableAttributedString(string: "")
        let nameColor = UIColor.adapterColor("#999999")
        
        self.isPersonResign = false
        self.isReplyPersonResign = false
        
        var linkOne: NSAttributedString? // 评论用户点击事件
        var linkTwo: NSAttributedString? // 评论父级点击事件
        let attConfig = CJLabel.configureAttributes(nil, isLink: false, activeLinkAttributes: nil, parameter: nil, clickLinkBlock: nil, longPress: nil)
        
        if model.status == .writeOff { // 评论用户已经注销
            self.isPersonResign = true
        } else {
            nameString.append(NSMutableAttributedString(string: model.name, attributes: [.foregroundColor: nameColor, .font: UIFont.xRegular(14)]))
            linkOne = CJLabel.initWith(model.name, strIdentifier: "one", configure: attConfig) // 第一个点击事件
        }
        
        if model.parentDTO.commentLevel == "2" { // 该评论主评论是2级评论
            if model.parentDTO.status == .writeOff {// 主评论用户已经注销
                self.isReplyPersonResign = true
                nameString.append(NSMutableAttributedString(string: " 回复  ", attributes: [.font: UIFont.xLight(14), .foregroundColor: UIColor.adapterColor("#666666", 1.0)]))
            }else{
                let replyName = NSMutableAttributedString(string: " 回复 \(model.parentDTO.name)：", attributes: [.font: UIFont.xLight(14), .foregroundColor: UIColor.adapterColor("#666666", 1.0)])
                replyName.addAttribute(.foregroundColor, value: nameColor, range: NSMakeRange(4, model.parentDTO.name.count+1))
                replyName.addAttribute(.font, value: UIFont.xRegular(14), range: NSMakeRange(4, model.parentDTO.name.count+1))
                
                nameString.append(replyName)
                linkTwo = CJLabel.initWith(model.parentDTO.name, strIdentifier: "two", configure: attConfig) // 第一个点击事件
            }
        }else{
            nameString.append(NSMutableAttributedString(string: "：", attributes: [.font: UIFont.xRegular(14), .foregroundColor: nameColor]))
        }
        // 最终评论数据
        nameString.append(contentString)
        var commentAttString = nameString
        
        // 点击名称事件
        attConfig?.clickLinkBlock = { linkModel in

        }
        
        attConfig?.isLink = true
        if linkOne != nil {
            commentAttString = CJLabel.configureAttrString(commentAttString, with: linkOne!, strIdentifier: "one", sameStringEnable: true, configure: attConfig)
        }

        if linkTwo != nil {
            commentAttString = CJLabel.configureAttrString(commentAttString, with: linkTwo!, strIdentifier: "two", sameStringEnable: true, configure: attConfig)
        }

        if self.isPersonResign {
            commentAttString = CJLabel.insertView(atAttrString: commentAttString, view: resignIcon, viewSize: CGSize(width: 58, height: 16), at: 0, lineAlignment: .verticalAlignmentCenter, configure: attConfig)
            if self.isReplyPersonResign { // 2个用户同时注销
                commentAttString = CJLabel.insertView(atAttrString: commentAttString, view: resignReplyIcon, viewSize: CGSize(width: 58, height: 16), at: 5, lineAlignment: .verticalAlignmentCenter, configure: attConfig)
            }
        }else{
            if self.isReplyPersonResign {
                commentAttString = CJLabel.insertView(atAttrString: commentAttString, view: resignReplyIcon, viewSize: CGSize(width: 58, height: 16), at: UInt(model.name.count)+4, lineAlignment: .verticalAlignmentCenter, configure: attConfig)
            }
        }
        
        contentLabel.attributedText = commentAttString
    }

    /// 是否展示加载更多
    /// - Parameter show: 展示
//    func showMoreLoadView(_ show: Bool) {
//        if show {
//            showMoreButton.isHidden = false
//            showMoreButton.snp.updateConstraints { make in
//                make.height.equalTo(36)
//            }
//        } else {
//            if showMoreButton.isHidden {
//                return
//            }
//            showMoreButton.isHidden = true
//            showMoreButton.snp.updateConstraints { make in
//                make.height.equalTo(0)
//            }
//        }
//    }

    /// 额外增加高度
    func upConsDisplayRepaly(_ view: UIView) {
        likeButton.snp.updateConstraints { make in
            make.bottom.equalTo(-35)
        }
    }

    func upConsHiddenRepaly(_ view: UIView) {
        likeButton.snp.updateConstraints { make in
            make.bottom.equalTo(-11)
        }
    }

    func viewLayout() {
        self.backgroundColor = .clear
//        self.cornerRadius = 2
        addSubview(topMarginCorner)
        addSubview(centerBackground)
        addSubview(bottomMarginCorner)
        addSubview(contentLabel)
        addSubview(replayButton)
        replayButton.addSubview(replayCountLbl)
        replayButton.addSubview(repayCountImg)
//        addSubview(showMoreButton)
//        showMoreButton.addSubview(showMoreLbl)
//        showMoreButton.addSubview(showMoreImg)
//        addSubview(moreButton)

        replayCountLbl.textColor = UIColor.adapterColor("#999999")
        repayCountImg.isHidden = true
        addSubview(likeAnimationImageView)
        addSubview(likeButton)
        addSubview(likeLbl)
        addSubview(timeLbl)
        likeAnimationImageView.isHidden = true
        clipsToBounds = true
        
        likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeunSelected, 16, .x999999), for: .normal)
        likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeSelected, 16, .xE91331), for: .selected)
        
        topMarginCorner.snp.makeConstraints { make in
            make.height.equalTo(0)
            make.left.right.top.equalToSuperview()
        }
        bottomMarginCorner.snp.makeConstraints { make in
            make.height.equalTo(0)
            make.bottom.left.right.equalToSuperview()
        }
        centerBackground.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topMarginCorner.snp.bottom).offset(-2)
            make.bottom.equalTo(bottomMarginCorner.snp.top).offset(2)
        }

//        showMoreButton.snp.makeConstraints { make in
//            make.top.equalToSuperview()
//            make.left.equalToSuperview().offset(12)
//            make.right.equalTo(contentLabel)
//            make.height.equalTo(0)
//        }
//
//        showMoreLbl.snp.makeConstraints { make in
//            make.left.equalToSuperview()
//            make.top.equalToSuperview().offset(8)
//        }
//        showMoreImg.snp.makeConstraints { make in
//            make.left.equalTo(showMoreLbl.snp.right).offset(4)
//            make.centerY.equalTo(showMoreLbl)
//        }
//
//        let lineView = UIView()
//        lineView.backgroundColor = .adapterColor("#DFA450")
//        lineView.isUserInteractionEnabled = false
//        showMoreButton.addSubview(lineView)
//        lineView.snp.makeConstraints { make in
//            make.left.equalTo(showMoreImg.snp.right).offset(15)
//            make.centerY.equalTo(showMoreImg)
//            make.right.equalTo(contentLabel)
//            make.height.equalTo(0.5)
//        }
        
        contentLabel.textColor = UIColor.adapterColor("#666666")
        contentLabel.snp.remakeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(topMarginCorner.snp.bottom).offset(-2)
            make.right.equalToSuperview().offset(-10)
        }
      
        // 确定控件总高
        likeLbl.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-10)
            make.centerY.equalTo(likeButton).offset(1)
        }
        
        likeButton.snp.makeConstraints { make in
            make.width.height.equalTo(20)
            make.top.equalTo(contentLabel.snp.bottom).offset(4)
            make.right.equalTo(likeLbl.snp.left).offset(-3)
            make.bottom.equalTo(-2)
        }
//        moreButton.si.setEnlargeEdge(top: 15, bottom: 15, left: 5, right: 15)

        replayButton.snp.makeConstraints { make in
            make.top.equalTo(likeButton.snp.bottom).offset(2)
            make.left.equalTo(contentLabel)
            make.right.equalTo(contentLabel).offset(-80)
            make.height.equalTo(30).priority(.high)
        }

        replayCountLbl.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.bottom.equalToSuperview()
        }
        repayCountImg.snp.makeConstraints { make in
            make.left.equalTo(replayCountLbl.snp.right).offset(4)
            make.centerY.equalTo(replayCountLbl)
            make.width.equalTo(5.43)
            make.height.equalTo(9.38)
        }

//        likeButton.snp.makeConstraints { make in
//            make.right.equalTo(moreButton.snp.left).offset(-12)
//            make.width.height.equalTo(16)
//            make.centerY.equalTo(moreButton.snp.centerY)
//        }
        likeAnimationImageView.snp.makeConstraints { make in
            make.edges.equalTo(likeButton)
        }

        likeButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 20, right: 5)
        
        timeLbl.snp.makeConstraints { make in
            make.left.equalTo(contentLabel)
            make.centerY.equalTo(likeButton).offset(1)
        }
        
        addSubview(ipAddressLabel)
        ipAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLbl.snp.right).offset(4)
            make.centerY.equalTo(timeLbl)
        }
    }

    override func didMoveToWindow() {
        super.didMoveToWindow()
        likeAnimationImageView.isHidden = true
        likeButton.isHidden = false
        if model.showStatus == 1 {
            if type == .detail {
                likeButton.isHidden = true
                return
            }
        }
        let tempModel = model
        model = tempModel
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }

    lazy var contentLabel: CJLabel = {
        let view = CJLabel.init(frame: CGRect.zero)
        view.font = .xLight(14)
        view.numberOfLines = 5
        return view
    }()
    
    // 注销图标
    lazy var resignIcon = UIImageView.init(image: R.image.comment_user_resign_icon()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }
    
    // 注销图标
    lazy var resignReplyIcon = UIImageView.init(image: R.image.comment_user_resign_icon()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }

    // 顶部间距圆角
    lazy var topMarginCorner = UIView().then { view in
        view.cornerRadius = 2
        view.backgroundColor = .xF0F0F0
    }
    // 底部间距圆角
    lazy var bottomMarginCorner = UIView().then { view in
        view.cornerRadius = 2
        view.backgroundColor = .xF0F0F0
    }
    // 中间背景
    lazy var centerBackground = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
}
