//
//  WinWillAboutCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SwifterSwift
import SnapKit


class WinWillAboutCell: UITableViewCell {
    
    private static let cardWidth = QWidthScreen - 30
    private static let cardHeight = cardWidth * (149.0 / 345.0)
    static let height = cardHeight + 90
    
    let titleView = WinWillDetailCellTitleView().then { view in
        let attributedText = NSAttributedString(string: "「关于问闻书店」", attributes: [.kern: 5])
        view.titleLabel.attributedText = attributedText
    }
    let cardView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.setWinWillImage("winwill-about")
        imageView.cornerRadius = 4
    }
    let moreLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor(hex: 0x1E120A)
        label.text = "查看更多"
    }
    let arrow = UIImageView().then { imageView in
        let image = EFIconFontSisypheTool.imageArrowRight(color: UIColor(hex: 0x1E120A)!, size: 15)
        imageView.image = image
    }
    private let titles = ["问闻初心", "书店命名", "空间主题", "主题设计", "设计者说"]
    
    var anchorClosure: ((Int) -> Void)?
    
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleView, self.cardView])
        self.titleView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.centerX.equalToSuperview()
        }
        self.cardView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.titleView.snp.bottom).offset(20)
            make.size.equalTo(CGSize(width: Self.cardWidth, height: Self.cardHeight))
        }
        self.cardView.addSubviews([self.moreLabel, self.arrow])
        self.moreLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-16.fit)
        }
        self.arrow.snp.makeConstraints { make in
            make.centerY.equalTo(self.moreLabel)
            make.left.equalTo(self.moreLabel.snp.right)
        }
        
        for index in 0 ..< 5 {
            let button = UIButton()
            button.si.backgroundColor(UIColor(hex: 0xB7B7B7), for: .normal)
            button.setWillWillImage("winwill-about-\(index)", for: .normal)
            button.tag = 1000 + index
            button.borderColor = .xBlack(0.4)
            button.cornerRadius = 2.fit
            button.borderWidth = 0.5
            button.addTarget(self, action: #selector(buttonClicked(sender:)), for: .touchUpInside)
            let label = UILabel()
            label.font = .xRegular(12.fit)
            label.textColor = UIColor(hex: 0x1E120A)
            label.text = self.titles[index]
            self.cardView.addSubviews([button, label])
            button.snp.makeConstraints { make in
                make.width.height.equalTo(56.fit)
                if index == 0 {
                    make.top.equalToSuperview().offset(25.fit)
                    make.leading.equalToSuperview().offset(17.fit)
                } else {
                    let preButton = self.viewWithTag(1000 + index - 1)!
                    make.left.equalTo(preButton.snp.right).offset(8.fit)
                    make.centerY.equalTo(preButton)
                }
            }
            label.snp.makeConstraints { make in
                make.centerX.equalTo(button)
                make.top.equalTo(button.snp.bottom).offset(5.fit)
            }
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func buttonClicked(sender: UIButton) {
        self.anchorClosure?(sender.tag - 1000)
    }
}
