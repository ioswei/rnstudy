//
//  CulturalActivityNavView.swift
//  SISYPHE
//
//  Created by awl on 2023/6/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class CulturalActivityNavView: UIView {
    static let height: CGFloat = QHeightStatus + 44
    
    var backBlock: Function?
    var rightActionBlock: Function?
    
    /// 是否已经收藏
    var isCollection: Bool? {
        didSet {
            collectionView.isSelected = isCollection!
        }
    }
    
    lazy var leftButton = UIButton().then { button in
        button.setImage(.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_white_1).withRenderingMode(.alwaysTemplate), for: .normal)
        button.imageView?.tintColor = .white
        button.layer.cornerRadius = 16
        button.layer.masksToBounds = true
        //        button.contentEdgeInsets = .init(top: 0, left: 7, bottom: 0, right: 0)
        button.backgroundColor = .black.withAlphaComponent(0.6)
    }
    
    lazy var titleLabel = UILabel().then { titleLabel in
        titleLabel.font = .xRegular(16)
        titleLabel.lineBreakMode = .byTruncatingTail
        titleLabel.textAlignment = .center
        titleLabel.textColor = .black
        titleLabel.isUserInteractionEnabled = false
        titleLabel.text = ""
    }
    
    /// 收藏View
    lazy var collectionView = UIButton().then { button in
        button.setImage(.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_white_1).withRenderingMode(.alwaysTemplate), for: .normal)
        button.setImage(.kitIcon(.save_filled).withTintColor(.color_line_brand_tertiary, renderingMode: .alwaysOriginal), for: .selected)
        button.imageView?.tintColor = .white
        button.layer.cornerRadius = 16
        button.layer.masksToBounds = true
        button.backgroundColor = .black.withAlphaComponent(0.6)
    }
    
    lazy var shareButton = UIButton().then { button in
        button.setImage(EFIconFontSisypheTool.imageShareWhiteIcon(), for: .normal)
        button.layer.cornerRadius = 16
        button.layer.masksToBounds = true
        button.backgroundColor = .black.withAlphaComponent(0.6)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.0)
        self.titleLabel.textColor = UIColor.adapterColor("#000000", 0.0)
        self.addSubview(self.titleLabel)
        self.addSubview(self.leftButton)
        self.addSubview(self.collectionView)
        self.addSubview(self.shareButton)
        
        leftButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(QHeightStatus + 6)
            make.width.height.equalTo(32)
        }
        let titleLabelWidth = QWidthScreen - 16 * 2 - 54 * 2
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(leftButton)
            make.width.equalTo(titleLabelWidth)
        }
        
        collectionView.snp.remakeConstraints { make in
            make.right.equalTo(shareButton.snp.left).offset(-SpacingMacro.spacing_xs)
            make.centerY.equalTo(shareButton)
            make.width.equalTo(32)
            make.height.equalTo(32)
        }
        
        shareButton.snp.remakeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalTo(leftButton)
            make.width.equalTo(32)
            make.height.equalTo(32)
        }
        
        layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.1).cgColor
        layer.shadowOpacity = 0
        layer.shadowRadius = 8
        layer.shadowOffset = CGSize(width: 2, height: 2)
        
        collectionView.isHidden = true
        shareButton.isHidden = true
    }
    
    func bind() {
        self.leftButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.backBlock?()
        }).disposed(by: self.rx.disposeBag)
        self.shareButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.rightActionBlock?()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 根据scrollview offset切换button颜色
    func changeColor(_ threshold: CGFloat) {
        backgroundColor = UIColor.adapterColor("#FFFFFF", threshold)
        titleLabel.textColor = UIColor.adapterColor("#000000", threshold)
        
        if threshold > 0.5 {
            leftButton.imageView?.tintColor = .black
            shareButton.setImage(EFIconFontSisypheTool.imageShareBlackIcon(), for: .normal)
            collectionView.imageView?.tintColor = .black
            leftButton.backgroundColor = .clear
            shareButton.backgroundColor = .clear
            collectionView.backgroundColor = .clear
            layer.shadowOpacity = 0
        } else {
            leftButton.imageView?.tintColor = .white
            shareButton.setImage(EFIconFontSisypheTool.imageShareWhiteIcon(), for: .normal)
            collectionView.imageView?.tintColor = .white
            leftButton.backgroundColor = .black.withAlphaComponent(0.6)
            shareButton.backgroundColor = .black.withAlphaComponent(0.6)
            collectionView.backgroundColor = .black.withAlphaComponent(0.6)
            layer.shadowOpacity = 1
        }
    }
}
