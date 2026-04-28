//
//  MallNavBarView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.kMargin
import UIKit

class MallNavBarView: UIView {
    var searchString = ""
    var messageAction: ((UIView) -> Void)?
    
    private var shrinked = false
    
    static let height = NavBarHeight
    static let minHeight = QHeightStatus
    
    var configColor: UIColor = UIColor.black
    
    private let messageWhite = R.image.home_message_icon()?.si.imageWithTintColor(color: UIColor.white)
    private let messageBlack = R.image.home_message_icon()?.si.imageWithTintColor(color: UIColor.black)
    
    var topWordIconStyle = 1 {
        didSet {
            if topWordIconStyle == 0 {
                // 需要设置为黑色
                messageButton.setImage(messageBlack, for: .normal)
            } else {
                // 白色
                messageButton.setImage(messageWhite, for: .normal)
            }
        }
    }
    
    lazy var searchView = QSearchView(frame: .zero).then { view in
        view.edges = UIEdgeInsets.zero
        view.searchBgColor = .xWhite(0.9)
        view.bgColor = .clear
        view.isShowCartButton = false
    }
    
    lazy var messageButton = NoHighlightButton().then { button in
        button.addTarget(self, action: #selector(moreButtonClicked), for: .touchUpInside)
        button.setImage(messageWhite, for: .normal)
    }
    
    lazy var countLabel = UILabel().then { label in
        label.backgroundColor = .xE91331
        label.cornerRadius = 8
        label.font = .xRegular(11)
        label.textColor = .white
        label.textAlignment = .center
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        backgroundColor = UIColor.clear
        
        addSubview(searchView)
        searchView.snp.makeConstraints { make in
            make.bottom.equalTo(-8)
            make.left.equalTo(kMargin)
        }
        
        addSubview(messageButton)
        messageButton.snp.makeConstraints { make in
            make.left.equalTo(searchView.snp.right).offset(16)
            make.right.equalToSuperview().offset(-kMargin)
            make.centerY.equalTo(searchView)
            make.size.equalTo(CGSize(width: 24, height: 24))
        }
        
        addSubview(countLabel)
        countLabel.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.top.equalTo(self.searchView)
            maker.left.equalTo(self.messageButton.snp.right).offset(-10).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
    }
    
    @objc private func moreButtonClicked() {
        messageAction?(messageButton)
    }
    
    
    func setCount(_ count: Int) {
        if count > 0 {
            countLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(11))
            countLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(14, labelWidth + 8))
            }
        } else {
            countLabel.isHidden = true
        }
    }
}
