//
//  UGCDigestDetailModuleView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class UGCDigestDetailModuleView: UIView {

    private let digestLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = "中国现在的人心中，不平和愤怒的分子太多了。直到现在我才知道一切。"
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let fromLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#9E9E9E")
        return view
    }()
    
    private let fromLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.text = "摘自《空屋》第120页"
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.lineBreakMode = .byTruncatingMiddle
        return label
    }()
    
    private let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xE5E5E5
        return view
    }()
    
    private let notesLabel : UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = "书摘随记：很喜欢《鲁迅箴言》中的这三句话，改变了我许多。很喜欢这本书中。"
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
//    private let bookContentView: BookDigestCommonView = {
//        let view = BookDigestCommonView()
//        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen-80.0, height: BookDigestCommonView.viewH)
//        view.si.roundCorners([.bottomLeft,.bottomRight], radius: 4)
//        return view
//    }()
    
    lazy var leftQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "ugc_left_qute")
        attachment.bounds = CGRect(x: 0, y: 3, width: 11, height: 8)
    }
    lazy var leftImageString = NSAttributedString(attachment: leftQute)
    lazy var rightQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "ugc_right_qute")
        attachment.bounds = CGRect(x: 0, y: 3, width: 11, height: 8)
    }
    lazy var rightImageString = NSAttributedString(attachment: rightQute)

    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func configData(model: ReviewModel) {

        // 书摘
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (22 - digestLabel.font.lineHeight)
        p.alignment = .justified
        
        let attr = NSMutableAttributedString(string: "")
        attr.append(leftImageString)
        attr.append(NSAttributedString.init(string: " \(model.reviewTitle) "))
        attr.append(rightImageString)
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: digestLabel.font as Any, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
        digestLabel.attributedText = attr
        
        // 处理书摘字数
        var displayAppShowName = model.reviewGoodsInfo.appShowName
        if displayAppShowName.count > 12 {
            displayAppShowName = displayAppShowName.prefix(12) + "..."
        }
        if model.pageNum.count > 0 {
            fromLabel.text = "摘自《\(displayAppShowName)》第\(model.pageNum)页"
        } else {
            fromLabel.text = "摘自《\(displayAppShowName)》"
        }
        
        if model.reviewContext.count > 0 {
            let noteStr = "书摘随记：" + model.reviewContext
            let attributedStr = NSMutableAttributedString(string: noteStr)
            attributedStr.addAttribute(.font, value: UIFont.xMedium(14), range: NSRange(location: 0, length: 5))
            attributedStr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 5, length: attributedStr.length-5))
            attributedStr.addAttribute(.kern, value: 0.3, range: NSRange(location: 5, length: attributedStr.length-5))
            let p = NSMutableParagraphStyle.init()
            p.lineSpacing = (22 - notesLabel.font.lineHeight)
            p.alignment = .justified
            
            attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
            notesLabel.attributedText = attributedStr
            lineView.isHidden = false
            
            notesLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview()
            }
        } else {
            notesLabel.text = ""
            lineView.isHidden = true
            
            notesLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(18)
            }
        }
    }

    
    func layoutUI() {
        addSubview(digestLabel)
        addSubview(fromLabel)
        addSubview(fromLineView)
        addSubview(lineView)
        addSubview(notesLabel)
//        addSubview(bookContentView)
        
        digestLabel.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        
        fromLabel.snp.makeConstraints { make in
            make.top.equalTo(digestLabel.snp.bottom).offset(5)
            make.right.equalToSuperview().offset(-12)
            make.left.greaterThanOrEqualTo(digestLabel)
            make.height.equalTo(20)
        }
        
        fromLineView.snp.makeConstraints { make in
            make.centerY.equalTo(fromLabel)
            make.right.equalTo(fromLabel.snp.left).offset(-4)
            make.width.equalTo(20)
            make.height.equalTo(0.5)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(digestLabel)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(0.5)
            make.top.equalTo(fromLabel.snp.bottom).offset(9)
        }
        
        notesLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom).offset(8)
            make.bottom.equalToSuperview()
        }
    }
}
