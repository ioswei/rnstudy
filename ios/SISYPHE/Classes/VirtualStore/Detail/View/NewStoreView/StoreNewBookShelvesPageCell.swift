//
//  StoreNewBookShelvesPageCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewCell
import class RxSwift.DisposeBag
import let SiSYPHEBase.QWidthScreen
import UIKit

import class SiSYPHEUIKit.FSPagerView


class StoreNewBookShelvesPageCell: FSPagerViewCell {
    var toolBarStyle: StoreToolBarStyle = .conventional
    let kCardMagin: CGFloat = 24
    var disposeBag = DisposeBag()
    public override init(frame: CGRect) {
        super.init(frame: frame)
        self.commonInit()
    }
    
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        self.commonInit()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = 16
        layout.minimumLineSpacing = 22
        layout.sectionInset = UIEdgeInsets(top: 20, left: 20, bottom: 0, right: 20)
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor.adapterColor("#F5F5F5")
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: StoreNewBookGoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        collectionView.si.viewRadius(4)
        return collectionView
    }()
    
    
    func commonInit() {
        self.clipsToBounds = true
        textLabel?.isHidden = true
        textLabel?.superview?.isHidden = true
        imageView?.removeSubviews()
        
        self.contentView.backgroundColor = UIColor.white
        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(12)
            maker.bottom.equalTo(-20)
        }
        
    }
    
    var goodsList: [GoodsResultModel]? {
        didSet {
            if let goodsList = self.goodsList {
                GoodsResultModel.checkGoodsGroupIsActivity(goodsList)
            }
            self.collectionView.reloadData()
        }
    }
}

extension StoreNewBookShelvesPageCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreNewBookGoodsCell.self, for: indexPath)
        if let goodLists = self.goodsList {
            let goods = goodLists[indexPath.item]
            cell.config(model: goods)
            
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodLists = self.goodsList {
            let goods = goodLists[indexPath.item]
            var page_Pvar = "镜像店常规店店铺页"
            if self.toolBarStyle == .travelCustom {
                page_Pvar = "镜像店旅行店店铺页"
            }
            
            
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: page_Pvar, stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
            
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        guard let goods = self.goodsList?[indexPath.item] else { return .zero }
        return StoreNewBookGoodsCell.cellSize(model: goods)
    }
}


class StoreNewBookGoodsCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.addSubviews([self.coverImageView])
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.coverImageView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(124.0 / 84.0)
        }
        
        self.contentView.addSubviews([self.titleLabel, self.priceLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(8)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(2)
        }
        
        self.contentView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.coverImageView)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(4)
        }
    }
    
    func config(model: GoodsResultModel, _ alignment: NSTextAlignment = .left) {
        self.coverImageMarkView.image = StoreBestSalesCell.filterCategoryCodeImage(categoryCode: model.showCategoryCode ?? "")
        self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
        self.describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
        self.describeLabel.text = model.operatorAdvertise ?? ""
        self.titleLabel.text = model.appShowName
        if model.spuType == 1 || model.spuType == 4{
            let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
            attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attributedPrice
        } else {
            let price = "¥ \(model.minSalePrice.priceString)"
            let attributedPrice = NSMutableAttributedString(string: price)
            attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attributedPrice
        }
        
        self.activityDisplayLableView.models = model.goodsActivityDTOS
        if let activityCount = self.activityDisplayLableView.models?.count, activityCount > 0 {
            self.activityDisplayLableView.isHidden = false
        } else {
            self.activityDisplayLableView.isHidden = true
        }
        if alignment == .center {
            self.titleLabel.textAlignment = .center
            self.describeLabel.textAlignment = .center
            self.priceLabel.textAlignment = .center
        } else {
            self.titleLabel.textAlignment = .left
            self.describeLabel.textAlignment = .left
            self.priceLabel.textAlignment = .left
        }
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
        shadowBaseView.addSubviews([self.coverImageMarkView])
        self.coverImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }
    }
    
    lazy var describeView = UIView().then { view in
        view.backgroundColor = UIColor.x666666.withAlphaComponent(0.4)
        view.si.viewRadius(4)
        view.isHidden = true
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "唐朝穿越指南"
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
    }
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow1
    }
    
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    lazy var coverImageMarkView = UIImageView()
    class func cellSize(model: GoodsResultModel) -> CGSize {
        let width = (QWidthScreen - 48 - 40 - 32) / 3.0 - 0.5
        var height = width * (124.0 / 84.0) + 54
        height += 14 //定高，有活动没活动一样高 14商品活动高度
        return CGSize(width: width, height: height)
    }
    
    class func travelCustomCellSize(_ model: GoodsResultModel = GoodsResultModel()) -> CGSize {
        let width: CGFloat = kTravelTopicGoodsWidth.fit
        var height = width * (124.0 / width) + 54
        height += 14 //定高，有活动没活动一样高 14商品活动高度
        return CGSize(width: width, height: height)
    }
}
