//
//  QBannerView.swift
//  SISYPHE
//
//  Created by blank on 2023/10/25.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEUIKit.FSPagerView
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

let QBannerScale = (120.0 / 343.0)
let QBannerWidth = QWidthScreen - 32
let QBannerHeight = QBannerWidth * QBannerScale

struct QBannerShadow {
    var color: UIColor = UIColor(hex: 0xC9C9C9)!.withAlphaComponent(0.0)
    var radius: CGFloat = 10
    var corner: CGFloat = 4
    var offset: CGSize = .init(width: 0, height: 4)
    var opacity: Float = 1.0
}

protocol QBannerViewProtocol: AnyObject {
    func numberOfItems(in pagerView: FSPagerView) -> Int
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int)
    func pagerViewScroll(_ pagerView: FSPagerView, scrollOffset: CGFloat)
}

extension QBannerViewProtocol {
    func pagerViewScroll(_ pagerView: FSPagerView, scrollOffset: CGFloat) {}
}

class QBannerView: UIView {
    var didSelect: FunctionParam?
    var didScrollBlock: ((Int) -> Void)?

    open weak var delegate: QBannerViewProtocol?

    /// bannner边距
    var edges: UIEdgeInsets = .zero {
        didSet {
            bannerView.snp.updateConstraints { make in
                make.edges.equalTo(self.edges)
            }
        }
    }

    /// pageControl页面控件底部间距
    var pageControlBottom: CGFloat = 8.0 {
        didSet {
            pageControl.snp.updateConstraints { make in
                make.bottom.equalTo(bannerView.snp.bottom).offset(-pageControlBottom)
            }
        }
    }

    /// 广告卡片大小，默认大小发现首页大小，广告宽高比例：120.0 / 343.0
    var itemSize: CGSize = .init(width: QBannerWidth, height: QBannerHeight) {
        didSet {
            bannerView.itemSize = itemSize
        }
    }

    /// 自动滑动时间间隔，必须automaticSwitch为true并且数值大于0才会滑动
    var automaticSlidingInterval: CGFloat = 5.0 {
        didSet {
            if automaticSwitch {
                bannerView.automaticSlidingInterval = automaticSlidingInterval
            }
        }
    }

    /// 设置是否自动开启自动滑动，默认是开启
    var automaticSwitch: Bool = true {
        didSet {
            if automaticSwitch == true {
                startAutomaticSliding()
            } else {
                stopAutomaticSliding()
            }
        }
    }

    /// 广告阴影
    var bannerShadow: QBannerShadow = .init() {
        didSet {
            bannerView.si.addShadowRoundCorner(ofColor: bannerShadow.color,
                                               radius: bannerShadow.radius,
                                               corner: bannerShadow.corner,
                                               offset: bannerShadow.offset,
                                               opacity: bannerShadow.opacity)
        }
    }

    /// itme阴影
    var itmeShadow: QBannerShadow = .init() {
        didSet {
            bannerView.reloadData()
        }
    }

    /// 图片圆角设置
    var itmeImageCornerRadius: CGFloat = 4.0 {
        didSet {
            bannerView.reloadData()
        }
    }

    // MARK: - Properties

    /// 当数据模型为[Banner]，若不是使用协议进行注入新的数据模型，刷新使用reloadData()
    var model: [Banner]? {
        didSet {
            if oldValue == model {
                return
            }
            bannerView.reloadData()
            pageControl.numberOfPages = model?.count ?? 0
            if model?.count ?? 0 > 0 {
                pageControl.currentPage = 0
                bannerView.selectItem(at: 0, animated: false)
                bannerView.deselectItem(at: 0, animated: false)
            }
        }
    }

    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = self.automaticSlidingInterval
        pagerView.isInfinite = true
        pagerView.interitemSpacing = 16
        pagerView.itemSize = self.itemSize
        pagerView.register(BannerPSCell.self, forCellWithReuseIdentifier: BannerPSCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.si.addShadowRoundCorner(ofColor: self.bannerShadow.color,
                                          radius: self.bannerShadow.radius,
                                          corner: self.bannerShadow.corner,
                                          offset: self.bannerShadow.offset,
                                          opacity: self.bannerShadow.opacity)
    }

