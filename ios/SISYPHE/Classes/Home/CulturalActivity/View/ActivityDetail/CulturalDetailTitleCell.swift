//
//  CulturalTitleCell.swift
//  SISYPHE
//
//  Created by awl on 2023/6/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class CulturalDetailTitleCell: BaseCell {
    var detailModel = CulturalActivityDetailModel() {
        didSet {
            let infoModal = detailModel.baseInfo
            activityTitleLabel.cityName = infoModal.areaCity
            activityTitleLabel.activeityTitle = infoModal.activityName
            
            if detailModel.tourActivityInfo.activityInfoList.count <= 1 {
                activityTitleLabel.snp.updateConstraints { make in
                    make.bottom.equalTo(-16)
                }
            } else {
                activityTitleLabel.snp.updateConstraints { make in
                    make.bottom.equalTo(0)
                }
            }
        }
    }
    
    // 活动标题
    lazy var activityTitleLabel = ActivityTitleLabel().then { label in
        label.titleFont = .sBold(18)
        label.titleLineHeight = 28
        
        label.setupCityThemeActivityDetail()
    }
    
    override func mounted() {
        backgroundColor = .white
    }
    
    override func viewLayout() {
        // 加载UI
        
        backgroundColor = .color_background_gray_1
        let backgroundView = UIView()
        backgroundView.backgroundColor = .white
        
        backgroundView.clipsToBounds = true
        backgroundView.layer.cornerRadius = 4
        backgroundView.layer.maskedCorners = [.layerMaxXMinYCorner, .layerMinXMinYCorner]
        
        self.contentView.addSubview(backgroundView)
        backgroundView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        self.contentView.addSubviews([
            self.activityTitleLabel,
        ])
        
        // 布局
        activityTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_s * 2)
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s * 2)
            make.top.equalTo(contentView).offset(SpacingMacro.spacing_s * 2)
            make.bottom.equalTo(0)
        }
    }
}
