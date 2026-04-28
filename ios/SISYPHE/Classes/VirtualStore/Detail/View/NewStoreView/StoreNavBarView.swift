//
//  StoreNavBarView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


class StoreNavBarView: UIView {
    
    static let contentHeight: CGFloat = 52
    
    lazy var leftButton = UIButton().then { (button) in
        button.setImage(R.image.global_back()?.si.imageWithTintColor(color: .black), for: .normal)
        button.contentHorizontalAlignment = .left
    }
    
    lazy var actionButton = UIButton().then { (button) in }
    lazy var shareButton = UIButton().then { (button) in }
    lazy var iconImageView = UIImageView().then { (imageView) in
        imageView.isUserInteractionEnabled = false
        imageView.contentMode = .scaleAspectFit
        imageView.image = R.image.storeIconSearch()?.si.imageWithTintColor(color: .x999999)
    }
    
    lazy var tipLabel = UILabel().then { (label) in
        label.isUserInteractionEnabled = false
        label.text = "搜索店内商品"
        label.textColor = .x999999
        label.font = .xRegular(14)
    }
    
    lazy var shadowButton = UIButton().then { (button) in
        button.cornerRadius = 18
        button.backgroundColor = UIColor(white: 1, alpha: 0.2)
    }
    
    private lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
    }
    
    private let countLabel = UILabel().then { (label) in
        label.backgroundColor = .xE91331
        label.cornerRadius = 8
        label.font = .xRegular(12)
        label.textColor = .white
        label.textAlignment = .center
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func bind() {
        self.leftButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false,
                                        scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            self?.backBlock?()
        }).disposed(by: self.rx.disposeBag)
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.top.equalTo(QHeightStatus)
            maker.leading.trailing.bottom.equalToSuperview()
        }
        
        self.contentView.addSubviews([self.leftButton,self.shadowButton, self.actionButton, self.shareButton, self.iconImageView, self.tipLabel])
        self.leftButton.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.centerY.equalTo(self.shadowButton)
            maker.width.height.equalTo(20)
        }
        self.leftButton.si.setEnlargeEdge(top: 20, bottom: 10, left: 16, right: 16)
        self.actionButton.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(iconImageView)
            maker.width.height.equalTo(24)
        }
        self.actionButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 6, right: 10)
        
        
        self.shareButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(actionButton.snp.left).offset(-12)
            maker.centerY.equalTo(iconImageView)
            maker.width.height.equalTo(24)
        }
        self.shareButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 6, right: 10)
        
        self.shadowButton.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(45)
            maker.top.equalToSuperview().offset(4)
            maker.height.equalTo(36)
            maker.right.equalTo(self.shareButton.snp.left).offset(-12)
        }
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.shadowButton).offset(12)
            maker.width.height.equalTo(20)
            maker.centerY.equalTo(self.shadowButton)
        }
        self.tipLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.iconImageView.snp.right).offset(4)
            maker.centerY.equalTo(self.iconImageView)
            maker.right.equalTo(self.shadowButton).offset(-15)
        }
        
        self.contentView.addSubview(self.countLabel)
        self.countLabel.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(16)
            maker.top.equalTo(self.shadowButton)
            maker.left.equalTo(self.actionButton.snp.right).offset(-10).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
    }
    
    func setCount(_ count: Int) {
        if count > 0 {
            self.countLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            self.countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(12))
            self.countLabel.snp.updateConstraints { (maker) in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
        } else {
            self.countLabel.isHidden = true
        }
    }
    
    var backBlock: Function?
    var stationType: StoreLogoType = .green
    var toolBarStyle: StoreToolBarStyle = .conventional
    var isDetail: Bool = true {
        didSet {
            if self.toolBarStyle == .conventional {
                if self.isDetail {
                    if self.stationType == .black {
                        self.backgroundColor = UIColor.black
                    } else if self.stationType == .red {
                        self.backgroundColor = UIColor.adapterColor("#710C00")
                    } else {
                        self.backgroundColor = UIColor.adapterColor("#055621")
                    }
                    let cartImage = ImageFromViewManager.instance.cartLargeWhite
                    self.actionButton.setImage(cartImage, for: .normal)
                    
                    self.shareButton.setImage(ImageFromViewManager.instance.shareWhite, for: .normal)
                    
                    self.shadowButton.backgroundColor = UIColor(white: 1, alpha: 0.2)
                    self.iconImageView.image =  R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor(white: 1, alpha: 0.5))
                    self.tipLabel.textColor = .white
                    self.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .white), for: .normal)
                } else {
                    self.backgroundColor = UIColor.white
                    let cartImage = ImageFromViewManager.instance.cartLargeBlack
                    self.actionButton.setImage(cartImage, for: .normal)
                    
                    self.shareButton.setImage(ImageFromViewManager.instance.shareBlack, for: .normal)
                    
                    self.shadowButton.backgroundColor = UIColor.xF5F5F5
                    self.iconImageView.image = R.image.storeIconSearch()?.si.imageWithTintColor(color: .x7A7A7A)
                    self.tipLabel.textColor = .x999999
                    self.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .black), for: .normal)
                }
            } else if self.toolBarStyle == .travelCustom {
                self.backgroundColor = UIColor.black
                let cartImage = ImageFromViewManager.instance.cartLargeWhite
                self.actionButton.setImage(cartImage, for: .normal)
                self.shareButton.setImage(ImageFromViewManager.instance.shareWhite, for: .normal)
                self.shadowButton.backgroundColor = UIColor(white: 1, alpha: 0.2)
                self.iconImageView.image =  R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor(white: 1, alpha: 0.5))
                self.tipLabel.textColor = UIColor.adapterColor("#FFFFFF",0.4)
                self.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .white), for: .normal)
            } else {
                self.backgroundColor = UIColor.clear
                let cartImage = ImageFromViewManager.instance.cartIconColor(size: .large, color: UIColor(hex: 0xFFF8DD)!)
                self.actionButton.setImage(cartImage, for: .normal)
                self.shareButton.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor(hex: 0xFFF8DD)!), for: .normal)
                self.shadowButton.backgroundColor = UIColor.white.withAlphaComponent(0.2)
                self.iconImageView.image = R.image.storeIconSearch()?.si.imageWithTintColor(color: .x7A7A7A)
                self.tipLabel.textColor = .x999999
                self.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: UIColor(hex: 0xFFF8DD)!), for: .normal)
            }
        }
    }
}

