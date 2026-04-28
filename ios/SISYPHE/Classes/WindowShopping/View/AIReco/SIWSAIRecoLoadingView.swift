//
//  SIWSAIRecoLoadingView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/9.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Lottie

class SIWSAIRecoLoadingView: UIView {

    private lazy var bgAnimationView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("AI_bg")
        imageView.loopMode = .loop
        return imageView
    }()
    
    private lazy var iconAnimationView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("AI_ball")
        imageView.loopMode = .loop
        return imageView
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        addSubview(bgAnimationView)
        bgAnimationView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        addSubview(iconAnimationView)
        iconAnimationView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 200, height: 200).sfit)
        }
    }

    func stop() {
        bgAnimationView.stop()
        iconAnimationView.stop()
    }
    
    func play() {
        bgAnimationView.play()
        iconAnimationView.play()
    }
    
}
