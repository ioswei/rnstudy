//
//  CommentSubModuleView.swift
//  SISYPHE
//
//  Created by Link on 2022/3/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import Lottie
import CJLabel


class CommentSubModuleView:  CommentBaseModuleView {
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
            likeAnimationImageView.isHidden = false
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

            likeLbl.text = model.likeStr
            if model.hasThumbsUp == 1 { // 未点赞
                selectedLike = false
                likeAnimationImageView.currentProgress = 0
                if model.refType == .winWill {
                    likeLbl.textColor = UIColor.adapterColor("#DFD3C3")
                } else {
                    likeLbl.textColor = UIColor.x999999
                }

            } else {
                selectedLike = true
                likeAnimationImageView.currentProgress = 1
                if model.refType == .winWill {
                    likeLbl.textColor = UIColor.xDFA450
                } else {
                    likeLbl.textColor = UIColor.adapterColor("#C20000")
                }
            }

            if model.showMore { // 有回复
                replayButton.isHidden = false
                upConsDisplayRepaly(moreButton)
            } else {
                replayButton.isHidden = true
                upConsHiddenRepaly(moreButton)
            }
            
//            if type == .all {
//                showMoreLoadView(false)
//
//            } else if type == .detail {
////                showMoreLoadView(model.hasLoadMore)
//            }
            ipAddressLabel.text = model.showIpAddress
            if model.refType == .winWill {
                self.resignIcon.image = R.image.comment_user_resign_icon_winwill()
                self.resignReplyIcon.image = R.image.comment_user_resign_icon_winwill()
//                self.backgroundColor = UIColor.adapterColor("#1A1A1A")
                topMarginCorner.backgroundColor = UIColor.adapterColor("#1A1A1A")
                centerBackground.backgroundColor = UIColor.adapterColor("#1A1A1A")
                bottomMarginCorner.backgroundColor = UIColor.adapterColor("#1A1A1A")
                
                replayCountLbl.textColor = UIColor.xDFA450
                repayCountImg.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462"))

                moreButton.setImage(R.image.ic_comment_more()?.si.imageWithTintColor(color: UIColor.adapterColor("#DFD3C3", 0.5)), for: .normal)

//                likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeunSelected, 16, UIColor.adapterColor("#DFD3C3", 0.5)), for: .normal)
//                likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeSelected, 16, UIColor.xDFA450), for: .selected)
            }
        }
    }
    
    var isFirstSubComment: Bool = false {
        didSet {
            if isFirstSubComment {
                topMarginCorner.snp.updateConstraints { make in
                    make.height.equalTo(10)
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
    

    func upConsDelete() {
        moreButton.isHidden = true
        likeButton.isHidden = true
        likeLbl.isHidden = true
        timeLbl.isHidden = true
        contentLabel.snp.remakeConstraints { make in
            make.top.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-10)
            make.bottom.equalTo(-kMargin)
        }
    }

    func setupContent() {
        foldButton.isUserInteractionEnabled = true
        foldButton.isHidden = true
        
        var nameColor = UIColor.adapterColor("#046626")
        var contentColor = UIColor.adapterColor("#333333", 1.0)
        self.timeLbl.textColor = UIColor.adapterColor("#999999")
        self.ipAddressLabel.textColor = UIColor.adapterColor("#999999")
        if model.refType == .winWill {
            contentColor = UIColor.adapterColor("#FFF8DD", 0.6)
            nameColor = UIColor.adapterColor("#D7A462")
            self.timeLbl.textColor = UIColor.adapterColor("#FFF8DD", 0.4)
            self.ipAddressLabel.textColor = UIColor.adapterColor("#FFF8DD", 0.4)
        }
        
        let kCommentOpenString = NSMutableAttributedString.init(string: "...展开").then { string in
            string.addAttribute(.foregroundColor, value: contentColor, range: NSRange(location: 0, length: 3))
            string.addAttribute(.foregroundColor, value: UIColor.clear, range: NSRange(location: 3, length: 2))
            string.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: 5))
        }
        
        let isOpen = model.isOpen
        foldButton.isSelected = isOpen
        if isOpen == true {
            contentLabel.numberOfLines = 0
        } else {
            contentLabel.numberOfLines = kMaxCommentLine
        }
        
        // 评论内容
        var contentString = NSMutableAttributedString(string: model.content, attributes: [.foregroundColor: contentColor] )
        ipAddressLabel.isHidden = false
        if model.showStatus == 1 {
            ipAddressLabel.isHidden = true
            contentString = NSMutableAttributedString(string: model.hideReason)
            if type == .detail {
                upConsDelete()
                if model.refType == .winWill {
                    contentString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#DFD3C3", 1.0), range: NSMakeRange(0, contentString.string.count))
                }else{
                    contentString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#333333", 1.0), range: NSMakeRange(0, contentString.string.count))
                }
            }
        }
        contentString.addAttribute(.font, value: UIFont.xRegular(12), range: NSMakeRange(0, contentString.string.count))

        // 昵称
        let nameString = NSMutableAttributedString(string: "")
        
        self.isPersonResign = false
        self.isReplyPersonResign = false
        
        var linkOne: NSAttributedString? // 评论用户点击事件
        var linkTwo: NSAttributedString? // 评论父级点击事件
        let attConfig = CJLabel.configureAttributes(nil, isLink: false, activeLinkAttributes: nil, parameter: nil, clickLinkBlock: nil, longPress: nil)
        
        if model.status == .writeOff { // 评论用户已经注销
            self.isPersonResign = true
        } else {
            nameString.append(NSMutableAttributedString(string: model.name, attributes: [.foregroundColor: nameColor, .font: UIFont.xSemibold(12)]))
            linkOne = CJLabel.initWith(model.name, strIdentifier: "one", configure: attConfig) // 第一个点击事件
        }
        
        if model.parentDTO.commentLevel == "2" { // 该评论主评论是2级评论
            if model.parentDTO.status == .writeOff {// 主评论用户已经注销
                self.isReplyPersonResign = true
                nameString.append(NSMutableAttributedString(string: " 回复  ", attributes: [.font: UIFont.xRegular(12), .foregroundColor: contentColor]))
            }else{
                let replyName = NSMutableAttributedString(string: " 回复 \(model.parentDTO.name)：", attributes: [.font: UIFont.xSemibold(12), .foregroundColor: contentColor])
                replyName.addAttribute(.foregroundColor, value: nameColor, range: NSMakeRange(4, model.parentDTO.name.count+1))
                replyName.addAttribute(.font, value: UIFont.xSemibold(12), range: NSMakeRange(4, model.parentDTO.name.count+1))
                
                nameString.append(replyName)
                linkTwo = CJLabel.initWith(model.parentDTO.name, strIdentifier: "two", configure: attConfig) // 第一个点击事件
            }
        }else{
            nameString.append(NSMutableAttributedString(string: "：", attributes: [.font: UIFont.xSemibold(12), .foregroundColor: nameColor]))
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
        
        setNeedsLayout()
        layoutIfNeeded()
        
//        commentAttString.addAttribute(NSAttributedString.Key.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: commentAttString.length))
        
        let width = QWidthScreen-(16+64+12+10)
        let lines = commentAttString.si.lines(width)
        
        if lines.count > kMaxCommentLine {
            foldButton.isHidden = false

            let additionalAttributedText = isOpen ?
            kCommentCloseString : kCommentOpenString
            let length = lines.prefix(kMaxCommentLine).reduce(0, { $0 + CTLineGetStringRange($1).length })
            contentLabel.attributedText = additionalAttributedText
            let truncationTokenWidth = contentLabel.sizeThatFits(.zero).width
            var maxLength = 0

            if isOpen {
                maxLength = commentAttString.length
            } else {
                maxLength = min(CTLineGetStringIndexForPosition(lines[kMaxCommentLine - 1], CGPoint(x: width - truncationTokenWidth, y: 0)), length) - 2
            }
            
            commentAttString = {
                let attributedText = NSMutableAttributedString(attributedString: commentAttString.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
                attributedText.append(additionalAttributedText)
                return attributedText
            }()
            
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = 3
            commentAttString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: commentAttString.length))
        }
        
        contentLabel.attributedText = commentAttString
    }
    
    // 折叠点击
    @objc func foldClick() {
        foldButton.isUserInteractionEnabled = false
        foldButton.isSelected.toggle()
        self.model.isOpen = foldButton.isSelected
        self.openActionBlock?()
    }

    lazy var foldButton = UIButton().then { button in
//        button.backgroundColor = .adapterColor("#eb3d3d", 0.5)
        button.setTitle("展开", for: .normal)
        button.setTitle("收起", for: .selected)
        button.addTarget(self, action: #selector(foldClick), for: .touchUpInside)
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = UIFont.xLight(14)
        button.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 8)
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
        moreButton.snp.updateConstraints { make in
            make.bottom.equalTo(-35)
        }
    }

    func upConsHiddenRepaly(_ view: UIView) {
        moreButton.snp.updateConstraints { make in
            make.bottom.equalTo(-11)
        }
    }

    func viewLayout() {
        self.backgroundColor = .clear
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
        addSubview(moreButton)

        addSubview(likeAnimationImageView)
        addSubview(likeButton)
        addSubview(likeLbl)
        addSubview(timeLbl)        
        
        clipsToBounds = true
        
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

//        showMoreLbl.snp.makeConstraints { make in
//            make.left.equalToSuperview()
//            make.top.equalToSuperview().offset(8)
//        }
//        showMoreImg.snp.makeConstraints { make in
//            make.left.equalTo(showMoreLbl.snp.right).offset(4)
//            make.centerY.equalTo(showMoreLbl)
//        }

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
        moreButton.snp.makeConstraints { make in
            make.width.height.equalTo(20)
            make.top.equalTo(contentLabel.snp.bottom).offset(4)
            make.right.equalToSuperview().offset(-10)
            make.bottom.equalTo(-2)
        }
        moreButton.si.setEnlargeEdge(top: 15, bottom: 15, left: 5, right: 15)

        replayButton.snp.makeConstraints { make in
            make.top.equalTo(moreButton.snp.bottom).offset(2)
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

        likeButton.snp.makeConstraints { make in
            make.right.equalTo(moreButton.snp.left).offset(-16)
            make.width.height.equalTo(16)
            make.centerY.equalTo(moreButton.snp.centerY)
        }
        likeAnimationImageView.snp.makeConstraints { make in
            make.edges.equalTo(likeButton)
        }

        likeButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 20, right: 5)
        likeLbl.snp.makeConstraints { make in
            make.right.equalTo(likeButton.snp.left).offset(-4)
            make.centerY.equalTo(moreButton).offset(1)
        }
        timeLbl.snp.makeConstraints { make in
            make.left.equalTo(contentLabel)
            make.centerY.equalTo(moreButton).offset(1)
        }
        
        addSubview(foldButton)
        foldButton.snp.makeConstraints { make in
            make.right.equalTo(contentLabel)
            make.bottom.equalTo(contentLabel).offset(1.5)
            make.height.equalTo(25)
            make.width.equalTo(50)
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
        view.font = .xRegular(12)
        view.numberOfLines = 0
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
        view.cornerRadius = 4
        view.backgroundColor = .xF5F5F5
    }
    // 底部间距圆角
    lazy var bottomMarginCorner = UIView().then { view in
        view.cornerRadius = 4
        view.backgroundColor = .xF5F5F5
    }
    // 中间背景
    lazy var centerBackground = UIView().then { view in
        view.backgroundColor = .xF5F5F5
    }
}
