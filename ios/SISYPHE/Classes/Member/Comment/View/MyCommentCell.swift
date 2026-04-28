//
//  MyCommentCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import Lottie
import SnapKit
import UIKit
import CJLabel


enum MyCommentCellType: String {
    case nomal
    case personPageThumb // 个人主页点赞_评论
    case personalThumb // 我的点赞_评论
}

class MyCommentCell: UITableViewCell, WriteOffLblProtocol {
    var disposeBag = DisposeBag()
    var isPersonPage: Bool = false {
        didSet {
            self.booksDigestView.isPersonPage = self.isPersonPage
        }
    }
    var openActionBlock: (() -> Void)?
    var moreActionBlock: FunctionParam?
    var thumbActionBlock: FunctionParam?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        bindModel()
        let recognizer = UILongPressGestureRecognizer(target: self,
                                                      action: #selector(longPressGestureClick(recognizer:)))
        recognizer.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(recognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
        bindModel()
    }

    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {
            moreButton.sendActions(for: .touchUpInside)
        }
    }
    
    @objc func bookDigestBackViewTapGestureRecognizer() {
        if self.commentModel != nil {
            if self.commentModel!.showStatus == 1 {
                QToast(message: self.commentModel!.hideReason)
                return
            }
            if self.parentClickBlock != nil {
                self.parentClickBlock!()
            }
        }
    }
    
