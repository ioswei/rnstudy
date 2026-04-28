//
//  SIWSGoodsInfoCouponCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/16.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import protocol SiSYPHEBase.BaseCellDelegate
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import UIKit

protocol SIWSGoodsInfoCouponCellDelegate: BaseCellDelegate {
    
    /// 使用优惠券
    /// - Parameter model: 活动信息
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel)
}

class SIWSGoodsInfoCouponCell: BaseCell {
    
    weak var baseDelegate: SIWSGoodsInfoCouponCellDelegate? {
        delegate as? SIWSGoodsInfoCouponCellDelegate
    }
    
    var isLast: Bool = false {
        didSet {
            containerView.frame = CGRect(x: SpacingMacro.spacing_s, y: 0, width: QWidthScreen - SpacingMacro.spacing_s * 2, height: SpacingMacro.spacing_s + 82.2.sfit)
            containerView.si.roundCorners([.bottomLeft, .bottomRight], radius: isLast ? SpacingMacro.radius_m : 0)
        }
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
            couponBaseView.model = model
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var couponBaseView: SIWSCouponBaseView = {
        let view = SIWSCouponBaseView()
        view.delegate = self
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubviews([bgView])
        
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
        
        bgView.addSubview(couponBaseView)
        couponBaseView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
}

extension SIWSGoodsInfoCouponCell: SIWSCouponBaseViewDelegate {
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel) {
        self.baseDelegate?.useCoupon(model)
    }
}

