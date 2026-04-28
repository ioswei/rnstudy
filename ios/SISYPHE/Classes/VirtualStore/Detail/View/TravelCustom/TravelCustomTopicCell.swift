//
//  TravelCustomTopicCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit
import SwifterSwift
import class SiSYPHEUIKit.FSPagerView


class TravelCustomTopicCell: BaseCell {
    
    var goodsList: [TravelGoodsListData] = []
    var pagerViewOffSetX:CGFloat = -180 * UIScreen.main.bounds.width / 375
    lazy var topMarkIMGView = UIImageView.init(image: R.image.store_travel_topic_topMark())
    lazy var bottomMarkIMGView = UIImageView.init(image: R.image.store_travel_topic_bottomMark())
    lazy var bgContentIMGView = UIImageView.init(image: R.image.store_travel_topic_bg())
    lazy var scaleContentView = UIView().then { view in
        view.backgroundColor = UIColor.clear
    }
    
    override var model: Any? {
        didSet {
            if let itemModel = model as? [TravelGoodsListData], itemModel.count > 0 {
                self.goodsList.removeAll()
                self.goodsList = itemModel
                self.pageView.reloadData()
                self.goodsListView.reloadData()
            }
        }
    }
    
    override func viewLayout() {
        self.contentView.addSubview(scaleContentView)
        scaleContentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(21)
            make.height.equalTo(50)
        }
        
        scaleContentView.addSubview(bgContentIMGView)
        bgContentIMGView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        scaleContentView.addSubview(pageView)
        pageView.snp.makeConstraints { make in
            make.top.bottom.right.equalToSuperview()
            make.left.equalTo(pagerViewOffSetX)
            
        }
        
        scaleContentView.addSubview(bottomLineView)
        bottomLineView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
        scaleContentView.addSubview(topMarkIMGView)
        topMarkIMGView.snp.makeConstraints { make in
            make.top.equalTo(-4)
            make.left.equalTo(93*UIScreen.main.bounds.width / 375)
            make.width.equalTo(10)
            make.height.equalTo(15)
        }
        
        scaleContentView.addSubview(bottomMarkIMGView)
        bottomMarkIMGView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.centerX.equalTo(topMarkIMGView)
            make.width.equalTo(13)
            make.height.equalTo(14)
        }
        
        scaleContentView.layer.addSublayer(leftMaskLayer)
        scaleContentView.layer.addSublayer(rightMakLayer)
        
        //==============================
        self.contentView.addSubview(self.goodsListView)
        self.goodsListView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(scaleContentView.snp.bottom).offset(4)
            maker.height.equalTo(kGoodListHeight)
            maker.bottom.equalToSuperview()
        }
        
        
    }
    
    lazy var bottomLineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#B9B9B9",0.44)
    }
    
    lazy var leftMaskLayer = CAGradientLayer().then {
        
        $0.colors = [UIColor(red: 0.89, green: 0.89, blue: 0.89, alpha: 0.00).cgColor, UIColor(red: 0.95, green: 0.95, blue: 0.95, alpha: 0.00).cgColor, UIColor(red: 1, green: 1, blue: 1, alpha: 1.00).cgColor]
        $0.locations = [0, 0, 1]
        $0.startPoint = CGPoint(x: 1.00, y: 0.62)
        $0.endPoint = CGPoint(x: 0.09, y: 0.62)
    }
    
    lazy var rightMakLayer =  CAGradientLayer().then {
        
        $0.colors = [UIColor(red: 0.89, green: 0.89, blue: 0.89, alpha: 0.00).cgColor, UIColor(red: 0.95, green: 0.95, blue: 0.95, alpha: 0.00).cgColor, UIColor(red: 1, green: 1, blue: 1, alpha: 1.00).cgColor]
        $0.locations = [0, 0, 1]
        $0.startPoint = CGPoint(x:0.07 , y: 0.62)
        $0.endPoint = CGPoint(x:1.00, y: 0.62)
    }
    let kGoodListHeight: CGFloat = 263 + 33
    lazy var goodsListView = FSPagerView().then { pagerView in
        pagerView.tag = 1
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        let itemWidth = QWidthScreen - 48
        pagerView.itemSize = CGSize(width: itemWidth, height: kGoodListHeight)
        pagerView.register(TravelCustomTopicBookPageCell.self, forCellWithReuseIdentifier: "TravelCustomTopicBookPageCell")
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.backgroundColor = UIColor.white.withAlphaComponent(0.27)
        
        let former = SISFSPagerViewTransformer(type: .linear)
        former.minimumScale = 0.9
        former.minimumAlpha = 1
        pagerView.transformer = former
    }
    
    lazy var pageView = FSPagerView().then { (pagerView) in
        pagerView.tag = 0
        pagerView.backgroundColor = .clear
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        pagerView.register(TravelCustomTopicScaleCell.self, forCellWithReuseIdentifier: "TravelCustomTopicScaleCell")
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.itemSize = CGSize(width: 95 * UIScreen.main.bounds.width / 375, height: 50)
    }
    
    
    override func layoutSubviews() {
        super.layoutSubviews()
        leftMaskLayer.frame = CGRect(x: 0, y: 0, width: 50, height: 50)
        rightMakLayer.frame = CGRect(x: UIScreen.main.bounds.width - 50, y: 0, width: 50, height: 50)
    }
    
    func updateCell(cell: TravelCustomTopicScaleCell, pagerView: FSPagerView) {
        if cell.tag == pagerView.currentIndex {
            cell.nameLbl.font = .xMedium(16)
            cell.nameLbl.textColor = UIColor.adapterColor("#232033",0.90)
        } else {
            cell.nameLbl.font = .xLight(13)
            cell.nameLbl.textColor = UIColor.adapterColor("#7D7D7D")
        }
    }
    
    
}


