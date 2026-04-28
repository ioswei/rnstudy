//
//  SIHeavyweightSmallListView.swift
//  SISYPHE
//
//  Created by blank on 2024/5/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import SiSYPHEUIKit
import UIKit

class SIHeavyweightSmallListView: SIHeavyweightBaseListView {
    var layout: UICollectionViewFlowLayout?

    init(withLayout frame: CGRect) {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = floor(SpacingMacro.spacing_xs)
        layout.minimumLineSpacing = floor(SpacingMacro.spacing_xs)
        layout.sectionInset = UIEdgeInsets(top: 0, left: floor(SpacingMacro.spacing_s), bottom: floor(SpacingMacro.spacing_s), right: floor(SpacingMacro.spacing_s))
        layout.itemSize = SIHeavyweightListSmallCell.cellSize()
        super.init(frame: frame, collectionViewLayout: layout)
        self.layout = layout
        contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func register() {
        super.register()
        register(cellWithClass: SIHeavyweightListSmallCell.self)
        register(cellWithClass: UICollectionViewCell.self)
    }

    override func setupDataSource() {
        diffableData = UICollectionViewDiffableDataSource<SIHomeHeavyTimeSection, SIHeavyweightAggModel>.init(collectionView: self, cellProvider: { collectionView, indexPath, itemIdentifier -> UICollectionViewCell? in
            if itemIdentifier.isEmptyData {
                let cell = collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
                return cell
            }
            let cell = collectionView.dequeueReusableCell(withClass: SIHeavyweightListSmallCell.self, for: indexPath)
            cell.busterModel = itemIdentifier
            return cell
        })
        super.setupDataSource()
    }

    // MARK: - 插入数据

    override func insertToFrontpappendApplySnapshot(_ models: [SIHeavyweightAggModel], _ hasData: Bool) {
        if isHot {
            super.insertToFrontpappendApplySnapshot(models, hasData)
            return
        }

        var array = models
        if models.count > 0 {
            var hasEmptyData = false
            if let firstModel = dataSnapshot.itemIdentifiers.first {
                hasEmptyData = firstModel.isEmptyData
            }

            var shouldUpdate: Bool = false
            if models.count % 2 != 0 {
                if !hasEmptyData {
                    // 奇数，上一次是偶数
                    let emptyModel = SIHeavyweightAggModel()
                    emptyModel.isEmptyData = true
                    array.insert(emptyModel, at: 0)
                } else {
                    // 奇数，上一次是奇数
                    shouldUpdate = true
                }

            } else if models.count % 2 != 0 {
                // 偶数，上一次是奇数
                if hasEmptyData {
                    let emptyModel = SIHeavyweightAggModel()
                    emptyModel.isEmptyData = true
                    array.insert(emptyModel, at: 0)
                    shouldUpdate = true
                }
            }
            if shouldUpdate {
                if let lastFirstModel = dataSnapshot.itemIdentifiers.first, let firstModel = models.last {
                    SIHeavyweightAggModel.dataAssignment(firstModel, to: lastFirstModel)
                    dataSnapshot.reloadItems([lastFirstModel])
                    array.removeLast()
                }
            }
        }

        super.insertToFrontpappendApplySnapshot(array, hasData)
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
            scrollViewDidScrollToRequestData(isForce)
            if contentOffset.y == 0.0 {
                baseDelegate?.scrollViewDidScroll(self, false, 0, 0)
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) { [weak self] in
                guard let self = self else { return }
                // 如果滚动到了底部，修改scrollModel值
                if isScrolledToBottom() {
                    self.updateScrollModel()
                }
                self.baseDelegate?.showYearTime(self, self.showYearTime(isForce))
                self.scrollViewDidScrollToShouldDisplayBackToTop(isForce)
            }
        }
    }

    // MARK: - 空视图

    override func updateEmptyView() {
        emptyView.snp.remakeConstraints { make in
            make.left.right.equalTo(0)
            make.top.width.equalToSuperview()
            make.bottom.equalToSuperview()
            make.height.equalToSuperview()
        }
    }

    // MARK: - other

    /// 更新想要的数据
    override func updateWanted(_ itemModel: SIHeavyweightAggModel) {
        super.updateWanted(itemModel)
        if let index = dataSnapshot.indexOfItem(itemModel), let cell = cellForItem(at: IndexPath(row: index, section: 0)) as? SIHeavyweightListSmallCell {
            cell.updateWanted(itemModel)
        }
    }

    // MARK: - update Offset

