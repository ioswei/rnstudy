//
//  CommentModuleView.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  评论组件view

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import Lottie
import UIKit
import CJLabel
import Kingfisher


class CommentModuleView: CommentBaseModuleView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var iconViewTap = UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))).then { tap in
        iconView.addGestureRecognizer(tap)
    }

    /// 点击开更多按钮
    var showMoreBlock: Function?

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

            setupNameTitle()
            setupContentString()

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

            if type == .all {
                showMoreLoadView(false)
                if model.showMore { // 有回复
                    replayButton.isHidden = false
                    upConsDisplayRepaly(moreButton)
                } else {
                    replayButton.isHidden = true
                    upConsHiddenRepaly(moreButton)
                }
            } else if type == .detail {
                showMoreLoadView(model.hasLoadMore)
            }
            
            ipAddressLabel.text = model.showIpAddress
            if model.refType == .winWill {
                writeOffLbl.borderColor = UIColor.adapterColor("#7A7A7A")
                writeOffLbl.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.05)
                nameLabel.textColor = UIColor.adapterColor("#FFF8DD", 1.0)
                contentLabel.textColor = UIColor.adapterColor("#DFD3C3")
                replayCountLbl.textColor = UIColor.xDFA450
                repayCountImg.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462"))
                timeLbl.textColor = UIColor.adapterColor("#FFF8DD", 0.5)
                ipAddressLabel.textColor = UIColor.adapterColor("#FFF8DD", 0.5)
                moreButton.setImage(R.image.ic_comment_more()?.si.imageWithTintColor(color: UIColor.adapterColor("#DFD3C3", 0.5)), for: .normal)
//                likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeunSelected, 16, UIColor.adapterColor("#DFD3C3", 0.5)), for: .normal)
//                likeButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconLikeSelected, 16, UIColor.xDFA450), for: .selected)
            }
        }
    }

