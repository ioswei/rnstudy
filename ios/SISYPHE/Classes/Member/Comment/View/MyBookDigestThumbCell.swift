//
//  MyBookDigestThumbCell.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
import Lottie


class MyBookDigestThumbCell: MyDynamicThumbCell, WriteOffLblProtocol {
    var disposeBag = DisposeBag()
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        bindModel()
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
            if !model.reviewToolDTO.thumbsSelf {
                // 假数据
                model.reviewToolDTO.thumbsSelf = true
                model.reviewToolDTO.thumbsCount = model.reviewToolDTO.thumbsCount + 1
                let number = model.reviewToolDTO.thumbsCount
                likeLabel.textColor = UIColor.adapterColor("#C20000")
                likeLabel.text = "\(number)"
                upSelectedDelay = true
                selectedLike = true
                thumbActionBlock?(self)
                likeAnimationImageView.play { _ in
                }
            } else {
                // 假数据
                model.reviewToolDTO.thumbsSelf = false
                model.reviewToolDTO.thumbsCount = model.reviewToolDTO.thumbsCount - 1
                let number = model.reviewToolDTO.thumbsCount
                likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                likeLabel.text = "\(number)"
                selectedLike = false
                thumbActionBlock?(self)
            }
        }
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        contentView.backgroundColor = .white
        selectionStyle = .none
        contentView.addSubview(nameLabel)
        contentView.addSubview(tipsLabel)
        
        contentView.addSubview(digestModuleView)
//        contentView.addSubview(commentTitleLabel)
//        contentView.addSubview(fromLineView)
//        contentView.addSubview(fromTitleLabel)
//        contentView.addSubview(notesLabel)
//        contentView.addSubview(notesLineView)
//        contentView.addSubview(bookContentView)
        contentView.addSubview(avatarImageView)
        contentView.addSubview(moreButton)
        contentView.addSubview(likeLabel)
        contentView.addSubview(likeAnimationImageView)
        contentView.addSubview(likeButton)
        
        avatarImageView.snp.makeConstraints { maker in
            maker.top.equalTo(16)
            maker.leading.equalToSuperview().offset(16)
            maker.width.height.equalTo(36)
        }
        
        nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.avatarImageView.snp.right).offset(12)
            maker.top.equalTo(16)
        }
        
        tipsLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom)
            make.left.equalTo(avatarImageView.snp.right).offset(12)
        }
        
        digestModuleView.snp.makeConstraints { make in
            make.left.equalTo(tipsLabel)
            make.top.equalTo(tipsLabel.snp.bottom).offset(10)
            make.right.equalToSuperview().offset(-16)
        }
        
