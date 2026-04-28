//
//  StoreBestSalesCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewLayoutAttributes
import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView


class SISBestSalesTransformer: FSPagerViewTransformer {
    
    open override func proposedInteritemSpacing() -> CGFloat {
        guard let _ = self.pagerView else {
            return 0
        }
        if self.type == .linear {
            
            if ShareData.instance.toolBarStyle == .travelCustom {
                return 6
            } else {
                return 2
            }
            
        } else {
            return super.proposedInteritemSpacing()
        }
    }
    
    open override func applyTransform(to attributes: FSPagerViewLayoutAttributes) {
        guard self.pagerView != nil else { return }
        let position = attributes.position
        if self.type == .linear {
            let childMinimumAlpha: CGFloat = 1.0
            let childMinimumScale: CGFloat = 1.0 - 80.0/100.0
            let scale = max(1 - childMinimumScale * abs(position), childMinimumScale)
            let transform = CGAffineTransform(scaleX: scale, y: scale)
            attributes.transform = transform
            let alpha = (childMinimumAlpha + (1-abs(position))*(1-childMinimumAlpha))
            attributes.alpha = alpha
            let zIndex = (1-abs(position)) * 10
            attributes.zIndex = Int(zIndex)
        }
    }
}

class StoreBestSalesCell: BaseCell {
    
    override func mounted() {
        self.moreLabelView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            self?.delegate?.action?(model: self?.model)
        }).disposed(by: rx.disposeBag)
    }
    
    override func viewLayout() {
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.contentLbl)
        self.contentLbl.snp.makeConstraints { maker in
            maker.top.equalTo(-6)
            maker.height.equalTo(24)
            maker.left.right.equalToSuperview()
        }
        self.contentView.addSubview(self.moreLabelView)
        self.moreLabelView.snp.remakeConstraints { maker in
            maker.top.equalTo(contentLbl.snp.bottom).offset(3)
            maker.left.right.equalToSuperview()
            maker.height.equalTo(24)
        }
        self.contentView.addSubview(self.goodsListView)
        self.goodsListView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(moreLabelView.snp.bottom)
            maker.height.equalTo(250-100+100.fit)
            maker.bottom.equalTo(0)
        }
        
    }
    
    lazy var goodsListView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        if ShareData.instance.toolBarStyle == .travelCustom {
            pagerView.interitemSpacing = 16
        } else {
            pagerView.interitemSpacing = 10
        }
        pagerView.decelerationDistance = 1
        pagerView.itemSize = CGSize(width: 100.fit, height: 250 - 100 + 100.fit)
        pagerView.register(StoreBestSalesGoodsCell.self, forCellWithReuseIdentifier: StoreBestSalesGoodsCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.backgroundColor = UIColor.white.withAlphaComponent(0.24)
        
        let former = SISBestSalesTransformer(type: .linear)
        pagerView.transformer = former
    }
    
    lazy var contentLbl: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(12)
        view.numberOfLines = 0
        view.textColor = UIColor.x7A7A7A
        view.text = "近期本店最受欢迎的头部畅销书"
        view.textAlignment = .center
        view.verticalAlignment = VerticalAlignment.VerticalAlignmentMiddle
        
        return view
    }()
    
    lazy var moreLabelView: StoreLabelMoreView = {
        let moreLabelView = StoreLabelMoreView()
        return moreLabelView
    }()
    
    private var goodsList: [GoodsResultModel]? {
        didSet {
            if goodsList != oldValue {
                DispatchQueue.main.async {
                    self.goodsListView.reloadData()
                    DispatchQueue.main.asyncAfter(deadline: .now()+0.05, execute: {
                        self.hidddenLable()
                    })
                }
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let itemModel = model as? StoreInfoLayoutItemModel {
                self.itemModel = itemModel
            }
        }
    }
    
    var itemModel: StoreInfoLayoutItemModel? {
        didSet {
            self.goodsList = itemModel?.goodsList
            self.contentLbl.text = itemModel?.subTitle
            self.bind()
        }
    }
    
    override func bind() {
        self.itemModel?.isUIRefresh.bind { [weak self] (flag) in
            guard let self = self else { return }
            if flag {
                self.goodsList = self.itemModel?.goodsList
                self.itemModel?.isUIRefresh.accept(false)
            }
        }.disposed(by: self.rx.disposeBag)
    }
}

