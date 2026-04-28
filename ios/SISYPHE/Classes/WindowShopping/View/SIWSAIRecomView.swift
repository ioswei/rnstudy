//
//  SIWSAIRecomView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWSAIRecomView : UIView {
    
    var model: SIWindowShoppingModel? {
        didSet {
            if model == nil {
                return
            }
            backgroundColor = .clear
            titleImageView.isHidden = false
            desLabel.isHidden = false
            gradientLayer.isHidden = false
            iconImageView.isHidden = false
        }
    }
    
    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_03_400()
        label.numberOfLines = 1
        label.text = "AI为你定制专属好书"
        label.textColor = .color_text_icon_black_3
        label.isHidden = true
        return label
    }()
    
    private lazy var contentView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical            // 纵向排列
        stackView.spacing = SpacingMacro.spacing_xxxs                // 子视图之间的间距为 4
        stackView.distribution = .equalSpacing // 可选：不强制拉伸
        stackView.alignment = .leading
        
        // 添加子视图
        stackView.addArrangedSubview(titleImageView)
        stackView.addArrangedSubview(desLabel)
        return stackView
    }()
    
    private lazy var titleImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_home_ai_title")
        view.isHidden = true
        return view
    }()
    
    private lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ai_cion")
        view.isHidden = true
        return view
    }()
    
    private lazy var gradientLayer: CAGradientLayer = {
        let layer = CAGradientLayer()
        layer.colors = [
            UIColor(red: 0.828, green: 1, blue: 0.887, alpha: 1).cgColor,
            UIColor(red: 1, green: 0.929, blue: 0.929, alpha: 1).cgColor
        ]
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0.25, y: 0.5)
        layer.endPoint = CGPoint(x: 0.75, y: 0.5)
        layer.frame = CGRect(x: 0, y: 0, width: Self.size().width, height: Self.size().height)
        return layer
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        cornerRadius = .radius_m
        self.layer.addSublayer(gradientLayer)
        gradientLayer.isHidden = true
        
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 34, height: 34).sfit)
            make.centerY.equalToSuperview()
        }
        
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(iconImageView.snp.left)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func size() ->CGSize {
        return CGSize(width: (QWidthScreen - SpacingMacro.spacing_m*2 - SpacingMacro.spacing_s) / 2.0, height: 80.5.sfit)
    }
}