//        commentTitleLabel.snp.makeConstraints { make in
//            make.left.equalTo(avatarImageView.snp.right).offset(12)
//            make.top.equalTo(avatarImageView.snp.bottom).offset(6)
//            make.right.equalTo(-16)
//        }
//
//        fromTitleLabel.snp.makeConstraints { make in
//            make.top.equalTo(commentTitleLabel.snp.bottom).offset(8)
//            make.right.equalToSuperview().offset(-16)
//        }
//
//        fromLineView.snp.makeConstraints { make in
//            make.centerY.equalTo(fromTitleLabel.snp.centerY)
//            make.right.equalTo(fromTitleLabel.snp.left).offset(-4)
//            make.height.equalTo(0.5)
//            make.width.equalTo(20)
//        }
//
//        notesLineView.snp.makeConstraints { make in
//            make.left.right.equalTo(commentTitleLabel)
//            make.height.equalTo(0.5)
//            make.top.equalTo(fromTitleLabel.snp.bottom).offset(8)
//        }
//
//        notesLabel.snp.makeConstraints { make in
//            make.left.right.equalTo(commentTitleLabel)
//            make.top.equalTo(notesLineView.snp.bottom).offset(6)
//        }
//
//        bookContentView.snp.makeConstraints { make in
//            make.left.equalTo(avatarImageView.snp.right).offset(12)
//            make.top.equalTo(notesLabel.snp.bottom).offset(10)
//            make.right.equalToSuperview().offset(-16)
//            make.height.equalTo(58)
//            make.bottom.equalTo(-40)
//        }
        
        moreButton.snp.makeConstraints { maker in
            maker.right.equalTo(self.digestModuleView)
            maker.top.equalTo(self.digestModuleView.snp.bottom).offset(8)
            maker.width.height.equalTo(20)
        }
        
        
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
            maker.left.equalTo(self.digestModuleView.snp.left)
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
            make.centerY.equalTo(self.avatarImageView).offset(-10)
        }
        
    }
    
    // MARK: - model
    override var commentModel: ReviewExcerptListModel? {
        didSet {
            if let model = commentModel {
//                self.bookContentView.model = model.reviewAbstract.reviewGoodsInfo
//                self.commentTitleLabel.text = model.reviewAbstract.reviewTitle
//                self.commentTitleLabel.si.lineHeight(20, kern: 0.3)
//
//                if model.reviewAbstract.pageNum.count > 0 {
//                    self.fromTitleLabel.text = "摘自《\(model.reviewAbstract.reviewGoodsInfo.displayAppShowName)》第\(model.reviewAbstract.pageNum)页"
//                } else {
//                    self.fromTitleLabel.text = "摘自《\(model.reviewAbstract.reviewGoodsInfo.displayAppShowName)》"
//                }
//                self.notesLabel.text = "书摘随记：\(model.reviewAbstract.reviewContext)"
//                let notesAttStr = NSMutableAttributedString(string: self.notesLabel.text!)
//                notesAttStr.addAttributes([.font: UIFont.xMedium(14)], range: NSRange.init(location: 0, length: 5))
//                notesAttStr.addAttributes([.kern: 0.3], range: NSRange.init(location: 5, length: model.reviewAbstract.reviewContext.count))
//                let p = NSMutableParagraphStyle.init()
//                p.lineSpacing = (20 - notesLabel.font.lineHeight)
//                notesAttStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, self.notesLabel.text!.count))
//                self.notesLabel.attributedText = notesAttStr
                
                self.nameLabel.text = model.reviewUser.nickName
                self.nameLabel.si.nikeNameOfficialLogo(isAdd: model.reviewUser.isOfficialAccount, logoUrlString: model.reviewUser.officialIdentityImageUrl)
                self.likeLabel.text = "\(model.reviewToolDTO.thumbsCount)"
                
                if model.reviewToolDTO.thumbsSelf == false  {
                    likeLabel.textColor = UIColor.adapterColor("#000000", 0.3)
                } else {
                    likeLabel.textColor = UIColor.adapterColor("#C20000")
                }
                if model.reviewUser.status == .writeOff {
                    avatarImageView.image = R.image.ic_writeoff()
                    nameLabel.isHidden = true
                    writeOffLbl.isHidden = false
                    tipsLabel.snp.remakeConstraints { make in
                        make.top.equalTo(writeOffLbl.snp.bottom).offset(4)
                        make.left.equalTo(avatarImageView.snp.right).offset(12)
                    }
                } else {
                    tipsLabel.snp.remakeConstraints { make in
                        make.top.equalTo(nameLabel.snp.bottom)
                        make.left.equalTo(avatarImageView.snp.right).offset(12)
                    }
                    avatarImageView.si.loadImagePath(path: model.reviewUser.avatarUrl, placeholder: model.reviewUser.avatarPlaceholder, true)
                    nameLabel.isHidden = false
                    writeOffLbl.isHidden = true
                }
                
                if model.reviewToolDTO.thumbsSelf == true {
                    selectedLike = true
                    likeAnimationImageView.currentProgress = 1
                } else {
                    selectedLike = false
                    likeAnimationImageView.currentProgress = 0
                }
                
                //v1.12.0 增加视频
                if model.reviewType == .video {
                    tipsLabel.text = "发布了视频"
                    digestView.removeFromSuperview()
                    digestModuleView.addSubview(videoView)
                    videoView.snp.remakeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    videoView.configData(model: model.reviewVideo)
                } else {
                    tipsLabel.text = "发布了书摘"
                    videoView.removeFromSuperview()
                    digestModuleView.addSubview(digestView)
                    digestView.snp.remakeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    digestView.configData(model: model, ugcSquareType: .personDynamic)
                }
                
                
//                if model.reviewAbstract.reviewContext.isEmpty {
//                    notesLineView.isHidden = true
//                    notesLabel.isHidden = true
//                    bookContentView.snp.remakeConstraints { make in
//                        make.left.equalTo(avatarImageView.snp.right).offset(12)
//                        make.top.equalTo(fromTitleLabel.snp.bottom).offset(12)
//                        make.right.equalToSuperview().offset(-16)
//                        make.height.equalTo(58)
//                        make.bottom.equalTo(-40)
//                    }
//                } else {
//                    notesLineView.isHidden = false
//                    notesLabel.isHidden = false
//                    bookContentView.snp.remakeConstraints { make in
//                        make.left.equalTo(avatarImageView.snp.right).offset(12)
//                        make.top.equalTo(notesLabel.snp.bottom).offset(12)
//                        make.right.equalToSuperview().offset(-16)
//                        make.height.equalTo(58)
//                        make.bottom.equalTo(-40)
//                    }
//                }
//                
//                self.layoutIfNeeded()
//                self.notesLabel.showTruncatedText(contentWidth: QWidthScreen-80)
            }
        }
    }
    
    @objc private func trunctate(send: UILabel) {
        self.detailAcionBlack?(self)
    }
    
    override var commentType: MyCommentCellType {
        didSet {
            if commentType == .personPageThumb {
                likeAnimationImageView.isHidden = true
                likeButton.isHidden = true
                likeLabel.isHidden = true
                moreButton.isHidden = true
                if let model = commentModel, model.reviewToolDTO.thumbsTime.count > 0 {
                    timeLabel.text = "\(model.reviewToolDTO.thumbsTime) 赞过"
                }
            } else if commentType == .personalThumb {
                if let model = commentModel, model.reviewToolDTO.thumbsTime.count > 0 {
                    timeLabel.text = "\(model.reviewToolDTO.thumbsTime) 赞过"
                }
            }
        }
    }
    
    override var isCollect: Bool {
        didSet {
            likeAnimationImageView.isHidden = true
            likeButton.isHidden = true
            likeLabel.isHidden = true
            moreButton.isHidden = true
            if let model = commentModel, model.reviewToolDTO.collectTime.count > 0 {
                timeLabel.text = "收藏于 \(model.reviewToolDTO.collectTime)"
            }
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
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "琳琳要变身了"
        label.isUserInteractionEnabled = true
        label.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapGesClick(tap:))))
    }
    
    private let tipsLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.text = "发布了书摘"
        label.textColor = .x999999
        return label
    }()
    