extension StoreBestSalesCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: StoreBestSalesGoodsCell.description(), at: index) as? StoreBestSalesGoodsCell ?? StoreBestSalesGoodsCell()
        if let goodsModel = self.goodsList?[index] {
            cell.config(model: goodsModel)
        }
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        defer {
            pagerView.deselectItem(at: index, animated: false)
        }
        if let goodLists = self.goodsList {
            let goods = goodLists[index]
            
            
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店常规店店铺页", stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
            
        }
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        self.hidddenLable()
    }
    
    func pagerViewDidEndDecelerating(_ pagerView: FSPagerView) {
        self.hidddenLable()
    }
    
    func hidddenLable(enddecelerating: Bool = true) {
        if let visibleCells = (self.goodsListView.subviews.first?.subviews.first as? UICollectionView)?.visibleCells {
            visibleCells.forEach { cell in
                let childPoint =  cell.si.zhmfPositionInScreen()
                let activityView = cell.subviews.first?.viewWithTag(6666) as? ActivityDisplayLableView
                let priceLable = cell.subviews.first?.viewWithTag(9999)
                let maskView = cell.subviews.first?.viewWithTag(8888)
                let nameLable = cell.subviews.first?.viewWithTag(7777)
                let coverImageView = cell.subviews.first?.viewWithTag(3333)
                let coverLeftImageView = cell.subviews.first?.viewWithTag(4444)
                let coverRightImageView = cell.subviews.first?.viewWithTag(5555)
                if childPoint.x <= 0 ||  childPoint.x + 34.fit > QWidthScreen {
                    priceLable?.isHidden = true
                    nameLable?.isHidden = true
                    activityView?.isHidden = true
                    maskView?.isHidden = false
                    UIView.animate(withDuration: 0.1) {
                        coverImageView?.alpha = 0
                        if  childPoint.x <= -34.fit {
                            coverLeftImageView?.alpha = 1
                            coverRightImageView?.alpha = 0
                        } else {
                            coverLeftImageView?.alpha = 0
                            coverRightImageView?.alpha = 1
                        }
                    }
                } else {
                    let scale =  1.0 + 1.0 - cell.transform.a
                    priceLable?.transform = CGAffineTransform(scaleX: scale, y: scale)
                    nameLable?.transform = CGAffineTransform(scaleX: scale, y: scale)
                    activityView?.transform = CGAffineTransform(scaleX: scale, y: scale)
                    
                    priceLable?.transform =  (priceLable?.transform.translatedBy(x: (1.0 - cell.transform.a)*cell.frame.width/2.0, y: 0))!
                    nameLable?.transform = (nameLable?.transform.translatedBy(x: (1.0 - cell.transform.a)*cell.frame.width/2.0, y: 0))!
                    activityView?.transform = (activityView?.transform.translatedBy(x: (1.0 - cell.transform.a)*cell.frame.width/2.0, y: (scale-1)/0.2*4))!
                    let imageWidth = coverImageView?.frame.width ?? 0.0
                    activityView?.storeBestSalesImageWidth = imageWidth - (imageWidth * (1.0 - cell.transform.a))
                    activityView?.isHidden = false
                    priceLable?.isHidden = false
                    nameLable?.isHidden = false
                    maskView?.isHidden = true
                    coverImageView?.alpha = 1
                    coverLeftImageView?.alpha = 0
                    coverRightImageView?.alpha = 0
                }
            }
        }
    }
}

