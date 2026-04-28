//
//  ExclusiveGoodsCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


class ExclusiveGoodsCell: UICollectionViewCell {
    let coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "UP咖啡抵扣券20元"
        label.numberOfLines = 1
    }
    
    let activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .exclusiveHeightHigh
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
                                   self.titleLabel,
                                   self.activityDisplayLableView])
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.contentView.si.add(
            cornerRadius: 4, shadowColor: UIColor(hex: 0x000000, transparency: 0.04)!,
            shadowOffset: CGSize(width: 0, height: 4), shadowRadius: 4)
    }
    
    func config(_ model: ExclusiveGoodsModel) {
        
        self.titleLabel.text = model.showCopy
        
        self.titleLabel.isHidden = model.cardType == .LARGE_CARDS
        self.activityDisplayLableView.isHidden = model.cardType == .LARGE_CARDS
        self.activityDisplayLableView.models = model.goodsActivityDTOS
        
        if model.cardType == .LARGE_CARDS {
            self.coverImageView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
            self.coverImageView.si.loadImagePath(
                path: model.cardImageUrl, placeholder: R.image.mall_banner_placeholder())
        } else {
            self.coverImageView.si.loadImagePath(
                path: model.cardImageUrl, placeholder: R.image.integral_goodsDetail())
            self.coverImageView.snp.remakeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.bottom.equalTo(-53)
            }
            self.titleLabel.snp.remakeConstraints { make in
                make.top.equalTo(self.coverImageView.snp.bottom).offset(6)
                make.left.equalTo(8)
                make.right.equalTo(-8)
            }
            self.activityDisplayLableView.snp.remakeConstraints { make in
                make.left.right.equalTo(self.titleLabel)
                make.height.equalTo(16)
                make.bottom.equalTo(-10)
            }
        }
    }
    
    class func cellSize(_ model: ExclusiveGoodsModel) -> CGSize {
        if model.cardType == .LARGE_CARDS {
            return CGSize(width: QWidthScreen-16, height: (QWidthScreen - 16) * (240 / 360))
        }
        let smallWidth = (QWidthScreen-16-8)/2.0
        return CGSize(width: smallWidth, height: smallWidth + 53.0)
    }
}

