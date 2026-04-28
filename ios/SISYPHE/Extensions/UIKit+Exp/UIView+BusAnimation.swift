//
//  UIView+Animation.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import UIKit

extension UIView {
    func shake() {
        let anim2 = CAKeyframeAnimation(keyPath: "transform.rotation.z")
        anim2.duration = 0.5
        anim2.beginTime = 0.25
        anim2.values = [0, -Double.pi / 4, Double.pi / 4, 0]
        anim2.repeatCount = 2
        self.layer.anchorPoint = CGPoint(x: 0.5, y: 0.5)
        
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = 0.75
        anim.beginTime = 0
        anim.autoreverses = false
        anim.isRemovedOnCompletion = false
        anim.fillMode = .forwards
        anim.values = [1.0, 2.0, 1.0]
        anim.repeatCount = 1
        
        let group = CAAnimationGroup()
        group.animations = [anim, anim2]
        group.duration = 0.75
        group.isRemovedOnCompletion = false
        group.fillMode = .forwards
        
        self.layer.add(group, forKey: nil)
    }
    
    func scale() {
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = 0.5
        anim.values = [1.0, 2.0, 1.0]
        anim.repeatCount = 1
        self.layer.add(anim, forKey: nil)
    }
    
    func heartbeat() {
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = 0.5
        anim.values = [1.0, 1.5, 2, 1.5, 1.0]
        anim.repeatCount = 2
        self.layer.add(anim, forKey: nil)
    }
    
    /// 阅历摇摆效果
    /// - Parameter fast: 是否快速
    func quiver(_ fast: Bool = false) {
        let anim = CAKeyframeAnimation(keyPath: "transform.rotation.z")
        let radio = Double(5.0 * .pi / 180)
        if fast {
            anim.duration = 0.16
            anim.values = [radio, -radio, radio]
        } else {
            anim.duration = 0.8
            anim.values = [0, radio, -radio, radio, 0]
        }
        anim.repeatCount = fast ? MAXFLOAT : 2
        self.layer.anchorPoint = CGPoint(x: 0.5, y: 0.5)
        self.layer.add(anim, forKey: nil)
    }
    
    func sideJitter() {
        // 创建左右抖动动画
        let animation = CAKeyframeAnimation()
        animation.keyPath = "transform.translation.x"
        let s = 2
        animation.values = [-s, 0, s, 0, -s, 0, s, 0]
        animation.duration = 0.25
        animation.repeatCount = 1
        self.layer.add(animation, forKey: "shake")
    }
    
    func sideY(_ fast: Bool = false) {
        // 上下抖动动画
        let shakeAnimation = CAKeyframeAnimation(keyPath: "transform.translation.y")
        shakeAnimation.values = [0, 8, 0, -8, 0]
        shakeAnimation.duration = fast ? 0.16 : 0.8
        //        shakeAnimation.speed = fast ? 5 : 1
        shakeAnimation.repeatCount = fast ? MAXFLOAT : 2
        self.layer.anchorPoint = CGPoint(x: 0.5, y: 0.5)
        self.layer.add(shakeAnimation, forKey: nil)
    }
    
    /// 闪烁
    func aphla(_ fast: Bool = false) {
        let shakeAnimation = CAKeyframeAnimation(keyPath: "opacity")
        shakeAnimation.values = [1, 0.1, 1]
        shakeAnimation.duration = fast ? 0.13 : 2
        //        shakeAnimation.speed = fast ? 15 : 1
        shakeAnimation.repeatCount = fast ? MAXFLOAT : 1
        self.layer.anchorPoint = CGPoint(x: 0.5, y: 0.5)
        self.layer.add(shakeAnimation, forKey: nil)
    }
    
    /// 呼吸
    func breath(_ fast: Bool = false) {
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = fast ? 0.13 : 0.8
        anim.values = [1.0, 1.06, 1.12, 1.06, 1.0]
        //        anim.speed = fast ? 6 : 1
        anim.repeatCount = fast ? 100 : 2
        self.layer.add(anim, forKey: nil)
    }
    
    /// 礼物点击放大
    func breathBounce() {
        let anim = CAKeyframeAnimation(keyPath: "transform.scale")
        anim.duration = 0.3
        anim.values = [1.0, 1.06, 1.12, 1.06, 1.0, 0.94, 1.0]
        anim.repeatCount = 1
        self.layer.add(anim, forKey: nil)
    }
}
