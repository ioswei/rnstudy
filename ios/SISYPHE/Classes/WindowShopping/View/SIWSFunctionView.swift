//
//  SIWSFunctionView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/3.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWSFunctionView: UIView {

    var model: SIWSAppFunction? {
        didSet {
            guard let model = model else { return }
            titleLabel.text = model.title
            iconImageView.image = model.iconImage
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_white_1
        label.numberOfLines = 1
        label.textAlignment = .center
        return label
    }()
    
    lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        return view
    }()
    
    lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = .radius_m
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)

        addSubviews([bgImageView,
                     titleLabel,
                     iconImageView])
       
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.top.equalTo(15.sfit)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.top.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func height() -> CGFloat {
        return 80.5.sfit
    }
}
