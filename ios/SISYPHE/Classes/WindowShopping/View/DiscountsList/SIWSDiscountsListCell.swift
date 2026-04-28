//
//  SIWSDiscountsListCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/23.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

protocol SIWSDiscountsListCellDelegate: BaseCellDelegate {
    
    /// 查看范围
    /// - Parameter model: 活动信息
    func viewRange(_ model: SIWSGoodsInfoDiscountsModel)
}

class SIWSDiscountsListCell: BaseCell {
    
    weak var baseDelegate: SIWSDiscountsListCellDelegate? {
        delegate as? SIWSDiscountsListCellDelegate
    }
    
    /// 活动分类
    var marketingCategory: SIWSHomeActivityType = .BOOK {
        didSet {
            if oldValue == marketingCategory {
                return
            }
            dataView.showRangeButton = marketingCategory != .CAFE
        }
    }
    
    override var model: Any? {
        didSet {
            guard let model = model as? SIWSGoodsInfoDiscountsModel else { return }
            dataView.model = model
            model.processingTimeShow()
            refreshTime()
        }
    }
    
    private lazy var dataView: SIWSActivityBaseView = {
        let view = SIWSActivityBaseView()
        view.delegate = self
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.storeShoppingActivityCountdownRefresh.name, object: nil)
        contentView.addSubviews([dataView])
        
        dataView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0,
                                            left: SpacingMacro.spacing_s,
                                            bottom: SpacingMacro.spacing_s,
                                            right: SpacingMacro.spacing_s))
        }
        
        dataView.rangeButton.setBackgroundColor(.color_background_brand_tertiary_6, .selected)
        dataView.rangeButton.setBackgroundColor(.color_background_brand_tertiary_6, .highlight)
        dataView.rangeButton.setBackgroundColor(.color_background_brand_tertiary_6, .normal)
        dataView.rangeButton.setColor(.color_text_icon_white_1, .normal)
        dataView.rangeButton.setColor(.color_text_icon_white_1, .highlight)
        dataView.rangeButton.setColor(.color_text_icon_white_1, .selected)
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
            self.dataView.timeLabel.text = "\(model.showTime)结束"
        } else {
            self.dataView.timeLabel.text = "\(model.endDate)结束"
        }
        self.dataView.timeLabel.textColor = model.displayCountdown ? .color_text_icon_error :  .color_text_icon_black_4
    }
}

extension SIWSDiscountsListCell: SIWSActivityBaseViewDelegate {
    func viewRange(_ model: SIWSGoodsInfoDiscountsModel) {
        self.baseDelegate?.viewRange(model)
    }
}
