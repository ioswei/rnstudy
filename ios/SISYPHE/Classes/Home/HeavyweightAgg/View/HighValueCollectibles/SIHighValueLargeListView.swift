//
//  SIHighValueLargeListView.swift
//  SISYPHE
//
//  Created by blank on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import SiSYPHEUIKit
import UIKit

class SIHighValueLargeListView: SIHighValueCollectiblesBaseListView {
    var layout: SIPageFlowLayout?
    /// 当前播放的cell
    private var playCell: SIHighValueLargeCell?
    
    init(pageFlowLayout frame: CGRect) {
        let layout = SIPageFlowLayout()
        layout.scrollDirection = .vertical
        /// 顶部固定间距
        layout.padding = 0
        /// 偏移量
        layout.transformX = 0
        layout.threshold = SIHighValueLargeCell.cellSize().height
        layout.minimumLineSpacing = ceil(14.sfit)
        layout.minimumInteritemSpacing = 0
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        layout.itemSize = SIHighValueLargeCell.cellSize()
        super.init(frame: frame, collectionViewLayout: layout)
        self.sourceComponent = "聚合页高值珍藏_大图模式列表"
        self.layout = layout
        contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func register() {
        super.register()
        register(cellWithClass: SIHighValueLargeCell.self)
    }
    
    override func setupDataSource() {
        diffableData = UICollectionViewDiffableDataSource<SIHomeHeavyTimeSection, SIHighValueCollectiblesModel>.init(collectionView: self, cellProvider: { collectionView, indexPath, itemIdentifier -> SIHighValueLargeCell? in
            let cell = collectionView.dequeueReusableCell(withClass: SIHighValueLargeCell.self, for: indexPath)
            cell.model = itemIdentifier
            cell.playCellAction = { [weak self] in
                self?.playCell = cell
            }
            return cell
        })
        super.setupDataSource()
    }
    
    // MARK: - 滚动
    
    override open func hanldyScorllToRow(_ row: Int, _ isForce: Bool = false, _ isAnimation: Bool = false) {
        super.hanldyScorllToRow(row, isForce, isAnimation)
        if isHidden && isForce == false {
            return
        }
        if let layout = layout {
            needToHandleScrollViewDidScroll = false
            var y = (layout.itemSize.height + layout.minimumLineSpacing) * CGFloat(row)
            // 最后一个,修改偏移量
            if dataSnapshot.itemIdentifiers.count - 1 == row && dataSnapshot.itemIdentifiers.count > 1 {
                y = contentSize.height - frame.height + QHeightBottom
            }
            self.layout?.lastOffset.y = y
            setValue(0.2, forKey: "contentOffsetAnimationDuration")
            setContentOffset(CGPoint(x: 0, y: y), animated: isAnimation)
            if isAnimation {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    hanldyEnd()
                }
            } else {
                hanldyEnd()
            }
        }
        func hanldyEnd() {
            needToHandleScrollViewDidScroll = true
            if playCell == nil {
                hanldyPlayVideo()
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) { [weak self] in
                guard let self = self else { return }
                self.scrollViewDidScrollToShouldDisplayBackToTop(isForce)
            }
            if contentOffset.y == 0.0 {
                baseDelegate?.scrollViewDidScroll(self, true, 0, 0)
            }
        }
    }
    
    // MARK: - 空视图
    
    override func updateEmptyView() {
        super.updateEmptyView()
        emptyView.snp.remakeConstraints { make in
            make.top.left.right.bottom.equalTo(0)
            make.height.width.equalToSuperview()
        }
    }
    
    // MARK: - update Offset
    
    override func resetOffset() {
        super.resetOffset()
        layout?.lastOffset = .zero
    }
    
    // MARK: - hanldy Video
    
    /// 视频播放停止处理
    func hanldyStopVideo() {
        workItem?.cancel()
        if let cell = playCell {
            cell.stopPlayVideo()
        }
    }
    
    private var workItem: DispatchWorkItem?
    
    /// 视频播放处理
    func hanldyPlayVideo() {
        if let scrollModel = scrollModel, let row = diffableData.snapshot().indexOfItem(scrollModel), let cell = cellForItem(at: IndexPath(row: row, section: 0)) as? SIHighValueLargeCell {
            if playCell != cell {
                // 即将播放的和已经播放的不是同一个，暂停播放已经播放的
                playCell?.stopPlayVideo()
                playCell = cell
            } else {
                // 即将播放的和已经播放的是同一个
                if let playCell = playCell, playCell.videoContentView.playerView.isPlaying {
                    return
                }
            }
        }
        if viewModel?.dataArray.count ?? 0 == 0 {
            return
        }
        workItem?.cancel()
        let item = DispatchWorkItem(block: { [weak self] in
            guard let self = self else { return }
            DispatchQueue.main.async {
                if self.isHidden == false && self.window != nil {
                    if let playCell = self.playCell, !playCell.videoContentView.playerView.isPlaying && UserConfigurationData.instance.isAutoPlayVideo {
                        playCell.starPlayVideo()
                    }
                }
            }
        })
        let queue = DispatchQueue.global()
        queue.asyncAfter(deadline: .now() + 3.0, execute: item)
        workItem = item
    }
    
    // MARK: - 滚动中的处理
    
    /// 滚动到指定位置时。触发是否显示回到顶部
    override func scrollViewDidScrollToShouldDisplayBackToTop(_ isForce: Bool = false) {
        if isHidden && isForce == false {
            // 如果说view显示隐藏状态，就不执行
            return
        }
        let offsetY = contentOffset.y
        // 最热排序的时候，滑动到第三个卡片才会出现
        if offsetY >= (SIHighValueLargeCell.cellSize().height + ceil(14.sfit)) * 2 {
            baseDelegate?.showBackToTopView(self, true)
        } else {
            baseDelegate?.showBackToTopView(self, false)
        }
    }
    
    
    // MARK: - UIScrollViewDelegate
    
    override func scrollViewDidScroll(_ scrollView: UIScrollView) {
        super.scrollViewDidScroll(scrollView)
        if needToHandleScrollViewDidScroll == false {
            return
        }
        let offsetY = scrollView.contentOffset.y
        // 解决反弹效果导致的问题
        if offsetY <= 0 {
            isDirectionUp = true
        } else if isScrolledToBottom() {
            if isDecelerating {
                return
            }
        }
        baseDelegate?.scrollViewDidScroll(self, isDirectionUp, offsetY - oldOffsetY, scrollView.contentOffset.y)
    }
    
    override func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        // 滚动停止时的处理
        let indexPaths = indexPathsForVisibleItems.sorted()
        if let indexPath = indexPaths.first {
            let snapshot = diffableData.snapshot()
            scrollModel = snapshot.itemIdentifiers[indexPath.row]
            if isHidden == false && window != nil {
                hanldyPlayVideo()
            }
        }
    }
    
    override func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        super.collectionView(collectionView, didSelectItemAt: indexPath)
        let model = dataSnapshot.itemIdentifiers[indexPath.row]
        Tracker.track(properties: ["EventType": "Click", "Page": "聚合页高值珍藏", "Component": "聚合页高值珍藏_大图模式列表", "SortNo": "\(indexPath.row + 1)", "EntityType": "商品SPU", "EntityName": model.spuName, "EntityCode": model.spuCode, "CustomData": viewModel?.isHot ?? false ? "最热" : "最新", "JumpType": "商品SPU", "JumpName": model.spuName, "JumpCode": model.spuCode])
    }
}
