//
//  OrderAfterBatchGoodsListCell.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class OrderAfterBatchGoodsListCell: UICollectionViewCell {
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xBlack(1)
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
        label.isHidden = true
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
        self.contentView.cornerRadius = 8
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
            maker.bottom.equalTo(self.coverImageView)
        }
        
        self.contentView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.firstBaseline.equalTo(self.priceLabel)
            maker.left.equalTo(self.priceLabel.snp.right).offset(4)
        }
        
        self.contentView.addSubview(self.quanityLabel)
        self.quanityLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.left.equalTo(self.titleLabel.snp.right).offset(2)
            maker.firstBaseline.equalTo(self.titleLabel)
        }
        
    }
    
    static let cellSize = CGSize(width: QWidthScreen - 32, height: 145)
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}

extension OrderAfterBatchGoodsListCell {
    
    func config(model: MyOrderGoodsModel) {
        let skuWidth = model.skuAttribute.si.widthForComment(font: .xLight(12))
        if model.skuType == 1 || model.skuType == 4{
            self.authorLabel.isHidden = false
            self.pressLabel.isHidden = false
            let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            self.pressLabel.text = model.publisher
            self.coverImageView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            
            self.skuButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
            }
        } else {
            self.coverImageView.exp_loadImagePath(path: model.skuImageUrl)
            self.authorLabel.isHidden = true
            self.pressLabel.isHidden = true
            self.titleLabel.numberOfLines = 2

            self.skuButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
            }
        }
        
        self.skuButton.isHidden = model.skuAttribute.isEmpty
        self.skuButton.setTitle(model.skuAttribute, for: .normal)
                
        self.titleLabel.text = model.appShowName
        self.advanceBuyLabel.isHidden = !(model.isPresell == 1)
        
        self.quanityLabel.text = "x\(model.userSelectAmount)"
        let priceText = "¥ \(String(format: "%.2f", model.originalPrice))"
        let attr = NSMutableAttributedString(string: priceText)
        attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
        self.priceLabel.attributedText = attr
    }
    
    func tagPrice(_ price: Double) -> NSMutableAttributedString? {
        let text = String(format: "¥ %0.2f", price)
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }
}

