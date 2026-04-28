//
//  UGCCommendShareBookView.swift
//  SISYPHE
//
//  Created by alw on 2022/12/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then
import SwifterSwift


class UGCCommendShareBookView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        bookIconContent.addShadow(ofColor: UIColor.adapterColor("#7A7A7A", 0.6),
                               radius: 2,
                               offset: CGSize.init(width: 1, height: 1),
                               opacity: 1)
        
    }

    func viewLayout() {
        self.backgroundColor = UIColor.adapterColor("#FAFAFA", 0.8)
        self.addSubviews([self.titleLabel, self.commentContentLabel,
                          self.bookTitleLabel, self.bookIconContent, self.authorLabel,
                          self.lineLabel, self.pressLabel, self.lineView])
        self.titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(12)
            make.right.equalTo(-12)
        }

//        self.commentTitleLabel.snp.makeConstraints { make in
//            make.left.equalTo(12)
//            make.right.equalTo(-12)
//            make.top.equalTo(titleLabel.snp.bottom).offset(4)
//        }

        self.commentContentLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
        }

        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.height.equalTo(0.5)
            make.top.equalTo(commentContentLabel.snp.bottom).offset(8)
        }

        self.bookIconContent.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(4)
            make.left.equalTo(12)
            make.width.equalTo(33)
            make.height.equalTo(50)
        }

        self.bookTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(bookIconContent.snp.top).offset(7)
            make.left.equalTo(bookIconContent.snp.right).offset(8)
            make.right.equalToSuperview().offset(-12)
        }

        self.authorLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIconContent.snp.right).offset(8)
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(1)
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

        self.si.boderColor(UIColor.adapterColor("#CBCBCB"), boderWidth: 0.5)
        self.si.viewRadius(4.0)
    }

   private var viewType: CommentBooksContentViewViewTye = .contentBooksComment {
        didSet {
            if viewType == .contentBooksComment {
                self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书评："
//                self.commentTitleLabel.isHidden = false
//                self.commentContentLabel.snp.remakeConstraints { make in
//                    make.left.equalTo(12)
//                    make.right.equalTo(-12)
//                    make.top.equalTo(commentTitleLabel.snp.bottom).offset(2)
//                }
            } else {
                self.titleLabel.text = "\(self.model?.reviewUser.nickName ?? "") 的书摘："
//                self.commentTitleLabel.isHidden = true
//                self.commentContentLabel.snp.remakeConstraints { make in
//                    make.left.equalTo(12)
//                    make.right.equalTo(-12)
//                    make.top.equalTo(titleLabel.snp.bottom).offset(2)
//                }
            }
            let titleAttStr = NSMutableAttributedString(string: self.titleLabel.text!)
            let nameText = self.model?.reviewUser.nickName ?? ""
            titleAttStr.addAttributes([.font: UIFont.xMedium(12)], range: NSRange.init(location: 0, length: nameText.count))
            self.titleLabel.attributedText = titleAttStr
        }
    }

    var viewHeight: CGFloat = 139.0

    var model: ReviewExcerptListModel? {
        didSet {
            if let model = model {

                // 测试数据
//                model.reviewUser.nickName = "王石"
//                model.reviewType = .excerpt
//                model.reviewAbstract.reviewTitle = "书摘内容书摘内容书摘内容书摘内容书摘内容书摘内容书摘内容书摘内容书摘内容"
//                model.reviewComment.reviewTitle = "书评标题"
//                model.reviewComment.reviewContext = "书评内容书评内容书评内容书评内容书评内容书评内容书评内容书评内容书评内容"
//                let info = model.reviewAbstract.reviewGoodsInfo
//                info.authorName = "作者"
//                info.pressName = "出版社"
//                info.appImgUrl = "https://imagetestspzt.sisyphe.top/2022/09/14/29d4a025-896d-4d99-8cb4-be301cdb8d81.png"

                let goodsInfo = model.currentDataInfo.reviewGoodsInfo
                if model.reviewType == .excerpt {
                    self.viewType = .contentBooksDigest
                    self.commentContentLabel.text = model.currentDataInfo.reviewTitle
                } else {
                    self.viewType = .contentBooksComment
                    
                    if !model.currentDataInfo.reviewTitle.isEmpty {
                        let noteStr = model.currentDataInfo.reviewTitle + " " + model.currentDataInfo.reviewContext
                        let attributedStr = NSMutableAttributedString(string: noteStr)
                        attributedStr.addAttribute(.font, value: UIFont.xLight(12), range: NSRange(location: 0, length: attributedStr.length))
                        
                        let p = NSMutableParagraphStyle.init()
                        p.lineSpacing = (18 - UIFont.xLight(12).lineHeight)
                        attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
                        attributedStr.addAttribute(.foregroundColor, value: UIColor.x333333, range: NSMakeRange(0, model.currentDataInfo.reviewTitle.count))
                        attributedStr.addAttribute(.font, value: UIFont.xMedium(12), range: NSMakeRange(0, model.currentDataInfo.reviewTitle.count))
                        
                        commentContentLabel.attributedText = attributedStr
                    } else {
//                        self.commentTitleLabel.text = model.currentDataInfo.reviewTitle
                        self.commentContentLabel.text = model.currentDataInfo.reviewContext
                        self.commentContentLabel.si.lineHeight(18)
                    }
                }
                
                self.bookIcon.si.loadBookImagePath(path: goodsInfo.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                self.bookTitleLabel.text = goodsInfo.appShowName
                self.authorLabel.text = goodsInfo.authorName
                self.pressLabel.text = goodsInfo.pressName

                self.setNeedsLayout()
                self.layoutIfNeeded()
                self.viewHeight = self.bookIconContent.frame.maxY + 6

            }
        }
    }
    private let titleLabel = UILabel().then {
        $0.textAlignment = .left
        $0.text = "我的书评："
        $0.font = .xRegular(12)
        $0.textColor = .x7A7A7A
    }

//    private let commentTitleLabel = UILabel().then {
//        $0.textAlignment = .left
//        $0.font = .xMedium(12)
//        $0.text = "无人问津的角落"
//        $0.numberOfLines = 0
//        $0.textColor = .x7A7A7A
//    }

    private let commentContentLabel = UILabel().then {
        $0.textAlignment = .left
        $0.font = .xLight(12)
        $0.text = "风景都是一样的，风景都是一样的，因为风景中最要紧的是距离和空气，风景都是一样的，因为风景中最要紧的是距离和空气。"
        $0.si.lineHeight(15)
        $0.numberOfLines = 2
        $0.textColor = .x7A7A7A
    }

    private let lineView : UILabel = {
        let label = UILabel()
        label.backgroundColor = .xE5E5E5
        return label
    }()

    lazy var bookIcon: ImageCommodityView = {
        let imgView = ImageCommodityView()
        imgView.cornerRadius = 2.0
        return imgView
    }()
    
    lazy var bookIconContent: UIView = {
        let view = UIView()
        view.addSubview(self.bookIcon)
        self.bookIcon.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        return view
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

}
