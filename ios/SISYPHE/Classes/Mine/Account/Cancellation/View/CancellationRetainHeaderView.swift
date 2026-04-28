//
//  CancellationRetainHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class CancellationRetainHeaderView: UIView {

    static let frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 167 + QHeightStatus)
    
    override var frame: CGRect {
        get {
            return Self.frame
        }
        set {
            super.frame = Self.frame
        }
    }
    
    let background = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xECF4F0)
        let gradientView = UIView()
        let layer = CAGradientLayer()
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 185)
        layer.colors = [UIColor(white: 1, alpha: 0).cgColor, UIColor.xF7F7F7.cgColor]
        layer.startPoint = CGPoint(x: 0.5, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 1)
        gradientView.layer.addSublayer(layer)
        view.addSubview(gradientView)
        gradientView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.height.equalTo(185)
        }
    }
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(24)
        label.textColor = .black
        label.text = "注销账号"
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(16)
        label.textColor = .black
        label.numberOfLines = 2
        label.text = R.string.localizable.accountCancellationRetain()
    }
    let imageView = UIImageView(image: R.image.cancellationWarning())
    
    override init(frame: CGRect) {
        super.init(frame: Self.frame)
        self.clipsToBounds = false
        self.addSubviews([self.background, self.imageView, self.descriptionLabel, self.titleLabel])
        self.background.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(118)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(32)
            make.top.equalToSuperview().offset(QHeightStatus + QHeightNavigation + 10)
        }
        self.imageView.snp.makeConstraints { make in
            make.width.height.equalTo(22)
            make.leading.equalToSuperview().offset(32)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(16)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(self.imageView.snp.right).offset(4)
            make.top.equalTo(self.imageView)
            make.trailing.equalToSuperview().offset(-32)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func update(_ contentOffset: CGPoint) {
        let offsetX = min(contentOffset.y, 0)
        self.background.snp.updateConstraints { make in
            make.top.equalToSuperview().offset(offsetX)
        }
    }
}
