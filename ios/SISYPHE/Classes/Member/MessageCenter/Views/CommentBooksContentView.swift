//
//  CommentBooksContentView.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
import RxCocoa


/// 书单 书摘 阅读月书单 阅读月动态
enum CommentBooksContentViewViewTye {
    case contentBooksComment, contentBooksDigest, contentReadList, contentReadDynamic
}

class CommentBooksContentView: UIView {
    var isPersonPage: Bool = false
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .xF0F0F0
        self.addSubviews([self.titleLabel, self.commentTitleLabel, self.commentContentLabel,
                          self.bookTitleLabel, self.bookIcon, self.authorLabel,
                          self.lineLabel, self.pressLabel, self.lineView, self.invalidLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(12)
            make.right.equalTo(-12)
        }
        
        self.commentTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
        }
        
        self.commentContentLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
        }
        
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.height.equalTo(1)
            make.top.equalTo(commentContentLabel.snp.bottom).offset(8)
        }
        
        self.bookIcon.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(8)
            make.left.equalTo(12)
            make.width.equalTo(28)
            make.height.equalTo(42)
            make.bottom.equalTo(-10)
        }
        
        self.bookTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(bookIcon.snp.top).offset(3)
            make.left.equalTo(bookIcon.snp.right).offset(8)
            make.right.equalToSuperview().offset(-12)
        }
        
        self.authorLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIcon.snp.right).offset(8)
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(2)
        }
        
        self.lineLabel.snp.makeConstraints { make in
            make.left.equalTo(authorLabel.snp.right).offset(6)
            make.width.equalTo(0.5)
            make.height.equalTo(11)
            make.centerY.equalTo(authorLabel.snp.centerY)
        }
        
        self.pressLabel.snp.makeConstraints { make in
            make.left.equalTo(lineLabel.snp.right).offset(6)
            make.centerY.equalTo(authorLabel.snp.centerY)
            make.right.equalToSuperview().offset(-12)
        }
        
        self.invalidLabel.snp.makeConstraints { make in
            make.centerY.equalTo(self.bookIcon)
            make.left.equalTo(self.bookIcon.snp.right)
            make.right.equalToSuperview()
        }
        
    }
    
    var viewType: CommentBooksContentViewViewTye = .contentBooksComment {
        didSet {
            if viewType == .contentBooksComment {
                if self.model?.isMessageList == true {
                    self.titleLabel.text = "我的书评："
                } else {
                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书评："
                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
                    self.titleLabel.attributedText = titleAttStr
                }
                self.commentContentLabel.numberOfLines = 4
            } else {
                if self.model?.isMessageList == true {
                    self.titleLabel.text = "我的书摘："
                } else {
                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书摘："
                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
                    self.titleLabel.attributedText = titleAttStr
                }
                self.commentContentLabel.numberOfLines = 3
            }
        }
    }
    
    var model: ReviewExcerptListModel? {
        didSet {
            if let model = model {
                var goodsInfo = ReviewRelationBookModel()
                commentContentLabel.font = .xLight(12)
                if model.reviewType == .excerpt {//书摘
                    self.viewType = .contentBooksDigest
                    let attr = NSMutableAttributedString(string: "")
                    attr.append(leftImageString)
                    attr.append(NSAttributedString.init(string: " \(model.reviewAbstract.reviewTitle) "))
                    attr.append(rightImageString)
                    let p = NSMutableParagraphStyle.init()
                    p.lineSpacing = (20 - UIFont.xLight(12).lineHeight)
                    if model.commentDetailTop {
                        p.lineBreakMode = .byTruncatingTail
                    }
                    
                    attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
                    attr.addAttribute(.font, value: UIFont.xLight(12), range: NSMakeRange(0, attr.length))
                    attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
                    self.commentContentLabel.attributedText = attr
                    goodsInfo = model.reviewAbstract.reviewGoodsInfo
                } else {
                    self.viewType = .contentBooksComment
                    if model.reviewComment.reviewTitle.count > 0 {
                        let noteStr = model.reviewComment.reviewTitle + " " + model.reviewComment.reviewContext
                        let attributedStr = NSMutableAttributedString(string: noteStr)
                        let p = NSMutableParagraphStyle.init()
                        p.lineSpacing = (20 - commentContentLabel.font.lineHeight)
                        if model.commentDetailTop {
                            p.lineBreakMode = .byTruncatingTail
                        }
                        attributedStr.addAttribute(.font, value: UIFont.xMedium(12), range: NSMakeRange(0, model.reviewComment.reviewTitle.count))
                        
                        attributedStr.addAttribute(.font, value: UIFont.xLight(12), range: NSRange(location: model.reviewComment.reviewTitle.count, length: attributedStr.length-model.reviewComment.reviewTitle.count))
                        attributedStr.addAttribute(.kern, value: 0.3, range: NSRange(location: 0, length: attributedStr.length))
                        attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
                        commentContentLabel.attributedText = attributedStr
                    } else {
                        commentContentLabel.text = model.reviewComment.reviewContext
                        commentContentLabel.si.lineHeight(20, kern: 0.3, isUgcContent: !model.commentDetailTop)
                    }
                    
//                    self.commentTitleLabel.text = model.reviewComment.reviewTitle
//                    self.commentContentLabel.text = model.reviewComment.reviewContext
                    goodsInfo = model.reviewComment.reviewGoodsInfo
                }
                if goodsInfo.spuPublishStatus == 0 {
                    self.bookIcon.coverImageView.image =  R.image.store_goods_pld()
                    self.invalidLabel.isHidden = false
                    self.bookTitleLabel.isHidden = true
                    self.authorLabel.isHidden = true
                    self.pressLabel.isHidden = true
                    self.lineLabel.isHidden = true
                } else {
                    self.bookIcon.exp_loadImagePath(path: goodsInfo.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                    self.bookTitleLabel.text = goodsInfo.appShowName
                    self.authorLabel.text = goodsInfo.authorName
                    self.pressLabel.text = goodsInfo.pressName
                    self.invalidLabel.isHidden = true
                    self.bookTitleLabel.isHidden = false
                    self.authorLabel.isHidden = false
                    self.pressLabel.isHidden = false
                    self.lineLabel.isHidden = false
                }
               
                self.layoutIfNeeded()
                self.commentContentLabel.viewWithTag(1000)?.removeFromSuperview()
                if !model.commentDetailTop {
                    if (self.isPersonPage == true && model.reviewType == .excerpt) {
                        return
                    }
                    self.commentContentLabel.showTruncatedText(font: .xLight(12), contentWidth: QWidthScreen-104)
                }
            }
        }
    }
    let titleLabel = UILabel().then {
        $0.textAlignment = .left
        $0.text = "我的书评："
        $0.font = .xRegular(12)
        $0.textColor = .x7A7A7A
    }
    
    let commentTitleLabel = UILabel().then {
        $0.textAlignment = .left
        $0.isHidden = true
        $0.font = .xMedium(12)
        $0.text = "无人问津的角落"
        $0.numberOfLines = 0
        $0.textColor = .x7A7A7A
    }
    
    lazy var leftQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "ugc_left_qute")
        attachment.bounds = CGRect(x: 0, y: 3.5, width: 8, height: 6)
    }
    lazy var leftImageString = NSAttributedString(attachment: leftQute)
    lazy var rightQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "ugc_right_qute")
        attachment.bounds = CGRect(x: 0, y: 3.5, width: 8, height: 6)
    }
    lazy var rightImageString = NSAttributedString(attachment: rightQute)

    let commentContentLabel = UILabel().then {
        $0.textAlignment = .left
        $0.font = .xLight(12)
        $0.text = "风景都是一样的，风景都是一样的，因为风景中最要紧的是距离和空气，风景都是一样的，因为风景中最要紧的是距离和空气。"
        $0.si.lineHeight(20)
        $0.numberOfLines = 4
        $0.textColor = .x7A7A7A
    }
    
    let lineView : UILabel = {
        let label = UILabel()
        label.backgroundColor = .xE5E5E5
        return label
    }()
    
    let bookIcon: ImageShadowBaseView = {
        let imgView = ImageShadowBaseView()
        imgView.style = ImageShadowBaseViewStyle.UGCBook.shadowLayerType
//        imgView.coverImageView.addBorder()
        return imgView
    }()
    
    private let bookTitleLabel : UILabel = {
        let label = UILabel()
        label.font = .sBold(12)
        label.text = "盗墓笔记"
        label.textColor = .x7A7A7A
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let authorLabel : UILabel = {
        let label = UILabel()
        label.font = .sRegular(11)
        label.text = "[中]南派三叔"
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        label.setContentHuggingPriority(.required, for: .horizontal)
        return label
    }()
    
    private let lineLabel : UILabel = {
        let label = UILabel()
        label.backgroundColor = .x7A7A7A
        return label
    }()
    
    private let pressLabel : UILabel = {
        let label = UILabel()
        label.font = .sRegular(11)
        label.text = "人民教育出版社"
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let invalidLabel : UILabel = {
        let label = UILabel()
        label.font = .xRegular(11)
        label.text = "- 该商品已失效 -"
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        label.textAlignment = .center
        return label
    }()
}

class CommentBooksSingleDetailContentView: CommentBooksContentView {

    var updateUIBlock: ((CGFloat) ->Void)?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .white
        self.commentContentLabel.numberOfLines = 2
        self.layer.borderWidth = 0.5
        self.layer.borderColor = UIColor(hex: 0xcbcbcb)!.cgColor
        self.si.viewRadius(4)
        self.bookIcon.snp.remakeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(8)
            make.left.equalTo(12)
            make.width.equalTo(28)
            make.height.equalTo(42)
        }
        
//        self.commentContentLabel.snp.remakeConstraints { make in
//            make.left.equalTo(12)
//            make.right.equalTo(-12)
//            make.top.equalTo(commentTitleLabel.snp.bottom).offset(3)
//        }
    }
    
