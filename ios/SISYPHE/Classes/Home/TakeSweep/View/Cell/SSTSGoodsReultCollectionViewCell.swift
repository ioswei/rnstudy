//
//  SSTSGoodsReultCollectionViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QWidthScreen

import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit


class SSTSGoodsReultCollectionViewCell: UICollectionViewCell {
    
    var hiddenActivityDisplayLableView: Bool = false {
        didSet {
            self.activityDisplayLableView.isHidden = self.hiddenActivityDisplayLableView
        }
    }

    // MARK: Properties
    var isOperatorAdvertise: Bool = false
    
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
    
    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
        label.lastLineFillPercent = 80
    }
    
    lazy var pressLabel = UILabel().then { (label) in
        label.text = "机械工业出版社"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
        label.lastLineFillPercent = 60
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
    
    lazy var scanMoreBt = NoHighlightButton().then { sender in
        sender.setTitle("查看更多", for: .normal)
        sender.setTitleColor(.xD7A462, for: .normal)
        sender.setImage(R.image.pub_gloab_more(),for: .normal)
        sender.titleLabel?.font = .xRegular(12)
        sender.si.imagePosition(at: .right, space: 8)
        sender.isUserInteractionEnabled = false
    }
    
    let advanceBuyLabel = UILabel.advanceBuyLabel()
    
//    var cartClosure: ((GoodsResultItemCell) -> Void)?
    
    //MARK: - funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.cornerRadius = 8
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.top.equalToSuperview().offset(12)
            maker.size.equalTo(CGSize(width: 80, height: 121))
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)
        
//        self.contentView.addSubview(self.describeView)
//        self.describeView.snp.makeConstraints { maker in
//            maker.left.equalTo(self.coverImageView).offset(4)
//            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
//            maker.height.equalTo(22)
//        }
        
        self.contentView.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalTo(self.coverImageView.snp.top)
        }
        
        self.contentView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.contentView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom)
        }
        
        self.contentView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
        }
        
        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.authorLabel.snp.left)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }
        
        self.contentView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }
        
        self.contentView.addSubview(self.scanMoreBt)
        self.scanMoreBt.snp.makeConstraints { (maker) in
            maker.right.equalToSuperview().inset(12)
            maker.trailing.bottom.equalToSuperview().offset(-12)
        }
        self.isSkeletonable = true
        self.contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    func config(model: GoodsResultModel) {
        self.titleLabel.text = model.appShowName
        self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        //12.28 袁祖波 通过产品 扫码列表不显示 该标签
//        if self.isOperatorAdvertise {
//            self.describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
//            self.describeLabel.text = model.operatorAdvertise ?? ""
//        } else {
//            self.describeView.isHidden = true
//        }
        self.activityDisplayLableView.isHidden = false
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.exp_loadImagePath(
                path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            self.pressLabel.text = model.pressInfo?.pressName ?? (model.pressName ?? "")
            self.authorLabel.text = model.authorDisplayText
            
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
        } else {
            // 非书商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            self.pressLabel.text = ""
            self.authorLabel.text = ""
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
    
    class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen - 32, height: 145)
    }
    
}
