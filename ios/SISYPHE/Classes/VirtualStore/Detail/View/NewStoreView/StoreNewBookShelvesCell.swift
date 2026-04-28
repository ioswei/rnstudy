//
//  StoreNewBookShelvesCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView


class StoreNewBookShelvesCell: BaseCell {
    
    let defaultContentLblText = "最近到店上架的各类新书"
    var toolBarStyle: StoreToolBarStyle = .conventional
    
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
        
        self.contentView.addSubview(self.moreLabelView)
        self.moreLabelView.snp.remakeConstraints { maker in
            maker.top.equalTo(contentLbl.snp.bottom).offset(3)
            maker.left.right.equalToSuperview()
            maker.height.equalTo(24)
        }
        
        self.contentView.addSubview(self.goodsListView)
        self.goodsListView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(moreLabelView.snp.bottom).offset(5)
            maker.height.equalTo(462.fit+12+26-20)
        }
        
        self.contentView.addSubview(self.pageControl)
        
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(6)
            maker.top.equalTo(goodsListView.snp.bottom).offset(5)
            maker.bottom.equalTo(-14)
        }
    }
    
    lazy var goodsListView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        let itemWidth = QWidthScreen - 48
        pagerView.itemSize = CGSize(width: itemWidth, height: 462.fit+12+26-20)
        pagerView.register(StoreNewBookShelvesPageCell.self, forCellWithReuseIdentifier: StoreNewBookShelvesPageCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.backgroundColor = UIColor.white
        
        let former = SISFSPagerViewTransformer(type: .linear)
        former.minimumScale = 0.9
        former.minimumAlpha = 1
        pagerView.transformer = former
    }
    
    lazy var pageControl = FSPageControl().then { (control) in
        control.hidesForSinglePage = true
        control.contentHorizontalAlignment = .center
        control.currentPage = 0
        control.numberOfPages = 1
        control.itemSpacing = 10
        control.interitemSpacing = 10
        control.setPath(UIBezierPath.init(roundedRect: .init(x: 0, y: 0, width: 6, height: 6), cornerRadius: 3), for: .normal)
        control.setPath(UIBezierPath.init(roundedRect: .init(x: 0, y: 0, width: 6, height: 6), cornerRadius: 3), for: .selected)
        control.setFillColor(UIColor.adapterColor("#06742C"), for: .selected)
        control.setFillColor(UIColor.adapterColor("#F2F2F2"), for: .normal)
    }
    
    lazy var contentLbl: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(12)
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
    
    override var model: Any? {
        didSet {
            if let itemModel = model as? StoreInfoLayoutItemModel {
                self.itemModel = itemModel
            }
        }
    }
    
    private var goodsList: [[GoodsResultModel]]? {
        didSet {
            if goodsList != oldValue {
                DispatchQueue.main.async {
                    self.pageControl.numberOfPages = self.goodsList?.count ?? 0
                    self.pageControl.currentPage = 0
                    self.goodsListView.reloadData()
                }
            }
        }
    }
    
    private var itemModel: StoreInfoLayoutItemModel? {
        didSet {
            self.loadGoodsList()
            
            if ShareData.instance.toolBarStyle == .travelCustom {
                self.contentLbl.font = .xThin(12)
                let attributedText = NSAttributedString(string: itemModel?.subTitle ?? defaultContentLblText,
                                                        attributes: [NSAttributedString.Key.kern: 1])
                self.contentLbl.attributedText = attributedText
            } else {
                self.contentLbl.font = .xRegular(12)
                self.contentLbl.text = itemModel?.subTitle
            }
            
            self.bind()
        }
    }
    
    private func loadGoodsList() {
        if  let goods = itemModel?.goodsList {
            var goodsList = [[GoodsResultModel]]()
            goods.forEach(slice: 6) { groupedGoods in
                goodsList.append(groupedGoods)
            }
            self.goodsList = goodsList
        }
    }
    
    internal override func bind() {
        self.itemModel?.isUIRefresh.bind { [weak self] (flag) in
            guard let self = self else { return }
            if flag {
                self.loadGoodsList()
                self.itemModel?.isUIRefresh.accept(false)
            }
        }.disposed(by: self.rx.disposeBag)
    }
}

extension StoreNewBookShelvesCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: StoreNewBookShelvesPageCell.description(), at: index) as? StoreNewBookShelvesPageCell ?? StoreNewBookShelvesPageCell()
        cell.toolBarStyle = self.toolBarStyle
        if let childList = self.goodsList?[index] {
            cell.goodsList = childList
        }
        return cell
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if self.pageControl.currentPage != pagerView.currentIndex {
            self.pageControl.currentPage = pagerView.currentIndex
        }
    }
}
