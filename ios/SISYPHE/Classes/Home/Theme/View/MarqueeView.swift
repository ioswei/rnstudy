//
//  MarqueeView.swift
//  SISYPHE
//
//  Created by awl on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class MarqueeView: UIView {

    weak var delegate: (UICollectionViewDelegateFlowLayout & UICollectionViewDataSource)!
    var collectionView: UICollectionView!
    init(frame: CGRect, collectionView: UICollectionView, delegate: (UICollectionViewDelegateFlowLayout & UICollectionViewDataSource)) {
        super.init(frame: frame)
        self.delegate = delegate

        collectionView.isScrollEnabled = false
        collectionView.dataSource = self
        collectionView.delegate = self
        self.collectionView = collectionView
        
        addSubview(collectionView)
        collectionView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }
    
    /// 是否支持手动滚动
    var isScrollManual = false {
        didSet{
            collectionView.isScrollEnabled = isScrollManual
        }
    }
    
    var canPageEnabled = false {
        didSet{
            collectionView.isPagingEnabled = canPageEnabled
        }
    }
    
    /// 当前是否在滚动
    var isScroll = false
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    override func forwardingTarget(for aSelector: Selector!) -> Any? {
        if super.responds(to: aSelector) {
            return self
        }else if let delegate = delegate, delegate.responds(to: aSelector) {
            return delegate
        }
        return self
    }
    override func responds(to aSelector: Selector!) -> Bool {
        if let delegate = delegate {
            return super.responds(to: aSelector) || delegate.responds(to: aSelector)
        }
        return super.responds(to: aSelector)
    }

}

extension MarqueeView {
    func reloadData() {
        collectionView.reloadData()
    }
}

extension MarqueeView {
    func horizontalScroll(_ offset: CGFloat) {
        guard (collectionView.collectionViewLayout as? UICollectionViewFlowLayout)?.scrollDirection == .horizontal else {
            return
        }
        if isScroll {
            return
        }
        collectionView.contentOffset.x += offset
    }
    func verticalScroll(_ offset: CGFloat) {
        guard (collectionView.collectionViewLayout as? UICollectionViewFlowLayout)?.scrollDirection == .vertical else {
            return
        }
        if isScroll {
            return
        }
        collectionView.contentOffset.y += offset
    }
}

extension MarqueeView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 100
    }
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return delegate.collectionView(collectionView, numberOfItemsInSection: section)
    }
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        return delegate.collectionView(collectionView, cellForItemAt: indexPath)
    }
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return  delegate.collectionView?(collectionView, layout: collectionViewLayout, sizeForItemAt: indexPath) ?? CGSize(width: 0, height: 0)
    }
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if (collectionView.collectionViewLayout as? UICollectionViewFlowLayout)?.scrollDirection == .horizontal {
            let contentOffsetX = scrollView.contentOffset.x
            let framWidth = bounds.width
            let contentLength = collectionView.contentSize.width
            if contentOffsetX <= 0 {
                collectionView.contentOffset.x = 0
            } else if contentOffsetX >= contentLength - framWidth {
                collectionView.contentOffset.x = 0
            }
        }else {
            let contentOffsetY = scrollView.contentOffset.y
            let framHeight = bounds.height
            let contentLength = collectionView.contentSize.height
            if contentOffsetY <= 0 {
                collectionView.contentOffset.y = 0
            } else if contentOffsetY >= contentLength - framHeight {
                collectionView.contentOffset.y = 0
            }
        }
        delegate.scrollViewDidScroll?(scrollView)
    }
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        isScroll = true
    }
    func scrollViewWillBeginZooming(_ scrollView: UIScrollView, with view: UIView?) {
        isScroll = true
    }
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if !decelerate {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                self.isScroll = false
            }
        }
    }
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            self.isScroll = false
        }
    }
    func scrollViewDidEndZooming(_ scrollView: UIScrollView, with view: UIView?, atScale scale: CGFloat) {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            self.isScroll = false
        }
    }
}

