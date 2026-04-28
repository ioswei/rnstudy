//
//  TravelCustomBestSalesCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView


class TravelCustomBestSalesCell: BaseCell {
    
    let defaultContentLblText  = "近期本店最受欢迎的头部畅销书"
    var pagerCollectionView: UICollectionView?
    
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
            maker.top.equalTo(0)
            maker.height.equalTo(24)
            maker.left.right.equalToSuperview()
        }
        self.contentView.addSubview(self.goodsListView)
        self.goodsListView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(contentLbl.snp.bottom)
            maker.height.equalTo(250-100+100.fit)
        }
        self.contentView.addSubview(self.moreLabelView)
        self.moreLabelView.snp.remakeConstraints { maker in
            maker.top.equalTo(goodsListView.snp.bottom).offset(0)
            maker.left.right.bottom.equalToSuperview()
            maker.height.equalTo(24)
        }
        
        let _ = goodsListView.subviews.first {[weak self] view in
            guard let self = self else { return false}
            let subView = view.subviews.first { view in
                return view.isKind(of: UICollectionView.self)
            }
            
            if let subView = (subView as? UICollectionView){
                self.pagerCollectionView = subView
                return true
            }
            return false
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
        view.font = .xThin(12)
        view.numberOfLines = 0
        view.textColor = UIColor.x7A7A7A
        view.text = defaultContentLblText
        view.textAlignment = .center
        view.verticalAlignment = .VerticalAlignmentMiddle
        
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
            
            
            let attributedText = NSAttributedString(string: itemModel?.subTitle ?? defaultContentLblText,
                                                    attributes: [NSAttributedString.Key.kern: 1])
            self.contentLbl.attributedText = attributedText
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
    
    func updateCell(cell: StoreBestSalesGoodsCell, pagerView: FSPagerView) {
        if cell.tag == pagerView.currentIndex {
            cell.titleLabel.textColor = UIColor.black
        } else {
            cell.titleLabel.textColor = UIColor.adapterColor("#7A7A7A")
        }
    }
    
    
}

extension TravelCustomBestSalesCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: StoreBestSalesGoodsCell.description(), at: index) as? StoreBestSalesGoodsCell ?? StoreBestSalesGoodsCell()
        if let goodsModel = self.goodsList?[index] {
            cell.config(model: goodsModel)
            cell.tag = index
            self.updateCell(cell: cell, pagerView: pagerView)
        }
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        defer {
            pagerView.deselectItem(at: index, animated: false)
        }
        if let goodLists = self.goodsList {
            let goods = goodLists[index]
            
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店旅行店店铺页", stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: vcModel)
            
        }
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        self.hidddenLable()
        if let collectionView = self.pagerCollectionView {
            for cell in collectionView.visibleCells {
                if let cell = cell as? StoreBestSalesGoodsCell {
                    self.updateCell(cell: cell, pagerView: pagerView)
                }
            }
        }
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
                    activityView?.isHidden = true
                    priceLable?.isHidden = true
                    nameLable?.isHidden = true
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
