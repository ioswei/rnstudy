//
//  BookOtherVersionCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  其他版本列表页

import enum SiSYPHEBase.PFFont
import UIKit
import class SiSYPHEBase.BaseCell

class BookOtherVersionCell: BaseCell {
        
    var cartClosure: ((BookOtherVersionCell) -> Void)?
    
    override func viewLayout() {

        self.contentView.addSubview(whiteBgView)
        whiteBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.bottom.equalToSuperview()
        }
        
        whiteBgView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.top.equalToSuperview().offset(12)
            maker.size.equalTo(CGSize(width: 80, height: 121))
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)
        
        whiteBgView.addSubview(self.describeView)
        self.describeView.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView).offset(4)
            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
            maker.height.equalTo(22)
        }
        
        whiteBgView.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }
        
        whiteBgView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.top.equalTo(self.coverImageView.snp.top)
            maker.right.equalToSuperview().offset(-12)
        }
        
        whiteBgView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
            maker.right.equalToSuperview().offset(-12)
        }
        
        self.coverImageView.addSubview(self.publishTimeLabel)
        self.publishTimeLabel.snp.makeConstraints {  maker in
            maker.centerX.equalToSuperview()
            maker.bottom.equalToSuperview().offset(-4)
            maker.left.equalToSuperview().offset(4)
            maker.height.equalTo(16)
        }
        
        whiteBgView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }
        
        whiteBgView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
        }
        
        whiteBgView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel.snp.left)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }
        
        whiteBgView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }
        
        whiteBgView.addSubview(self.cartButton)
        self.cartButton.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(24)
            maker.trailing.bottom.equalToSuperview().offset(-12)
        }
        self.isSkeletonable = true
        self.contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    @objc func cartButtonClicked() {
        self.cartClosure?(self)
    }
    
    func config(model: GoodsResultModel) {
        self.titleLabel.text = model.appShowName
        self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        if self.isOperatorAdvertise {
            self.describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
            self.describeLabel.text = model.operatorAdvertise ?? ""
        } else {
            self.describeView.isHidden = true
        }
        self.cartButton.setImage(
            ImageFromViewManager.instance.cartMediumGreen, for: .normal)
        self.cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        self.activityDisplayLableView.isHidden = false
        
        if model.spuType == 1 || model.spuType == 4 {
            // 书类商品
            self.coverImageView.exp_loadImagePath(
                path: model.appImgUrl, placeholder: R.image.children_rankDetail_default(), true)
            
            // 作者名
            self.authorLabel.text = model.authorDisplayText
            // 出版社
            self.pressLabel.text = model.pressInfo?.pressName ?? model.pressName ?? ""
            // 出版时间
            if model.pressPublishDate.count > 0 {
                self.publishTimeLabel.isHidden = false
                self.publishTimeLabel.text = model.pressPublishDate + "出版"
            } else {
                self.publishTimeLabel.isHidden = true
            }
            
            let attributedPrice = NSMutableAttributedString(
                string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
            if model.salePrice < model.standardPrice {
                self.originPriceLabel.isHidden = false
                let attributedOriginPrice = NSAttributedString(
                    string: String(format: "¥ %.2f", model.standardPrice),
                    attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
                self.originPriceLabel.attributedText = attributedOriginPrice
            } else {
                self.originPriceLabel.isHidden = true
            }
            
            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.authorLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
            }
            self.activityDisplayLableView.models = model.goodsActivityDTOS
        } else {
            // 非书商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            self.pressLabel.text = ""
            self.authorLabel.text = ""
            self.publishTimeLabel.isHidden = true
            if model.minSalePrice < model.maxSalePrice {
                let attributedPrice = NSMutableAttributedString(
                    string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
                attributedPrice.addAttribute(
                    .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            } else {
                let attributedPrice = NSMutableAttributedString(
                    string: String(format: "¥ %.2f", model.minSalePrice))
                attributedPrice.addAttribute(
                    .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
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
    
    var hiddenActivityDisplayLableView: Bool = false {
        didSet {
            self.activityDisplayLableView.isHidden = self.hiddenActivityDisplayLableView
        }
    }
    
    // MARK: Properties
    var isOperatorAdvertise: Bool = false
    
    private let whiteBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.cornerRadius = 8
        return view
    }()
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
        label.isHidden = true
    }
    
    lazy var describeView = UIView().then { view in
        view.backgroundColor = UIColor.x666666.withAlphaComponent(0.4)
        view.si.viewRadius(4)
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        view.isHidden = true
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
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
        label.text = "欧洲音乐文化"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14).fit
        label.numberOfLines = 2
        label.lastLineFillPercent = 0
    }
    
    let authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .x666666
        label.font = .sRegular(12)
        label.textAlignment = .left
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
    }
    
    let publishTimeLabel = UILabel().then { (label) in
        label.text = "2022-8出版"
        label.textColor = .white
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.backgroundColor = .adapterColor("#000000", 0.6)
        label.layer.cornerRadius = 2
        label.layer.masksToBounds = true
    }
    
    let pressLabel = UILabel().then { (label) in
        label.text = "江苏出版社"
        label.textAlignment = .left
        label.textColor = .x666666
        label.font = .sRegular(12)
    }
    
    lazy var priceLabel = UILabel().then { (label) in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sBold(14)
    }
    
    lazy var originPriceLabel = UILabel().then { (label) in
        label.textColor = .xBlack(0.25)
        label.font = .sRegular(12)
        label.isHidden = true
    }
    
    lazy var cartButton = QButton().then { button in
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }
    
    let advanceBuyLabel = UILabel.advanceBuyLabel()
    
}
    
