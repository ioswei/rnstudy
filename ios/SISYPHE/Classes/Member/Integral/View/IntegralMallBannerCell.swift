//
//  IntegralMallBannerCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit
import class SiSYPHEUIKit.FSPagerView
import SnapKit
import Then
import SiSYPHEUIKit

class IntegralMallBannerCell: UICollectionViewCell {
    
    static let size = CGSize(
        width: QWidthScreen,
        height: (QWidthScreen - SpacingMacro.spacing_xxl) * (1 / 2.5)
    )
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.isSkeletonable = true
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 5
        pagerView.isInfinite = false
        pagerView.interitemSpacing = 16
        pagerView.itemSize = CGSize(width: QWidthScreen - 32, height: Self.size.height)
        pagerView.register(FSPagerViewCell.self, forCellWithReuseIdentifier: FSPagerViewCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
    }
    
    lazy var pageControl = FSPageControl().then { (control) in
        control.hidesForSinglePage = true
        control.contentHorizontalAlignment = .center
        control.currentPage = 0
        control.numberOfPages = 6
        control.itemSpacing = 6
        control.interitemSpacing = SpacingMacro.spacing_xs
        control.setFillColor(UIColor.white.withAlphaComponent(0.5), for: .normal)
        control.setFillColor(.white, for: .selected)
//        control.setPath(
//            UIBezierPath(
//                roundedRect: CGRect(x: 0, y: 0, width: 8, height: 1),
//                cornerRadius: 1.5),
//            for: .normal)
//        control.setPath(
//            UIBezierPath(
//                roundedRect: CGRect(x: 0, y: 0, width: 8, height: 1),
//                cornerRadius: 1.5),
//            for: .selected)
    }
    
    var banners: [IntegralActivityModel] =  [IntegralActivityModel]() {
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
        self.contentView.addSubview(self.bannerView)
        self.isSkeletonable = true
        self.bannerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        self.contentView.addSubview(self.pageControl)
        self.pageControl.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(1)
            maker.bottom.equalToSuperview().offset(-9)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension IntegralMallBannerCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.banners.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: FSPagerViewCell.description(), at: index)
        cell.contentView.cornerRadius = 10
        cell.imageView?.si.loadImagePath(path: self.banners[index].imgUrl, placeholder: R.image.mall_banner_placeholder(), true)
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        pagerView.deselectItem(at: index, animated: false)
        let activityVC = IntegralActivityVC()
        activityVC.activityId = self.banners[index].activityId
        self.si.getCurrentVC()?.navigationController?.pushViewController(activityVC, animated: true)
        //埋点
        Tracker.track(event: QBuryPoint.MyRewardPointsPageLotteryAreaBannerCardClick, properties: ["JumpCode": self.banners[index].activityId])
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if pagerView.currentIndex == self.banners.count - 1 {
            pagerView.automaticSlidingInterval = 0
        }
        if self.pageControl.currentPage != pagerView.currentIndex {
            self.pageControl.currentPage = pagerView.currentIndex
        }
    }
}
