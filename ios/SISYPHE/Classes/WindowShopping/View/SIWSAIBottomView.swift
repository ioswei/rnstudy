//
//  SIWSAIBottomView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/14.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen
import UIKit

class SIWSAIBottomView: UIView {
    
    /// 背景蒙版
    private lazy var backgroundViewBlur: UIVisualEffectView = {
        let effect = UIBlurEffect(style: .dark)
        let effectView = UIVisualEffectView(effect: effect)
        effectView.cornerRadius = 0
        effectView.clipsToBounds = true
        effectView.alpha = 0.9
        return effectView
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_01_400()
        label.textColor = .color_text_icon_black_1
        label.text = "在店选书找书问AI..."
        label.numberOfLines = 1
        return label
    }()
    
    private lazy var aiIconImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.loopMode = .loop
        return imageView
    }()
    
    private lazy var contentView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.white
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        let layer = CAGradientLayer()
        layer.colors =  [
            UIColor.adapterColor("#2FC563").cgColor,
            UIColor.adapterColor("#EA4040").cgColor
        ]
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 1, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen - 20.sfit * 2.0, height: 56.sfit)
        contentView.layer.addSublayer(layer)
        
        addSubview(backgroundViewBlur)
        backgroundViewBlur.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        let blurView = backgroundViewBlur.contentView
        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 1).cgColor, UIColor.black.cgColor],
                                      locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                      end: CGPoint(x: 1, y: 1))
        blurView.backgroundColor = .xBlack(0.17)
        
        contentView.cornerRadius = .radius_m
        bgView.cornerRadius = .radius_m

        aiIconImageView.animation = LottieAnimation.named("ai_tab_bar_icon")
        aiIconImageView.play()
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.height.equalTo(56.sfit)
            make.edges.equalTo(UIEdgeInsets(top: 16, left: 20, bottom: 32, right: 20).sfit)
        }
        
        contentView.addSubviews([bgView,
                                 titleLabel,
                                 aiIconImageView])
        
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 2, left: 2, bottom: 2, right: 2))
        }
        
        aiIconImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.size.equalTo(CGSize(width: 32, height: 32).sfit)
            make.centerY.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(aiIconImageView.snp.right).offset(SpacingMacro.spacing_s)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func height() -> CGFloat {
        return 56.sfit + 16.sfit + 32.sfit
    }
}