//    override var viewType: CommentBooksContentViewViewTye {
//        didSet {
//            if viewType == .contentBooksComment {
//                if self.model?.isMessageList == true {
//                    self.titleLabel.text = "我的书评："
//                } else {
//                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书评："
//                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
//                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
//                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
//                    self.titleLabel.attributedText = titleAttStr
//                }
//                self.commentTitleLabel.isHidden = false
//                self.commentContentLabel.snp.remakeConstraints { make in
//                    make.left.equalTo(12)
//                    make.right.equalTo(-12)
//                    make.top.equalTo(commentTitleLabel.snp.bottom).offset(2)
//                }
//            } else {
//                if self.model?.isMessageList == true {
//                    self.titleLabel.text = "我的书摘："
//                } else {
//                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书摘："
//                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
//                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
//                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
//                    self.titleLabel.attributedText = titleAttStr
//                }
//                self.commentTitleLabel.isHidden = true
//                self.commentContentLabel.snp.remakeConstraints { make in
//                    make.left.equalTo(12)
//                    make.right.equalTo(-12)
//                    make.top.equalTo(titleLabel.snp.bottom).offset(4)
//                }
//            }
//        }
//    }
    
    override var model: ReviewExcerptListModel? {
        didSet {
            if self.isDelete {
                self.subviews.forEach { view in
                    view.isHidden = true
                }
                self.addSubview(self.deleteView)
                self.deleteView.isHidden = false
                self.deleteView.snp.makeConstraints { make in
                    make.edges.equalToSuperview()
                }
                self.updateUIBlock?(90)
            } else {
//                self.commentTitleLabel.si.lineHeight(19, kern: 0.3, isUgcContent: true)
//                self.commentContentLabel.si.lineHeight(19, kern: 0.3, isUgcContent: true)
                self.updateUIBlock?(self.bookIcon.frame.height+self.bookIcon.frame.origin.y+5)
            }
        }
    }
    var isDelete: Bool = false
    lazy var deleteView : DeletedView = {
        let view = DeletedView()
        view.isHidden = true
        view.backgroundColor = UIColor(hex: 0xf4f4f4)
        view.si.viewRadius(4)
        view.layer.borderColor = UIColor.xC1C1C1.cgColor
        view.layer.borderWidth = 0.5
        view.deleteDesLabel.text = "该书评已被删除"
        return view
    }()
    
}

