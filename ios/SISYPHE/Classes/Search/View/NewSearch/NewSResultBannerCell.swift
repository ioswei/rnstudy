//
//  NewSResultBannerCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 搜索结果banner

import UIKit
import class SiSYPHEBase.BaseCell
import class SiSYPHEUIKit.FSPagerView
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

class NewSResultBannerCell: BaseCell {
    
    static let itemWidth = QWidthScreen - SpacingMacro.spacing_xl
    static let itemHeight = itemWidth * 1 / 2.5
    
    var banners: AdvertisementRespDTO?
    
    lazy var bannerView: QBannerView = {
        let banner = QBannerView(frame: .zero)
        banner.itemSize = CGSize(width: NewSResultBannerCell.itemWidth, height: NewSResultBannerCell.itemHeight)
        banner.backgroundColor = .clear
        banner.delegate = self
        return banner
    }()
    
    //MARK: - init func
    override func viewLayout() {
        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(horizontal: 0, vertical: 0))
            make.height.equalTo(NewSResultBannerCell.itemHeight)
        }
    }
    
    override func bind() {
        bannerView.didSelect = { [weak self] index in
            guard let `self` = self else { return }
            if let model = banners {
                QNewLinkType(rawValue: model.linkType.rawValue)?.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue, subSkipType: model.subSkipType, pageName: "")
            }
        }
    }
    
    //MARK: - func
    public func setupBannerModel(_ model: AdvertisementRespDTO?) {
        banners = model
    }
    
}

extension NewSResultBannerCell: QBannerViewProtocol {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return banners == nil ? 0 : 1
    }
    
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.contentMode = .scaleAspectFit
        cell.imageView?.si.loadImagePath(path: banners?.advertisementImgUrl, placeholder: UIImage(named: "s_empty_image"), imageBack: { image in
            if image != nil {
                cell.imageView?.contentMode = .scaleAspectFill
            } else {
                cell.imageView?.contentMode = .scaleAspectFit
            }
        })
        cell.imageView?.backgroundColor = .white
        cell.cornerRadius = SpacingMacro.radius_m
    }
    
}