//    var levelType: CommentLevelType? {
//        didSet {
//            if levelType == .one {
//                iconView.snp.remakeConstraints { make in
//                    make.left.top.equalToSuperview()
//                    make.width.height.equalTo(36)
//                }
//                iconView.cornerRadius = 18
//                nameLabel.snp.remakeConstraints { make in
//                    make.top.equalTo(iconView)
//                    make.left.equalTo(iconView.snp.right).offset(12)
//                    make.height.equalTo(22)
//                    make.right.equalToSuperview()
//                }
//                nameLabel.font = .xRegular(14)
//            } else {
//                iconView.snp.remakeConstraints { make in
//                    make.left.top.equalToSuperview()
//                    make.width.height.equalTo(22)
//                }
//                iconView.cornerRadius = 11
//                nameLabel.snp.remakeConstraints { make in
//                    make.top.equalTo(iconView)
//                    make.left.equalTo(iconView.snp.right).offset(12)
//                    make.height.equalTo(20)
//                    make.right.equalToSuperview()
//                }
//                nameLabel.font = .xRegular(12)
//            }
//        }
//    }

    // 折叠点击
    @objc func foldClick() {
        foldButton.isUserInteractionEnabled = false
        foldButton.isSelected.toggle()
        self.model.isOpen = foldButton.isSelected
        self.openActionBlock?()
    }
    
    func upConsDelete() {
        moreButton.isHidden = true
        likeButton.isHidden = true
        likeLbl.isHidden = true
        timeLbl.isHidden = true
        iconView.snp.remakeConstraints { make in
            make.left.equalToSuperview()
            make.width.height.equalTo(36)
            make.top.equalTo(4)
        }
        contentLabel.snp.remakeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(8)
            make.left.right.equalTo(nameLabel)
            make.bottom.equalTo(-kMargin)
        }
    }

    func setupNameTitle() {
//        replyNameButton.isHidden = true
        meNameButton.isHidden = false
//        twoLevelNameContentView.isHidden = true

        let font = UIFont.xSemibold(14)
//        if levelType == .two {
//            font = UIFont.xRegular(12)
//        }
//        twoLevelNameContentView.levelType = levelType ?? .one
//        twoLevelNameContentView.refType = model.refType
        nameLabel.isHidden = true
        if model.status == .writeOff { // 用户已经注销的情况
            if model.refType == .winWill {
                iconView.image = R.image.winwillResign_defualt_icon()
            }else{
                iconView.image = R.image.ic_writeoff()
            }
//            self.nameLabel.text = model.userCode
//            twoLevelNameContentView.isHidden = false
//            twoLevelNameContentView.model = model
            writeOffLbl.isHidden = false
            meNameButton.snp.updateConstraints { make in
                make.width.equalTo(kMinWith + 2)
            }
//            if model.parentDTO.commentLevel == "2" { // 当注销用户有回复二级评论时， 设置被回复人点击事件
////                var replyWith: CGFloat = kMinWith + 2
////                if model.parentDTO.status != .writeOff {
////                    replyWith = model.parentDTO.name.si.widthForComment(font: font)
////                }
////                replyNameButton.snp.updateConstraints { make in
////                    make.width.equalTo(replyWith + 6)
////                }
//            }
        } else {
            iconView.si.loadImagePath(path: model.avatarUrl, placeholder: model.deaultImage, true)
            writeOffLbl.isHidden = true

            let nameWith = model.name.si.widthForComment(font: font)
//            if model.parentDTO.commentLevel == "2" {
//                var replyWith = model.parentDTO.name.si.widthForComment(font: font)
////                replyNameButton.isHidden = false
//                if model.parentDTO.status == .writeOff { // 当回复人被注销时，不显示名称
//                    twoLevelNameContentView.isHidden = false
//                    twoLevelNameContentView.model = model
//                    if nameWith >= kMaxWith {
//                        nameWith = kMaxWith
//                    }
//                    replyWith = kMinWith + 2
//                } else {
//                    let attstring = NSMutableAttributedString(string: "\(model.name) 回复 \(model.parentDTO.name)", attributes: [.foregroundColor: UIColor.adapterColor("#7A7A7A"), .font: font])
//                    attstring.setAttributes([.foregroundColor: UIColor.adapterColor("#000000"), .font: font], range: NSRange(location: model.name.count + 1, length: 2))
//                    nameLabel.attributedText = attstring
//                    nameLabel.lineBreakMode = .byTruncatingTail
//                    nameLabel.isHidden = false
//                }
////                replyNameButton.snp.updateConstraints { make in
////                    make.width.equalTo(replyWith + 6)
////                }
//            } else {
//                nameLabel.text = model.name
//                nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount)
//                nameLabel.font = font
//                nameLabel.isHidden = false
//            }
            nameLabel.text = model.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount, logoUrlString: model.officialIdentityImageUrl)
            nameLabel.font = font
            nameLabel.isHidden = false
            meNameButton.snp.updateConstraints { make in
                make.width.equalTo(nameWith)
            }
        }
    }
    
    // officalImage: 身份标识
    func setupContentString(officalImage: UIImage? = nil) {
        foldButton.isUserInteractionEnabled = true
        foldButton.isHidden = true
        ipAddressLabel.isHidden = false
        if model.showStatus == 1 {
            ipAddressLabel.isHidden = true
            contentLabel.text = model.hideReason
            contentLabel.textColor = UIColor.adapterColor("#999999", 0.4)
            if type == .detail {
                upConsDelete()
                if model.refType == .winWill {
                    nameLabel.textColor = UIColor.adapterColor("#FFEDDC", 0.7)
                    contentLabel.textColor = UIColor.adapterColor("#DFD3C3")
                }
                return
            }
        } else {
            let isOpen = model.isOpen
            foldButton.isSelected = isOpen
            if isOpen == true {
                contentLabel.numberOfLines = 0
            } else {
                contentLabel.numberOfLines = kMaxCommentLine
            }
            
            var contentColor = UIColor.x333333
            var nameColor = UIColor.adapterColor("#048726")
            var iconResign = resignIcon
            if model.refType == .winWill {
                contentColor = UIColor.adapterColor("#DFD3C3")
                nameColor = UIColor.adapterColor("#D7A462")
                iconResign = resignReplyIcon
            }
            
            let kCommentOpenString = NSMutableAttributedString.init(string: "...展开").then { string in
                string.addAttribute(.foregroundColor, value: contentColor, range: NSRange(location: 0, length: 3))
                string.addAttribute(.foregroundColor, value: UIColor.clear, range: NSRange(location: 3, length: 2))
                string.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: 5))
            }
            
            let attConfig = CJLabel.configureAttributes(nil, isLink: false, activeLinkAttributes: nil, parameter: nil, clickLinkBlock: nil, longPress: nil)
            var contentString: NSMutableAttributedString
            if model.parentDTO.commentLevel == "2" {
                contentString = NSMutableAttributedString(string: "回复 ", attributes: [.font:UIFont.xRegular(14), .foregroundColor:contentColor])
                if model.parentDTO.status == .writeOff {// 用户已经注销
                    contentString.append(NSMutableAttributedString(string: " \(model.content)", attributes: [.font:UIFont.xRegular(14), .foregroundColor:contentColor]))
                    contentString = CJLabel.insertView(atAttrString: contentString, view: iconResign, viewSize: CGSize(width: 58, height: 16), at: 3, lineAlignment: .verticalAlignmentCenter, configure: attConfig)
                }else{
                    let logoWidth = UIFont.xRegular(14).pointSize.int
                    contentString.append(NSMutableAttributedString(string: "\(model.parentDTO.name)：", attributes: [.font:UIFont.xSemibold(14), .foregroundColor:nameColor]))
                    contentString.append(NSMutableAttributedString(string: model.content, attributes: [.font:UIFont.xRegular(14), .foregroundColor:contentColor]))
                    // 身份标识
                    if model.parentDTO.isOfficialAccount == true {
                        let image = KingfisherManager.shared.cache.retrieveImageInMemoryCache(forKey: model.parentDTO.officialIdentityImageUrl, options: .none)
                        if image != nil {
                            contentString = CJLabel.insertView(atAttrString: contentString, view: UIImageView.init(image:image), viewSize: CGSize(width: logoWidth, height: logoWidth), at: UInt(model.parentDTO.name.count+3), lineAlignment: .verticalAlignmentBottom, configure: attConfig)
                        } else {
                            contentString = CJLabel.insertView(atAttrString: contentString, view: UIImageView.init(image:R.image.officialSpace()), viewSize: CGSize(width: logoWidth, height: logoWidth), at: UInt(model.parentDTO.name.count+3), lineAlignment: .verticalAlignmentBottom, configure: attConfig)
                            if let url = URL(string: model.parentDTO.officialIdentityImageUrl) {
                                KingfisherManager.shared.retrieveImage(with: url) { result in
                                    switch result {
                                    case .success(let imageResult):
                                        self.setupContentString(officalImage: imageResult.image)
                                    default:
                                        break
                                    }
                                }
                            }
                        }
                        contentString = CJLabel.insertView(atAttrString: contentString, view: UIImageView.init(image:R.image.officialSpace()), viewSize: CGSize(width: 4, height: 6), at: UInt(model.parentDTO.name.count+3), lineAlignment: .verticalAlignmentTop, configure: attConfig)
                    }
                    
                    let linkOne = CJLabel.initWith(model.parentDTO.name, strIdentifier: "one", configure: attConfig)
                    // 点击名称事件
                    attConfig?.clickLinkBlock = {[weak self] linkModel in
                        let linkModel = linkModel ?? CJLabelLinkModel()
                        let nameString = linkModel.attributedString.string
                        if nameString == self?.model.parentDTO.name{
                        }
                    }
                    attConfig?.isLink = true
                    contentString = CJLabel.configureAttrString(contentString, with: linkOne, strIdentifier: "one", sameStringEnable: true, configure: attConfig)
                }
            }else{
                contentString = NSMutableAttributedString(string: model.content)
                contentString.addAttribute(.foregroundColor, value: contentColor, range: NSRange(location: 0, length: contentString.length))
                contentString.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: contentString.length))
            }
            
            setNeedsLayout()
            layoutIfNeeded()
            
            let width = QWidthScreen-(16+36+12+16)
            let lines = contentString.si.lines(width)

            if lines.count > kMaxCommentLine {
                foldButton.isHidden = false

                let additionalAttributedText = isOpen ?
                kCommentCloseString : kCommentOpenString
                let length = lines.prefix(kMaxCommentLine).reduce(0, { $0 + CTLineGetStringRange($1).length })
                contentLabel.attributedText = additionalAttributedText
                let truncationTokenWidth = contentLabel.sizeThatFits(.zero).width
                var maxLength = 0

                if isOpen {
                    maxLength = contentString.length
                } else {
                    maxLength = min(CTLineGetStringIndexForPosition(lines[kMaxCommentLine - 1], CGPoint(x: width - truncationTokenWidth, y: 0)), length)-2
                }

                contentString = {
                    let attributedText = NSMutableAttributedString(attributedString: contentString.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
                    attributedText.append(additionalAttributedText)
                    return attributedText
                }()
                
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = 3
                contentString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: contentString.length))
            }
            contentLabel.attributedText = contentString
        }
    }

    /// 是否展示加载更多
    /// - Parameter show: 展示
    func showMoreLoadView(_ show: Bool) {
        if show {
            showMoreButton.isHidden = false
            showMoreButton.snp.updateConstraints { make in
                make.height.equalTo(36)
            }
        } else {
            if showMoreButton.isHidden {
                return
            }
            showMoreButton.isHidden = true
            showMoreButton.snp.updateConstraints { make in
                make.height.equalTo(0)
            }
        }
    }

    /// 额外增加高度
    func upConsDisplayRepaly(_ view: UIView) {
        moreButton.snp.updateConstraints { make in
            make.bottom.equalTo(-38)
        }
    }

    func upConsHiddenRepaly(_ view: UIView) {
        moreButton.snp.updateConstraints { make in
            make.bottom.equalTo(-kCommentModuleMargin)
        }
    }

    func viewLayout() {
        addSubview(nameLabel)
        addSubview(contentLabel)
        addSubview(iconView)
        addSubview(replayButton)
        replayButton.addSubview(replayCountLbl)
        replayButton.addSubview(repayCountImg)
        addSubview(showMoreButton)
        showMoreButton.addSubview(showMoreLbl)
        showMoreButton.addSubview(showMoreImg)
        addSubview(moreButton)

        addSubview(likeAnimationImageView)
        addSubview(likeButton)
        addSubview(likeLbl)
        addSubview(timeLbl)
        addSubview(meNameButton)
//        addSubview(replyNameButton)
        addSubview(writeOffLbl)
//        addSubview(twoLevelNameContentView)

        clipsToBounds = true

        showMoreButton.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(iconView)
            make.right.equalTo(contentLabel)
            make.height.equalTo(0)
        }

        showMoreLbl.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(8)
        }
        showMoreImg.snp.makeConstraints { make in
            make.left.equalTo(showMoreLbl.snp.right).offset(4)
            make.centerY.equalTo(showMoreLbl)
        }

        let lineView = UIView()
        lineView.backgroundColor = .adapterColor("#DFA450")
        lineView.isUserInteractionEnabled = false
        showMoreButton.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(showMoreImg.snp.right).offset(15)
            make.centerY.equalTo(showMoreImg)
            make.right.equalTo(contentLabel)
            make.height.equalTo(0.5)
        }

        iconView.snp.makeConstraints { make in
            make.top.equalTo(showMoreButton.snp.bottom).offset(10)
            make.left.equalToSuperview()
            make.width.height.equalTo(36)
        }

        nameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.height.equalTo(22)
            make.right.equalToSuperview()
        }

        meNameButton.snp.makeConstraints { make in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.height.equalTo(22)
            make.width.equalTo(1)
        }

