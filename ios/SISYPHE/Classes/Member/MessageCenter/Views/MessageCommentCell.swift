//
//  MessageCommentCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import SnapKit
import UIKit


enum MyCommentCellViewType {
    case booksDigest, normal, readList, readDynamic, video
}

class MessageCommentCell: UITableViewCell, WriteOffLblProtocol {
    
    var commentModel: MessageModel?
    
    var personPageClosure: ((MessageModel, MessageCommentCell) -> Swift.Void)?
    
    var disposeBag = DisposeBag()
    
    var isThumb: Bool = false {
        didSet{
            //点赞时 只跳转视频详情
            videoView.isUserInteractionEnabled = !isThumb
            readMonthView.isUserInteractionEnabled = !isThumb
        }
    }
    private var viewType: MyCommentCellViewType = .normal {
        didSet {
            self.backViewMyCommentView.isHidden = !(self.viewType == .normal)
            self.booksDigestView.isHidden = self.viewType == .normal
            self.videoView.isHidden = self.viewType != .video
            self.readMonthView.isHidden = true
            if self.viewType == .normal {
                self.backViewMyCommentView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
                    maker.left.right.equalTo(self.replyMyTextView)
                    maker.bottom.equalToSuperview().offset(-14)
                }
                self.booksDigestView.snp.remakeConstraints { (maker) in
                    maker.top.left.right.equalToSuperview()
                }
            } else if self.viewType == .readList || self.viewType == .readDynamic {
                // 阅读书单/阅读动态
                self.booksDigestView.isHidden = true
                self.readMonthView.isHidden = false
                self.readMonthView.snp.remakeConstraints { make in
                    make.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
                    make.left.right.equalTo(self.replyMyTextView)
                    make.bottom.equalTo(-12)
                }
            } else if self.viewType == .video {
                // 视频
                self.booksDigestView.isHidden = true
                self.readMonthView.isHidden = true
                self.videoView.snp.remakeConstraints { make in
                    make.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
                    make.left.right.equalTo(self.replyMyTextView)
                    make.bottom.equalTo(-12)
                }
            } else {
                self.booksDigestView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
                    maker.left.right.equalTo(self.replyMyTextView)
                    maker.bottom.equalToSuperview().offset(-14)
                }
                self.backViewMyCommentView.snp.remakeConstraints { (maker) in
                    maker.top.left.right.equalToSuperview()
                }
            }
            