class ReadMonthContentView: UIView {
    var viewHeight: CGFloat = 139.0
    lazy var titleLabel = UILabel().then {
        $0.textAlignment = .left
        $0.text = "我的书评："
        $0.font = .xRegular(12)
        $0.textColor = .x7A7A7A
    }
    
    lazy var commentContentLabel = UILabel().then {
        $0.font = .xLight(12)
        $0.text = "风景都是一样的，风景都是一样的，因为风景中最要紧的是距离和空气，风景都是一样的，因为风景中最要紧的是距离和空气。"
        $0.numberOfLines = 2
        $0.textColor = .x7A7A7A
    }
    
    /// 阅读动态 图片
    lazy var readDynamicImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(2)
    }
    
    var viewType: CommentBooksContentViewViewTye = .contentBooksComment {
        didSet {
            if viewType == .contentReadList {
                ///阅读月 书单
                if self.model?.isMessageList == true {
                    self.titleLabel.text = "我的阅读动态："
                } else {
                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的阅读动态："
                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
                    self.titleLabel.attributedText = titleAttStr
                }
            } else {
                ///阅读月 阅读动态
                if self.model?.isMessageList == true {
                    self.titleLabel.text = "我的阅读瞬间："
                } else {
                    self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的阅读瞬间："
                    let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
                    let nameText = NSString.init(string: self.model?.reviewUser.nickName ?? "")
                    titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.length))
                    self.titleLabel.attributedText = titleAttStr
                }
                
            }
        }
    }
    
    var model: ReviewExcerptListModel? {
        didSet {
            if let model = model {
                
                if self.isDelete {
                    self.subviews.forEach { view in
                        view.isHidden = true
                    }
                    self.addSubview(self.deleteView)
                    self.deleteView.isHidden = false
                    self.deleteView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    self.updateUIBlock?(90)
                } else {
                    if model.reviewType == .readList {//阅读月 书单
                        viewType = .contentReadList
                        commentContentLabel.text = model.readBookInfo.remarks
                        readDynamicImgView.si.loadImagePath(path: model.readBookInfo.bookListImage)
                    } else if model.reviewType == .readDynamic {//阅读月 动态
                        viewType = .contentReadDynamic
                        commentContentLabel.text = model.readTrendsInfo.remarks
                        readDynamicImgView.si.loadImagePath(path: model.readTrendsInfo.trendsImage)
                    }
                    self.setNeedsLayout()
                    self.layoutIfNeeded()
                    viewHeight = readDynamicImgView.frame.maxY+12
                    updateUIBlock?(readDynamicImgView.frame.maxY+12)
                }
                
                
            }
        }
    }
    
    var updateUIBlock: ((CGFloat) ->Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.layer.borderWidth = 0.5
        self.layer.borderColor = UIColor(hex: 0xcbcbcb)!.cgColor
        self.si.viewRadius(4)
       
        self.backgroundColor = .white
        self.addSubviews([self.titleLabel, self.commentContentLabel, self.readDynamicImgView])
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(12)
            make.right.equalTo(-12)
        }
        
        commentContentLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
        }
        
        readDynamicImgView.snp.remakeConstraints { make in
            make.size.equalTo(CGSize(width: 48, height: 48))
            make.left.equalTo(commentContentLabel)
            make.top.equalTo(commentContentLabel.snp.bottom).offset(8)
        }
        
    }
    
    
    var isDelete: Bool = false
    lazy var deleteView : DeletedView = {
        let view = DeletedView()
        view.isHidden = true
        view.backgroundColor = UIColor(hex: 0xf4f4f4)
        view.si.viewRadius(4)
        view.layer.borderColor = UIColor.xC1C1C1.cgColor
        view.layer.borderWidth = 0.5
        return view
    }()
    
}

class DeletedView: UIView {
    
    lazy var deleteDesLabel = UILabel().then {
        $0.textAlignment = .center
        $0.font = .xRegular(14)
        $0.text = "该书评已被删除"
        $0.textColor = UIColor.black.withAlphaComponent(0.3)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        let leftView = UIView()
        addSubview(leftView)
        leftView.snp.makeConstraints { make in
            make.left.bottom.top.equalToSuperview()
            make.width.equalTo(60)
        }
        
        let rightView = UIView()
        addSubview(rightView)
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
        addSubview(lineView)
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
        
    }
    
}
