//
//  SIHighValueSmallListView.swift
//  SISYPHE
//
//  Created by blank on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QHeightBottom
import SiSYPHEUIKit
import UIKit

class SIHighValueSmallListView: SIHighValueCollectiblesBaseListView {
    var layout: UICollectionViewFlowLayout?
    
    init(withLayout frame: CGRect) {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = floor(SpacingMacro.spacing_xs)
        layout.minimumLineSpacing = floor(SpacingMacro.spacing_xs)
        layout.sectionInset = UIEdgeInsets(top: 0, left: floor(SpacingMacro.spacing_s), bottom: floor(SpacingMacro.spacing_s), right: floor(SpacingMacro.spacing_s))
        layout.itemSize = SIHighValueSmallCell.cellSize()
        super.init(frame: frame, collectionViewLayout: layout)
        self.sourceComponent = "聚合页高值珍藏_小图模式列表"
        self.layout = layout
        contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func register() {
        super.register()
        register(cellWithClass: SIHighValueSmallCell.self)
        register(cellWithClass: UICollectionViewCell.self)
    }
    
    override func setupDataSource() {
        diffableData = UICollectionViewDiffableDataSource<SIHomeHeavyTimeSection, SIHighValueCollectiblesModel>.init(collectionView: self, cellProvider: { collectionView, indexPath, itemIdentifier -> UICollectionViewCell? in
            let cell = collectionView.dequeueReusableCell(withClass: SIHighValueSmallCell.self, for: indexPath)
            cell.dataModel = itemIdentifier
            return cell
        })
        super.setupDataSource()
    }
    
    // MARK: - 滚动
    
    override func hanldyScorllToRow(_ row: Int, _ isForce: Bool = false, _ isAnimation: Bool = false) {
        if isHidden && isForce == false {
            return
        }
        needToHandleScrollViewDidScroll = false
        setValue(0.2, forKey: "contentOffsetAnimationDuration")
        safeScrollToItem(at: IndexPath(row: row, section: 0), at: .top, animated: isAnimation)
        if isAnimation {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                hanldyEnd()
            }
        } else {
            hanldyEnd()
        }
        func hanldyEnd() {
            needToHandleScrollViewDidScroll = true
            if contentOffset.y == 0.0 {
                baseDelegate?.scrollViewDidScroll(self, false, 0, 0)
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) { [weak self] in
                guard let self = self else { return }
                // 如果滚动到了底部，修改scrollModel值
                //                if isScrolledToBottom() {
                //                    self.updateScrollModel()
                //                }
                self.scrollViewDidScrollToShouldDisplayBackToTop(isForce)
            }
        }
    }
    
    // MARK: - 空视图
    
    override func updateEmptyView() {
        emptyView.snp.remakeConstraints { make in
            make.top.left.right.bottom.equalTo(0)
            make.height.width.equalToSuperview()
        }
    }
    
    // MARK: - 滚动中的处理
    
    override func scrollViewDidScrollToShouldDisplayBackToTop(_ isForce: Bool = false) {
        if isHidden && isForce == false {
            // 如果说view显示隐藏状态，就不执行
            return
        }
        let offsetY = contentOffset.y
        // 最热排序的时候，滑动到第三屏才会出现
        if offsetY >= frame.size.height * 2 {
            baseDelegate?.showBackToTopView(self, true)
        } else {
            baseDelegate?.showBackToTopView(self, false)
        }
    }
    
    //    private func updateScrollModel() {
    //        let indexPaths = indexPathsForVisibleItems.sorted()
    //        if let indexPath = indexPaths.first {
    //            let snapshot = diffableData.snapshot()
    //            if !snapshot.itemIdentifiers[indexPath.row].isEmptyData {
    //                scrollModel = snapshot.itemIdentifiers[indexPath.row]
    //            } else {
    //                scrollModel = snapshot.itemIdentifiers[indexPath.row + 1]
    //            }
    //        }
    //    }
    
    // MARK: - UIScrollViewDelegate
    
    override func scrollViewDidScroll(_ scrollView: UIScrollView) {
        super.scrollViewDidScroll(scrollView)
        if needToHandleScrollViewDidScroll == false {
            return
        }
        let offsetY = scrollView.contentOffset.y
        baseDelegate?.scrollViewDidScroll(self, isDirectionUp, offsetY - oldOffsetY, scrollView.contentOffset.y)
    }
    
    override func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        //        updateScrollModel()
    }
    
    override func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        super.collectionView(collectionView, didSelectItemAt: indexPath)
        let model = dataSnapshot.itemIdentifiers[indexPath.row]
        Tracker.track(properties: ["EventType": "Click", "Page": "聚合页高值珍藏", "Component": "聚合页高值珍藏_小图模式列表", "SortNo": "\(indexPath.row + 1)", "EntityType": "商品SPU", "EntityName": model.spuName, "EntityCode": model.spuCode, "CustomData": viewModel?.isHot ?? false ? "最热" : "最新", "JumpType": "商品SPU", "JumpName": model.spuName, "JumpCode": model.spuCode])
        
    }
}