            self.setNeedsLayout()
            self.layoutIfNeeded()
        }
    }
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
        self.bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }
    
    @objc func tapGesClick(tap: UITapGestureRecognizer) {
        if self.jumpBackCommentBlock != nil {
            self.jumpBackCommentBlock!(tap.view?.tag == 1000 ? .booksDigest : .normal)
        }
    }
    
    @objc func readMonthTapGesClick(tap: UITapGestureRecognizer) {
        if self.jumpBackCommentBlock != nil {
            self.jumpBackCommentBlock!(.booksDigest)
        }
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.selectionStyle = .none
        
        self.contentView.addSubview(self.iconView)
        self.iconView.snp.makeConstraints { (maker) in
            maker.top.leading.equalToSuperview().offset(16)
            maker.width.height.equalTo(36)
        }
        
        self.contentView.addSubview(self.redView)
        self.redView.isHidden = true
        self.redView.snp.makeConstraints { (maker) in
            maker.right.equalTo(self.iconView)
            maker.top.equalTo(self.iconView).offset(1)
            maker.width.height.equalTo(8)
        }
        
        self.contentView.addSubview(self.nameLabel)
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.iconView.snp.right).offset(12)
            maker.top.equalTo(self.iconView).offset(2)
        }
        
        self.contentView.addSubview(self.dateLabel)
        self.dateLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(-1)
        }
        
        self.contentView.addSubview(self.replyMyTextView)
        self.replyMyTextView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.iconView.snp.bottom).offset(10)
            maker.left.equalTo(self.nameLabel)
            maker.trailing.equalToSuperview().offset(-16)
        }
        
        self.contentView.addSubview(self.booksDigestView)
        self.contentView.addSubview(self.backViewMyCommentView)
        self.backViewMyCommentView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
            maker.left.right.equalTo(self.replyMyTextView)
            maker.bottom.equalToSuperview().offset(-14)
        }
        
        self.backViewMyCommentView.addSubview(self.myCommentTextView)
        self.myCommentTextView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(12)
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
            maker.bottom.equalToSuperview().offset(-12)
        }
        
        self.contentView.addSubview(self.writeOffLbl)
        self.writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(self.iconView.snp.right).offset(12)
            make.top.equalTo(self.iconView)
        }
        
        // 阅读月
        self.contentView.addSubview(readMonthView)
        //视频
        self.contentView.addSubview(videoView)
    }
    
    func bind() {
        self.iconView.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self, let model = self.commentModel else { return }
            self.personPageClosure?(model, self)
        }).disposed(by: self.disposeBag)
        
        self.nameLabel.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self, let model = self.commentModel else { return }
            self.personPageClosure?(model, self)
        }).disposed(by: self.disposeBag)
        
        self.videoView.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            if !self.isThumb {
                self.jumpBackCommentBlock?(.video)
            }
        }).disposed(by: self.disposeBag)
    }
    
    var replyMyTextViewText: String? {
        didSet {
            guard replyMyTextViewText != nil else { return }
            let attr = NSMutableAttributedString.init(string: replyMyTextViewText!)
            if (replyMyTextViewText?.range(of: "评论我：")) != nil {
                attr.addAttribute(
                    .foregroundColor, value: UIColor.black, range: NSRange(location: 0, length: attr.length))
                attr.addAttribute(
                    .font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attr.length))
                
                let range = replyMyTextViewText?.si.nsRange(from: (replyMyTextViewText?.range(of: "评论我："))!)
                attr.addAttribute(
                    .foregroundColor, value: UIColor.adapterColor("#999999").withAlphaComponent(0.5),
                    range: range!)
                attr.addAttribute(.font, value: UIFont.xRegular(14), range: range!)
            } else {
                if !self.isThumb {
                    attr.addAttribute(
                        .foregroundColor, value: UIColor.adapterColor("#C1C1C1"),
                        range: NSRange(location: 0, length: attr.length))
                    attr.addAttribute(
                        .font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attr.length))
                } else {
                    attr.addAttribute(
                        .foregroundColor, value: UIColor.black, range: NSRange(location: 0, length: attr.length)
                    )
                    attr.addAttribute(
                        .font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attr.length))
                }
            }
            let paragraphStyle = NSMutableParagraphStyle.init()
            paragraphStyle.lineSpacing = 4
            paragraphStyle.lineBreakMode = NSLineBreakMode.byTruncatingTail
            paragraphStyle.alignment = .left
            attr.addAttribute(
                NSAttributedString.Key.paragraphStyle, value: paragraphStyle,
                range: NSRange(location: 0, length: attr.length))
            self.replyMyTextView.attributedText = attr
        }
    }
    var myTextViewText: String? {
        didSet {
            guard myTextViewText != nil else { return }
            if (myTextViewText?.range(of: "我的评论")) != nil ||
                (myTextViewText?.range(of: "我的书评")) != nil ||
                (myTextViewText?.range(of: "我的书摘")) != nil ||
                (myTextViewText?.range(of: "我的视频")) != nil {
                let attr = NSMutableAttributedString.init(string: myTextViewText!)
                attr.addAttribute(
                    .foregroundColor, value: UIColor.adapterColor("#7A7A7A"),
                    range: NSRange(location: 0, length: 4))
                attr.addAttribute(
                    .font, value: UIFont.xRegular(12), range: NSRange(location: 0, length: 4))
                let paragraphStyle = NSMutableParagraphStyle.init()
                paragraphStyle.lineSpacing = 4
                paragraphStyle.lineBreakMode = NSLineBreakMode.byTruncatingTail
                paragraphStyle.alignment = .left
                attr.addAttribute(
                    NSAttributedString.Key.paragraphStyle, value: paragraphStyle,
                    range: NSRange(location: 0, length: attr.length))
                self.myCommentTextView.attributedText = attr
            } else {
                let preText = (self.commentModel?.show ?? false) ? "我的评论：" : ""
                let attr = NSMutableAttributedString.init(string: "\(preText)\(myTextViewText!)")
                
                var attributeLength = 4
                if isReadMonthCell() && preText.count > 6 {
                    attributeLength = 6
                }
                
                attr.addAttribute(
                    .foregroundColor, value: UIColor.adapterColor("#7A7A7A"),
                    range: NSRange(location: 0, length: attributeLength))
                attr.addAttribute(
                    .font, value: UIFont.xRegular(12), range: NSRange(location: 0, length: attributeLength))
                let paragraphStyle = NSMutableParagraphStyle.init()
                paragraphStyle.lineSpacing = 4
                paragraphStyle.lineBreakMode = NSLineBreakMode.byTruncatingTail
                paragraphStyle.alignment = .left
                attr.addAttribute(
                    NSAttributedString.Key.paragraphStyle, value: paragraphStyle,
                    range: NSRange(location: 0, length: attr.length))
                self.myCommentTextView.attributedText = attr
            }
            
        }
    }
    // MARK: - model
    func configModel(model: MessageModel) {
        self.videoView.snp.remakeConstraints { make in
            make.top.equalTo(self.replyMyTextView.snp.bottom).offset(8)
            make.left.right.equalTo(self.replyMyTextView)
        }
        self.readMonthView.snp.removeConstraints()
        self.backViewMyCommentView.snp.removeConstraints()
        booksDigestView.snp.removeConstraints()
        
        model.review?.isMessageList = true
        self.booksDigestView.model = model.review
        self.readMonthView.configData(messageModel: model)
        if model.review?.reviewType == .video {
            //给视频赋值
            self.videoView.configData(model: model.review ?? ReviewExcerptListModel())
        }
        self.commentModel = model
        let commentModel = model.appComment
        self.redView.isHidden = (model.status == 1)
        self.dateLabel.text = model.timeYMD
        if !self.isThumb {
            if !model.appComment.parentDTO.commentCode.isEmpty {
                self.viewType = .normal
            } else {
                if model.review != nil && model.show == true {
                    if model.review?.reviewType == .readList {
                        // 阅读书单
                        self.viewType = .readList
                    } else if model.review?.reviewType == .readDynamic {
                        // 阅读动态
                        self.viewType = .readDynamic
                    } else if model.review?.reviewType == .video {
                        // 视频
                        self.viewType = .video
                    } else {
                        self.viewType = .booksDigest
                    }
                } else {
                    self.viewType = .normal
                }
            }
            self.nameLabel.text = commentModel.name
            self.nameLabel.si.nikeNameOfficialLogo(isAdd: commentModel.isOfficialAccount, logoUrlString: commentModel.officialIdentityImageUrl)
            if commentModel.showStatus == 1 {
                self.replyMyTextViewText = commentModel.hideReason
            } else {
                self.replyMyTextViewText = "评论我：\(commentModel.content)"
            }
            if commentModel.parentDTO.showStatus == 1 {
                if model.review != nil && !model.show {
                    if model.review?.reviewType == .review {
                        self.myTextViewText = "我的书评：" + model.errorMessage
                    } else if model.review?.reviewType == .readList {
                        self.myTextViewText = "我的阅读动态：" + model.errorMessage
                    } else if model.review?.reviewType == .readDynamic {
                        self.myTextViewText = "我的阅读瞬间：" + model.errorMessage
                    } else if model.review?.reviewType == .video {
                        self.myTextViewText = "我的视频：" + model.errorMessage
                    } else {
                        self.myTextViewText = "我的书摘：" + model.errorMessage
                    }
                } else {
                    self.myTextViewText = commentModel.parentDTO.hideReason
                }
            } else {
                self.myTextViewText = "我的评论：\(commentModel.parentDTO.content)"
            }
            if commentModel.status == .writeOff {
                self.iconView.image = R.image.ic_writeoff()
                self.nameLabel.isHidden = true
                self.writeOffLbl.isHidden = false
            } else {
                self.iconView.si.loadImagePath(
                    path: commentModel.avatarUrl, placeholder: commentModel.deaultImage, true)
                self.nameLabel.textColor = .adapterColor("#999999")
                self.nameLabel.isHidden = false
                self.writeOffLbl.isHidden = true
            }
            
        } else {
            if model.commentThumbup.commentCode == "-1" || model.appComment.commentCode.isEmpty  {
                if model.review != nil && model.show == true {
                    if model.review?.reviewType == .video {
                       // 视频
                       self.viewType = .video
                    } else if model.review?.reviewType == .readList {
                        // 阅读书单
                        self.viewType = .readList
                    } else if model.review?.reviewType == .readDynamic {
                        // 阅读动态
                        self.viewType = .readDynamic
                    } else {
                        self.viewType = .booksDigest
                    }
                } else {
                    self.viewType = .normal
                }
            } else {
                self.viewType = .normal
            }
            self.nameLabel.text = model.commentThumbup.name
            self.nameLabel.si.nikeNameOfficialLogo(isAdd: model.commentThumbup.isOfficialAccount, logoUrlString: model.commentThumbup.officialIdentityImageUrl)
            if model.commentThumbup.commentCode == "-1" || model.appComment.commentCode.isEmpty {
                if model.review?.reviewType == .review {
                    self.replyMyTextViewText = "赞了我的书评"
                } else if model.review?.reviewType == .readList {
                    self.replyMyTextViewText = "赞了我的阅读动态"
                } else if model.review?.reviewType == .readDynamic {
                    self.replyMyTextViewText = "赞了我的阅读瞬间"
                } else if model.review?.reviewType == .video {
                    self.replyMyTextViewText = "赞了我的视频"
                } else {
                    self.replyMyTextViewText = "赞了我的书摘"
                }
            } else {
                self.replyMyTextViewText = "赞了我的评论"
            }
            if model.review != nil && !model.show {
                commentModel.showStatus = 1
            }
            if commentModel.showStatus == 1 {
                if model.review != nil && !model.show {
                    if model.review?.reviewType == .review {
                        self.myTextViewText = "我的书评：" + model.errorMessage
                    } else if model.review?.reviewType == .readList {
                        self.myTextViewText = "我的阅读动态：" + model.errorMessage
                    } else if model.review?.reviewType == .readDynamic {
                        self.myTextViewText = "我的阅读瞬间：" + model.errorMessage
                    } else if model.review?.reviewType == .video {
                        self.myTextViewText = "我的视频：" + model.errorMessage
                    } else {
                        self.myTextViewText = "我的书摘：" + model.errorMessage
                    }
                } else {
                    self.myTextViewText = commentModel.hideReason
                }
            } else {
                self.myTextViewText = "我的评论：\(commentModel.content)"
            }
            if model.commentThumbup.status == .writeOff {
                self.iconView.image = R.image.ic_writeoff()
                self.nameLabel.isHidden = true
                self.writeOffLbl.isHidden = false
            } else {
                self.iconView.si.loadImagePath(
                    path: model.commentThumbup.avatarUrl, placeholder: model.commentThumbup.deaultImage, true)
                self.nameLabel.textColor = .adapterColor("#999999")
                self.nameLabel.isHidden = false
                self.writeOffLbl.isHidden = true
            }
        }
    }
    /// 是否是阅读月
    private func isReadMonthCell() -> Bool {
        if self.commentModel?.review?.reviewType == .readList || self.commentModel?.review?.reviewType == .readDynamic {
            return true
        }
        return false
    }
    
    lazy var writeOffLbl = self.getWriteOffLbl()
    
    lazy var iconView = UIImageView().then { (imageView) in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 18
        imageView.isUserInteractionEnabled = true
        imageView.si.addHeaderBorder()
    }
    
    lazy var nameLabel = UILabel().then { (label) in
        label.font = .xMedium(14)
        label.textColor = .adapterColor("#999999")
        label.isUserInteractionEnabled = true
    }
    
    lazy var dateLabel = UILabel().then { (label) in
        label.font = .xRegular(10)
        label.textColor = .adapterColor("#C1C1C1")
    }
    
    lazy var redView: UIView = {
        let view = UIView()
        view.si.viewRadius(4)
        view.backgroundColor = .xE91331
        view.layer.borderWidth = 1
        view.layer.borderColor = UIColor.white.cgColor
        
        return view
    }()
    
    lazy var replyMyTextView: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.numberOfLines = 5
        
        return view
    }()
    
    var jumpBackCommentBlock: ((MyCommentCellViewType) -> Void)?
    
    lazy var backViewMyCommentTap = UITapGestureRecognizer(
        target: self, action: #selector(tapGesClick(tap:)))
    lazy var booksDigestViewTap = UITapGestureRecognizer(
        target: self, action: #selector(tapGesClick(tap:)))
    lazy var readMonthViewTap = UITapGestureRecognizer(
        target: self, action: #selector(readMonthTapGesClick(tap:)))
    
    lazy var backViewMyCommentView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F0F0F0")
        view.si.viewRadius(2)
        view.addGestureRecognizer(backViewMyCommentTap)
        return view
    }()
    lazy var myCommentTextView: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textColor = UIColor.adapterColor("#7A7A7A")
        view.numberOfLines = 5
        
        return view
    }()
    
    lazy var booksDigestView: CommentBooksContentView = CommentBooksContentView().then { view in
        view.isHidden = true
        view.tag = 1000
        view.si.viewRadius(2)
        view.addGestureRecognizer(booksDigestViewTap)
    }
    
    /// 阅读月
    private lazy var readMonthView = CommentReadMonthView().then {
        $0.backgroundColor = .adapterColor("#F0F0F0")
        $0.clipsToBounds = true
        $0.layer.cornerRadius = 2
        $0.isHidden = true
        // 阅读书单/阅读动态详情
        $0.addGestureRecognizer(readMonthViewTap)
    }
    
    /// 视频
    private lazy var videoView = CommentNewVideoQuoteItemView().then {
        $0.isHidden = true
    }
}
