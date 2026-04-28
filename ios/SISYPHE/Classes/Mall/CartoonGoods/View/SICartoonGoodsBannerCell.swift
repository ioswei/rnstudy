//
//  SICartoonGoodsBannerCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SICartoonGoodsBannerCell: SICGBaseCollectionCell {
    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SICartoonAdvModel {
                bannerImageView.contentMode = .scaleAspectFit
                bannerImageView.si.loadImagePath(path: data.imgUrl, placeholder: UIImage(named: "s_empty_image"), imageBack: { image in
                    if image != nil {
                        self.bannerImageView.contentMode = .scaleAspectFill
                    } else {
                        self.bannerImageView.contentMode = .scaleAspectFit
                    }
                })
            }
        }
    }

    override func viewLayout() {
        contentView.backgroundColor = .white
        contentView.si.addShadow(shadowType: SIShadowType.shadow_s_onwhite, cornerRadius: 8.sfit)
        containerView.layer.cornerRadius = SpacingMacro.radius_m
        bannerImageView.layer.cornerRadius = SpacingMacro.radius_m

        contentView.addSubview(containerView)
        containerView.addSubview(bannerImageView)

        containerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        bannerImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    override class func cellSize() -> CGSize {
        let width = floor(QWidthScreen - SpacingMacro.spacing_s * 2)
        let height = width * (146.0 / 366.0)
        return CGSize(width: width, height: height)
    }

    private lazy var containerView = UIView().then { _ in
    }

    private lazy var bannerImageView = UIImageView().then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
    }
}
