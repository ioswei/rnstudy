//
//  ActivityDetailBottom.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import UIKit
import RxCocoa

import SnapKit
import SwifterSwift
import Then



class ActivityDetailBottom: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.otherButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                self?.buyClick()
            }).disposed(by: self.rx.disposeBag)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        if self.isGoodspoPop == true {
            self.otherButton.si.roundCorners([.topLeft, .bottomLeft], radius: 4)
            self.addCartButton.si.roundCorners([.topRight, .bottomRight], radius: 4)
        } else {
            self.addCartButton.si.roundCorners(.allCorners, radius: 4)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = UIColor.white
        self.isSkeletonable = true
        self.addSubviews([
            self.totalPriceLabel, self.totalNumberLabel, self.priceDesLabel,
            self.otherButton, self.addCartButton
        ])
        self.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
        self.addCartButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.size.equalTo(CGSize(width: 88, height: 44))
            if QiPhoneX {
                make.top.equalToSuperview().offset(14)
            } else {
                make.centerY.equalToSuperview()
            }
        }
        self.otherButton.snp.makeConstraints { make in
            make.size.centerY.equalTo(self.addCartButton)
            make.right.equalTo(self.addCartButton.snp.left)
        }
        self.totalNumberLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.height.equalTo(20)
            make.bottom.equalTo(self.addCartButton.snp.centerY).offset(2)
        }
        self.totalPriceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.totalNumberLabel.snp.right)
            make.height.bottom.equalTo(self.totalNumberLabel)
        }
        self.priceDesLabel.snp.makeConstraints { make in
            make.left.equalTo(self.totalNumberLabel)
            make.top.equalTo(self.addCartButton.snp.centerY).offset(6)
            make.right.lessThanOrEqualTo(self.otherButton.snp.left).offset(-2)
        }
    }

    var isGoodspoPop = false {
        didSet {
            if isGoodspoPop {
                self.priceDesLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.right.equalTo(otherButton.snp.left).offset(-2)
                    maker.top.equalTo(addCartButton.snp.centerY).offset(4)
                }
            } else {
                self.priceDesLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.right.equalTo(addCartButton.snp.left).offset(-2)
                    maker.top.equalTo(addCartButton.snp.centerY).offset(4)
                }
            }
        }
    }

    var totalPrice: Double = 0.0 {
        didSet {
            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", self.totalPrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineHeightMultiple = 0.9
            attributedPrice.addAttribute(
                .paragraphStyle, value: paragraphStyle,
                range: NSRange(location: 0, length: attributedPrice.length)
            )
            self.totalPriceLabel.attributedText = attributedPrice
        }
    }

    var totalQuantity: Int = 0 {
        didSet {
            self.totalNumberLabel.text = "小计(\(totalQuantity)件): "
        }
    }

    var activityExpired: Bool = false {
        didSet {
            if self.activityExpired == true {
                self.totalQuantity = 0
                self.totalPrice = 0.0
                self.otherButton.isHidden = true
            }
        }
    }
    
    let totalPriceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.lastLineFillPercent = 100
        let attributedPrice = NSMutableAttributedString(string: "¥ 0.00")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineHeightMultiple = 0.9
        attributedPrice.addAttribute(
            .paragraphStyle, value: paragraphStyle,
            range: NSRange(location: 0, length: attributedPrice.length)
        )
        label.attributedText = attributedPrice
    }
    
    let totalNumberLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "小计(0件): "
        label.lastLineFillPercent = 100
    }
    
    let priceDesLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.text = "还未享受优惠，选择上面的商品去凑单吧"
        label.minimumScaleFactor = 0.6
        label.adjustsFontSizeToFitWidth = true
    }

    private lazy var addCartButton = UIButton().then { (button) in
        button.addTarget(self, action: #selector(click), for: .touchUpInside)
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("去购物车", for: .normal)
        button.backgroundColor = .x046626
    }

    lazy var otherButton = NoHighlightButton().then { (button) in
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("换购商品", for: .normal)
        button.si.backgroundColor(.xD7A462, for: .normal)
        button.si.backgroundColor(.xD7A462.withAlphaComponent(0.5), for: .disabled)
        button.isHidden = true
    }
    var jumpCartBlock: Function?
    var buyBlock: Function?
    @objc func buyClick() {
        self.buyBlock?()
    }
    @objc func click() {
        self.jumpCartBlock?()
    }
}
