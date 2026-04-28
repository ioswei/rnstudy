//
//  WinWillQuestionCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class WinWillQuestionCell: UITableViewCell {
    
    private static let cardWidth = QWidthScreen - 32
    private static let cardHeight = cardWidth * (156.0 / 343.0)
    static let height = cardHeight + 90
    
    let titleView = WinWillDetailCellTitleView().then { view in
        let attributedText = NSAttributedString(string: "「天地千问 阅世界 见真实」", attributes: [.kern: 3])
        view.titleLabel.attributedText = attributedText
    }
    
    lazy var cardView = UIImageView().then { view in
        view.setWinWillImage("winwill-question-card")
        view.cornerRadius = 4
        let numberIcon = UIImageView().setWinWillImage("winwill-question-number")
        view.addSubview(numberIcon)
        numberIcon.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 20, height: 18))
            maker.leading.equalToSuperview().offset(13)
            maker.top.equalToSuperview().offset(16)
        }
        view.addSubview(self.numberLabel)
        self.numberLabel.snp.makeConstraints { maker in
            maker.left.equalTo(numberIcon.snp.right).offset(4)
            maker.bottom.equalTo(numberIcon).offset(2)
        }
        let line = UIView()
        line.backgroundColor = UIColor(hex: 0x1E120A)
        view.addSubview(line)
        line.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.height.equalTo(0.5)
            maker.width.equalTo(65)
            maker.top.equalTo(numberIcon.snp.bottom).offset(3)
        }
        let quote = UIImageView().setWinWillImage("winwill-question-quote")
        view.addSubview(quote)
        quote.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(14)
            maker.top.equalTo(line.snp.bottom).offset(8)
            maker.width.height.equalTo(16)
        }
        view.addSubview(self.commentLabel)
        self.commentLabel.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
        }
        let commentIcon = UIImageView().setWinWillImage("winwill-question-comment")
        view.addSubview(commentIcon)
        commentIcon.snp.makeConstraints { maker in
            maker.width.height.equalTo(16)
            maker.bottom.equalToSuperview().offset(-16)
            maker.right.equalTo(self.commentLabel.snp.left).offset(-4)
            maker.centerY.equalTo(self.commentLabel)
        }
        
        view.addSubview(self.contentLabel)
        self.contentLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(13)
            maker.trailing.equalToSuperview().offset(-13)
            maker.top.equalTo(line.snp.bottom).offset(16)
        }
    }
    
    lazy var numberLabel = UILabel().then { label in
        label.textColor = .black
    }
    
    lazy var commentLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor(hex: 0xFFE1C9)
        label.text = "999+"
    }
    
    lazy var contentLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor(hex: 0xFFE1C9)
        label.numberOfLines = 3
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
        }
        self.contentView.addSubview(self.cardView)
        self.cardView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalTo(self.titleView.snp.bottom).offset(20)
            maker.height.equalTo(self.cardView.snp.width).multipliedBy(156.0 / 343.0)
        }
        
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = UIColor(hex: 0x1E120A)
        label.text = "查看更多"
        let arrow = UIImageView()
        let image = EFIconFontSisypheTool.imageArrowRight(color: UIColor(hex: 0x1E120A)!, size: 15)
        arrow.image = image
        self.cardView.addSubviews([label, arrow])
        arrow.snp.makeConstraints { maker in
            maker.width.height.equalTo(15)
            maker.top.equalToSuperview().offset(20)
            maker.trailing.equalToSuperview().offset(-10.5)
        }
        label.snp.makeConstraints { maker in
            maker.right.equalTo(arrow.snp.left).offset(2)
            maker.centerY.equalTo(arrow).offset(1)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ model: WinWillQuestionModel) {
        guard !model.id.isEmpty else { return }
        let codeString = String(format: "%.3d", model.code.int ?? 0)
        var numberString = ""
        codeString.forEach { character in
            switch character {
            case "1":
                numberString += String(EFIconFontSisyphe.iconNumber1.rawValue)
            case "2":
                numberString += String(EFIconFontSisyphe.iconNumber2.rawValue)
            case "3":
                numberString += String(EFIconFontSisyphe.iconNumber3.rawValue)
            case "4":
                numberString += String(EFIconFontSisyphe.iconNumber4.rawValue)
            case "5":
                numberString += String(EFIconFontSisyphe.iconNumber5.rawValue)
            case "6":
                numberString += String(EFIconFontSisyphe.iconNumber6.rawValue)
            case "7":
                numberString += String(EFIconFontSisyphe.iconNumber7.rawValue)
            case "8":
                numberString += String(EFIconFontSisyphe.iconNumber8.rawValue)
            case "9":
                numberString += String(EFIconFontSisyphe.iconNumber9.rawValue)
            default:
                numberString += String(EFIconFontSisyphe.iconNumber0.rawValue)
            }
        }
        let font = UIFont(name: "sisyphe", size: 16) ?? .xRegular(16)
        let attributedNumber = NSAttributedString(string: numberString, attributes: [.font: font, .kern: 1])
        self.numberLabel.attributedText = attributedNumber
        
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 3
        paragraphStyle.lineBreakMode = .byTruncatingTail
        let contentAttributes: [NSAttributedString.Key: Any] = [.paragraphStyle: paragraphStyle]
        let attributedContent = NSAttributedString(string: model.content ?? "", attributes: contentAttributes)
        self.contentLabel.attributedText = attributedContent
    }
    
    func setCommentCount(_ count: Int) {
        self.commentLabel.text = count > 999 ? "999+" : "\(count)"
    }
}
