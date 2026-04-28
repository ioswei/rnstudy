//
//  CustomTransFormer.swift
//  FSPagerViewExample
//
//  Created by Link on 2023/4/18.
//  Copyright © 2023 Wenchao Ding. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerViewLayoutAttributes
import class SiSYPHEUIKit.FSPagerView
import UIKit

class CustomTransFormer: FSPagerViewTransformer {
    override func applyTransform(to attributes: FSPagerViewLayoutAttributes) {
        guard let pagerView = pagerView else {
            return
        }
        let position = attributes.position
        let scrollDirection = pagerView.scrollDirection
        switch position {
        case -CGFloat.greatestFiniteMagnitude ... -0.5:
            attributes.alpha = 0
        case -0.5 ..< 0.5:
            attributes.alpha = 1
            attributes.zIndex = Int((1 - position)*CGFloat(10))
            let direction: CGFloat = position < 0 ? 1 : -1
            let theta = position * .pi*(scrollDirection == .horizontal ? 1 : -1)
            let radius = scrollDirection == .horizontal ? attributes.bounds.width : attributes.bounds.height
            var transform3D = CATransform3DIdentity
            transform3D.m34 = -0.002
            switch scrollDirection {
            case .horizontal:
                // ForwardX -> RotateY -> BackwardX
                attributes.center.x += direction*radius*0.5 // ForwardX
                transform3D = CATransform3DRotate(transform3D, theta, 0, 1, 0) // RotateY
                transform3D = CATransform3DTranslate(transform3D, -direction*radius*0.5, 0, 0) // BackwardX
            case .vertical:
                // ForwardY -> RotateX -> BackwardY
                attributes.center.y += direction*radius*0.5 // ForwardY
                transform3D = CATransform3DRotate(transform3D, theta, 1, 0, 0) // RotateX
                transform3D = CATransform3DTranslate(transform3D, 0, -direction*radius*0.5, 0) // BackwardY
            }
            attributes.transform3D = transform3D
        case 0.5 ... CGFloat.greatestFiniteMagnitude:
            attributes.alpha = 0
        default:
            attributes.alpha = 0
            attributes.zIndex = 0
        }
    }
}
