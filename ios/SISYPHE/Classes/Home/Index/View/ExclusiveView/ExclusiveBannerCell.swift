//
//  ExclusiveBannerCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView
import SnapKit
import Then


class ExclusiveBannerCell: UICollectionViewCell {
    
    static let size = CGSize(
        width: QWidthScreen-16,
        height: (QWidthScreen - 16) * (240 / 360) + 2
    )
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 5
        pagerView.isInfinite = true
        pagerView.interitemSpacing = 16
        pagerView.backgroundColor = .clear
        pagerView.itemSize = CGSize(width: Self.size.width, height: Self.size.height-2)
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
        control.setFillColor(UIColor.white.withAlphaComponent(0.5), for: .normal)
        control.setFillColor(.white, for: .selected)
        control.setPath(
            UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: 4, height: 4),
                cornerRadius: 2),
            for: .normal)
        control.setPath(
            UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: 4, height: 4),
                cornerRadius: 2),
            for: .selected)
    }
    
    var banners: [ExclusiveBannerModel] =  [ExclusiveBannerModel]() {
        didSet {
            if self.banners != oldValue {
                self.pageControl.numberOfPages = banners.count
                self.pageControl.currentPage = 0
                self.bannerView.reloadData()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.contentView.addSubview(self.bannerView)
        self.isSkeletonable = true
        self.bannerView.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
            make.bottom.equalTo(-2)
        }
        
        self.contentView.addSubview(self.pageControl)
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(4)
            maker.bottom.equalToSuperview().offset(-9)
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.bannerView.layer.cornerRadius = 4
        self.bannerView.layer.shadowColor = UIColor(hex: 0x000000, transparency: 0.04)!.cgColor
        self.bannerView.layer.shadowOpacity = 1
        self.bannerView.layer.shadowRadius = 4
        self.bannerView.layer.shadowOffset = CGSize(width: 0, height: 4)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension ExclusiveBannerCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return min(self.banners.count, 10)
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: FSPagerViewCell.description(), at: index)
        cell.backgroundColor = .clear
        cell.contentView.cornerRadius = 4
        cell.imageView?.contentMode = .scaleAspectFill
        cell.imageView?.si.loadImagePath(path: self.banners[index].bannerImageUrl, placeholder: R.image.mall_banner_placeholder(), true)
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        pagerView.deselectItem(at: index, animated: false)
        let banner = self.banners[index]
        banner.linkType.linkJump(name: banner.skipName, skipValue: banner.skipValue, subSkipType: banner.subSkipType, pageName: "独家定制")
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if self.pageControl.currentPage != pagerView.currentIndex {
            self.pageControl.currentPage = pagerView.currentIndex
        }
    }
}

