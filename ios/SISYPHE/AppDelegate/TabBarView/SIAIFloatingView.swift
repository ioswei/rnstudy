//
//  SIAiFloatingView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Lottie
import SiSYPHEUIKit

class SIAIFloatingView: UIView {
    
    /// AI 悬浮入口
    private lazy var animationView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("ai_tab_bar_icon")
        imageView.loopMode = .loop
        return imageView
    }()
    
    private lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func layoutUI() {
        backgroundColor = .clear

        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: -24.sfit))
        }
        contentView.backgroundColor = UIColor.white.withAlphaComponent(0.5)
        contentView.layer.cornerRadius = Self.size().height / 2.0
        contentView.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.12).cgColor
        contentView.layer.shadowOffset = CGSize(width: 0, height: 3)
        contentView.layer.shadowOpacity = 1
        contentView.layer.shadowRadius = 8
        contentView.layer.masksToBounds = false
        contentView.si.addCoverBlur(.light, 1)

        addSubview(animationView)
        animationView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.size.equalTo(CGSize(width: 32, height: 32).sfit)
            make.centerY.equalToSuperview()
        }
        animationView.play()
        
    }
    
    class func size() -> CGSize {
        return CGSize(width: 52, height: 48).sfit
    }
}

