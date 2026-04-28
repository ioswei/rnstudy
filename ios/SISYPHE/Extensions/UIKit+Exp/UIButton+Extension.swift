//
//  UIButton+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/7/30.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import UIKit

extension UIButton {
    /// sku属性标签
    /// - Returns: UIButton
    class func skuButton() -> UIButton {
        let button = UIButton()
        button.cornerRadius = 2
        button.backgroundColor = .xF0F0F0
        button.titleLabel?.font = .xLight(12)
        button.setTitle("黄色  陶瓷", for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.isUserInteractionEnabled = false
        button.isHidden = true
        return button
    }

    /// 点赞按钮便利方法
    class func thumbButton(thumbSize: CGFloat = 24) -> UIButton {
        let button = UIButton()

        let animationView = LottieAnimationView()
        animationView.animation = LottieAnimation.named("like_data")
        animationView.loopMode = .playOnce
        animationView.size = CGSize(width: thumbSize, height: thumbSize)
        animationView.tag = 999
        button.addSubview(animationView)
        animationView.snp.makeConstraints { maker in
            maker.width.height.equalTo(thumbSize)
            maker.centerX.centerY.equalToSuperview()
        }

        return button
    }
}
