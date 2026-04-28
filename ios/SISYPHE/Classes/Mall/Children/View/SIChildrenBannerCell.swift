//
//  SIChildrenBannerCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerView
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SIChildrenBannerCell: SIChildrenBaseCell {
    static let sBannerWidth = QWidthScreen - SpacingMacro.spacing_s * 2.0

    /// 当前选中
    private var currentIndex: Int = 0

    lazy var bannerView = QBannerView().then { pagerView in
        pagerView.itemSize = CGSize(width: SICGTopBannerCCell.sBannerWidth, height: floor(SICGTopBannerCCell.cellSize().height))
        pagerView.edges = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        pagerView.pageControlBottom = SpacingMacro.spacing_s
        pagerView.automaticSlidingInterval = 2.5
        pagerView.automaticSwitch = true
        pagerView.itmeImageCornerRadius = SpacingMacro.radius_m
        pagerView.backgroundColor = .clear
        pagerView.delegate = self
    }

    override var model: Any? {
        didSet {
            if let model = model, let data = model as? [SICartoonAdvModel] {
                bannerList = data
            }
        }
    }

    private var bannerList: [SICartoonAdvModel] = [SICartoonAdvModel]() {
        didSet {
            if oldValue == bannerList {
                return
            }
            bannerView.reloadData()
        }
    }

    override func mounted() {
    }

    override func viewLayout() {
        contentView.backgroundColor = .adapterColor("#D7EF93")
        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: SpacingMacro.spacing_m, right: 0))
        }
        bannerView.updateStyle()
        bannerView.updateScrollAnimationDuration()
    }

    override func bind() {
        bannerView.didSelect = { [weak self] index in
            guard let self = self, let index = index as? Int else { return }
            self.currentIndex = index
            self.delegate?.actionCell?(cell: self, model: self.bannerList[index])
            self.scrolToCurrentOffset()
            Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_顶部广告", "SortNo": "\(index + 1)", "EntityType": self.bannerList[index].linkType.rawValue, "EntityName": self.bannerList[index].skipName, "EntityCode":self.bannerList[index].skipValue, "JumpType":self.bannerList[index].linkType.rawValue, "JumpName":self.bannerList[index].skipName, "JumpCode": self.bannerList[index].skipValue])
        }
    }

    public func scrolToCurrentOffset() {
        bannerView.bannerView.scrollToItem(at: currentIndex, animated: true)
    }

    override class func getHeight() -> CGFloat {
        return SIImageType.ad_2_5_1.getHeight(Self.sBannerWidth) + SpacingMacro.spacing_m
    }
}

extension SIChildrenBannerCell: QBannerViewProtocol {
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.contentMode = .scaleAspectFit
        cell.imageView?.si.loadImagePath(path: bannerList[index].imgUrl, placeholder: UIImage(named: "s_empty_image"), imageBack: { image in
            if image != nil {
                cell.imageView?.contentMode = .scaleAspectFill
            } else {
                cell.imageView?.contentMode = .scaleAspectFit
            }
        })
        cell.imageView?.backgroundColor = .white
    }

    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return bannerList.count
    }

    func pagerViewScroll(_ pagerView: FSPagerView, scrollOffset: CGFloat) {
        currentIndex = pagerView.currentIndex
    }
}
