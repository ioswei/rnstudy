//
//  MallBannerHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEUIKit.FSPagerView
import UIKit

class MallBannerHeaderView: UIView {
    static let bannerWidth = QWidthScreen - MallEdgeSpacing * 2
    static let bannerScale = 160.0 / 355.0
    static let frame: CGRect = CGRect(x: 0, y: 0, width: QWidthScreen, height: MallBannerHeaderView.bannerScale * MallBannerHeaderView.bannerWidth + 8)
    var dataArray: [MallFocusImage] = [MallFocusImage]() {
        didSet {
            bannerView.reloadData()
        }
    }
    
    /// 当前颜色
    var bannerCurrentColorBlock: ((UIColor) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        backgroundColor = .clear
        addSubviews([bannerView])
        bannerView.snp.makeConstraints { make in
            make.left.equalTo(MallEdgeSpacing)
            make.right.equalTo(-MallEdgeSpacing)
            make.top.equalTo(4)
            make.bottom.equalTo(-4)
        }
    }
    
    lazy var bannerView: QBannerView = {
        let view = QBannerView(frame: .zero)
        view.delegate = self
        view.itemSize = CGSize(width: MallBannerHeaderView.bannerWidth, height: MallBannerHeaderView.bannerScale * MallBannerHeaderView.bannerWidth)
        view.pageControlBottom = 12
        var bannerShadow = QBannerShadow()
        bannerShadow.color = .clear
        view.bannerShadow = bannerShadow
        view.itmeShadow = bannerShadow
        view.pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 5, height: 5),
                                              cornerRadius: 2.5),
                                 for: .normal)
        view.pageControl.setPath(UIBezierPath(roundedRect: CGRect(x: 0, y: 0, width: 5, height: 5),
                                              cornerRadius: 2.5),
                                 for: .selected)
        //        view.pageControl.interitemSpacing = 0
        //        view.pageControl.itemSpacing = 0        
        view.itmeImageCornerRadius = 4
        view.backgroundColor = .clear
        return view
    }()
}

extension MallBannerHeaderView: QBannerViewProtocol {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return dataArray.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.cornerRadius = 0
        cell.imageView?.si.loadImagePath(
            path: dataArray[index].focusImg,
            placeholder: R.image.mallFocusFullscreen()
        )
        cell.playImgView.isHidden = true
    }
    
    func pagerViewScroll(_ pagerView: FSPagerView, scrollOffset: CGFloat) {
        
        let start = scrollOffset.floor.int
        let end = scrollOffset.ceil.int
        let endIndex = end >= dataArray.count ? 0 : end
        let startColor = UIColor.adapterColor(dataArray[start].colorImg)
        let endColor = UIColor.adapterColor(dataArray[endIndex].colorImg)
        //        let progress = start < 1 ? scrollOffset : scrollOffset.truncatingRemainder(dividingBy: start.cgFloat)
        let progress = scrollOffset - CGFloat(start)
        //        DebugLogTool.sprint("111:\(start),222:\(endIndex),3333:\(progress),~~~~~:\(scrollOffset)")
        let color = UIColor.interpolateColor(fromColor: startColor, toColor: endColor, progress: progress)
        bannerCurrentColorBlock?(color)
    }
    
}
