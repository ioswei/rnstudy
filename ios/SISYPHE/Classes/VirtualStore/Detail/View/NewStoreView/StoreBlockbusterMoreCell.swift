//
//  StoreBlockbusterMoreCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit


class StoreBlockbusterMoreCell: BaseCell {
    
    override func mounted() {
        self.clipsToBounds = true
        self.moreLabelView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            if self?.goodsList?.count ?? 0 >= 3 {
                self?.delegate?.action?(model: self?.model)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    override var model: Any? {
        didSet {
            if let itemModel = model as? StoreInfoLayoutItemModel {
                self.goodsList = itemModel.goodsList
            }
        }
    }
    private var cellAllHeight: CGFloat = 219.0
    private var goodsList: [GoodsResultModel]? {
        didSet {
            if let goodsList = self.goodsList {
                if goodsList.first(where: {$0.goodsActivityDTOS?.count ?? 0 > 0 }) != nil {
                    self.cellAllHeight = 228.0
                }
                if goodsList.count >= 3 {
                    self.moreLabelView.isHidden = false
                    self.moreLabelView.snp.remakeConstraints { maker in
                        maker.left.right.top.equalToSuperview()
                        maker.height.equalTo(24)
                    }
                    self.collectionView.snp.remakeConstraints { (maker) in
                        maker.top.equalTo(moreLabelView.snp.bottom).offset(16)
                        maker.left.right.equalToSuperview()
                        maker.height.equalTo(self.cellAllHeight-114+114.fit).priority(.high)
                        maker.bottom.equalTo(-12)
                    }
                } else {
                    self.moreLabelView.isHidden = true
                    self.collectionView.snp.remakeConstraints { (maker) in
                        maker.top.left.right.equalToSuperview()
                        maker.height.equalTo(self.cellAllHeight-114+114.fit).priority(.high)
                        maker.bottom.equalTo(-12)
                    }
                }
                self.collectionView.reloadData()
            }
        }
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(self.cellAllHeight-114+114.fit).priority(.high)
            maker.bottom.equalTo(-12)
        }
        self.contentView.addSubview(moreLabelView)
    }
    
    lazy var moreLabelView: StoreLabelMoreView = {
        let moreLabelView = StoreLabelMoreView()
        moreLabelView.isHidden = true
        return moreLabelView
    }()
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: StoreBlockbusterMoreSubGoodCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = UIColor.clear
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
        return collectionView
    }()
}

extension StoreBlockbusterMoreCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreBlockbusterMoreSubGoodCell.self, for: indexPath)
        if let goodsModels = self.goodsList {
            cell.config(model: goodsModels[indexPath.item])
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        let count =  self.goodsList?.count ?? 0
        if count >= 3 {
            return 10
        } else {
            return 14
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodsModels = self.goodsList {
            let goodsModel = goodsModels[indexPath.row]
            
            let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "镜像店常规店店铺页")
            QLink.linkGoodsVC(from: vcModel)
            
            
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let count =  self.goodsList?.count ?? 0
        if count >= 3 {
            return CGSize(width: 150.fit, height: self.cellAllHeight-114+114.fit)
        } else {
            return CGSize(width: (QWidthScreen-32-14)/2.0, height: self.cellAllHeight-114+114.fit)
        }
    }
}

class StoreBlockbusterMoreSubGoodCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    func viewLayout() {
        self.contentView.addSubview(self.containerBGView)
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.containerView)
        self.containerView.addSubview(self.coverImageView)
        self.containerView.addSubview(self.titleLabel)
        self.containerView.addSubview(self.authorLabel)
        self.containerView.addSubview(self.priceLabel)
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.containerView.addSubview(self.activityDisplayLableView)
        self.containerView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        self.containerBGView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(56)
        }
        
        self.coverImageView.snp.makeConstraints { maker in
            maker.top.equalTo(0)
            maker.left.equalTo(12)
            maker.height.equalTo(114.fit)
            maker.width.equalTo(82.fit)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.trailing.equalTo(-12)
            maker.leading.equalTo(16)
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(16)
        }
        
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(authorLabel.snp.bottom).offset(4)
        }
        
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(2)
        }
    }
    
    func config(model: GoodsResultModel) {
        self.titleLabel.text = model.appShowName
        //self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
            self.authorLabel.text = model.authorDisplayText
            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
        } else {
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            // 非书商品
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
        }
        
        self.activityDisplayLableView.models = model.goodsActivityDTOS
        if let activityCount = self.activityDisplayLableView.models?.count, activityCount > 0 {
            self.activityDisplayLableView.isHidden = false
        } else {
            self.activityDisplayLableView.isHidden = true
        }
    }
    
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .clear
    }
    
    
    lazy var containerBGView = UIView().then { view in
        view.cornerRadius = 2.0
        view.backgroundColor = .xF5F5F5
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .black
        label.text = "唐朝穿越指南"
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
    }
    
    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
    }
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow1
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
