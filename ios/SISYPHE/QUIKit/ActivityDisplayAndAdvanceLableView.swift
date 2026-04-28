//
//  ActivityDisplayAndAdvanceLableView.swift
//  SISYPHE
//
//  Created by blank on 2023/5/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.ActivityTaggingStyle
import UIKit

class ActivityDisplayAndAdvanceLableView: UIView {
    // MARK: - override system
    
    /// 是否显示了标签
    var isShowTag: Bool = false {
        didSet {
            isHidden = isShowTag ? false : true
        }
    }
    
    /// 设置是否需要显示预售标签逻辑 个别地方需要单独处理 任何情况不展示 默认是需要
    var isShowAdvanceBuy: Bool = true {
        didSet {
            isShowTag = isShowAdvanceBuy || isShowActivity ? false : true
        }
    }
    
    /// 设置是否需要显示活动标签逻辑 个别地方需要单独处理 任何情况不展示 默认是需要
    var isShowActivity: Bool = true {
        didSet {
            isShowTag = (!isShowAdvanceBuy && !isShowActivity) ? false : true
        }
    }
    
    var style: ActivityTaggingStyle = .redBorderHeightLow {
        didSet {
            if oldValue != style {
                activityDisplayLableView.style = style
                showHieght = style.height
            }
        }
    }
    
    var showHieght: CGFloat = 13 {
        didSet {
            activityDisplayLableView.snp.remakeConstraints { make in
                make.right.equalToSuperview()
                make.left.equalTo(self.advanceBuyLabel.snp.right).offset(2)
                make.centerY.equalTo(self.advanceBuyLabel)
                make.top.bottom.equalToSuperview()
                make.height.equalTo(self.showHieght)
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    // MARK: - viewLayout
    
    private func viewLayout() {
        backgroundColor = .clear
        addSubview(advanceBuyLabel)
        addSubview(activityDisplayLableView)
        
        advanceBuyLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.size.equalTo(UILabel.newAdvanceBuyLabelSize)
        }
        
        activityDisplayLableView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.left.equalTo(self.advanceBuyLabel.snp.right).offset(2)
            make.centerY.equalTo(self.advanceBuyLabel)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(self.showHieght)
        }
    }
    
    // MARK: - Method
    
    /// 配置数据
    /// - Parameters:
    ///   - advanceBuy: 是否预售
    ///   - goodsActivityDTOS: 营销标签数据
    func setAdvanceBuy(isAdvanceBuy: Bool, goodsActivityDTOS: [ProductActivityModel]?) {
        if isShowAdvanceBuy {
            advanceBuyLabel.isHidden = isAdvanceBuy ? false : true
        } else {
            advanceBuyLabel.isHidden = true
        }
        activityDisplayLableView.models = goodsActivityDTOS
        if isShowActivity {
            activityDisplayLableView.isHidden = (goodsActivityDTOS?.count ?? 0) > 0 ? false : true
        } else {
            activityDisplayLableView.isHidden = true
        }
        
        activityDisplayLableView.snp.remakeConstraints { make in
            make.right.equalToSuperview()
            if advanceBuyLabel.isHidden {
                make.left.equalTo(self.advanceBuyLabel.snp.left)
            } else {
                make.left.equalTo(self.advanceBuyLabel.snp.right).offset(2)
            }
            make.height.equalTo(self.showHieght)
            make.centerY.equalTo(self.advanceBuyLabel)
            make.top.bottom.equalToSuperview()
        }
        isShowTag = (!advanceBuyLabel.isHidden || !activityDisplayLableView.isHidden) ? true : false
    }
    
    // MARK: - lazy
    
    private lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
        label.isHidden = true
    }
    
    private lazy var advanceBuyLabel = UILabel.newAdvanceBuyLabel()
}
