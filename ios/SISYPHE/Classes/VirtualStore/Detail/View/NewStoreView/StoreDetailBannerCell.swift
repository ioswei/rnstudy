//
//  StoreDetailBannerCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView


class StoreDetailBannerCell: BaseCell {
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 3
        pagerView.isInfinite = true
        pagerView.interitemSpacing = 16
        let itemWidth = QWidthScreen - 32
        let itemHeight = itemWidth * (72.0 / 343.0)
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
        control.itemSpacing = 2
        control.interitemSpacing = 10
        control.setImage(UIImage.init(color: .white.withAlphaComponent(0.5), size: CGSize.init(width: 8, height: 1)), for: .normal)
        control.setImage(UIImage.init(color: .white, size: CGSize.init(width: 8, height: 1)), for: .selected)
    }
    override var model: Any? {
        didSet {
            if let banners = model as? [Banner] {
                self.bannerView.isHidden = banners.count == 0
                self.pageControl.numberOfPages = banners.count
                if self.bannerList != banners {
                    self.bannerList = banners
                    self.pageControl.currentPage = 0
                    self.bannerView.reloadData()
                }
            }
        }
    }
    private var bannerList: [Banner]?
    
    var bannerViewHeight = (QWidthScreen - 32) * (72.0 / 343.0)
    var cellCornerRadius = 4.0
    
    override func mounted() {
        self.backgroundColor = .white
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.bannerView)
        self.bannerView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(20)
            maker.height.equalTo(bannerViewHeight)
            maker.bottom.equalToSuperview().offset(-14)
        }
        
        self.contentView.addSubview(self.pageControl)
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(1)
            maker.bottom.equalTo(bannerView.snp.bottom).offset(-16)
        }
    }
    
}

extension StoreDetailBannerCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return min(10, self.bannerList?.count ?? 0)
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: FSPagerViewCell.description(), at: index)
        cell.contentView.cornerRadius = self.cellCornerRadius
        if let banner = self.bannerList?[index] {
            var path = banner.imgUrlList.first
            if path == nil {
                path = banner.imgUrl
            }
            cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
            cell.imageView?.contentMode = .scaleAspectFill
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
        self.delegate?.action?(model: self.bannerList?[index])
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

/// 店铺-活动Banner
class StoreActivityBannerCell: StoreDetailBannerCell {
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        let itemWidth = QWidthScreen
        let itemHeight = itemWidth * (163.0 / 375.0)
        self.bannerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
        self.bannerViewHeight = itemHeight
        self.cellCornerRadius = 0
        super.viewLayout()
        
        self.bannerView.snp.updateConstraints { maker in
            maker.top.equalToSuperview()
            maker.bottom.equalToSuperview()
        }
        
        self.pageControl.contentHorizontalAlignment = .center
        self.pageControl.currentPage = 0
        self.pageControl.numberOfPages = 6
        self.pageControl.itemSpacing = 9
        self.pageControl.interitemSpacing = 6
        self.pageControl.setFillColor(UIColor.adapterColor("#FFFFFF", 0.5), for: .normal)
        self.pageControl.setFillColor(.white, for: .selected)
        self.pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6, height: 6), cornerRadius: 3), for: .normal)
        self.pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6, height: 6), cornerRadius: 3), for: .selected)
        self.pageControl.setImage(nil, for: .normal)
        self.pageControl.setImage(nil, for: .selected)
        self.pageControl.snp.updateConstraints { (maker) in
            maker.height.equalTo(6)
            maker.bottom.equalTo(self.bannerView.snp.bottom).offset(-8)
        }
    }
    
}
