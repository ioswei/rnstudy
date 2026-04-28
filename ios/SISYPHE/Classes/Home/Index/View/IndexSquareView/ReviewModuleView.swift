//
//  ReviewModuleView.swift
//  SISYPHE
//
//  Created by Link on 2023/1/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class ReviewModuleView: UIView {
    
    var commentInfoLabelWidth: CGFloat = QWidthScreen - 64

    var maxNumberOfLines: Int = 6 {
        didSet {
            commentInfoLabel.numberOfLines = maxNumberOfLines
        }
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        addSubview(commentTitleLabel)
        addSubview(commentInfoLabel)
        addSubview(bookContentView)
        
        commentTitleLabel.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        commentInfoLabel.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        bookContentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(commentInfoLabel.snp.bottom).offset(10)
            make.height.equalTo(BookDigestCommonView.viewH)
            make.bottom.equalToSuperview()
        }
    }
    
    func configData(model: ReviewExcerptListModel, ugcSquareType: UGCSquareType) {
//        commentTitleLabel.text = model.reviewComment.reviewTitle
        
        
        if model.reviewComment.reviewTitle.count > 0 {
            commentInfoLabel.snp.remakeConstraints { make in
                make.top.equalTo(commentTitleLabel.snp.bottom).offset(4)
                make.left.right.equalToSuperview()
            }
            commentTitleLabel.text = model.reviewComment.reviewTitle

        } else {
            
            commentTitleLabel.text = ""
            
            commentInfoLabel.snp.remakeConstraints { make in
                make.top.equalToSuperview()
                make.left.right.equalToSuperview()
            }
        }
        
        
        commentInfoLabel.text = model.reviewComment.reviewContext
        commentInfoLabel.si.lineHeight(UIFont.font_body_02_400().slineHeight, .justified, kern: 0.3, isUgcContent: true)
        
        
//        if model.reviewComment.reviewTitle.count > 0 {
//            let noteStr = model.reviewComment.reviewTitle + " " + model.reviewComment.reviewContext
//            let attributedStr = NSMutableAttributedString(string: noteStr)
//            attributedStr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attributedStr.length))
//            attributedStr.addAttribute(.kern, value: 0.3, range: NSRange(location: 0, length: attributedStr.length))
//            
//            let p = NSMutableParagraphStyle.init()
//            p.lineSpacing = (20 - commentInfoLabel.font.lineHeight)
//            p.alignment = .left
//            attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
//            attributedStr.addAttribute(.foregroundColor, value: UIColor.black, range: NSMakeRange(0, model.reviewComment.reviewTitle.count))
//            
//            commentInfoLabel.attributedText = attributedStr
//        } else {
//            commentInfoLabel.text = model.reviewComment.reviewContext
//            commentInfoLabel.si.lineHeight(20,.justified,kern: 0.3, isUgcContent: true)
//        }
        
        // 书籍区域赋值
        if ugcSquareType == .square {
            bookContentView.backgroundColor = model.reviewComment.bookBackColor
        }else{
            bookContentView.backgroundColor = .adapterColor(ColorType.gray.getUGCBookColorString())
        }
        
        bookContentView.model = model.reviewComment.reviewGoodsInfo
        // ...全部 按钮
        self.layoutIfNeeded()
        self.superview?.layoutIfNeeded()
        
        commentInfoLabel.showTruncatedText(font:UIFont.font_body_02_500(), textColor: UIColor.color_text_icon_black_1, contentWidth: self.commentInfoLabelWidth)
        
//        self.commentInfoLabel.showTruncatedText(contentWidth: self.commentInfoLabelWidth)
    }
    
    private let commentTitleLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_body_02_500()
        label.text = ""
        label.numberOfLines = 1
        label.textColor = .black
        return label
    }()
    
    private let commentInfoLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_body_02_400()
        label.text = "抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过抑郁的最大限制。抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过了解抑郁症的真相，才能航过。了"
        label.textColor = UIColor.color_text_icon_black_3
        label.numberOfLines = 4
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    let bookContentView: BookDigestCommonView = {
        let view = BookDigestCommonView()
        view.cornerRadius = 2
        return view
    }()
}