//    private let commentTitleLabel: UILabel = {
//        let label = UILabel()
//        label.font = .xRegular(14)
//        label.text = "抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过抑郁的最大限制。抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过了解抑郁症的真相，才能航过。了"
//        label.si.lineHeight(20)
//        label.textColor = .x333333
//        label.numberOfLines = 4
//        return label
//    }()
//
//    private let fromLineView: UIView = {
//        let view = UIView()
//        view.backgroundColor = UIColor(hex: 0x9E9E9E)
//        return view
//    }()
//
//    private let fromTitleLabel: UILabel = {
//        let label = UILabel()
//        label.font = .xRegular(14)
//        label.text = "摘自《世纪敦煌》第120页"
//        label.textColor = .x7A7A7A
//        label.numberOfLines = 1
//        label.lineBreakMode = .byTruncatingTail
//        return label
//    }()
//
//    private let notesLabel: UILabel = {
//        let label = UILabel()
//        label.font = .xRegular(14)
//        label.text = "书摘随记：很喜欢《鲁迅箴言》中的这三句话，改变了我许多。很喜欢这本书中。"
//        label.si.lineHeight(20)
//        label.textColor = .x7A7A7A
//        label.numberOfLines = 2
//        label.lineBreakMode = .byTruncatingTail
//        return label
//    }()
//
//    private let notesLineView: UIView = {
//        let view = UIView()
//        view.backgroundColor = UIColor.xE5E5E5
//        return view
//    }()
//
//    private let bookContentView: BookDigestCommonView = {
//        let view = BookDigestCommonView()
//        return view
//    }()
    
    private var digestModuleView = UIView()
    /// 视频video
    private var videoView = CommentNewVideoItemView()
    /// 其他
    private var digestView = DigestModuleView()
    
    lazy var moreButton = UIButton().then { button in
        button.setImage(R.image.ic_comment_more(), for: .normal)
    }
    
    lazy var likeButton = UIButton().then { button in
        button.addTarget(self, action: #selector(likeClick), for: .touchUpInside)
    }
    
    lazy var likeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
    }
    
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
            make.width.equalTo(52)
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
        leftLineView.backgroundColor = UIColor(hex: 0xCCCCCC)
        rightView.addSubview(leftLineView)
        leftLineView.snp.makeConstraints { make in
            make.width.equalTo(20)
            make.height.equalTo(0.5)
            make.centerY.equalToSuperview()
            make.right.equalTo(deleteDesLabel.snp.left).offset(-4)
        }
        
        let rightLineView = UIView()
        rightLineView.backgroundColor = UIColor(hex: 0xCCCCCC)
        rightView.addSubview(rightLineView)
        rightLineView.snp.makeConstraints { make in
            make.width.equalTo(20)
            make.height.equalTo(0.5)
            make.centerY.equalToSuperview()
            make.left.equalTo(deleteDesLabel.snp.right).offset(4)
        }
        
        return view
    }()
    
    lazy var deleteDesLabel = UILabel().then {
        $0.textAlignment = .center
        $0.font = .xRegular(14)
        $0.text = "该书评已被删除"
        $0.textColor = UIColor.black.withAlphaComponent(0.3)
    }
}