    // MARK: - bind
    func bindModel() {
        moreButton.rx.tap
            .throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.moreActionBlock?(self)
            }).disposed(by: disposeBag)
    }

    @objc func tapGesClick(tap: UITapGestureRecognizer) {
    }

    @objc func likeClick(button: UIButton) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if let model = commentModel {
            if model.hasThumbsUp == 1 {
                // 假数据
                model.hasThumbsUp = 0
                model.thumbsUp = model.thumbsUp + 1
                let number = model.thumbsUp
                likeLabel.textColor = UIColor.adapterColor("#C20000")
                likeLabel.text = model.thumbsUpLikeStr(thumbsUp: number)
                model.isJudgeLikeAnimation = false
                upSelectedDelay = true
                selectedLike = true
                thumbActionBlock?(self)
                likeAnimationImageView.play { _ in
                }
            } else {
                // 假数据
                model.hasThumbsUp = 1
                model.thumbsUp = model.thumbsUp - 1
                let number = model.thumbsUp
                likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                likeLabel.text = model.thumbsUpLikeStr(thumbsUp: number)
                selectedLike = false
                thumbActionBlock?(self)
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        contentView.backgroundColor = .white
        selectionStyle = .none

        contentView.addSubview(avatarImageView)
        avatarImageView.snp.makeConstraints { maker in
            maker.leading.top.equalToSuperview().offset(16)
            maker.width.height.equalTo(36)
        }

        contentView.addSubview(nameLabel)
        nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.avatarImageView.snp.right).offset(12)
            maker.centerY.equalTo(self.avatarImageView)
        }

        contentView.addSubview(replyLabel)
        replyLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(8)
        }
        
        contentView.addSubview(self.booksDigestView)
        
        contentView.addSubview(commentSubjectView)
        commentSubjectView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.replyLabel)
            maker.top.equalTo(self.replyLabel.snp.bottom).offset(8)
        }

        contentView.addSubview(moreButton)
        moreButton.snp.makeConstraints { maker in
            maker.right.equalTo(self.commentSubjectView)
            maker.top.equalTo(self.commentSubjectView.snp.bottom).offset(8)
            maker.width.height.equalTo(20)
        }

        contentView.addSubview(likeLabel)
        contentView.addSubview(likeAnimationImageView)
        contentView.addSubview(likeButton)

        likeAnimationImageView.snp.makeConstraints { maker in
            maker.right.equalTo(self.likeLabel.snp.left).offset(-3.5)
            maker.width.height.equalTo(16)
            maker.centerY.equalTo(self.moreButton).offset(-1)
        }

        likeButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(26)
            maker.center.equalTo(self.likeAnimationImageView)
        }

        likeLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.moreButton.snp.left).offset(-11)
            maker.centerY.equalTo(self.moreButton)
        }

        contentView.addSubview(timeLabel)
        timeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.replyLabel)
            maker.centerY.equalTo(self.moreButton)
        }

        contentView.addSubview(separator)
        separator.snp.makeConstraints { maker in
            maker.top.equalTo(self.moreButton.snp.bottom).offset(12)
            maker.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(1)
        }

        contentView.addSubview(writeOffLbl)
        writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(self.avatarImageView.snp.right).offset(12)
            make.centerY.equalTo(self.avatarImageView)
        }
        
        contentView.addSubview(ipAddressLabel)
        ipAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLabel.snp.right).offset(4)
            make.centerY.equalTo(timeLabel)
        }
        
        contentView.addSubview(foldButton)
        foldButton.snp.makeConstraints { make in
            make.right.equalTo(replyLabel)
            make.bottom.equalTo(replyLabel).offset(1.9)
            make.height.equalTo(25)
            make.width.equalTo(50)
        }
    }
    
    // 折叠点击
    @objc func foldClick() {
        foldButton.isUserInteractionEnabled = false
        foldButton.isSelected.toggle()
        self.commentModel?.isOpen = foldButton.isSelected
        self.openActionBlock?()
    }
   private var viewType: MyCommentCellViewType = .normal {
        didSet {
            self.commentSubjectView.isHidden = !(self.viewType == .normal)
            self.booksDigestView.isHidden = self.viewType == .normal
            if self.viewType == .normal {
                commentSubjectView.snp.remakeConstraints { maker in
                    maker.left.right.equalTo(self.replyLabel)
                    maker.top.equalTo(self.replyLabel.snp.bottom).offset(8)
                }
                moreButton.snp.remakeConstraints { maker in
                    maker.right.equalTo(self.commentSubjectView)
                    maker.top.equalTo(self.commentSubjectView.snp.bottom).offset(8)
                    maker.width.height.equalTo(20)
                }
            } else {
                if !(self.commentModel?.appCommentMainDTO.show ?? false) {
                    self.deleteView.isHidden = false
                    self.booksDigestView.clipsToBounds = true
                    self.booksDigestView.snp.remakeConstraints { maker in
                        maker.left.right.equalTo(self.replyLabel)
                        maker.height.equalTo(50)
                        maker.top.equalTo(self.replyLabel.snp.bottom).offset(8)
                    }
                } else {
                    self.booksDigestView.snp.remakeConstraints { maker in
                        maker.left.right.equalTo(self.replyLabel)
                        maker.top.equalTo(self.replyLabel.snp.bottom).offset(8)
                    }
                    self.booksDigestView.clipsToBounds = true
                    self.deleteView.isHidden = true
                }
                moreButton.snp.remakeConstraints { maker in
                    maker.right.equalTo(self.booksDigestView)
                    maker.top.equalTo(self.booksDigestView.snp.bottom).offset(8)
                    maker.width.height.equalTo(20)
                }
            }
        }
    }
    var replyText: String? {
        didSet {
            guard let reply = replyText, reply.count > 0 else { return }
            let isOpen = commentModel?.isOpen ?? false
            foldButton.isUserInteractionEnabled = true
            foldButton.isSelected = isOpen
            if isOpen == true {
                replyLabel.numberOfLines = 0
            } else {
                replyLabel.numberOfLines = kMaxCommentLine
            }

            var attr = NSMutableAttributedString()
            if commentModel?.parentCode != "0" { // 子评论
                let replyString = "回复："
                attr = NSMutableAttributedString(string: replyString + reply)
                attr.addAttribute(.foregroundColor, value: UIColor.adapterColor("#999999"), range: NSRange(location: 0, length: 3))
                attr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: 3))
                attr.addAttribute(.foregroundColor, value: UIColor.adapterColor("#000000"), range: NSRange(location: 3, length: attr.length - 3))
                attr.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 3, length: attr.length - 3))
            } else {
                attr = NSMutableAttributedString(string: reply)
                attr.addAttribute(.foregroundColor, value: UIColor.adapterColor("#000000"), range: NSRange(location: 0, length: attr.length))
                attr.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: attr.length))
            }

            setNeedsLayout()
            layoutIfNeeded()

            let width = QWidthScreen-(16+36+12+16)
            let lines = attr.si.lines(width)

            if lines.count > kMaxCommentLine {
                foldButton.isHidden = false
             
                let additionalAttributedText = isOpen ?
                kCommentCloseString : kCommentOpenString
                let length = lines.prefix(kMaxCommentLine).reduce(0, { $0 + CTLineGetStringRange($1).length })
                replyLabel.attributedText = additionalAttributedText
                let truncationTokenWidth = replyLabel.sizeThatFits(.zero).width
                var maxLength = 0

                if isOpen {
                    maxLength = attr.length
                } else {
                    maxLength = min(CTLineGetStringIndexForPosition(lines[kMaxCommentLine - 1], CGPoint(x: width - truncationTokenWidth, y: 0)), length)-2
                }

                attr = {
                    let attributedText = NSMutableAttributedString(attributedString: attr.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
                    attributedText.append(additionalAttributedText)
                    return attributedText
                }()
            }else{
                foldButton.isHidden = true
            }

            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = 3
            attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: attr.length))
            replyLabel.attributedText = attr
        }
    }

    // MARK: - model
    var commentModel: CommentListModel? {
        didSet {
            if let model = commentModel {
                self.viewType = (model.appCommentMainDTO.review == nil ||
                                 (model.appCommentMainDTO.review != nil && (model.parentCode != "0" || model.appCommentMainDTO.review?.reviewType == .video))) ? .normal : .booksDigest
                self.booksDigestView.model = model.appCommentMainDTO.review
                self.deleteDesLabel.text = model.appCommentMainDTO.errorMessage
                
                timeLabel.text = QDate.timeTransYearFormat(timeStamp: model.createTimeLong)
                ipAddressLabel.text = model.showIpAddress
                nameLabel.text = model.name
                nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount, logoUrlString: model.officialIdentityImageUrl)
                likeLabel.text = model.likeStr

                commentSubjectView.myCommentModal = model
                //v1.12.0 如果是视频增加跳转详情手势 //判断当前视频是否下架(内部)
                if model.refType == .video {
                    let tapGes = UITapGestureRecognizer(target: self, action: #selector(bookDigestBackViewTapGestureRecognizer))
                    commentSubjectView.addGestureRecognizer(tapGes)
                } else {
                    //原逻辑中 没有添加对应手势，所以还原
                    commentSubjectView.removeGestureRecognizers()
                }
                replyText = model.content
                if model.hasThumbsUp == 1 {
                    likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                } else {
                    likeLabel.textColor = UIColor.adapterColor("#C20000")
                }
                if model.status == .writeOff {
                    avatarImageView.image = R.image.ic_writeoff()
                    nameLabel.isHidden = true
                    writeOffLbl.isHidden = false
                } else {
                    avatarImageView.si.loadImagePath(path: model.avatarUrl, placeholder: model.deaultImage, true)
                    nameLabel.isHidden = false
                    writeOffLbl.isHidden = true
                }

                if model.hasThumbsUp == 0 {
                    selectedLike = true
                    likeAnimationImageView.currentProgress = 1
                } else {
                    selectedLike = false
                    likeAnimationImageView.currentProgress = 0
                }
            }
        }
    }

    var commentType: MyCommentCellType = MyCommentCellType.nomal {
        didSet {
            if commentType == .personPageThumb {
                likeAnimationImageView.isHidden = true
                likeButton.isHidden = true
                likeLabel.isHidden = true
                moreButton.isHidden = true
                ipAddressLabel.isHidden = true
                if let model = commentModel, model.thumbUpTime.count > 0 {
                    timeLabel.text = "\(model.thumbUpTime) 赞过"
                }
            } else if commentType == .personalThumb {
                ipAddressLabel.isHidden = true
                if let model = commentModel, model.thumbUpTime.count > 0 {
                    timeLabel.text = "\(model.thumbUpTime) 赞过"
                }
            }
        }
    }

    /// 父评论点击
    var parentClickBlock: Function? {
        didSet {
            self.commentSubjectView.parentClickBlock = parentClickBlock
        }
    }

    lazy var avatarImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 18
        imageView.si.addHeaderBorder()
        imageView.isUserInteractionEnabled = true
        imageView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))))
    }

    lazy var nameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .x999999
        label.isUserInteractionEnabled = true
        label.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))))
    }

    lazy var replyLabel: CJLabel = {
        let view = CJLabel.init(frame: CGRect.zero)
        view.font = .xLight(14)
        view.textColor = .x333333
        view.numberOfLines = 0
        view.isUserInteractionEnabled = false
        return view
    }()

    lazy var commentSubjectView = MyCommentSubjectView().then {
        $0.si.viewRadius(2)
    }
    lazy var booksDigestView: CommentBooksContentView = CommentBooksContentView().then { view in
        view.isHidden = true
        view.si.viewRadius(2)
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(bookDigestBackViewTapGestureRecognizer))
        view.addGestureRecognizer(tapGes)
        view.addSubview(self.deleteView)
        self.deleteView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    lazy var moreButton = UIButton().then { button in
        button.setImage(R.image.ic_comment_more(), for: .normal)
    }

    lazy var likeButton = UIButton().then { button in
        button.addTarget(self, action: #selector(likeClick), for: .touchUpInside)
    }
    
    lazy var foldButton = UIButton().then { button in
        button.setTitle("展开", for: .normal)
        button.setTitle("收起", for: .selected)
        button.addTarget(self, action: #selector(foldClick), for: .touchUpInside)
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = UIFont.xLight(14)
        button.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 4)
    }

    lazy var likeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }

    lazy var timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }
    
    lazy var ipAddressLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.text = ""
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

    /// 动画开始，不使用刷新UI
    var upSelectedDelay = false
    lazy var deleteView : UIView = {
        let view = UIView()
        view.isHidden = true
        view.backgroundColor = UIColor(hex: 0xf4f4f4)
        view.si.viewRadius(4)
        view.layer.borderColor = UIColor.xC1C1C1.cgColor
        view.layer.borderWidth = 0.5
        
        
        let leftView = UIView()
        view.addSubview(leftView)
        leftView.snp.makeConstraints { make in
            make.left.bottom.top.equalToSuperview()
            make.width.equalTo(34)
        }
        
        let rightView = UIView()
        view.addSubview(rightView)
        rightView.snp.makeConstraints { make in
            make.top.bottom.right.equalToSuperview()
            make.left.equalTo(leftView.snp.right)
        }
        
        let imageView = UIImageView()
        leftView.addSubview(imageView)
        imageView.contentMode = .scaleAspectFit
        imageView.image = R.image.ugc_delete_default()
        imageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.equalTo(26)
        }
        
        let lineView = UIView()
        lineView.backgroundColor = UIColor.xC1C1C1
        view.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(leftView.snp.right)
            make.width.equalTo(0.5)
        }
        
        //right
        rightView.addSubview(self.deleteDesLabel)
        self.deleteDesLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        let leftLineView = UIView()
        rightView.addSubview(leftLineView)
        leftLineView.snp.makeConstraints { make in
            make.width.equalTo(20)
            make.height.equalTo(0.5)
            make.centerY.equalToSuperview()
            make.right.equalTo(deleteDesLabel.snp.left).offset(-4)
        }
        
        let rightLineView = UIView()
        rightView.addSubview(rightLineView)
        rightLineView.snp.makeConstraints { make in
            make.width.equalTo(20)
            make.height.equalTo(0.5)
            make.centerY.equalToSuperview()
            make.left.equalTo(deleteDesLabel.snp.right).offset(4)
        }
        
        let leftLineLayer = CAGradientLayer()
        leftLineLayer.colors = [UIColor(red: 0.80, green: 0.80, blue: 0.80, alpha: 1.00).cgColor,
                           UIColor(red: 0.76, green: 0.76, blue: 0.76, alpha: 0.00).cgColor]
        leftLineLayer.locations = [0, 1]
        leftLineLayer.frame = CGRect(x: 0, y: 0, width: 20, height: 0.5)
        leftLineLayer.startPoint = CGPoint(x: 0.58, y: 0.50)
        leftLineLayer.endPoint = CGPoint(x: 0.00, y: 1.00)
        leftLineView.layer.addSublayer(leftLineLayer)
        
        let rightLineLayer = CAGradientLayer()
        rightLineLayer.colors = [UIColor(red: 0.80, green: 0.80, blue: 0.80, alpha: 1.00).cgColor,
                           UIColor(red: 0.76, green: 0.76, blue: 0.76, alpha: 0.00).cgColor]
        rightLineLayer.locations = [0, 1]
        rightLineLayer.frame = CGRect(x: 0, y: 0, width: 20, height: 0.5)
        rightLineLayer.startPoint = CGPoint(x: 0.58, y: 0.50)
        rightLineLayer.endPoint = CGPoint(x: 0.00, y: 1.00)
        rightLineView.layer.addSublayer(rightLineLayer)
        
        return view
    }()
    
    lazy var deleteDesLabel = UILabel().then {
        $0.textAlignment = .center
        $0.font = .xRegular(12)
        $0.text = "该书评已被删除"
        $0.textColor = UIColor.black.withAlphaComponent(0.3)
    }
}
