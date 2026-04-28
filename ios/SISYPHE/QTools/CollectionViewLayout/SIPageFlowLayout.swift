//
//  HomePageFlowLayout.swift
//  SISYPHE
//
//  Created by Link on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

private let kScrollPageRatio: CGFloat = 0.4 // 翻页滚动距离比例
private let kVelocityMin: CGFloat = 0.3 // 翻页滚动速度
class SIPageFlowLayout: UICollectionViewFlowLayout {
    /// 计算比例要的 滑动距离
    var threshold: CGFloat = BlockbusterCardCell.cardWitdh
    /// 左边或者顶部固定间距
    var padding: CGFloat = SpacingMacro.spacing_m
    /// 偏移量
    var transformX = SpacingMacro.spacing_m - SpacingMacro.spacing_s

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
        if isFast {
            collectionView?.decelerationRate = .fast
        } else {
            collectionView?.decelerationRate = .normal
        }
    }

    override func shouldInvalidateLayout(forBoundsChange newBounds: CGRect) -> Bool {
        return true
    }

    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        guard let collectionView = collectionView,
              let array = super.layoutAttributesForElements(in: rect)
        else { return nil }
        let visibleRect = CGRect(origin: collectionView.contentOffset, size: collectionView.bounds.size)
        if scrollDirection == .vertical {
            return verticalLayoutAttributesForElements(array, visibleRect)
        }
        return horizontalLayoutAttributesForElements(array, visibleRect)
    }

    private func verticalLayoutAttributesForElements(_ array: [UICollectionViewLayoutAttributes], _ visibleRect: CGRect) -> [UICollectionViewLayoutAttributes] {
        for attributes in array {
            attributes.frame.origin.x = sectionInset.left
            let distance = attributes.frame.minY - visibleRect.minY
            if distance >= threshold {
                attributes.transform = .identity
            } else {
                if distance <= padding {
                    let fromtopPadding = padding - distance
                    let percent = min(1, fromtopPadding / (threshold - padding))
                    let transform = CGAffineTransform(
                        a: 1, b: 0, c: 0, d: 1,
                        tx: 0,
                        ty: -percent * transformX
                    )
                    attributes.transform = transform
                }
            }
        }
        return array
    }

    private func horizontalLayoutAttributesForElements(_ array: [UICollectionViewLayoutAttributes], _ visibleRect: CGRect) -> [UICollectionViewLayoutAttributes] {
        for attributes in array {
            attributes.frame.origin.y = sectionInset.top
            let distance = attributes.frame.minX - visibleRect.minX
            if distance >= threshold {
                attributes.transform = .identity
            } else {
                if distance <= padding {
                    let frompadding = padding - distance
                    let percent = min(1, frompadding / (threshold - padding))
                    let transform = CGAffineTransform(
                        a: 1, b: 0, c: 0, d: 1,
                        tx: -percent * transformX,
                        ty: 0
                    )
                    attributes.transform = transform
                }
            }
        }
        return array
    }

    override func targetContentOffset(forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint) -> CGPoint {
        if ignoreScrollPageWidth {
            return proposedContentOffset
        }

        guard let collectionView = collectionView else {
            return proposedContentOffset
        }
        if scrollDirection == .vertical {
            return verticalContentOffset(forProposedContentOffset: proposedContentOffset, withScrollingVelocity: velocity, collectionView)
        } else {
            return horizontalContentOffset(forProposedContentOffset: proposedContentOffset, withScrollingVelocity: velocity, collectionView)
        }
    }

    private func verticalContentOffset(forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint, _ collectionView: UICollectionView) -> CGPoint {
        let pageSpace = stepSpace()
        let topInset = sectionInset.top + collectionView.contentInset.top
        let bottomInset = sectionInset.bottom + collectionView.contentInset.bottom
        let offsetMax: CGFloat = collectionView.contentSize.height + bottomInset - collectionView.bounds.height
        let offsetMin: CGFloat = -topInset

        let subOffset = proposedContentOffset.y - lastOffset.y
        // 位移距离
        let offsetForCurrentPointY: CGFloat = abs(subOffset)
        let velocityY = velocity.y

        // 向上 true, 向下 fasle
        let direction: Bool = subOffset > 0

        var cOffsetY: CGFloat = 0
        if velocityY > kVelocityMin || velocityY < -kVelocityMin {
            cOffsetY = lastOffset.y + (velocityY > 0 ? pageSpace : -pageSpace)
        } else {
            if offsetForCurrentPointY > pageSpace * kScrollPageRatio {
                cOffsetY = lastOffset.y + (direction ? pageSpace : -pageSpace)
            } else {
                cOffsetY = lastOffset.y
            }
        }
        var pageOffsetY = CGFloat(Int((cOffsetY + 0.5 * pageSpace) / pageSpace)) * pageSpace - topInset

        // 防止回弹
        if pageOffsetY >= offsetMax {
            pageOffsetY = offsetMax
        } else if pageOffsetY <= offsetMin {
            pageOffsetY = offsetMin
        }
        lastOffset.y = pageOffsetY + sectionInset.top + collectionView.contentInset.top
        return CGPoint(x: proposedContentOffset.y, y: pageOffsetY + sectionInset.top + collectionView.contentInset.top)
    }

    private func horizontalContentOffset(forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint, _ collectionView: UICollectionView) -> CGPoint {
        let pageSpace = stepSpace()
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

        var cOffsetX: CGFloat = 0.0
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
        if scrollDirection == .vertical {
            return itemSize.height + minimumLineSpacing
        } else {
            return itemSize.width + minimumLineSpacing
        }
    }
}
