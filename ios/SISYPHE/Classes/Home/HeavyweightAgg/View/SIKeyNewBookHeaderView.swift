//
//  SIKeyNewBookHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2024/12/16.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

class SIKeyNewBookHeaderView: UIView {
    
    class func size() -> CGSize {
        return CGSize(width: QWidthScreen, height: SIKeyNewBookBnanerCell.sBannerHeight + SpacingMacro.spacing_m)
    }
    
    var bannerModel: [SIHomeImageLinkModel] = [] {
        didSet {
            bannerView.reloadData()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(SIKeyNewBookBnanerCell.sBannerHeight)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        bannerView.updateStyle()
        
        bannerView.didSelect = { [weak self] index in
            guard let self = self else { return }
            /// 点击跳转
            if let index = index as? Int {
                let item = self.bannerModel[index]
                item.linkType.linkJump(name: item.skipName, skipValue: item.skipValue, subSkipType: item.subSkipType, pageName: "独家专享")
            }
        }
    }
    
    private lazy var bannerView = QBannerView().then { pagerView in
        pagerView.itemSize = CGSize(width: SIKeyNewBookBnanerCell.sBannerWidth, height: SIKeyNewBookBnanerCell.sBannerHeight)
        pagerView.edges = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        pagerView.pageControlBottom = SpacingMacro.spacing_s
        pagerView.automaticSlidingInterval = 2.5
        pagerView.automaticSwitch = true
        pagerView.backgroundColor = .clear
        pagerView.delegate = self
    }
}
extension SIKeyNewBookHeaderView: QBannerViewProtocol {
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        /// 首页新模型
        let path = bannerModel[index].imgUrl
        cell.imageView?.si.loadImagePath(path: path, placeholder: R.image.mall_banner_placeholder(), true)
        // 如果是视频
        cell.playImgView.isHidden = bannerModel[index].linkType != .VIDEO_DETAIL
    }
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return bannerModel.count
    }
    
}
