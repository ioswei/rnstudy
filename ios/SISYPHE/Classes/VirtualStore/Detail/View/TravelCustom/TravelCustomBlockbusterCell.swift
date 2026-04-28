//
//  TravelCustomBlockbusterCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit
import SwifterSwift


class TravelCustomBlockbusterCell: BaseCell {
    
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
    
    private var goodsList: [GoodsResultModel]? {
        didSet {
            if let goodsList = self.goodsList {
                var layout = UICollectionViewFlowLayout()
                if goodsList.count >= 3 {
                    self.moreLabelView.isHidden = false
                    self.collectionView.snp.remakeConstraints { (maker) in
                        maker.top.left.right.equalToSuperview()
                        maker.height.equalTo(152)
                    }
                    self.moreLabelView.snp.remakeConstraints { maker in
                        maker.left.right.equalToSuperview()
                        maker.height.equalTo(24)
                        maker.top.equalTo(collectionView.snp.bottom).offset(8)
                        maker.bottom.equalTo(-12)
                    }
                    collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
                    layout = UICollectionViewFlowLayout()
                    layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
                    layout.minimumInteritemSpacing = 16
                } else {
                    self.moreLabelView.isHidden = true
                    self.collectionView.snp.remakeConstraints { (maker) in
                        maker.top.bottom.left.right.equalToSuperview()
                        maker.height.equalTo(152)
                    }
                    collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
                    layout = UICollectionViewFlowLayout()
                    layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
                    layout.minimumInteritemSpacing = 0
                }
                self.collectionView.collectionViewLayout = layout
                self.collectionView.reloadData()
            }
        }
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.left.top.right.bottom.equalToSuperview()
            maker.height.equalTo(152)
            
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
        collectionView.register(cellWithClass: TravelCustomSubBlockbusterCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = UIColor.clear
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
        return collectionView
    }()
}

extension TravelCustomBlockbusterCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: TravelCustomSubBlockbusterCell.self, for: indexPath)
        if let goodsModels = self.goodsList {
            cell.config(model: goodsModels[indexPath.item])
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodsModels = self.goodsList {
            let goodsModel = goodsModels[indexPath.row]
            
            let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "镜像店旅行店店铺页")
            QLink.linkGoodsVC(from: vcModel)
            
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let count =  self.goodsList?.count ?? 0
        if count >= 2 {
            return CGSize(width: QWidthScreen - 121, height: 152)
        } else {
            return CGSize(width: QWidthScreen - 32, height: 152)
        }
    }
    
}

class TravelCustomSubBlockbusterCell: UICollectionViewCell {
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
        self.shadowContainerView.layer.shadowPath = UIBezierPath(rect: self.shadowContainerView.bounds).cgPath
    }
    
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.shadowContainerView)
        self.contentView.addSubview(self.containerView)
        self.contentView.addSubview(self.coverImageView)
        self.containerView.addSubview(self.titleLabel)
        self.containerView.addSubview(self.authorLabel)
        self.containerView.addSubview(self.priceLabel)
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.containerView.addSubview(self.activityDisplayLableView)
        
        self.containerView.snp.makeConstraints { maker in
            maker.height.equalTo(105)
            maker.left.right.equalToSuperview()
            maker.top.equalTo(35)
        }
        
        self.shadowContainerView.snp.makeConstraints { maker in
            maker.edges.equalTo(containerView)
        }
        
        self.coverImageView.snp.makeConstraints { maker in
            maker.top.equalTo(0)
            maker.left.equalTo(kMargin)
            maker.height.equalTo(124)
            maker.width.equalTo(83)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(coverImageView)
            maker.left.equalTo(coverImageView.snp.right).offset(12)
            maker.right.equalTo(-kMargin)
        }
        
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(authorLabel.snp.bottom).offset(9)
        }
        
        self.layoutIfNeeded()
    }
    
    func updateLayout(isActivity: Bool = false) {
        if isActivity {
            self.activityDisplayLableView.isHidden = false
            self.titleLabel.snp.remakeConstraints { maker in
                maker.top.equalTo(2)
                maker.left.equalTo(coverImageView.snp.right).offset(12)
                maker.right.equalTo(-kMargin)
            }
            self.authorLabel.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.titleLabel)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(2)
            }
            self.priceLabel.snp.remakeConstraints { maker in
                maker.left.right.equalTo(self.titleLabel)
                maker.top.equalTo(authorLabel.snp.bottom).offset(24)
            }
        } else {
            self.activityDisplayLableView.isHidden = true
            self.titleLabel.snp.remakeConstraints { maker in
                maker.centerY.equalTo(coverImageView)
                maker.left.equalTo(coverImageView.snp.right).offset(12)
                maker.right.equalTo(-kMargin)
            }
            self.authorLabel.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.titleLabel)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
            }
            self.priceLabel.snp.remakeConstraints { maker in
                maker.left.right.equalTo(self.titleLabel)
                maker.top.equalTo(authorLabel.snp.bottom).offset(9)
            }
        }
    }
    
    func config(model: GoodsResultModel) {
        self.coverImageView.si.loadBookImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
        self.titleLabel.text = model.appShowName
        //self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.si.loadBookImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
            self.authorLabel.text = model.authorDisplayText
            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
        } else {
            // 非书商品
            self.coverImageView.si.loadBookImagePath(path: model.appImgUrl)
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
        self.updateLayout(isActivity: true)
    }
    
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.si.viewRadius(8)
    }
    
    lazy var shadowContainerView = UIView().then { (view) in
        view.backgroundColor = UIColor.clear
        view.addShadow(ofColor: UIColor.adapterColor("#DFDFDF", 0.6),
                       radius: 8,
                       offset: CGSize.zero,
                       opacity: 1)
    }
    
    lazy var coverImageView = ImageCommodityView().then { coverImageView in
        coverImageView.backgroundColor = .white
        coverImageView.si.viewRadius(4)
        coverImageView.image = R.image.store_goods_pld()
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
        label.style = .redBorderHeightLow
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
