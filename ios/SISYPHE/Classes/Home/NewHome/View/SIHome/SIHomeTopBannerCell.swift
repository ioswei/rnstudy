//
//  SIHomeTopBannerCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 金刚区上的banner

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

import class SiSYPHEUIKit.FSPagerView
import RswiftResources
import SiSYPHEUIKit

protocol SIHomeTopBannerCellDelegate: CardCellDelegate {
    func themeColorDidChange(_ color: UIColor)
}

public class SIHomeTopBannerCell: CardCell<SIHomeBannerModel> {
    override var model: SIHomeBannerModel? {
        didSet {
            guard let model = model else { return }
            bannerModel = model
        }
    }
    
    weak var delegate: SIHomeTopBannerCellDelegate? {
        baseDelegate as? SIHomeTopBannerCellDelegate
    }
    
    /// banner宽度
    static let sBannerWidth = QWidthScreen - SpacingMacro.spacing_m * 2.0
    static let sBannerHeight = sBannerWidth * (1.0 / 2.5)
    static let cellHeight = sBannerHeight + SpacingMacro.spacing_xs + SpacingMacro.spacing_s
    
    /// 新模型
    var bannerModel: SIHomeBannerModel? {
        didSet {
            bannerView.reloadData()
            /// 需要给首页顶部背景渐变设置一个初始值，防止只有一个banner时无渐变颜色
            if let bannerList = bannerModel?.bannerList, let color = bannerList[safe: 0]?.themeColor {
                delegate?.themeColorDidChange(UIColor.adapterColor(color))
            }
        }
    }
    
    /// 当前选中 埋点
    var currentIndex: Int = 0 {
        didSet {
            if oldValue == currentIndex {
                return
            }
            guard let banners = bannerModel?.bannerList else {
                return
            }
            // 埋点
            let item = banners[safe: currentIndex]
            let JumpType = item?.linkType.rawValue
            let JumpCode = item?.skipValue
            let JumpName = item?.skipName
            Tracker.track(
                event: QBuryPoint.MainPageBannerCardView,
                properties: [
                    "JumpType": JumpType ?? "",
                    "JumpCode": JumpCode ?? "",
                    "JumpName": JumpName ?? "",
                    "DisplaySortNo": "\(currentIndex + 1)"
                ]
            )
        }
    }
    
    lazy var bannerView = QBannerView().then { pagerView in
        pagerView.itemSize = CGSize(width: SIHomeTopBannerCell.sBannerWidth, height: SIHomeTopBannerCell.sBannerHeight)
        pagerView.edges = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        pagerView.pageControlBottom = SpacingMacro.spacing_s
        pagerView.automaticSlidingInterval = 2.5
        pagerView.automaticSwitch = true
        pagerView.backgroundColor = .clear
        pagerView.delegate = self
    }
    
    override public func viewLayout() {
        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            maker.height.equalTo(SIHomeTopBannerCell.sBannerHeight)
        }
        bannerView.updateStyle()
        bannerView.updateScrollAnimationDuration()
    }
    
    override public func bind() {
        bannerView.didSelect = { [weak self] index in
            guard let self = self else { return }
            /// 点击跳转
            if let model = self.bannerModel?.bannerList, let index = index as? Int {
                /// 首页新模型
                let item = model[index]
                let name = item.skipName
                let number = index
                let JumpType = item.linkType.rawValue
                let JumpCode = item.skipValue
                let JumpName = item.skipName
                item.linkType.linkJump(name: item.skipName, skipValue: item.skipValue, subSkipType: item.subSkipType, pageName: "首页")
                Tracker.track(
                    event: QBuryPoint.MainPageBannerCardClick,
                    properties: [
                        "ButtonName": name,
                        "JumpType": JumpType,
                        "JumpCode": JumpCode,
                        "JumpName": JumpName,
                        "DisplaySortNo": number
                    ]
                )
            }
        }
    }
}

extension SIHomeTopBannerCell: QBannerViewProtocol {
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        if let banner = bannerModel?.bannerList[index] {
            /// 首页新模型
            let path = banner.operationPositionPatternUrl
            cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
            // 如果是视频
            cell.playImgView.isHidden = banner.linkType != .VIDEO_DETAIL
        }
    }
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return bannerModel?.bannerList.count ?? 0
    }
    
    func pagerViewScroll(_ pagerView: FSPagerView, scrollOffset: CGFloat) {
        guard let banners = bannerModel?.bannerList else {
            return
        }
        let floor = scrollOffset.floor /// 下
        var ceil = scrollOffset.ceil /// 上
        let bannerLength = banners.count - 1
        ceil = ceil > bannerLength.cgFloat ? 0 : ceil
        let startColor = UIColor.adapterColor(banners[safe: floor.int]?.themeColor ?? "#046624")
        let endColor = UIColor.adapterColor(banners[safe: ceil.int]?.themeColor ?? "#046624")
        let gradeColor = UIColor.interpolateColor(fromColor: startColor, toColor: endColor, progress: scrollOffset - floor)
        delegate?.themeColorDidChange(gradeColor)
        currentIndex = pagerView.currentIndex
    }
}
