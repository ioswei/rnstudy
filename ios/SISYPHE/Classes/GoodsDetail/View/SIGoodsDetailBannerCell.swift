//
//  SIGoodsDetailBannerCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

protocol SIGoodsDetailBannerCellDelegate: BaseCellDelegate {
    /// 广告跳转
    func bannerJump(_ model: SIGoodsDetailBannerModel)
}

class SIGoodsDetailBannerCell: SIGoodsDetailBaseCell {
    class func cellHeight() -> CGFloat {
        return SpacingMacro.spacing_s + SIImageType.ad_4_1.getHeight(QWidthScreen - SpacingMacro.spacing_s * 2)
    }
    
    private weak var baseDelegate: SIGoodsDetailBannerCellDelegate? {
        delegate as? SIGoodsDetailBannerCellDelegate
    }
    
    private var baseModel: SIGoodsDetailBannerModel = SIGoodsDetailBannerModel()
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailBannerModel {
                baseModel = model
                bgImageView.si.loadImagePath(path: model.imgUrl, type: .ad_4_1)
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.height.equalTo(containerView.snp.width).multipliedBy(SIImageType.ad_4_1.ration)
        }
        bgImageView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.baseDelegate?.bannerJump(self.baseModel)
        }).disposed(by: rx.disposeBag)
    }
    
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        return view
    }()
}
