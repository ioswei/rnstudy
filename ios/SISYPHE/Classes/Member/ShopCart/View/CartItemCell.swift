//
//  CartItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/29.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class CartItemCell: UICollectionViewCell {

    enum ItemType {
        case normal
        case redeem
        case gift
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xBlack(0.9)
        label.textAlignment = .left
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.font = .sRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var pressLabel = UILabel().then { (label) in
        label.font = .sRegular12
        label.textColor = .x7A7A7A
    }

    lazy var skuButton = UIButton.skuButton()

    lazy var priceLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xC50000
    }

    lazy var originPriceLabel = UILabel().then { (label) in
        label.font = .sBold(12)
        label.textColor = UIColor(hex: 0xCCCCCC)
    }

    lazy var quanityLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
//        self.contentView.cornerRadius = 6
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 80, height: 120))
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(12)
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.top.equalTo(self.coverImageView)
        }

        self.contentView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }

        self.contentView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }

        self.contentView.addSubview(self.skuButton)
        self.skuButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            maker.height.equalTo(22)
            maker.width.equalTo(16)
        }

        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }

        self.contentView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.firstBaseline.equalTo(self.priceLabel)
            maker.left.equalTo(self.priceLabel.snp.right).offset(12)
        }

        self.contentView.addSubview(self.quanityLabel)
        self.quanityLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.left.equalTo(self.titleLabel.snp.right).offset(2)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }
        
        self.quanityLabel.setContentHuggingPriority(.required, for: .horizontal)
        self.quanityLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

    }
    
    var isComboGoods: Bool = false {
        didSet {
            if self.isComboGoods {
                self.quanityLabel.snp.remakeConstraints { (maker) in
                    maker.left.centerY.equalTo(self.priceLabel)
                }
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                    maker.top.equalTo(self.coverImageView)
                    maker.right.equalTo(-12)
                }
            } else {
                self.quanityLabel.snp.remakeConstraints { (maker) in
                    maker.trailing.equalToSuperview().offset(-12)
                    maker.left.equalTo(self.titleLabel.snp.right).offset(2)
                    maker.firstBaseline.equalTo(self.titleLabel)
                }
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                    maker.top.equalTo(self.coverImageView)
                }
            }
        }
    }
    static let cellSize = CGSize(width: QWidthScreen, height: 140)
    static let culturalCellSize = CGSize(width: QWidthScreen, height: 100)

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}

extension CartItemCell {

