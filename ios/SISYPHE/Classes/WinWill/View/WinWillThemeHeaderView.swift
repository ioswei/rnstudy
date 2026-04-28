//
//  WinWillThemeHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class WinWillThemeHeaderView: UIView {
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold(28)
        label.textColor = .white
        label.text = "虚构的真实"
    }
    let describeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .xWhite(0.7)
        label.numberOfLines = 2
        label.textAlignment = .center
    }
    lazy var strechView = UIView().then { view in
        view.clipsToBounds = true
        UIColor.getWinwillPatternImage("theme-header-background") { [weak view] color in
            view?.backgroundColor = color
        }
        view.addSubview(self.background)
        self.background.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalToSuperview().offset(20)
        }
    }
    let background = UIImageView()
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.addSubview(self.strechView)
        self.strechView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.addSubviews([self.titleLabel, self.describeLabel])
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(QHeightStatus + QHeightNavigation - 3)
        }
        self.describeLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(58).priority(.high)
            make.trailing.equalToSuperview().offset(-58).priority(.high)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(10)
        }
    }
    
    func update(_ translate: CGFloat) {
        if translate >= 0 {
            self.strechView.snp.updateConstraints { maker in
                maker.top.equalToSuperview()
            }
        } else {
            self.strechView.snp.updateConstraints { maker in
                maker.top.equalToSuperview().offset(translate)
            }
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
