//
//  SIHighValueCollectiblesBaseListView.swift
//  SISYPHE
//
//  Created by blank on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

public protocol SIHighValueBaseListViewDelegate: AnyObject {
    
    /// 是否显示置顶
    /// - Parameters:
    ///   - listView: view
    ///   - isShow: 是否显示置顶
    func showBackToTopView(_ listView: SIHighValueCollectiblesBaseListView, _ isShow: Bool)
    
    /// 滑动过程中
    /// - Parameters:
    ///   - listView: view
    ///   - isDirectionUp: 滑动方向
    ///   - offset: 滑动了多少
    ///   - contentOffsetY: 当前偏移量
    func scrollViewDidScroll(_ listView: SIHighValueCollectiblesBaseListView, _ isDirectionUp: Bool, _ offset: CGFloat, _ contentOffsetY: CGFloat)
    
}

public class SIHighValueCollectiblesBaseListView: UICollectionView {
    
    var sourceComponent: String = ""
    
    var scrollModel: SIHighValueCollectiblesModel?
    
    weak var baseDelegate: SIHighValueBaseListViewDelegate?
    
    /// 滚动方向
    var isDirectionUp: Bool = true
    
    /// 之前的偏移量
    var oldOffsetY: CGFloat = 0
    
    /// 需要处理 ScrollViewDidScroll里面的代码逻辑吗
    var needToHandleScrollViewDidScroll: Bool = true
    
    var viewModel: SIHighValueCollectiblesViewModel? {
        didSet {
            if viewModel != nil {
                bind()
            }
        }
    }
    
    /// 是否含有更多
    private var hasNoMore: Bool = false
    
    var diffableData: UICollectionViewDiffableDataSource<SIHomeHeavyTimeSection, SIHighValueCollectiblesModel>!
    var dataSnapshot = NSDiffableDataSourceSnapshot<SIHomeHeavyTimeSection, SIHighValueCollectiblesModel>()
    