extension TravelCustomTopicCell: FSPagerViewDataSource, FSPagerViewDelegate {
    public func numberOfItems(in pagerView: FSPagerView) -> Int {
        if pagerView.tag == 0 {
            return self.goodsList.count
        } else {
            return self.goodsList.count
        }
        
    }
    
    public func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        if pagerView.tag == 0 {
            let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "TravelCustomTopicScaleCell", at: index) as? TravelCustomTopicScaleCell ?? TravelCustomTopicScaleCell()
            cell.tag = index
            let model = goodsList[index]
            cell.nameLbl.text =  model.topicName
            self.updateCell(cell: cell, pagerView: pagerView)
            return cell
        } else {
            let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "TravelCustomTopicBookPageCell", at: index) as? TravelCustomTopicBookPageCell ?? TravelCustomTopicBookPageCell()
            cell.travelModel = goodsList[index]
            return cell
        }
        
    }
    
    // MARK:- FSPagerView Delegate
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        
        self.pageView.deselectItem(at: index, animated: true)
        self.pageView.scrollToItem(at: index, animated: true)
        
        self.goodsListView.deselectItem(at: index, animated: true)
        self.goodsListView.scrollToItem(at: index, animated: true)
    }
    
    
    
    func pagerViewDidScroll(_ pagerView: FSPagerView){
        
        for index in 0..<goodsList.count {
            
            if let customCell = pagerView.cellForItem(at: index) as? TravelCustomTopicScaleCell {
                self.updateCell(cell: customCell, pagerView: pagerView)
            }
        }
        
    }
    
    func pagerViewWillEndDragging(_ pagerView: FSPagerView, targetIndex: Int) {
        //        self.pageControl.currentPage = targetIndex
        self.pageView.deselectItem(at: targetIndex, animated: true)
        self.pageView.scrollToItem(at: targetIndex, animated: true)
        
        self.goodsListView.deselectItem(at: targetIndex, animated: true)
        self.goodsListView.scrollToItem(at: targetIndex, animated: true)
    }
    
    func pagerViewDidEndScrollAnimation(_ pagerView: FSPagerView) {
        //        self.pageControl.currentPage = pagerView.currentIndex
    }
}
