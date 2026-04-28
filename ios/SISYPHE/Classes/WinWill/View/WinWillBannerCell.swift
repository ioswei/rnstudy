//
//  WinWillBannerCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then
import class SiSYPHEUIKit.FSPagerView


class WinWillBannerCell: UITableViewCell {
    
    class var height: CGFloat {
        let itemWidth = QWidthScreen - 40
        let itemHeight = itemWidth * (146.0 / 335.0)
        return itemHeight + 32
    }
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 5
        pagerView.isInfinite = true
        pagerView.interitemSpacing = 20
        let itemWidth = QWidthScreen - 40
        let itemHeight = itemWidth * (146.0 / 335.0)
        pagerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
        pagerView.register(FSPagerViewCell.self, forCellWithReuseIdentifier: FSPagerViewCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
    }
    
    lazy var pageControl = FSPageControl().then { (control) in
        control.hidesForSinglePage = true
        control.contentHorizontalAlignment = .center
        control.currentPage = 0
        control.numberOfPages = 6
        control.itemSpacing = 4
        control.interitemSpacing = 4
        control.setFillColor(.white, for: .normal)
        control.setFillColor(.xD7A462, for: .selected)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: -2, y: 0, width: 4, height: 4),
                                     cornerRadius: 2),
                        for: .normal)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: -4, y: 0, width: 8, height: 4),
                                     cornerRadius: 2),
                        for: .selected)
    }
    
    var bannerList: [Banner]?
    var jumpClosure: ((Int) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubview(self.bannerView)
        self.bannerView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
            maker.height.equalTo((QWidthScreen - 40) * (146.0 / 335.0))
        }
        
        self.contentView.addSubview(self.pageControl)
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(2)
            maker.bottom.equalToSuperview().offset(-24)
        }
    }
    
    func config(_ banners: [Banner]) {
        self.bannerView.isHidden = banners.count == 0
        if self.bannerList != banners {
            self.bannerList = banners
            self.pageControl.numberOfPages = banners.count
            self.pageControl.currentPage = 0
            self.bannerView.reloadData()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension WinWillBannerCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.bannerList?.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: FSPagerViewCell.description(), at: index)
        cell.contentView.cornerRadius = self.isKind(of: WinWillStoreActivityBannerCell.self) ? 0 : 10
        
        if let banner = self.bannerList?[index] {
            var path = banner.imgUrlList.first
            if path == nil {
                path = banner.imgUrl
            }
            cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
            cell.contentMode = .scaleAspectFill
        }
        return cell
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if self.pageControl.currentPage != pagerView.currentIndex {
            self.pageControl.currentPage = pagerView.currentIndex
        }
        
        
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        defer {
            pagerView.deselectItem(at: index, animated: false)
        }
        self.jumpClosure?(index)
    }
    
    func pagerView(_ pagerView: FSPagerView, willDisplay cell: FSPagerViewCell, forItemAt index: Int) {
        if index < self.bannerList?.count ?? 0 {
            if let banner = self.bannerList?[index] {
                let clickParams = ["bannerId": banner.id, "index": index] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfwwmirrorstore_details_explod_banner.rawValue, properties: clickParams)
            }
        }
    }
}

/// 问闻店铺-活动Banner
class WinWillStoreActivityBannerCell: WinWillBannerCell {
    
    class var ActivityBannerHeight: CGFloat {
        let itemWidth = QWidthScreen
        let itemHeight = itemWidth * (163.0 / 375.0)
        return itemHeight + 32
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        let itemWidth = QWidthScreen
        let itemHeight = itemWidth * (163.0 / 375.0)
        bannerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
        
        self.bannerView.snp.remakeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
            maker.height.equalTo((QWidthScreen) * (163.0 / 375.0))
        }
    }
    
}