    /// 插入前面的数据之后更新操作
    /// - Parameters:
    ///   - models: 前面插入的数据
    ///   - contentSize: 之前的contentSize
    override func insertToFrontUpdateOffset(_ models: [SIHeavyweightAggModel], _ contentOffset: CGPoint) {
        super.insertToFrontUpdateOffset(models, contentOffset)
        if let layout = layout {
            let lines = Int(models.count / 2)
            let height = (layout.itemSize.height + layout.minimumLineSpacing) * CGFloat(lines)
            needToHandleScrollViewDidScroll = false
            self.contentOffset = CGPoint(x: 0, y: contentOffset.y + height)
            oldOffsetY = contentOffset.y + height
            needToHandleScrollViewDidScroll = true
        }
    }

    // MARK: - 滚动中的处理

    override func scrollViewDidScrollToShouldDisplayBackToTop(_ isForce: Bool = false) {
        if isHidden && isForce == false {
            // 如果说view显示隐藏状态，就不执行
            return
        }
        let offsetY = contentOffset.y
        if isHot {
            // 最热排序的时候，滑动到第三屏才会出现
            if offsetY >= frame.size.height * 2 {
                baseDelegate?.showBackToTopView(self, true)
            } else {
                baseDelegate?.showBackToTopView(self, false)
            }
        } else {
            // 最新排序的时候，判断当前是否显示是否含有当天最近的一天数据，含有当天最近的一天数据的时候不显示
            if let viewModel = viewModel, let recentModel = viewModel.recentModel {
                let snapshot = diffableData.snapshot()
                if let recentIndex = snapshot.indexOfItem(recentModel) {
                    if indexPathsForVisibleItems.filter({ $0.row == recentIndex }).first != nil {
                        baseDelegate?.showBackToTopView(self, false)
                    } else {
                        baseDelegate?.showBackToTopView(self, true)
                    }
                } else {
                    baseDelegate?.showBackToTopView(self, true)
                }
            }
        }
    }

    /// 滚动到指定位置时。触发请求数据请求数据
    override func scrollViewDidScrollToRequestData(_ isForce: Bool = false) {
        if (isHidden && isForce == false) || isHot {
            // 如果说view显示隐藏状态，就不执行
            return
        }
        var loadTop = false
        var loadBottom = false
        if contentOffset.y <= (SIHeavyweightListSmallCell.cellSize().height + floor(SpacingMacro.spacing_xs)) * 2 && topCanRequest {
            if !isHot && needToHandleScrollViewDidScroll {
                loadTop = true
                if isScrolledToBottom() && bottomCanRequest {
                    loadBottom = true
                }
            }
        } else if (contentOffset.y + bounds.size.height >= contentSize.height - (SIHeavyweightListSmallCell.cellSize().height + floor(SpacingMacro.spacing_xs)) * 2 && bottomCanRequest) || (isScrolledToBottom() && bottomCanRequest) {
            if !isHot && needToHandleScrollViewDidScroll && bottomCanRequest {
                loadBottom = true
            }
        }
        if loadTop && loadBottom {
            topCanRequest = false
            viewModel?.getData(.insertFront, { [weak self] in
                self?.bottomCanRequest = false
                self?.viewModel?.getData(.insertBack)
            })
        } else {
            if loadTop {
                topCanRequest = false
                viewModel?.getData(.insertFront)
            } else if loadBottom {
                bottomCanRequest = false
                viewModel?.getData(.insertBack)
            }
        }
    }

    /// 显示年份时间
    /// - Returns: 需要显示的年份数据
    override func showYearTime(_ isForce: Bool = false) -> SIHeavyweightAggModel? {
        if (isHidden && isForce == false) || isHot {
            // 如果说view显示隐藏状态，就不执行
            return nil
        }
        // 滚动停止时的处理
        let indexPaths = indexPathsForVisibleItems.sorted()
        if let indexPath = indexPaths.first {
            let snapshot = diffableData.snapshot()
            let currentModel = snapshot.itemIdentifiers[indexPath.row]
            if indexPath.row > 0 {
                let lastModel = snapshot.itemIdentifiers[indexPath.row - 1]
                if lastModel.releaseYear != currentModel.releaseYear {
                    return currentModel
                } else {
                    if indexPath.row < snapshot.itemIdentifiers.count - 1 {
                        let nextModel = snapshot.itemIdentifiers[indexPath.row + 1]
                        if nextModel.releaseYear != currentModel.releaseYear {
                            return nextModel
                        }
                    }
                    return nil
                }
            } else if indexPath.row == 0 && topHasData == false {
                return currentModel
            }
            return nil
        } else {
            return nil
        }
    }

    private func updateScrollModel() {
        let indexPaths = indexPathsForVisibleItems.sorted()
        if let indexPath = indexPaths.first {
            let snapshot = diffableData.snapshot()
            if !snapshot.itemIdentifiers[indexPath.row].isEmptyData {
                scrollModel = snapshot.itemIdentifiers[indexPath.row]
            } else {
                scrollModel = snapshot.itemIdentifiers[indexPath.row + 1]
            }
        }
    }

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
        updateScrollModel()
    }
}