    override init(frame: CGRect, collectionViewLayout layout: UICollectionViewLayout) {
        super.init(frame: frame, collectionViewLayout: layout)
        backgroundColor = .white
        delegate = self
        si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel?.getData(true)
        }
        si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel?.getData()
        }
        emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel?.getData(true)
        }
        register()
        setupDataSource()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    open func register() {
        register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: SIHeavyweightListFooterView.self)
    }
    
    open func setupDataSource() {
        /// 节头
        diffableData.supplementaryViewProvider = { collectionView, kind, indexPath -> UICollectionReusableView? in
            if kind == UICollectionView.elementKindSectionFooter {
                let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SIHeavyweightListFooterView.self, for: indexPath)
                return footer
            }
            return nil
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        viewModel?.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(resp):
                if let resp = resp as? ([SIHighValueCollectiblesModel], Bool, Bool) {
                    self.hasNoMore = !resp.2
                    self.insertToBackpappendApplySnapshot(resp.0, resp.1)
                    self.si.closeLoading(!resp.2)
                    self.si.reloadDataWithStyle()
                    if self.viewModel?.dataArray.count == 0 {
                        self.si.reloadEmptyView(.empty)
                        self.updateEmptyView()
                    } else {
                        self.si.removeEmptyView()
                    }
                }
            case .failed:
                self.si.closeLoading()
                if self.viewModel?.dataArray.count == 0 {
                    self.si.reloadEmptyView(.faild)
                    self.updateEmptyView()
                }
            case .lost:
                self.si.closeLoading()
                if self.viewModel?.dataArray.count == 0 {
                    self.si.reloadEmptyView(.lost)
                    self.updateEmptyView()
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    // MARK: - 滚动
    
    /// 滚动到某一条数据
    /// - Parameter model: 指定的数据
    /// - Parameter isForce: 是否强制执行
    /// - Parameter isAnimation: 是否需要动画
    open func scorllToModel(_ model: SIHighValueCollectiblesModel?, _ isForce: Bool = false, _ isAnimation: Bool = false) {
        guard let model = model else { return }
        scrollModel = model
        let snapshot = diffableData.snapshot()
        if let row = snapshot.indexOfItem(model) {
            hanldyScorllToRow(row, isForce, isAnimation)
        }
    }
    
    /// 处理滚动到指定的行
    /// - Parameter row: 行
    /// - Parameter isForce: 是否强制执行
    /// - Parameter isAnimation: 是否需要动画
    open func hanldyScorllToRow(_ row: Int, _ isForce: Bool = false, _ isAnimation: Bool = false) {
    }
    
    // MARK: - 空视图
    
    /// 更新空视图
    open func updateEmptyView() {
        //        self.emptyView.reloadData(.empty, UIImage.init(named: "new_theme_empty_icon"))
        
    }
    
    // MARK: - update Offset
    
    /// 重置偏移量
    open func resetOffset() {
        contentOffset = .zero
    }
    
    
    // MARK: - 插入数据
    
    private func removeSnapshot() {
        dataSnapshot.deleteAllItems()
        dataSnapshot.appendSections([.main])
    }
    
    /// 插到后面
    /// - Parameters:
    ///   - mainModels: 数据源
    ///   - _isReset: 是否重置 默认不重置
    public func insertToBackpappendApplySnapshot(_ models: [SIHighValueCollectiblesModel], _ isReset: Bool = false) {
        if isReset {
            removeSnapshot()
        }
        // 往snapshot里插入sections和items
        if !dataSnapshot.sectionIdentifiers.contains([.main]) {
            // 当前snapshot没有该section
            dataSnapshot.appendSections([.main])
            dataSnapshot.appendItems(models, toSection: .main)
        } else {
            if isReset {
                dataSnapshot.appendItems(models, toSection: .main)
            } else {
                if let sectionIdentifier = dataSnapshot.sectionIdentifiers.last, let lastModel = dataSnapshot.itemIdentifiers(inSection: sectionIdentifier).last, models.count > 0 {
                    dataSnapshot.insertItems(models, afterItem: lastModel)
                }
            }
        }
        needToHandleScrollViewDidScroll = false
        diffableData.apply(dataSnapshot, animatingDifferences: false) { [weak self] in
            guard let self = self else { return }
            self.needToHandleScrollViewDidScroll = true
            if isReset {
                self.scrollModel = models.first
                self.hanldyScorllToRow(0)
            }
        }
    }
    
    // MARK: - 滚动中的处理
    
    /// 滚动到指定位置时。触发是否显示回到顶部
    /// - Parameter isForce:  是否强制执行
    open func scrollViewDidScrollToShouldDisplayBackToTop(_ isForce: Bool = false) {
    }
    
    /// 判断是否滚动了底部
    /// - Returns: 底部
    func isScrolledToBottom() -> Bool {
        return contentOffset.y + bounds.size.height >= contentSize.height
    }
}

// MARK: - UICollectionViewDelegate, UICollectionViewDelegateFlowLayout

extension SIHighValueCollectiblesBaseListView: UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    public func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        if let viewModel = viewModel, hasNoMore && viewModel.dataArray.count > 0 {
            return SIHeavyweightListFooterView.size()
        }
        return .zero
    }
    
    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = dataSnapshot.itemIdentifiers[indexPath.row]
        let goodModel = GoodsLinkModel()
        goodModel.spuCode = model.spuCode
        goodModel.spuType = model.spuType
        goodModel.sourcePage = "聚合页高值珍藏"
        goodModel.sourceComponent = sourceComponent
        QLink.linkGoodsVC(from: goodModel)
    }
    
    public func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        oldOffsetY = contentOffset.y
    }
    
    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if needToHandleScrollViewDidScroll == false {
            return
        }
        scrollViewDidScrollToShouldDisplayBackToTop()
        // 判断滚动方向
        if scrollView.contentOffset.y - oldOffsetY > 0 {
            isDirectionUp = false
            debugPrint("向下滚动")
        } else {
            isDirectionUp = true
            debugPrint("向上滚动")
        }
    }
    
    public func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
    }
    
    /// 状态栏点击返回到顶部
    public func scrollViewShouldScrollToTop(_ scrollView: UIScrollView) -> Bool {
        return false
    }
}