class StoreBestSalesGoodsCell: FSPagerViewCell {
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
        self.contentView.layer.shadowPath = UIBezierPath(rect: self.contentView.bounds).cgPath
    }
    
    func viewLayout() {
        self.contentView.layer.shadowColor = UIColor.white.withAlphaComponent(0.24).cgColor
        self.contentView.layer.shadowRadius = 8
        self.contentView.layer.shadowOpacity = 0.75
        self.contentView.layer.shadowOffset = CGSize(width: 0, height: 4)
        self.contentView.clipsToBounds = false
        self.contentView.addSubviews([self.coverImageView, self.coverLeftImageView, self.coverRightImageView])
        self.coverImageView.addSubview(self.advanceBuyLabel)
        self.coverImageView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(16)
            maker.height.equalTo(self.coverImageView.snp.width).multipliedBy(150.0 / 100.0)
        }
        self.coverLeftImageView.snp.makeConstraints { maker in
            maker.size.equalTo(coverImageView)
            maker.left.equalTo(coverImageView.snp.left).offset(34.fit)
            maker.centerY.equalTo(coverImageView)
        }
        
        self.coverRightImageView.snp.makeConstraints { maker in
            maker.size.equalTo(coverImageView)
            maker.left.equalTo(coverImageView.snp.left).offset(-34.fit)
            maker.centerY.equalTo(coverImageView)
        }
        
        self.contentView.addSubviews([self.titleLabel, self.priceLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalTo(-10)
            maker.height.equalTo(24)
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(10)
        }
        
        self.priceLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalTo(-10)
            maker.top.equalTo(self.titleLabel.snp.bottom)
        }
        
        self.contentView.insertSubview(self.bottomShadowView, belowSubview: self.coverImageView)
        self.bottomShadowView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.height.equalTo(8.fit)
            maker.bottom.equalTo(coverImageView.snp.bottom).offset(3.fit)
        }
        if ShareData.instance.toolBarStyle == .travelCustom {
            self.bottomShadowView.isHidden = true
            self.coverImageView.style = ImageShadowBaseViewStyle.travelCustom.shadowLayerType
        }else {
            self.bottomShadowView.isHidden = false
        }
        self.contentView.addSubview(self.maskLayerView)
        self.maskLayerView.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(-34.fit)
            maker.right.equalTo(34.fit)
        }
        
        self.contentView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.coverImageView)
            maker.height.equalTo(14)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(2)
        }
    }
    
    func config(model: GoodsResultModel) {
        self.exp_loadImagePath(path: model.appImgUrl ?? "", code: model.showCategoryCode ?? "", spuType: model.spuType)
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
    }
    
    private func exp_loadImagePath(path: String, code: String = "", spuType: Int = 1) {
        if spuType == 1 || spuType == 4{
            self.coverImageView.exp_loadImagePath(path: path, placeholder: R.image.store_goods_pld())
            self.coverLeftImageView.exp_loadImagePath(path: path, placeholder: R.image.store_goods_pld())
            self.coverRightImageView.exp_loadImagePath(path: path, placeholder: R.image.store_goods_pld())
        } else {
            self.coverImageView.exp_loadImagePath(path: path)
            self.coverLeftImageView.exp_loadImagePath(path: path)
            self.coverRightImageView.exp_loadImagePath(path: path)
        }
        self.coverImageMarkView.image = StoreBestSalesCell.filterCategoryCodeImage(categoryCode: code)
        self.coverLeftImageMarkView.image = StoreBestSalesCell.filterCategoryCodeImage(categoryCode: code)
        self.coverRightImageMarkView.image = StoreBestSalesCell.filterCategoryCodeImage(categoryCode: code)
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.tag = 3333
        shadowBaseView.style = ImageShadowBaseViewStyle.storeDetail.shadowLayerType
        
        let shadowMaskImageView = UIImageView()
        shadowMaskImageView.image = R.image.store_best_coverImageshadow()
        shadowBaseView.addSubview(shadowMaskImageView)
        shadowMaskImageView.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
        }
        
        shadowBaseView.addSubviews([self.coverImageMarkView])
        self.coverImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }
    }
    
    lazy var coverLeftImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.alpha = 0
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.tag = 4444
        
        let shadowMaskImageView = UIImageView()
        shadowMaskImageView.image = R.image.store_best_coverImageshadow()
        shadowBaseView.addSubview(shadowMaskImageView)
        shadowMaskImageView.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
        }
        
        shadowBaseView.addSubviews([self.coverLeftImageMarkView])
        self.coverLeftImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }
    }
    
    lazy var coverRightImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.alpha = 0
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.tag = 5555
        
        let shadowMaskImageView = UIImageView()
        shadowMaskImageView.image = R.image.store_best_coverImageshadow()
        shadowBaseView.addSubview(shadowMaskImageView)
        shadowMaskImageView.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
        }
        
        shadowBaseView.addSubviews([self.coverRightImageMarkView])
        self.coverRightImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }
    }
    
    lazy var titleLabel = SISLabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.verticalAlignment = .VerticalAlignmentMiddle
        label.tag = 7777
        label.text = "唐朝穿越指南"
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
        label.tag = 9999
    }
    
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow1
        label.tag = 6666
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    lazy var coverLeftImageMarkView = UIImageView()
    lazy var coverRightImageMarkView = UIImageView()
    lazy var coverImageMarkView = UIImageView()
    lazy var maskLayerView = UIView().then { maskView in
        maskView.backgroundColor = .white
        maskView.alpha = 0.75
        maskView.tag = 8888
        maskView.isHidden = true
    }
    
    lazy var bottomShadowView = UIImageView().then { view in
        view.image = R.image.store_best_coverbottom()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
    }
}

extension StoreBestSalesCell {
    static  func filterCategoryCodeImage(categoryCode: String) -> UIImage? {
        if categoryCode == "A3" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_shenghuo_black()
            }
            return R.image.store_mark_shenghuo()
        }
        if categoryCode == "A9" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_xinlixinling_black()
            }
            return R.image.store_mark_xinlixinling()
        }
        if categoryCode == "A2" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_wenxue_black()
            }
            return R.image.store_mark_wenxue()
        }
        if categoryCode == "A4" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_yishu_black()
            }
            return R.image.store_mark_yishu()
        }
        if categoryCode == "A5" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_sheji_black()
            }
            return R.image.store_mark_sheji()
        }
        if categoryCode == "A8" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_jijiguanli_black()
            }
            return R.image.store_mark_jijiguanli()
        }
        if categoryCode == "A7" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_keji_black()
            }
            return R.image.store_mark_keji()
        }
        if categoryCode == "A6" {
            if ShareData.instance.toolBarStyle == .travelCustom {
                return R.image.store_mark_sheke_black()
            }
            return R.image.store_mark_sheke()
        }
        return nil
    }
    
}

