//
//  MallWaterFlowLayout.swift
//  SISYPHE
//
//  Created by blank on 2023/11/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

@objc protocol MallWaterFlowLayoutDelegate: NSObjectProtocol {
    /// 每个section 边距（默认为0）
    @objc optional func insetForSection(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> UIEdgeInsets
    
    /// 每个section 列间距（默认为0）
    @objc optional func lineSpacing(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> CGFloat
    
    /// 每个section item之间间距（默认为0）
    @objc optional func interitemSpacing(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> CGFloat
}

class MallWaterFlowLayout: UICollectionViewFlowLayout {
    var getAllWidthClosure: (([CGFloat]) -> Void)?
    
    weak var delegate: MallWaterFlowLayoutDelegate?
    
    private var sectionInsets: UIEdgeInsets = .zero
    private var lineSpacing: CGFloat = 0
    private var interitemSpacing: CGFloat = 0
    private var contentWidth: CGFloat = 0
    private var oldSectionWidthArray: [CGFloat] = []
    
    lazy var layoutAttributesForItems = [UICollectionViewLayoutAttributes]()
    
    var sectionWidthArray: [CGFloat] = [] {
        didSet {
            oldSectionWidthArray = sectionWidthArray
            self.getAllWidthClosure?(sectionWidthArray)
        }
    }
    
    override func prepare() {
        super.prepare()
        guard let collectionView = collectionView else { return }
        layoutAttributesForItems.removeAll()
        sectionWidthArray.removeAll()
        var array: [CGFloat] = []
        var lastXEnd: CGFloat = 0.0
        // 前面section结束的X
        var lastX = 0.0
        // section遍历
        for section in 0 ..< collectionView.numberOfSections {
            // 遍历cell
            var lastY = 0.0
            var lastEndWidth = 0.0
            if let delegate = delegate {
                if let inset = delegate.insetForSection?(collectionView: collectionView, layout: self, section: section) {
                    sectionInsets = inset
                    lastX = lastX + sectionInsets.left
                    lastY = lastY + sectionInsets.top
                }
                if let lineSpacing = delegate.lineSpacing?(collectionView: collectionView, layout: self, section: section) {
                    self.lineSpacing = lineSpacing
                }
                if let interitem = delegate.interitemSpacing?(collectionView: collectionView, layout: self, section: section) {
                    interitemSpacing = interitem
                }
            }
            
            for item in 0 ..< collectionView.numberOfItems(inSection: section) {
                let indexPath = IndexPath(item: item, section: section)
                guard let attributes = super.layoutAttributesForItem(at: indexPath) else { continue }
                if indexPath.row == 0 {
                    // 第一个
                    attributes.frame = CGRect(x: lastX, y: lastY, width: attributes.frame.size.width, height: attributes.frame.size.height)
                    lastEndWidth = attributes.frame.size.width
                } else {
                    if lastY + interitemSpacing + attributes.frame.size.height + sectionInsets.bottom > collectionView.frame.size.height {
                        // 换行
                        lastX = lastEndWidth + lineSpacing + lastX
                        attributes.frame = CGRect(x: lastX, y: sectionInsets.top, width: attributes.frame.size.width, height: attributes.frame.size.height)
                        lastEndWidth = attributes.frame.size.width
                        lastY = sectionInsets.top
                    } else {
                        attributes.frame = CGRect(x: lastX, y: lastY + interitemSpacing, width: attributes.frame.size.width, height: attributes.frame.size.height)
                        lastEndWidth = max(attributes.frame.size.width, lastEndWidth)
                    }
                }
                lastY = lastY + attributes.frame.size.height
                // 最后一个
                if indexPath.row == collectionView.numberOfItems(inSection: section) - 1 {
                    // prepare会多次，布局为0时为成功布局完成
                    if attributes.frame.origin.x != 0 {
                        array.append(attributes.frame.origin.x + lastEndWidth + sectionInsets.right - lastXEnd)
                        lastXEnd = attributes.frame.origin.x + lastEndWidth + sectionInsets.right
                    }
                    lastX = attributes.frame.origin.x + lastEndWidth + sectionInsets.right
                    contentWidth = lastX
                }
                layoutAttributesForItems.append(attributes)
            }
        }
        sectionWidthArray = array
    }
    
    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        return layoutAttributesForItems
    }
    
    override var collectionViewContentSize: CGSize {
        if contentWidth <= QWidthScreen {
            return CGSize(width: QWidthScreen + 1, height: 0)
        }
        return CGSize(width: contentWidth, height: 0)
    }
}
