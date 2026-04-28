//
//  WinWillThemeShelfCover.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


class WinWillThemeShelfCover: UIView {
    
    lazy var collectionView: UICollectionView = {
        let layout = BookshelfLayout()
        layout.itemSize = CGSize(width: 73.fit, height: 111.fit)
        layout.minimumInteritemSpacing = 12.fit
        layout.minimumLineSpacing = 12.fit
        layout.sectionInset = UIEdgeInsets(
            top: 0, left: layout.leftPadding,
            bottom: 0, right: QWidthScreen - 124.fit
        )
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.bounces = false
        collectionView.register(cellWithClass: CoverItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    var goodsList = [GoodsResultModel]()
    private var dataSource = [Int]()
    private let cycleCount = 20
    var currentItem = 0
    
    var scrollClosure: ((CGPoint) -> Void)?
    var displayClousre: ((Int) -> Void)?
    var selectionClosure: ((Int) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setContentOffset(_ offset: CGPoint) {
        self.collectionView.contentOffset = offset
    }
    
    func restoreToCenter() {
        if self.goodsList.count < 4 {
            return
        }
        let cycleStartIndex = self.cycleCount / 2 * self.goodsList.count + self.currentItem
        let originX = cycleStartIndex.cgFloat * 85.fit
        self.collectionView.contentOffset = CGPoint(x: originX, y: 0)
    }
    
    func reloadData() {
        DispatchQueue.global(qos: .userInteractive).async {
            self.dataSource.removeAll()
            if self.goodsList.count < 4 {
                self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
            } else {
                for _ in 0 ..< self.cycleCount {
                    self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
                }
            }
            DispatchQueue.main.async {
                self.collectionView.reloadData()
                self.restoreToCenter()
            }
        }
    }
}

extension WinWillThemeShelfCover: UICollectionViewDataSource, UICollectionViewDelegate {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.dataSource.count
    }
    
    func collectionView(
        _ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath
    ) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CoverItemCell.self, for: indexPath)
        let model = self.goodsList[indexPath.item % self.goodsList.count]
        if model.spuType == 1 || model.spuType == 4{
            cell.imageView.si.loadBookImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
        } else {
            cell.imageView.si.loadBookImagePath(path: model.appImgUrl)
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = indexPath.item % self.goodsList.count
        self.selectionClosure?(item)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.isDragging || scrollView.isTracking || scrollView.isDecelerating {
            self.scrollClosure?(scrollView.contentOffset)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let indexPaths = self.collectionView.indexPathsForVisibleItems.sorted()
        if let leftIndexPath = indexPaths.first(where: { indexPath in
            if let cell = self.collectionView.cellForItem(at: indexPath) {
                return self.collectionView.convert(cell.frame, to: self).minX > 0
            }
            return false
        }) {
            self.currentItem = leftIndexPath.item % self.goodsList.count
            self.restoreToCenter()
            self.displayClousre?(self.currentItem)
        }
    }
}

internal class CoverItemCell: UICollectionViewCell {
    
    let imageView = ImageCommodityView().then { imageView in
        imageView.cornerRadius = 3.fit
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.imageView)
        self.imageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

internal class BookshelfLayout: UICollectionViewFlowLayout {
    
    var threshold: CGFloat = 136.fit
    /// (原始宽度*缩放比例-原始宽度)/2+左边固定间距
    var leftPadding: CGFloat = 51.fit
    /// (原始高度*缩放比例-原始高度)/2
    var transformY = 17.fit
    /// (原始宽度*缩放比例-原始宽度)/2
    var transformX = 11.5.fit
    /// 缩放比例
    var ratio: CGFloat = 96 / 73
    
    /// 限制滑动方向-横向
    override var scrollDirection: UICollectionView.ScrollDirection {
        get { return .horizontal }
        set { super.scrollDirection = .horizontal }
    }
    
    override init() {
        super.init()
        self.scrollDirection = .horizontal
    }
    
    override func shouldInvalidateLayout(forBoundsChange newBounds: CGRect) -> Bool {
        return true
    }
    
    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        guard let collectionView = self.collectionView,
              let array = super.layoutAttributesForElements(in: rect)
        else { return nil }
        let visibleRect = CGRect(origin: collectionView.contentOffset, size: collectionView.bounds.size)
        array.forEach({ attributes in
            attributes.frame.origin.y = 0
            let distance = attributes.frame.minX - visibleRect.minX
            if distance >= self.threshold {
                attributes.transform = .identity
            } else {
                if distance > self.leftPadding {
                    let percent = (self.threshold - distance) / (self.threshold - self.leftPadding)
                    let distanceRatio = 1 + (self.ratio - 1) * percent
                    let distanceX = self.transformX * percent
                    let distanceY = self.transformY * percent
                    let transform = CGAffineTransform(
                        a: distanceRatio, b: 0, c: 0, d: distanceRatio,
                        tx: -distanceX, ty: distanceY
                    )
                    attributes.transform = transform
                } else {
                    let fromLeftPadding = self.leftPadding - distance
                    let percent = min(1, fromLeftPadding / (self.threshold - self.leftPadding))
                    let transform = CGAffineTransform(
                        a: self.ratio, b: 0, c: 0, d: self.ratio,
                        tx: -transformX - percent * (self.leftPadding - self.minimumInteritemSpacing),
                        ty: self.transformY
                    )
                    attributes.transform = transform
                }
            }
        })
        return array
    }
    
    override func targetContentOffset(
        forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint
    ) -> CGPoint {
        guard let collectionView = self.collectionView else { return proposedContentOffset }
        var contentOffset = collectionView.contentOffset
        if contentOffset.x < proposedContentOffset.x {
            contentOffset.x += self.itemSize.width + self.minimumLineSpacing
        } else if contentOffset.x > proposedContentOffset.x {
            contentOffset.x -= self.itemSize.width + self.minimumLineSpacing
        }
        let rect = CGRect(origin: contentOffset, size: collectionView.bounds.size)
        guard let array = super.layoutAttributesForElements(in: rect) else { return proposedContentOffset }
        var adjustmentX = CGFloat.greatestFiniteMagnitude
        array.forEach { attributes in
            let minX = attributes.frame.minX
            let distance = minX - (contentOffset.x + self.leftPadding)
            if abs(distance) < abs(adjustmentX) {
                adjustmentX = distance
            }
        }
        let maxContentOffsetX = collectionView.contentSize.width - collectionView.bounds.width
        return CGPoint(x: max(0, min(ceil(contentOffset.x + adjustmentX), maxContentOffsetX)), y: 0)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
