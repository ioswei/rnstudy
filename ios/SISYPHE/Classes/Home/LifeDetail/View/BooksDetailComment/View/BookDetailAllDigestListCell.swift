//
//  BookDetailAllDigestListCell.swift
//  SISYPHE
//
//  Created by Link on 2023/1/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import Lottie


class BookDetailAllDigestListCell: UITableViewCell, WriteOffLblProtocol {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
    }
    
    let viewModel = UGCSquareViewModel()
    
    let kReviewOpenString = NSMutableAttributedString.init(string: "...全部").then { string in
        string.addAttribute(.foregroundColor, value: UIColor.adapterColor("#333333"), range: NSRange(location: 0, length: 3))
        string.addAttribute(.foregroundColor, value: UIColor.clear, range: NSRange(location: 3, length: 2))
        string.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: 5))
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func commentClick(button: UIButton) {
        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": model?.reviewAbstract.reviewId ?? "", "refType": 9, "isAnchorPoint": true])
    }
    
    @objc func collectionClick(button: UIButton) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if let model = model {
            if model.reviewToolDTO.collectSelf == false {
                // 假数据
                model.reviewToolDTO.collectSelf = true
                model.reviewToolDTO.collectCount = model.reviewToolDTO.collectCount + 1
                let number = model.reviewToolDTO.collectCount
                collectionLabel.textColor = UIColor.adapterColor("#C20000")
                collectionLabel.text = "\(number)"
                //                collectionActionBlock?(self)
                upSelectedDelay = true
                selectedCollect = true
                self.viewModel.bookCollection(reviewId: model.reviewAbstract.reviewId, actionBlock: { flag in
                    if flag == false {
                        
                    }
                })
                collecAnimationImageView.play { _ in
                }
            } else {
                // 假数据
                collectionButton.isSelected = false
                model.reviewToolDTO.collectSelf = false
                model.reviewToolDTO.collectCount = model.reviewToolDTO.collectCount - 1
                let number = model.reviewToolDTO.collectCount
                collectionLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                collectionLabel.text = "\(number)"
                selectedCollect = false
                //                collectionActionBlock?(self)
                self.viewModel.bookCollection(reviewId: model.reviewAbstract.reviewId, actionBlock: { flag in
                    if flag == false {
                        
                    }
                })
            }
        }
    }
    
    @objc func likeClick(button: UIButton) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if let model = model {
            if model.reviewToolDTO.thumbsSelf == false {
                // 假数据
                model.reviewToolDTO.thumbsSelf = true
                model.reviewToolDTO.thumbsCount = model.reviewToolDTO.thumbsCount + 1
                let number = model.reviewToolDTO.thumbsCount
                likeLabel.textColor = UIColor.adapterColor("#C20000")
                likeLabel.text = "\(number)" // model.thumbsUpLikeStr(thumbsUp: number)
                //                model.isJudgeLikeAnimation = false
                upSelectedDelay = true
                selectedLike = true
                //                thumbActionBlock?(self)
                self.viewModel.bookThumbUp(reviewId: model.reviewAbstract.reviewId, actionBlock: { flag in
                    if flag == false {
                        
                    }
                })
                likeAnimationImageView.play { _ in
                }
            } else {
                // 假数据
                model.reviewToolDTO.thumbsSelf = false
                model.reviewToolDTO.thumbsCount = model.reviewToolDTO.thumbsCount - 1
                let number = model.reviewToolDTO.thumbsCount
                likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                likeLabel.text = "\(number)" //model.thumbsUpLikeStr(thumbsUp: number)
                selectedLike = false
                //                thumbActionBlock?(self)
                self.viewModel.bookThumbUp(reviewId: model.reviewAbstract.reviewId, actionBlock: { flag in
                    if flag == false {
                        
                    }
                })
            }
        }
    }
    
    @objc func tapGesClick(tap: UITapGestureRecognizer) {

    }
    
    func config(model:ReviewExcerptListModel) {
        self.model = model
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        backgroundColor = .white
        contentView.backgroundColor = .white
        contentView.addSubview(nameLabel)
        contentView.addSubview(iconView)
        
        nameLabel.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))))
        iconView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))))
        
        
        iconView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(12)
            make.left.equalToSuperview().offset(16)
            make.width.height.equalTo(36)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.height.equalTo(30)
        }
        
        contentView.addSubview(writeOffLbl)
        writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(12)
            make.centerY.equalTo(iconView)
        }
        
        contentView.addSubview(digestLabel)
        digestLabel.snp.makeConstraints { maker in
            maker.left.equalTo(nameLabel)
            maker.right.equalTo(-15)
            maker.top.equalTo(iconView.snp.bottom).offset(4)
        }
        
        contentView.addSubview(fromLabel)
        contentView.addSubview(fromLineView)
        fromLabel.snp.makeConstraints { make in
            make.top.equalTo(digestLabel.snp.bottom).offset(2)
            make.right.equalTo(digestLabel)
            make.height.equalTo(20)
        }
        
        fromLineView.snp.makeConstraints { make in
            make.centerY.equalTo(fromLabel)
            make.right.equalTo(fromLabel.snp.left).offset(-2)
            make.width.equalTo(20)
            make.height.equalTo(0.5)
        }
        
        contentView.addSubview(reviewModule)
        reviewModule.snp.makeConstraints { make in
            make.left.left.right.equalTo(digestLabel)
            make.top.equalTo(fromLabel.snp.bottom).offset(7.5)
        }
        
        //        contentView.addSubview(replyLabel)
        //        replyLabel.snp.makeConstraints { maker in
        //            maker.left.equalTo(nameLabel)
        //            maker.right.equalTo(-15)
        //            maker.top.equalTo(digestLabel.snp.bottom).offset(4)
        //        }
        
        contentView.addSubview(likeLabel)
        contentView.addSubview(likeAnimationImageView)
        contentView.addSubview(likeButton)
        
        likeAnimationImageView.snp.makeConstraints { maker in
            maker.right.equalTo(self.likeLabel.snp.left).offset(-5)
            maker.top.equalTo(reviewModule.snp.bottom).offset(10)
            maker.width.height.equalTo(16)
        }
        
        likeButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(26)
            maker.center.equalTo(self.likeAnimationImageView)
        }
        
        likeLabel.snp.makeConstraints { maker in
            maker.right.equalTo(reviewModule)
            maker.centerY.equalTo(self.likeAnimationImageView).offset(1)
        }
        
        contentView.addSubviews([commentButton,commentLabel,collecAnimationImageView,collectionLabel])
        contentView.addSubview(collectionButton)
        commentButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(16)
            maker.right.equalTo(self.commentLabel.snp.left).offset(-6)
            maker.centerY.equalTo(self.likeAnimationImageView).offset(1)
        }
        
        commentLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.likeAnimationImageView.snp.left).offset(-8)
            maker.centerY.equalTo(self.likeAnimationImageView).offset(1)
        }
        
        collecAnimationImageView.snp.makeConstraints { maker in
            maker.width.height.equalTo(16)
            maker.right.equalTo(self.collectionLabel.snp.left).offset(-6)
            maker.centerY.equalTo(self.likeAnimationImageView).offset(1)
        }
        
        collectionButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(26)
            maker.center.equalTo(self.collecAnimationImageView)
        }
        
        collectionLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.commentButton.snp.left).offset(-8)
            maker.centerY.equalTo(self.likeAnimationImageView).offset(1)
        }
        
        commentButton.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 6)
        collectionButton.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 6)
        
        contentView.addSubview(timeLabel)
        timeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.digestLabel)
            maker.centerY.equalTo(self.collectionLabel)
        }
        
        contentView.addSubview(separator)
        separator.snp.makeConstraints { maker in
            maker.top.equalTo(self.likeAnimationImageView.snp.bottom).offset(13)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(1)
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
        }
        
        //        contentView.addSubview(foldButton)
        //        foldButton.snp.makeConstraints { make in
        //            make.right.equalTo(digestLabel)
        //            make.bottom.equalTo(digestLabel).offset(1.9)
        //            make.height.equalTo(25)
        //            make.width.equalTo(50)
        //        }
    }
    
    //    var replyText: String? {
    //        didSet {
    //            guard let reply = replyText, reply.count > 0 else { return }
    //            let isOpen = false
    //            foldButton.isUserInteractionEnabled = false
    //            foldButton.isSelected = isOpen
    //
    //            var attr =  NSMutableAttributedString(string: reply)
    //            attr.addAttributes([.font: UIFont.xRegular(14)], range: NSRange.init(location: 0, length: reply.count))
    //
    //            setNeedsLayout()
    //            layoutIfNeeded()
    //
    //            let width = QWidthScreen-(64+15)
    //            let lines = attr.lines(width)
    //
    //            if lines.count > 2 {
    //                foldButton.isHidden = false
    //
    //                let additionalAttributedText = kReviewOpenString
    //                let length = lines.prefix(kMaxCommentLine).reduce(0, { $0 + CTLineGetStringRange($1).length })
    //                replyLabel.attributedText = additionalAttributedText
    //                let truncationTokenWidth = replyLabel.sizeThatFits(.zero).width
    //                var maxLength = 0
    //
    //                maxLength = min(CTLineGetStringIndexForPosition(lines[4 - 1], CGPoint(x: width - truncationTokenWidth, y: 0)), length)-2
    //
    //                attr = {
    //                    let attributedText = NSMutableAttributedString(attributedString: attr.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
    //                    attributedText.append(additionalAttributedText)
    //                    return attributedText
    //                }()
    //
    //                attr.addAttributes([.foregroundColor:UIColor.x7A7A7A], range: NSRange(location: 0, length: attr.length-2))
    //            }else{
    //                foldButton.isHidden = true
    //                attr.addAttributes([.foregroundColor:UIColor.x7A7A7A], range: NSRange(location: 0, length: attr.length))
    //            }
    //
    //            let paragraphStyle = NSMutableParagraphStyle()
    //            paragraphStyle.lineSpacing = 2
    //            attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: attr.length))
    //            replyLabel.attributedText = attr
    //        }
    //    }
    //
    func setupNameTitle() {
        nameLabel.isHidden = true
        if model?.reviewUser.status == .writeOff { // 用户已经注销的情况
            iconView.image = R.image.ic_writeoff()
            writeOffLbl.isHidden = false
        } else {
            var defaultImg: UIImage
            if model?.reviewUser.gender == "FEMALE" {
                defaultImg = R.image.pld_avatar_female()!
            } else {
                defaultImg = R.image.pld_avatar_male()!
            }
            iconView.si.loadImagePath(path: model?.reviewUser.avatarUrl, placeholder: defaultImg, true)
            writeOffLbl.isHidden = true
            nameLabel.text = model?.reviewUser.nickName
            nameLabel.si.nikeNameOfficialLogo(isAdd: model?.reviewUser.isOfficialAccount ?? false, logoUrlString: model?.reviewUser.officialIdentityImageUrl ?? "")
            nameLabel.isHidden = false
        }
    }
    
    // MARK: - model
    private var model: ReviewExcerptListModel? {
        didSet {
            if let model = model {
                if model.reviewAbstract.createTime != 0 {
                    timeLabel.text = QDate.timeTransRule(timeStamp: model.reviewAbstract.createTime)
                } else{
                    timeLabel.text = ""
                }
                setupNameTitle()
                likeLabel.text = "\(model.reviewToolDTO.thumbsUpCountStr)"
                collectionLabel.text = "\(model.reviewToolDTO.collectCountStr)"
                commentLabel.text = "\(model.reviewToolDTO.commentCountStr)"
                
                digestLabel.text = model.reviewAbstract.reviewTitle
                //                replyText = model.reviewAbstract.reviewContext
                
                if model.reviewToolDTO.thumbsSelf == false {
                    selectedLike = false
                    likeAnimationImageView.currentProgress = 0
                    likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                } else {
                    selectedLike = true
                    likeAnimationImageView.currentProgress = 1
                    likeLabel.textColor = UIColor.adapterColor("#C20000")
                }
                
                if model.reviewToolDTO.collectSelf == false {
                    selectedCollect = false
                    collecAnimationImageView.currentProgress = 0
                    collectionLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                }else{
                    selectedCollect = true
                    collecAnimationImageView.currentProgress = 1
                    collectionLabel.textColor = UIColor.adapterColor("#C20000")
                }
                
                digestLabel.si.lineHeight(22, kern: 0.3)
                
                if model.reviewAbstract.pageNum.count > 0 {
                    fromLabel.text = "摘自《\(model.reviewAbstract.reviewGoodsInfo.displayAppShowName)》第\(model.reviewAbstract.pageNum)页"
                } else {
                    fromLabel.text = "摘自《\(model.reviewAbstract.reviewGoodsInfo.displayAppShowName)》"
                }
                if model.reviewAbstract.reviewContext.count > 0 {
                    reviewModule.isHidden = false
                    let noteStr = "书摘随记：" + model.reviewAbstract.reviewContext
                    let attributedStr = NSMutableAttributedString(string: noteStr)
                    attributedStr.addAttribute(.font, value: UIFont.xMedium(14), range: NSRange(location: 0, length: 5))
                    attributedStr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 5, length: attributedStr.length-5))
                    attributedStr.addAttribute(.kern, value: 0.3, range: NSRange(location: 5, length: attributedStr.length-5))
                    reviewModule.replyLabel.attributedText = attributedStr
                    
                    self.layoutIfNeeded()
                    reviewModule.replyLabel.showTruncatedText(contentWidth: QWidthScreen-64-15)
                    reviewModule.snp.updateConstraints { make in
                        make.top.equalTo(fromLabel.snp.bottom).offset(7.5)
                    }
                } else {
                    reviewModule.replyLabel.text = ""
                    reviewModule.isHidden = true
                    reviewModule.snp.updateConstraints { make in
                        make.top.equalTo(fromLabel.snp.bottom).offset(-2)
                    }
                }
            }
        }
    }
    //    lazy var replyLabel: UILabel = {
    //        let view = UILabel.init(frame: CGRect.zero)
    //        view.font = .xRegular(14)
    //        view.textColor = .x333333
    //        view.numberOfLines = 2
    //        view.isUserInteractionEnabled = false
    //        return view
    //    }()
    //
    lazy var digestLabel: UILabel = {
        let view = UILabel.init(frame: CGRect.zero)
        view.font = .xRegular(14)
        view.textColor = .black
        view.numberOfLines = 4
        view.isUserInteractionEnabled = false
        return view
    }()
    
    lazy var likeButton = UIButton().then { button in
        button.addTarget(self, action: #selector(likeClick), for: .touchUpInside)
    }
    lazy var likeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor.adapterColor("#000000", 0.3)
    }
    
    lazy var commentButton = UIButton().then { button in
        button.setImage(R.image.square_comment_gray(), for: .normal)
        button.addTarget(self, action: #selector(commentClick), for: .touchUpInside)
    }
    lazy var commentLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor.adapterColor("#000000", 0.3)
    }
    
    lazy var collectionButton = UIButton().then { button in
        button.addTarget(self, action: #selector(collectionClick), for: .touchUpInside)
    }
    lazy var collectionLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }
    
    lazy var foldButton = UIButton().then { button in
        button.setTitle("全部", for: .normal)
        button.isUserInteractionEnabled = false
        //        button.setTitle("收起", for: .selected)
        //        button.addTarget(self, action: #selector(foldClick), for: .touchUpInside)
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = UIFont.xLight(14)
        button.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 4)
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }
    
    private let fromLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#9E9E9E")
        return view
    }()
    private let fromLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.text = ""
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.lineBreakMode = .byTruncatingMiddle
        return label
    }()
    
    //    lazy var ipAddressLabel: UILabel = {
    //        let view = UILabel()
    //        view.font = .xRegular(12)
    //        view.textColor = .x999999
    //        view.text = ""
    //        return view
    //    }()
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
    lazy var nameLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textColor = .x999999
        view.text = ""
        view.tag = 1
        view.isUserInteractionEnabled = true
        return view
    }()
    
    
    lazy var writeOffLbl = self.getWriteOffLbl()
    
    lazy var separator = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xF0F0F0)
    }
    
    lazy var likeAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("like_data")
        imageView.loopMode = .playOnce
        return imageView
    }()
    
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
    
    lazy var collecAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("collection_data_gray")
        imageView.loopMode = .playOnce
        return imageView
    }()
    
    
    var selectedCollect: Bool = false {
        didSet {
            if selectedCollect != oldValue {
                if selectedCollect == true {
                    if upSelectedDelay == false {
                        collecAnimationImageView.currentProgress = 1
                    } else {
                        upSelectedDelay = false
                    }
                } else {
                    collecAnimationImageView.currentProgress = 0
                }
            }
        }
    }
    
    /// 动画开始，不使用刷新UI
    var upSelectedDelay = false
    
    lazy var reviewModule = BookDetailDigestReviewModule()
}
