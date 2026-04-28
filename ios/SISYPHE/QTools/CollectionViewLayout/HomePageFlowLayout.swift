//
//  HomePageFlowLayout.swift
//  SISYPHE
//
//  Created by Link on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

private let kScrollPageRatio: CGFloat = 0.4 // 翻页滚动距离比例
private let kVelocityMin: CGFloat = 0.3 // 翻页滚动速度
// 可滚动cell宽度
let kPageCellWidth: CGFloat = 327
let kPageCellPading: CGFloat = 1
class HomePageFlowLayout: UICollectionViewFlowLayout {
    var lastOffset: CGPoint!
    
    var isFast = true
    
    // 是否忽略 scrollPageWidth属性
    var ignoreScrollPageWidth = false
    
    var scrollPageWidth: CGFloat = 0
        
    override init() {
        super.init()
        lastOffset = CGPoint.zero
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepare() {
        super.prepare()
        scrollDirection = .horizontal
        if isFast {
            collectionView?.decelerationRate = .fast
        } else {
            collectionView?.decelerationRate = .normal
        }
    }
    
    override func targetContentOffset(forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint) -> CGPoint {
        if ignoreScrollPageWidth {
            return proposedContentOffset
        }
        
        let pageSpace = stepSpace()
        guard let collectionView = collectionView else {
            return proposedContentOffset
        }
        let letfInset = collectionView.contentInset.left
        let rightInset = collectionView.contentInset.right
        let offsetMax: CGFloat = collectionView.contentSize.width + rightInset - collectionView.bounds.width
        let offsetMin: CGFloat = -letfInset
        
        let subOffset = proposedContentOffset.x - lastOffset.x
        // 位移距离
        let offsetForCurrentPointX: CGFloat = abs(subOffset)
        let velocityX = velocity.x
        
        // 向左 true, 向右 fasle
        let direction: Bool = subOffset > 0

        var cOffsetX: CGFloat = 0
        if velocityX > kVelocityMin || velocityX < -kVelocityMin {
            cOffsetX = lastOffset.x + (velocityX > 0 ? pageSpace : -pageSpace)
        } else {
            if offsetForCurrentPointX > pageSpace * kScrollPageRatio {
                cOffsetX = lastOffset.x + (direction ? pageSpace : -pageSpace)
            } else {
                cOffsetX = lastOffset.x
            }
        }
        var pageOffsetX = CGFloat(Int((cOffsetX + 0.5 * pageSpace) / pageSpace)) * pageSpace - letfInset
        
        // 防止回弹
        if pageOffsetX >= offsetMax {
            pageOffsetX = offsetMax
        } else if pageOffsetX <= offsetMin {
            pageOffsetX = offsetMin
        }
        lastOffset.x = pageOffsetX
        return CGPoint(x: pageOffsetX, y: proposedContentOffset.y)
    }
    
    // 每滑动一页的间距
    public func stepSpace() -> CGFloat {
        if scrollPageWidth != 0 {
            return scrollPageWidth
        }
        return itemSize.width + minimumLineSpacing
    }
}
