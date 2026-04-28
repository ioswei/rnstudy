//
//  CancellationChecklistHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class CancellationChecklistHeaderView: UIView {

    static let frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 182 + QHeightStatus)
    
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
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        label.text = R.string.localizable.accountCancellationDescription()
    }
    let imageView = UIImageView(image: R.image.cancellationIllustration())
    
    override init(frame: CGRect) {
        super.init(frame: Self.frame)
        self.clipsToBounds = false
        self.addSubviews([self.background, self.imageView, self.descriptionLabel, self.titleLabel])
        self.background.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(103)
        }
        self.imageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 124, height: 120))
            make.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(-16)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(-18)
            make.leading.equalToSuperview().offset(32)
            make.right.equalTo(self.imageView.snp.left).offset(-30)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.descriptionLabel)
            make.bottom.equalTo(self.descriptionLabel.snp.top).offset(-8)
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

class CancellationChecklistCornerView: UITableViewHeaderFooterView {
    
    enum Position {
        case top, bottom
    }
    
    var position = Position.top
    private var cornerView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.addSubview(self.cornerView)
        self.cornerView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16).priority(.high)
            make.top.bottom.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.cornerView.si.roundCorners(
            self.position == .top ? [.topLeft, .topRight] : [.bottomLeft, .bottomRight],
            radius: 4
        )
    }
}
