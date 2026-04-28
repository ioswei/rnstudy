//
//  RankBannerCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView
import SnapKit


class RankBannerCell: BaseCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.clipsToBounds = true
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var banner = [Banner]() {
        didSet{
            if oldValue == banner {
                return
            }
            bannerView.reloadData()
        }
    }
    
    func setupUI() {
        backgroundColor = .xF7F7F7
        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(20)
            make.bottom.equalTo(-10)
            make.height.equalTo(RankBannerCell.fetchCellHeight())
        }
    }

    class func fetchCellHeight() -> CGFloat {
        return (QWidthScreen-32)*128.0/345
    }
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 5
        pagerView.isInfinite = true
        pagerView.interitemSpacing = 16
        let itemWidth = QWidthScreen - 32
        let itemHeight = RankBannerCell.fetchCellHeight()
        pagerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
        pagerView.register(BannerRankCell.self, forCellWithReuseIdentifier: BannerRankCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.cornerRadius = 4
//        pagerView.si.addShadowRoundCorner(ofColor: UIColor(hex: 0xC9C9C9)!.withAlphaComponent(0.5),
//                                   radius: 10,
//                                   corner: 4,
//                                   offset: CGSize.init(width: 0, height: 4),
//                                   opacity: 1)
    }
}

extension RankBannerCell: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return self.banner.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: BannerRankCell.description(), at: index)
        let path = self.banner[index].imgUrl
        cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
        return cell
    }

//    func pagerViewDidScroll(_ pagerView: FSPagerView) {
//        if self.pageControl.currentPage != pagerView.currentIndex {
//            self.pageControl.currentPage = pagerView.currentIndex
//        }
//    }
//
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        defer {
            pagerView.deselectItem(at: index, animated: false)
        }
        let model = self.banner[index]
        model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "榜单首页")
    }

}

class BannerRankCell: FSPagerViewCell {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.cornerRadius = 4
        self.imageView?.contentMode = .scaleAspectFill
        self.contentView.si.addShadowRoundCorner(ofColor: UIColor(hex: 0xC9C9C9)!.withAlphaComponent(0.0),
                                   radius: 10,
                                   corner: 4,
                                   offset: CGSize.init(width: 0, height: 4),
                                   opacity: 1)
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
