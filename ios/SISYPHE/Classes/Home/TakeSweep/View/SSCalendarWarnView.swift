//
//  SSCalendarWarnView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/29.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SSCalendarWarnView: UIView {
    
    lazy var tipImgView = UIImageView().then { imageView in
        imageView.image = R.image.sw_cerma_warn()
    }
    
    lazy var tipLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.text = "暂未无法识别"
        label.font = .xSemibold(14)
    }
    
    lazy var tipSecLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.text = "建议阅历画面清晰不倾斜，识别更准确"
        label.font = .xRegular(12)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.4)
        initViews()
    }
    
    func initViews() {
        addSubviews([tipImgView,tipLbl,tipSecLbl])
        tipImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(169)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipImgView.snp.bottom).offset(9)
        }
        
        tipSecLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipLbl.snp.bottom).offset(4)
        }
        
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
