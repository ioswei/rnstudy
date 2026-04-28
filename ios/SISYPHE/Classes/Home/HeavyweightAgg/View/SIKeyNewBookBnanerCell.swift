//
//  SIKeyNewBookBnanerCell.swift
//  SISYPHE
//
//  Created by blank on 2024/12/11.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

class SIKeyNewBookBnanerCell: BaseCell {
    override var model: Any? {
        didSet {
            guard let model = model as? SIHomeImageLinkModel else { return }
            bannerModel = model
        }
    }
    /// banner宽度
    static let sBannerWidth = QWidthScreen - SpacingMacro.spacing_m * 2.0
    static let sBannerHeight = sBannerWidth * (179.0 / 358.0)
    
    /// 新模型
    private var bannerModel: SIHomeImageLinkModel? {
        didSet {
            bannerView.si.loadImagePath(path: bannerModel?.imgUrl ?? "" , placeholder: R.image.mall_banner_placeholder(), true)
        }
    }
    
    override public func viewLayout() {
        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalToSuperview()
            make.height.equalTo(SIKeyNewBookBnanerCell.sBannerHeight)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
    }
    
    private lazy var bannerView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = .radius_s
    }
}
