//
//  SIWSCouponCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/24.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QNotification
import UIKit

protocol SIWSCouponCellDelegate: BaseCellDelegate {
    
    /// 使用优惠券
    /// - Parameter model: 活动信息
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel)
}

class SIWSCouponCell: BaseCell {
    
    weak var baseDelegate: SIWSCouponCellDelegate? {
        delegate as? SIWSCouponCellDelegate
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
            couponBaseView.model = model
            model.processingTimeShow()
            refreshTime()
        }
    }
    
    private lazy var couponBaseView: SIWSCouponBaseView = {
        let view = SIWSCouponBaseView()
        view.delegate = self
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.storeShoppingCouponCountdownRefresh.name, object: nil)

        contentView.addSubview(couponBaseView)
        couponBaseView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
    }
    
    @objc private func refresh() {
        if Thread.isMainThread {
            refreshTime()
        } else {
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.refreshTime()
            }
        }
    }
    
    private func refreshTime() {
        guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
        if model.displayCountdown {
            self.couponBaseView.timeLabel.text = "\(model.showTime)过期"
        } else {
            self.couponBaseView.timeLabel.text = "\(model.endDate)过期"
        }
        self.couponBaseView.timeLabel.textColor = model.displayCountdown ? .color_text_icon_error :  .color_text_icon_black_4
    }
}

extension SIWSCouponCell: SIWSCouponBaseViewDelegate {
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel) {
        self.baseDelegate?.useCoupon(model)
    }
}

