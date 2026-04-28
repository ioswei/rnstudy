//
//  StoreBlockbusterOneCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import class SiSYPHEBase.BaseCell
import UIKit


class StoreBlockbusterOneCell: BaseCell {
    override func mounted() {
        self.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return}
            if let goods =  self.goodsModel {
                
                let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店常规店店铺页")
                QLink.linkGoodsVC(from: vcModel)
                
            }
        }).disposed(by: rx.disposeBag)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.containerViewLayer.frame = CGRect.init(x: 84,
                                                    y: 0,
                                                    width: self.bounds.width-84-38,
                                                    height: self.bounds.height-12)
        self.containerViewLayer.cornerRadius = 4
    }
    
    override func viewLayout() {
        self.selectionStyle = .none
        self.contentView.layer.addSublayer(self.containerViewLayer)
        self.contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.top.equalTo(0)
            maker.bottom.equalTo(-12)
            maker.leading.equalTo(38)
            maker.trailing.equalTo(-38)
        }
        
        self.containerView.addSubviews([self.coverImageView])
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.equalTo(0)
            maker.top.equalTo(10)
            maker.bottom.equalTo(-10)
            maker.size.equalTo(CGSize(width: 82.fit, height: 114.fit))
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)
        
        self.coverImageView.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }
        
        self.containerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-8)
            maker.top.equalTo(12)
        }
        
        self.containerView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        
        self.containerView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(2)
        }
        
        self.containerView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
        }
        
        self.containerView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.authorLabel.snp.left)
            maker.bottom.equalTo(-12)
        }
        
        self.containerView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }
    }
    override var model: Any? {
        didSet {
            if let itemModel = model as? StoreInfoLayoutItemModel,
               let goodsModel = itemModel.goodsList?.first {
                self.config(model: goodsModel)
            }
        }
    }
    private var goodsModel: GoodsResultModel?
    private func config(model: GoodsResultModel) {
        self.goodsModel = model
        self.titleLabel.text = model.appShowName
        //self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
            self.pressLabel.text = model.pressInfo?.pressName ?? (model.pressName ?? "")
            self.authorLabel.text = model.authorDisplayText
            
            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
            if model.salePrice < model.standardPrice {
                self.originPriceLabel.isHidden = false
                let attributedOriginPrice = NSAttributedString(string: String(format: "¥ %.2f", model.standardPrice), attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
                self.originPriceLabel.attributedText = attributedOriginPrice
            } else {
                self.originPriceLabel.isHidden = true
            }
            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.authorLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
            }
        } else {
            // 非书商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            self.pressLabel.text = ""
            self.authorLabel.text = ""
            if model.minSalePrice < model.maxSalePrice {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            } else {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.minSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            }
            self.originPriceLabel.isHidden = true
            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.authorLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            }
        }
        self.activityDisplayLableView.models = model.goodsActivityDTOS
    }
    
    // MARK: Properties
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .clear
    }
    
    lazy var containerViewLayer = CAGradientLayer().then { containerViewLayer in
        containerViewLayer.colors = [UIColor(red: 0.95, green: 0.91, blue: 0.87, alpha: 1.00).cgColor,
                                     UIColor(red: 0.99, green: 0.97, blue: 0.94, alpha: 1.00).cgColor,
                                     UIColor(red: 0.99, green: 0.97, blue: 0.95, alpha: 0.62).cgColor,
                                     UIColor(red: 0.98, green: 0.97, blue: 0.96, alpha: 0.38).cgColor]
        containerViewLayer.locations = [0, 0.18, 0.56, 1]
        containerViewLayer.startPoint = CGPoint(x: 1.22, y: 0.50)
        containerViewLayer.endPoint = CGPoint(x: -0.23, y: 0.50)
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
    }
    
    lazy var noticeLabel = UILabel().then { (label) in
        label.text = " 补货中 "
        label.backgroundColor = .xBlack(0.5)
        label.textColor = .xWhite(0.85)
        label.font = PFFont.pingFangSCRegular.of(size: 10)
        label.isHidden = true
        label.cornerRadius = 2
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14)
        label.numberOfLines = 1
    }
    
    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
    }
    
    lazy var pressLabel = UILabel().then { (label) in
        label.text = "机械工业出版社"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
    }
    
    lazy var priceLabel = UILabel().then { (label) in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sRegular(14)
    }
    
    lazy var originPriceLabel = UILabel().then { (label) in
        label.textColor = .xBlack(0.25)
        label.font = .sRegular(12)
        label.isHidden = true
    }
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
