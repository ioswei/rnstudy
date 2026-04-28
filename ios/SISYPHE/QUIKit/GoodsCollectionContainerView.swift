//
//  GoodsCollectionContainerView.swift
//  SISYPHE
//
//  Created by Link on 2023/6/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QWidthScreen

/**
 book：文创展示样式以书本展示样式
 life：展示样式以文创书本本来样式展示，宽度固定
 */
enum GoodsImageType: Int {
    case book = 0 // 书本 96.fit * 144.fit
    case life // 文创 96.fit * 96.fit
}

let kCellLineScale: CGFloat = 144 / 96

class GoodsCollectionContainerView: UIView {
    var goodsImageType: GoodsImageType = .book
    
    /// 点击购物车
    var cartClosure: (() -> Void)?
    /// 是否需要购物车图标
    var isNeedCart = false
    
    /// 是否包含运营标签
    var hasOperation = true
    
    static let activityDisplayLableViewHeight: CGFloat = 14.fit
    static let activityDisplayLableViewTop: CGFloat = 3.fit
    
    lazy var cartImage = ImageFromViewManager.instance.cartMediumGreen
    
    class func getBooksHeight(width: CGFloat, goodsList: [GoodsResultModel]) -> CGFloat {
        guard !goodsList.isEmpty else {
            return 0
        }
        var height = 0.0
        for itme in goodsList {
            height = max(height, GoodsCollectionContainerView.getBookHeight(width: width, model: itme))
        }
        return height
    }
    
    class func getLifesHeight(width: CGFloat, goodsList: [GoodsResultModel]) -> CGFloat {
        guard !goodsList.isEmpty else {
            return 0
        }
        var height = 0.0
        for itme in goodsList {
            height = max(height, GoodsCollectionContainerView.getLifeHeight(width: width, model: itme))
        }
        return height
    }
    
    class func getBookHeight(width: CGFloat, model: GoodsResultModel) -> CGFloat {
        return GoodsCollectionContainerView.getHeight(width: width, type: .book, spuAdvanceSale: model.spuAdvanceSale, goodsActivityDTOS: model.goodsActivityDTOS)
    }
    
    class func getLifeHeight(width: CGFloat, model: GoodsResultModel) -> CGFloat {
        return GoodsCollectionContainerView.getHeight(width: width, type: .life, spuAdvanceSale: model.spuAdvanceSale, goodsActivityDTOS: model.goodsActivityDTOS)
    }
    
    class func getHeight(width: CGFloat, type: GoodsImageType, spuAdvanceSale: Int, goodsActivityDTOS: [ProductActivityModel]?) -> CGFloat {
        var height = 22.fit + 8.fit + 18.fit
        if type == .book {
            height = height + width * (3.0 / 2.0)
        } else {
            height = height + width
        }
        if goodsActivityDTOS?.count ?? 0 > 0 || !(spuAdvanceSale == 0) {
            height = height + 3.fit + 14
        }
        return height
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = false
        addSubviews([coverImageView, titleLabel, priceLabel, activityDisplayLableView])
        coverImageView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            //            make.height.equalTo(144.fit)
            make.height.equalTo(self.coverImageView.snp.width).multipliedBy(2.0 / 3.0)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.coverImageView)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(8.fit)
            make.height.equalTo(22.fit)
        }
        priceLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom)
            make.height.equalTo(18.fit)
        }
        activityDisplayLableView.snp.makeConstraints { make in
            make.left.right.equalTo(self.priceLabel)
            make.top.equalTo(self.priceLabel.snp.bottom).offset(GoodsCollectionContainerView.activityDisplayLableViewTop)
            make.height.equalTo(GoodsCollectionContainerView.activityDisplayLableViewHeight)
        }
        coverImageView.addSubviews([advanceBuyLabel, describeView])
        describeView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(4.fit)
            make.trailing.bottom.equalToSuperview().offset(-4.fit)
            make.height.equalTo(22.fit)
        }
        
        addSubview(cartButton)
        cartButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(24)
            maker.trailing.equalToSuperview()
            maker.centerY.equalTo(self.priceLabel)
        }
        cartButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }
    
    /// 购物车
    @objc func cartButtonClicked() {
        cartClosure?()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    let coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowConfig.bookWeight
        let shadow = UIImageView(image: R.image.mallGoods3d())
        shadow.isHidden = true
        imageView.addSubview(shadow)
        shadow.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var describeView = UIView().then { view in
        view.backgroundColor = .x666666.withAlphaComponent(0.4)
        view.cornerRadius = 4.fit
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = .xWhite(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "唐朝穿越指南"
        label.lastLineFillPercent = 100
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
        label.lastLineFillPercent = 50
    }
    
    lazy var activityDisplayLableView = ActivityDisplayAndAdvanceLableView().then { label in
        label.style = .redBorderHeightLow
        //        label.isHiddenWhenSkeletonIsActive = true
    }
    
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    
    lazy var cartButton = QButton().then { button in
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }
    
    // MARK: Size
    class func cellWidth(_ type: GoodsImageType = .book) -> CGFloat {
        if type == .book {
            return QWidthScreen / 3 - 32
        } else{
            return (QWidthScreen-32-18) / 3
        }
    }
}

extension GoodsCollectionContainerView {
    func config(model: GoodsResultModel) {
        describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
        describeLabel.text = model.operatorAdvertise ?? ""
        titleLabel.text = model.appShowName
        
        // 购物车
        if isNeedCart {
            cartButton.setImage(cartImage, for: .normal)
            cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        }
        
        if model.spuType == 1 || model.spuType == 4 {
            coverImageView.exp_loadImagePath(path: model.appImgUrl?.resizeImage(GoodsCollectionContainerView.cellWidth(.book)), placeholder: R.image.store_goods_pld(), true)
            let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSMakeRange(0, 2))
            priceLabel.attributedText = attributedPrice
        } else {
            coverImageView.exp_loadImagePath(path: model.appImgUrl?.resizeImage(GoodsCollectionContainerView.cellWidth(.life)), placeholder: R.image.store_goods_life_pld(), true)
            let price = "¥ \(model.minSalePrice.priceString)"
            let attributedPrice = NSMutableAttributedString(string: price)
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSMakeRange(0, 2))
            priceLabel.attributedText = attributedPrice
        }
        
        if goodsImageType == .book {
            coverImageView.snp.remakeConstraints { make in
                make.leading.top.trailing.equalToSuperview()
                make.height.equalTo(self.coverImageView.snp.width).multipliedBy(3.0 / 2.0)
            }
        } else if goodsImageType == .life {
            if model.spuType == 1 || model.spuType == 4 {
                coverImageView.snp.remakeConstraints { make in
                    make.leading.top.trailing.equalToSuperview()
                    make.height.equalTo(self.coverImageView.snp.width).multipliedBy(3.0 / 2.0)
                }
                coverImageView.style = ImageShadowConfig.bookWeight
            } else {
                coverImageView.snp.remakeConstraints { make in
                    make.leading.top.trailing.equalToSuperview()
                    make.height.equalTo(self.coverImageView.snp.width)
                }
                coverImageView.style = ImageShadowConfig.culturalWeight
            }
        }
        if hasOperation {
            coverImageView.setupTagInfo(operationType: model.operationType)
        } else {
            coverImageView.setupTagInfo(operationType: .none)
        }
        activityDisplayLableView.setAdvanceBuy(isAdvanceBuy: !(model.spuAdvanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS)
    }
}
