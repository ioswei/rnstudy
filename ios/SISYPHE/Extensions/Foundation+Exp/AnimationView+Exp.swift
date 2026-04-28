//
//  AnimationView+Exp.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Lottie

extension LottieAnimationView {
    
    /// 播放网络 json
    /// - Parameter url: 地址
    func exp_playFromURL(url: String) {
        guard let animation = LottieAnimation.named(url) else {
            return
        }
        self.animation = animation
        self.play()
    }
    
}