//        replyNameButton.snp.makeConstraints { make in
//            make.top.equalTo(iconView)
//            make.height.equalTo(22)
//            make.width.equalTo(1)
//            make.left.equalTo(meNameButton.snp.right).offset(30)
//        }
        
        writeOffLbl.snp.makeConstraints { maker in
            maker.left.equalTo(meNameButton)
            maker.centerY.equalTo(nameLabel)
        }

//        twoLevelNameContentView.snp.makeConstraints { make in
//            make.left.equalTo(iconView.snp.right).offset(12)
//            make.centerY.equalTo(nameLabel)
//            make.height.equalTo(26)
//            make.right.equalToSuperview()
//        }

        contentLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(8)
            make.left.equalTo(nameLabel)
            make.right.equalToSuperview()
        }

        // 确定控件总高
        moreButton.snp.makeConstraints { make in
            make.width.height.equalTo(20)
            make.top.equalTo(contentLabel.snp.bottom).offset(6)
            make.right.equalToSuperview()
            make.bottom.equalTo(-8)
        }
        moreButton.si.setEnlargeEdge(top: 15, bottom: 15, left: 5, right: 15)

        replayButton.snp.makeConstraints { make in
            make.top.equalTo(moreButton.snp.bottom)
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
        }

        likeButton.snp.makeConstraints { make in
            make.right.equalTo(moreButton.snp.left).offset(-kMargin)
            make.width.height.equalTo(16)
            make.centerY.equalTo(moreButton.snp.centerY)
        }
        likeAnimationImageView.snp.makeConstraints { make in
            make.edges.equalTo(likeButton)
        }

        likeButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 20, right: 5)
        likeLbl.snp.makeConstraints { make in
            make.right.equalTo(likeButton.snp.left).offset(-2)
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
            make.left.equalTo(timeLbl.snp.right).offset(8)
            make.centerY.equalTo(timeLbl)
        }
    }

    override func didMoveToWindow() {
        super.didMoveToWindow()
        likeAnimationImageView.isHidden = false
        likeButton.isHidden = false
        if model.showStatus == 1 {
            if type == .detail {
                likeAnimationImageView.isHidden = true
                likeButton.isHidden = true
                return
            }
        }
        //        let tempModel = model
        //        model = tempModel
    }

    @objc func tapGesClick(tap: UITapGestureRecognizer) {

    }

    @objc func meJumpPerson() {

    }

    @objc func replyJumpPerson() {

    }

    lazy var meNameButton = UIButton().then { button in
        button.isHidden = true
        button.addTarget(self, action: #selector(meJumpPerson), for: .touchUpInside)
    }

//    var replyNameButton = UIButton().then { button in
//        button.isHidden = true
//        button.addTarget(self, action: #selector(replyJumpPerson), for: .touchUpInside)
//    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    // MARK: - lazy propertiesQOrderDetailInfoCell

    lazy var nameLabel: UILabel = {
        let view = UILabel()
        view.font = .xSemibold(14)
        view.textColor = .x333333
        view.text = ""
        view.tag = 1
        view.isUserInteractionEnabled = true
        return view
    }()

//    /// 二级评论，有注销用户的情况下，逻辑View
//    lazy var twoLevelNameContentView = CommentSubNameModleView().then { view in
//        view.backgroundColor = .clear
//        view.isHidden = true
//    }
    
    lazy var contentLabel: CJLabel = {
        let view = CJLabel.init(frame: CGRect.zero)
        view.font = .xRegular(14)
        view.textAlignment = .justified
        view.textColor = .x333333
        view.text = ""
        view.numberOfLines = 0
        return view
    }()
    
    lazy var foldButton = UIButton().then { button in
//        button.backgroundColor = .adapterColor("#eb3d3d", 0.5)
        button.setTitle("展开", for: .normal)
        button.setTitle("收起", for: .selected)
        button.addTarget(self, action: #selector(foldClick), for: .touchUpInside)
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = UIFont.xLight(14)
        button.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 4)
    }

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.image = R.image.ic_order_integral()
        view.cornerRadius = 18
        view.si.addHeaderBorder()
        view.clipsToBounds = true
        view.tag = 0
        view.isUserInteractionEnabled = true
        return view
    }()
    
    // 注销图标
    lazy var resignIcon = UIImageView.init(image: R.image.comment_user_resign_icon()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }
    // 注销图标
    lazy var resignReplyIcon = UIImageView.init(image: R.image.comment_user_resign_icon_winwill()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }
}