    lazy var pageControl = FSPageControl().then { control in
        control.hidesForSinglePage = true
        control.contentHorizontalAlignment = .center
        control.currentPage = 0
        control.numberOfPages = 0
        control.itemSpacing = 4
        control.interitemSpacing = 6
        control.setFillColor(UIColor.adapterColor("#FFFFFF", 0.3), for: .normal)
        control.setFillColor(.white, for: .selected)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 4, height: 4),
                                     cornerRadius: 2),
                        for: .normal)
        control.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 4, height: 4),
                                     cornerRadius: 2),
                        for: .selected)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor.white
        LayoutUI()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        LayoutUI()
    }

    // MARK: - viewLayout

    private func LayoutUI() {
        addSubviews([bannerView, pageControl])

        bannerView.snp.makeConstraints { make in
            make.edges.equalTo(self.edges)
        }

        pageControl.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(4)
            make.bottom.equalTo(bannerView.snp.bottom).offset(-pageControlBottom)
        }
    }

    // MARK: - Private Method

    /// 启动自动滑行
    private func startAutomaticSliding() {
        if bannerView.automaticSlidingInterval == 0 {
            bannerView.automaticSlidingInterval = automaticSlidingInterval
        }
    }

    /// 关闭自动滑行
    private func stopAutomaticSliding() {
        if bannerView.automaticSlidingInterval != 0 {
            bannerView.automaticSlidingInterval = 0
        }
    }

    // MARK: -  Method

    /// 当数据模型为不为[Banner]，使用协议进行注入新的数据模型，刷新使用
    func reloadData() {
        bannerView.reloadData()
        ///bugly反馈偶然selectItem超过数量，故延迟
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
            if let delegate = self.delegate {
                let numberOfPages = delegate.numberOfItems(in: self.bannerView)
                self.pageControl.numberOfPages = numberOfPages
                if numberOfPages > 0 {
                    self.pageControl.currentPage = 0
                    self.bannerView.selectItem(at: 0, animated: false)
                    self.bannerView.deselectItem(at: 0, animated: false)
                }
            }
        }
        
    }

    /// 更新为新版 组件样式 390
    public func updateStyle() {
        bannerView.interitemSpacing = SpacingMacro.spacing_m
        pageControl.itemSpacing = 6.sfit
        pageControl.interitemSpacing = SpacingMacro.spacing_xs
        pageControl.setFillColor(.color_text_icon_white_3, for: .normal)
        pageControl.setFillColor(.color_text_icon_white_1, for: .selected)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6.sfit, height: 6.sfit),
                                         cornerRadius: 3.sfit),
                            for: .normal)
        pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 6.sfit, height: 6.sfit),
                                         cornerRadius: 3.sfit),
                            for: .selected)
    }

    /// 修改动画时间
    /// - Parameter duration: 时间
    public func updateScrollAnimationDuration(_ duration: CGFloat = 0.5) {
        if let collection = bannerView.subviews.first?.subviews.first, collection is UICollectionView {
            collection.setValue(duration, forKeyPath: "contentOffsetAnimationDuration")
        }
    }
}

extension QBannerView: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        if let delegate = delegate {
            return delegate.numberOfItems(in: pagerView)
        }
        return model?.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell: BannerPSCell = pagerView.dequeueReusableCell(withReuseIdentifier: BannerPSCell.description(), at: index) as! BannerPSCell
        if let delegate = delegate {
            delegate.pagerView(pagerView, cell: cell, cellForItemAt: index)
        } else {
            if let banner = model?[index] {
                let path = banner.imgUrlList.first
                cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
                // 如果是视频
                cell.playImgView.isHidden = banner.linkType != .VIDEO_DETAIL
            }
        }
        cell.contentView.si.addShadowRoundCorner(ofColor: itmeShadow.color,
                                                 radius: itmeShadow.radius,
                                                 corner: itmeShadow.corner,
                                                 offset: itmeShadow.offset,
                                                 opacity: itmeShadow.opacity)
        cell.imageView?.cornerRadius = itmeImageCornerRadius
        cell.hiddenSelectedForegroundView()
        return cell
    }

    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        delegate?.pagerViewScroll(pagerView, scrollOffset: pagerView.scrollOffset)
        if pageControl.currentPage != pagerView.currentIndex {
            pageControl.currentPage = pagerView.currentIndex
            didScrollBlock?(pagerView.currentIndex)
        }
    }

    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        defer {
            pagerView.deselectItem(at: index, animated: false)
        }
        didSelect?(index)
    }
}

class BannerPSCell: FSPagerViewCell {
    lazy var playImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.pub_video_play()
        imgView.isHidden = true
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        imageView?.contentMode = .scaleAspectFill
        imageView?.addSubview(playImgView)
        playImgView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 40.fit, height: 40.fit))
        }
        imageView?.cornerRadius = 4
        contentView.si.addShadowRoundCorner(ofColor: UIColor(hex: 0xC9C9C9)!.withAlphaComponent(0.0),
                                            radius: 10,
                                            corner: 4,
                                            offset: CGSize(width: 0, height: 4),
                                            opacity: 1)
    }

    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func hiddenSelectedForegroundView() {
        if let imageView = imageView {
            for subview in imageView.subviews {
                if subview != playImgView {
                    subview.isHidden = true
                }
            }
        }
    }
//    
//    override var isSelected: Bool {
//        return false
//    }
//    
//    override var isHighlighted: Bool {
//        return false
//    }
}
