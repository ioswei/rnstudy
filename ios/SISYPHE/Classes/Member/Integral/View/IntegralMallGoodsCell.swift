//
//  IntegralMallGoodsCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

import SnapKit
import SwifterSwift
import Then
import SiSYPHEUIKit

class IntegralMallGoodsCell: UICollectionViewCell {
    
    private static let width = (QWidthScreen - ceil(SpacingMacro.spacing_xl) - ceil(SpacingMacro.spacing_xs)) / 2.0
    private static let height = width + 60.sfit
    static let size = CGSize(width: width, height: height)
    
    let coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.isSkeletonable = true
    }
    
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
        view.isSkeletonable = true
//        let gradientLayer = CAGradientLayer()
//        gradientLayer.frame = CGRect(x: 0, y: 0, width: Self.width, height: 68)
//        gradientLayer.colors = [
//            UIColor(hex: 0xF0C992, transparency: 0.07)!.cgColor,
//            UIColor.xD7A462.withAlphaComponent(0).cgColor
//        ]
//        gradientLayer.locations = [0, 1]
//        gradientLayer.startPoint = CGPoint(x: 0.5, y: 0)
//        gradientLayer.endPoint = CGPoint(x: 0.5, y: 1)
//        view.layer.addSublayer(gradientLayer)
        
        view.addSubviews([
            self.titleLabel, self.integralLabel
        ])
        
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
        }
        
        self.integralLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.left.equalTo(titleLabel)
            make.height.equalTo(20.sfit)
        }

        view.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    let titleLabel = SILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "UP咖啡抵扣券20元"
        label.numberOfLines = 2
        label.lastLineFillPercent = 40
    }
    
    ///积分
    let integralLabel = SILabel().then { label in
        label.font = .font_label_02_500()
        label.textColor = .color_text_icon_brand_secondary
        label.text = "15000000"
        label.isHiddenWhenSkeletonIsActive = true
    }
    
    let soldOutIcon = UIImageView(image: R.image.integralGoodsSoldout()).then { imageView in
        imageView.isHiddenWhenSkeletonIsActive = true
    }

    let sellOutMaskView = UIView().then { view in
        view.backgroundColor = .white.withAlphaComponent(0.85)
        view.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isSkeletonable = true
        let containerView = UIView()
        containerView.isSkeletonable = true
        containerView.cornerRadius = 4
        self.contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        containerView.addSubviews([self.coverImageView,
                                   self.bottomView,
                                   self.sellOutMaskView,
                                   self.soldOutIcon])
        self.coverImageView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(self.coverImageView.snp.width)
        }
        self.bottomView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.coverImageView.snp.bottom)
        }
        self.sellOutMaskView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.soldOutIcon.snp.makeConstraints { make in
            make.width.height.equalTo(84.sfit)
            make.right.equalToSuperview()
            make.top.equalToSuperview().offset(107.sfit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ model: IntegralGoodsModel) {
        self.coverImageView.si.loadImagePath(
            path: model.productImgList?.first,
            placeholder: R.image.integral_goodsDetail(),
            true)
        self.titleLabel.text = model.productName
        if let needValue = model.stateInfoDTO?.needValue, !needValue.isEmpty {
            if needValue.contains(".") {
                self.integralLabel.text = String(
                    format: "%.2f积分", needValue.double() ?? 0
                )
            } else {
                self.integralLabel.text = "\(needValue)积分"
            }
        } else {
            self.integralLabel.text = "0.00积分"
        }
        if model.stateInfoDTO?.isSellOut ?? false {
            // 已抢光
            self.soldOutIcon.isHidden = false
//            self.sellOutMaskView.isHidden = false
        } else {
            // 可兑换
            self.soldOutIcon.isHidden = true
//            self.sellOutMaskView.isHidden = true
        }
    }
    
    class func cellSize(_ model: IntegralGoodsModel) -> CGSize {
        let attString = NSMutableAttributedString(string: model.productName, attributes: [.font: UIFont.font_label_02_400()])
        let lines = attString.si.lines(Self.size.width - ceil(SpacingMacro.spacing_xs) * 2)
        let titleHeight = CGFloat(min(lines.count, 2)) * UIFont.font_label_02_400().slineHeight
        return CGSize(width: Self.size.width, height: Self.size.width + SpacingMacro.spacing_xs + SpacingMacro.spacing_xxs + SpacingMacro.spacing_xs + titleHeight + UIFont.font_label_02_500().slineHeight)
    }
}
