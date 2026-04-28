//
//  SIWindowShoppingBannerView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/3.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWindowShoppingBannerView: UIView {
    
    /// banner宽度
    static let sBannerWidth = QWidthScreen - SpacingMacro.spacing_m * 2.0
    static let sBannerHeight = sBannerWidth * (1.0 / 2.5)
    
    /// banner列表
    var model: [SIWSBannerModel]? {
        didSet {
            guard let model = model else { return }
            noDataView.isHidden = model.count != 0
            bannerView.isHidden = model.count == 0
            bannerView.reloadData()
        }
    }
    
    private lazy var noDataView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        view.cornerRadius = .radius_m
        return view
    }()
    
    /// 广告
    private lazy var bannerView = QBannerView().then { pagerView in
        pagerView.itemSize = CGSize(width: SIWindowShoppingBannerView.sBannerWidth, height: SIWindowShoppingBannerView.sBannerHeight)
        pagerView.edges = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        pagerView.pageControlBottom = SpacingMacro.spacing_s
        pagerView.automaticSlidingInterval = 2.5
        pagerView.automaticSwitch = true
        pagerView.backgroundColor = .clear
        pagerView.bannerView.interitemSpacing = SpacingMacro.spacing_m
        pagerView.delegate = self
        pagerView.itmeImageCornerRadius = .radius_m
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(noDataView)
        noDataView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_m,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_m))
        }
        addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m))
        }
        
        bannerView.didSelect = { [weak self] index in
            guard let self = self, let index = index as? Int, let bannerList = self.model else { return }
            let model = bannerList[index]
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店模式主页",
                                       "Component": "逛店模式主页—广告",
                                       "SortNo": "\(index + 1)",
                                       "EntityType": model.linkType.rawValue,
                                       "EntityName": model.skipName,
                                       "EntityCode": model.skipValue,
                                       "JumpType": model.linkType.rawValue,
                                       "JumpName": model.skipName,
                                       "JumpCode": model.skipValue])
            model.linkType.linkJump(name: model.skipName,
                                    skipValue: model.skipValue,
                                    subSkipType: model.subSkipType,
                                    pageName: "逛店模式主页",
                                    sourceComponent: "逛店模式主页—广告")
        }
        bannerView.isHidden = true
        bannerView.updateStyle()
        bannerView.updateScrollAnimationDuration()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension SIWindowShoppingBannerView: QBannerViewProtocol {
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.si.loadImagePath(path: "", placeholder: R.image.mall_banner_placeholder(), true)
        if let model = model {
            let banner = model[index]
            cell.imageView?.si.loadImagePath(path: banner.imgUrl, placeholder: R.image.mall_banner_placeholder(), true)
        }
    }
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return model?.count ?? 0
    }
}
