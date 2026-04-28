//
//  VerticalLeftAlignmentFlowLayout.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/6/28.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class VerticalLeftAlignmentFlowLayout: UICollectionViewFlowLayout {
    
    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        guard let superAttributesList = super.layoutAttributesForElements(in: rect) else { return nil }
        guard let attributesList =  superAttributesList.map({ $0.copy() }) as? [UICollectionViewLayoutAttributes] else { return nil }
        guard let layoutCollectionView = self.collectionView else { return nil}
        for (index, attributes) in attributesList.enumerated() {
            if attributes.representedElementCategory == .cell {
                if attributes.indexPath.item > 0 && index > 0 {
                    let preAttributes = attributesList[index - 1]
                    if preAttributes.frame.minY == attributes.frame.minY {
                        var spacing = self.minimumInteritemSpacing
                        if let layoutDelegate = layoutCollectionView.delegate as? UICollectionViewDelegateFlowLayout {
                            if let delegateSpacing = layoutDelegate.collectionView?(layoutCollectionView, layout: self, minimumInteritemSpacingForSectionAt: attributes.indexPath.section) {
                                spacing = delegateSpacing
                            }
                        }
                        attributes.frame.origin.x = preAttributes.frame.maxX + spacing
                        continue
                    }
                }

                var leading = self.sectionInset.left
                if let layoutDelegate = layoutCollectionView.delegate as? UICollectionViewDelegateFlowLayout {
                    if let delegateLeading = layoutDelegate.collectionView?(layoutCollectionView, layout: self, insetForSectionAt: attributes.indexPath.section) {
                        leading = delegateLeading.left
                    }
                }
                attributes.frame.origin.x = leading

            }
        }
        return attributesList
    }
}

class HorizontalLeftAlignmentLayout: UICollectionViewFlowLayout {
    
    lazy var layoutAttributesForItems = [UICollectionViewLayoutAttributes]()
    
    private var contentWidth: CGFloat = 0
    
    override var collectionViewContentSize: CGSize {
        return CGSize(width: self.contentWidth, height: 0)
    }
    
    override func prepare() {
        super.prepare()
        guard let collectionView = self.collectionView else { return }
        var maxXForRows = [CGFloat: CGFloat]()
        for section in 0 ..< collectionView.numberOfSections {
            for item in 0 ..< collectionView.numberOfItems(inSection: section) {
                let indexPath = IndexPath(item: item, section: section)
                guard let attributes = super.layoutAttributesForItem(at: indexPath) else { continue }
                let minY = attributes.frame.minY
                if let maxX = maxXForRows[minY] {
                    attributes.frame.origin.x = maxX + self.minimumInteritemSpacing
                    maxXForRows[minY] = attributes.frame.maxX
                } else {
                    if let deltaY = maxXForRows.keys.first(where: { ($0 - minY).abs < attributes.frame.height }),
                        let maxX = maxXForRows[deltaY] {
                        attributes.frame.origin.x = maxX + self.minimumInteritemSpacing
                        attributes.frame.origin.y = deltaY
                        maxXForRows[deltaY] = attributes.frame.maxX
                    } else {
                        attributes.frame.origin.x = self.sectionInset.left
                        maxXForRows[minY] = attributes.frame.maxX
                    }
                }
                self.layoutAttributesForItems.append(attributes)
            }
        }
        self.contentWidth = (maxXForRows.values.max() ?? 0) + self.sectionInset.right
    }
    
    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        return self.layoutAttributesForItems
    }
}