    func config(type: ItemType, model: ConfirmOrderGoodsModel) {
        if model.giftTypeEnum != .COUPON {
            guard let lifeModel = model.lifeModel, let sku = lifeModel.skus.first(where: {$0.skuCode == model.skuCode}) else { return }
            self.pressLabel.isHidden = false
            self.authorLabel.isHidden = false
            self.priceLabel.isHidden = false
            self.originPriceLabel.isHidden = false
            self.advanceBuyLabel.isHidden = false
            let skuWidth = sku.primaryProperty.si.widthForComment(font: .xLight(12))
            if lifeModel.spuType == 3 {
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
                self.authorLabel.isHidden = true
                self.pressLabel.isHidden = true
                
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
                self.coverImageView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 80))
                }
            } else {
                self.coverImageView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 120))
                }

                self.authorLabel.isHidden = false
                self.pressLabel.isHidden = false
                self.authorLabel.text = lifeModel.authorDisplayText
                self.pressLabel.text = lifeModel.pressDisplayText
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
                
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            }
//            if lifeModel.spuType == 1 || lifeModel.spuType == 4{
//                self.titleLabel.numberOfLines = !sku.primaryProperty.isEmpty ? 1 : 2
//                self.authorLabel.isHidden = false
//                self.pressLabel.isHidden = false
//                self.authorLabel.text = lifeModel.authorDisplayText
//                self.pressLabel.text = lifeModel.pressDisplayText
//                self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
//
//                self.skuButton.snp.remakeConstraints { (maker) in
//                    maker.left.equalTo(self.titleLabel)
//                    maker.height.equalTo(22)
//                    maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
//                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
//                }
//
//            } else {
//                self.titleLabel.numberOfLines = 2
//                self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
//                self.authorLabel.isHidden = true
//                self.pressLabel.isHidden = true
//
//                self.skuButton.snp.remakeConstraints { (maker) in
//                    maker.left.equalTo(self.titleLabel)
//                    maker.height.equalTo(22)
//                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
//                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
//                }
//            }
            self.titleLabel.numberOfLines = !sku.primaryProperty.isEmpty ? 1 : 2
            self.advanceBuyLabel.isHidden = (sku.advanceSale == 0)
            self.titleLabel.text = lifeModel.appShowName ?? lifeModel.spuName
            self.skuButton.isHidden = sku.primaryProperty.isEmpty
            self.skuButton.setTitle(sku.primaryProperty, for: .normal)
               
            self.quanityLabel.text = "x\(model.quantity)"
            switch type {
            case .normal:
                let priceString = "¥ \(sku.salePrice.priceString)"
                let attributedPrice = NSMutableAttributedString(string: priceString)
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
                self.priceLabel.attributedText = attributedPrice
                self.originPriceLabel.isHidden = true
            case .redeem:
                let priceString = "换购价 ¥ \((model.redeemPrice.double() ?? 0).priceString)"
                let attributedPrice = NSMutableAttributedString(string: priceString)
                attributedPrice.addAttribute(.font, value: UIFont.sBold(10), range: NSRange(location: 0, length: 4))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 4, length: 2))
                self.priceLabel.attributedText = attributedPrice
                self.originPriceLabel.isHidden = false
                let standardPriceString = "¥ \(sku.salePrice.priceString)"
                let attributes = [NSAttributedString.Key.strikethroughStyle: NSUnderlineStyle.single.rawValue]
                let attributedStandard = NSAttributedString(string: standardPriceString, attributes: attributes)
                self.originPriceLabel.attributedText = attributedStandard
            case .gift:
                let priceString = "¥ 0.00"
                let attributedPrice = NSMutableAttributedString(string: priceString)
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
                self.priceLabel.attributedText = attributedPrice
                self.originPriceLabel.isHidden = false
                let standardPriceString = "¥ \(sku.salePrice.priceString)"
                let attributes = [NSAttributedString.Key.strikethroughStyle: NSUnderlineStyle.single.rawValue]
                let attributedStandard = NSAttributedString(string: standardPriceString, attributes: attributes)
                self.originPriceLabel.attributedText = attributedStandard
                
                self.pressLabel.isHidden = true
                self.authorLabel.isHidden = true
                self.priceLabel.isHidden = true
                self.originPriceLabel.isHidden = true
                self.advanceBuyLabel.isHidden = true
            }
        } else {
            self.pressLabel.isHidden = true
            self.authorLabel.isHidden = true
            self.priceLabel.isHidden = true
            self.originPriceLabel.isHidden = true
            self.advanceBuyLabel.isHidden = true
            self.coverImageView.exp_loadImagePath(path: "", placeholder: R.image.virtual_incentive_order() , true)
            self.titleLabel.text = model.comboName
            self.quanityLabel.text = "x\(model.quantity)"
        }
    }

    func config(type: ItemType, modeladditional: CartAddComboDetailModel) {
        let model = modeladditional
        guard let lifeModel = model.lifeModel, let sku = lifeModel.skus.first(where: {$0.skuCode == model.skuCode}) else { return }
        self.pressLabel.isHidden = false
        self.authorLabel.isHidden = false
        self.priceLabel.isHidden = false
        self.originPriceLabel.isHidden = false
        self.advanceBuyLabel.isHidden = false
        self.skuButton.isHidden = true
        let skuWidth = model.primaryProperty.si.widthForComment(font: .xLight(12))
        
        if lifeModel.spuType == 3 {
            self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
            self.authorLabel.isHidden = true
            self.pressLabel.isHidden = true
            
            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
            self.coverImageView.snp.updateConstraints { (maker) in
                maker.size.equalTo(CGSize(width: 80, height: 80))
            }
        } else {
            self.coverImageView.snp.updateConstraints { (maker) in
                maker.size.equalTo(CGSize(width: 80, height: 120))
            }
            self.authorLabel.isHidden = false
            self.pressLabel.isHidden = false
            self.authorLabel.text = lifeModel.authorDisplayText
            self.pressLabel.text = lifeModel.pressDisplayText
            self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
            
            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
        }
//        if lifeModel.spuType == 1 || lifeModel.spuType == 4{
//            self.titleLabel.numberOfLines = !sku.primaryProperty.isEmpty ? 1 : 2
//            self.authorLabel.isHidden = false
//            self.pressLabel.isHidden = false
//            self.authorLabel.text = lifeModel.authorDisplayText
//            self.pressLabel.text = lifeModel.pressDisplayText
//            self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
//
//            self.skuButton.snp.remakeConstraints { (maker) in
//                maker.left.equalTo(self.titleLabel)
//                maker.height.equalTo(22)
//                maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
//                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
//            }
//
//        } else {
//            self.titleLabel.numberOfLines = 2
//            self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
//            self.authorLabel.isHidden = true
//            self.pressLabel.isHidden = true
//
//            self.skuButton.snp.remakeConstraints { (maker) in
//                maker.left.equalTo(self.titleLabel)
//                maker.height.equalTo(22)
//                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
//                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
//            }
//        }
        self.titleLabel.numberOfLines = !sku.primaryProperty.isEmpty ? 1 : 2
        self.advanceBuyLabel.isHidden = (sku.advanceSale == 0)
        self.titleLabel.text = lifeModel.appShowName ?? lifeModel.spuName
        self.skuButton.isHidden = model.primaryProperty.isEmpty
        self.skuButton.setTitle(model.primaryProperty, for: .normal)
        
        self.quanityLabel.text = "x\(model.optionalNum)"
        let priceString = "¥ \(sku.salePrice.priceString)"
        let attributedPrice = NSMutableAttributedString(string: priceString)
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
        self.priceLabel.attributedText = attributedPrice
        self.originPriceLabel.isHidden = true
    }
}
