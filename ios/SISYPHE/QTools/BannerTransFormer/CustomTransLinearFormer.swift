//
//  CustomTransLinearFormer.swift
//  SISYPHE
//
//  Created by blank on 2023/6/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewLayoutAttributes
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerView
import UIKit

class CustomTransLinearFormer: FSPagerViewTransformer {
    override func applyTransform(to attributes: FSPagerViewLayoutAttributes) {
        guard let pagerView = self.pagerView else {
            return
        }
        let position = attributes.position
        let scrollDirection = pagerView.scrollDirection
        guard scrollDirection == .horizontal else {
            // This type doesn't support vertical mode
            return
        }
        let scale = max(1 - (1 - self.minimumScale) * abs(position), self.minimumScale)
        let transform = CGAffineTransform(scaleX: scale, y: scale)
        attributes.transform = transform
        let zIndex = (1 - abs(position)) * 10
        attributes.zIndex = Int(zIndex)
    }

    override open func proposedInteritemSpacing() -> CGFloat {
        return 0
    }
}
