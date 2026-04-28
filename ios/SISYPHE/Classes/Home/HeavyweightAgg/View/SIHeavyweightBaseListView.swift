//
//  SIHeavyweightBaseListView.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

public protocol SIHeavyweightBaseListViewDelegate: AnyObject {
    /// 是否显示年份
    /// - Parameters:
    ///   - listView: view
    ///   - model: 需要显示年份的数据
    func showYearTime(_ listView: SIHeavyweightBaseListView, _ model: SIHeavyweightAggModel?)

    /// 是否显示置顶
    /// - Parameters:
    ///   - listView: view
    ///   - isShow: 是否显示置顶
    func showBackToTopView(_ listView: SIHeavyweightBaseListView, _ isShow: Bool)

    /// 滑动过程中
    /// - Parameters:
    ///   - listView: view
    ///   - isDirectionUp: 滑动方向
    ///   - offset: 滑动了多少
    ///   - contentOffsetY: 当前偏移量
    func scrollViewDidScroll(_ listView: SIHeavyweightBaseListView, _ isDirectionUp: Bool, _ offset: CGFloat, _ contentOffsetY: CGFloat)

    /// 更新刷新想要数据
    /// - Parameter itemModel: 需要刷新想要的数据
    func updateItemWanted(_ listView: SIHeavyweightBaseListView, itemModel: SIHeavyweightAggModel)
}

public class SIHeavyweightBaseListView: UICollectionView {
    var scrollModel: SIHeavyweightAggModel?

    weak var baseDelegate: SIHeavyweightBaseListViewDelegate?

    /// 滚动方向
    var isDirectionUp: Bool = true

    /// 之前的偏移量
    var oldOffsetY: CGFloat = 0

    /// 需要处理 ScrollViewDidScroll里面的代码逻辑吗
    var needToHandleScrollViewDidScroll: Bool = true

    /// 滚动到顶部是否可以请求数据
    var topCanRequest: Bool = false

    /// 顶部是否还有数据
    var topHasData: Bool = false

    /// 滚动到底部是否可以请求数据
    var bottomCanRequest: Bool = false

    /// 是否含有更多
    var hasNoMore: Bool = false

    /// 是否为最热
    var isHot: Bool = false {
        didSet {
            if isHot {
                si.addPullToRefresh { [weak self] in
                    guard let self = self else { return }
                    self.viewModel?.getData(.reset)
                }
                si.addInfiniteScrolling { [weak self] in
                    guard let self = self else { return }
                    self.viewModel?.getData(.insertBack)
                }
                bounces = true
            } else {
                si.closeLoading(true)
                bounces = false
            }
        }
    }

    var viewModel: SIHeavyweightListViewModel? {
        didSet {
            if viewModel != nil {
                bind()
            }
        }
    }

    var diffableData: UICollectionViewDiffableDataSource<SIHomeHeavyTimeSection, SIHeavyweightAggModel>!
    var dataSnapshot = NSDiffableDataSourceSnapshot<SIHomeHeavyTimeSection, SIHeavyweightAggModel>()

    override init(frame: CGRect, collectionViewLayout layout: UICollectionViewLayout) {
        super.init(frame: frame, collectionViewLayout: layout)
        backgroundColor = .white
        delegate = self
        register()
        setupDataSource()
        bounces = false
        emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel?.getData(.reset)
        }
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
        viewModel?.refreshObject.subscribe(onNext: { [weak self] model in
            guard let self = self, let viewModel = self.viewModel else { return }
            if viewModel.dataArray.count == 0 {
                self.si.reloadEmptyView(.empty, UIImage.init(named: "new_theme_empty_icon"), "暂未找到重多重磅，请重新选择后再试哦", nil)
                self.isScrollEnabled = false
                self.updateEmptyView()
            } else {
                self.isScrollEnabled = true
                self.si.removeEmptyView()
            }
            // 1、数据 2、数据加载方式 3、本次请求是否含有数据(由于做了筛选数据操作，筛选时可能已经导致数据为空，不能根据数据源判断是否含有数据)
            if let model = model as? ([SIHeavyweightAggModel], SIHeavyweightListReloadType, Bool) {
                self.hasNoMore = !model.2
                if self.isHot {
                    si.closeLoading(!model.2)
                }
                switch model.1 {
                case .reset:
                    self.insertToBackpappendApplySnapshot(model.0, true, model.2)
                case .insertFront:
                    self.insertToFrontpappendApplySnapshot(model.0, model.2)
                case .insertBack:
                    self.hasNoMore = !model.2
                    self.insertToBackpappendApplySnapshot(model.0, false, model.2)
                }
            }
        }).disposed(by: rx.disposeBag)
        viewModel?.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .failed:
                if self.diffableData.snapshot().itemIdentifiers.count == 0 {
                    self.si.reloadDataWithStyle(.faild)
                    self.updateEmptyView()
                }
            case .lost:
                if self.diffableData.snapshot().itemIdentifiers.count == 0 {
                    self.si.reloadDataWithStyle(.lost)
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
    open func scorllToModel(_ model: SIHeavyweightAggModel?, _ isForce: Bool = false, _ isAnimation: Bool = false) {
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

    // MARK: - other

    /// 更新想要的数据
    open func updateWanted(_ itemModel: SIHeavyweightAggModel) {
    }
    
    // MARK: - update Offset

    open func insertToFrontUpdateOffset(_ models: [SIHeavyweightAggModel],  _ contentOffset: CGPoint) {
    }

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
    public func insertToBackpappendApplySnapshot(_ models: [SIHeavyweightAggModel], _ isReset: Bool = false, _ hasData: Bool) {
        if isReset {
            removeSnapshot()
            topCanRequest = models.count == 0 ? false : true
            topHasData = models.count == 0 ? false : true
            if models.count == 0 {
                if hasData == false {
                    bottomCanRequest = false
                    needToHandleScrollViewDidScroll = false
                    diffableData.apply(dataSnapshot, animatingDifferences: false)
                    needToHandleScrollViewDidScroll = true
                    resetOffset()
                }
                return
            }
        }
        bottomCanRequest = hasData
        // 往snapshot里插入sections和items
        if !dataSnapshot.sectionIdentifiers.contains([.main]) {
            // 当前snapshot没有该section
            dataSnapshot.appendSections([.main])
            dataSnapshot.appendItems(models, toSection: .main)
        } else {
            if isReset {
                dataSnapshot.appendItems(models, toSection: .main)
            } else {
                if let sectionIdentifier = dataSnapshot.sectionIdentifiers.last, let lastModel = dataSnapshot.itemIdentifiers(inSection: sectionIdentifier).last {
                    dataSnapshot.insertItems(models, afterItem: lastModel)
                }
            }
        }
        needToHandleScrollViewDidScroll = false
        diffableData.apply(dataSnapshot, animatingDifferences: false) { [weak self] in
            guard let self = self else { return }
            self.needToHandleScrollViewDidScroll = true
            if self.isHot {
                if isReset {
                    self.scrollModel = models.first
                    self.hanldyScorllToRow(0)
                }
            } else {
                if isReset {
                    if let shouldScrollToModel = self.viewModel?.shouldScrollToModel, let row = models.firstIndex(of: shouldScrollToModel) {
                        self.scrollModel = shouldScrollToModel
                        self.hanldyScorllToRow(row)
                    } else {
                        self.scrollModel = models.first
                        self.hanldyScorllToRow(0)
                    }
                }
            }
        }
    }

    /// 插入前面
    /// - Parameter mainModels: 数据
    open func insertToFrontpappendApplySnapshot(_ models: [SIHeavyweightAggModel], _ hasData: Bool) {
        topCanRequest = hasData
        topHasData = hasData
        if models.count == 0 {
            if hasData == false {
                baseDelegate?.showYearTime(self, showYearTime())
            }
            return
        }

        // 取到当前的snapshot
        if let firstModel = dataSnapshot.itemIdentifiers(inSection: .main).first {
            dataSnapshot.insertItems(models, beforeItem: firstModel)
            let contentOffset  = contentOffset
            self.insertToFrontUpdateOffset(models, contentOffset)
            diffableData.apply(dataSnapshot, animatingDifferences: false) {
//                guard let self = self, let scrollModel = self.scrollModel else { return }
//                self.scorllToModel(scrollModel)
            }
        } else {
            dataSnapshot.appendItems(models)
//            let contentOffset  = contentOffset
//            self.insertToFrontUpdateOffset(models, contentOffset)
            diffableData.apply(dataSnapshot, animatingDifferences: false) {
                self.scorllToModel(self.scrollModel)
            }
        }
    }

    // MARK: - 滚动中的处理

    /// 滚动请求数据
    /// - Parameter isForce: 是否强制执行
    open func scrollViewDidScrollToRequestData(_ isForce: Bool = false) {
    }

    /// 滚动到指定位置时。触发是否显示回到顶部
    /// - Parameter isForce:  是否强制执行
    open func scrollViewDidScrollToShouldDisplayBackToTop(_ isForce: Bool = false) {
    }

    /// 显示年份时间
    /// - Returns: 需要显示的年份数据
    open func showYearTime(_ isForce: Bool = false) -> SIHeavyweightAggModel? {
        return nil
    }

    /// 判断是否滚动了底部
    /// - Returns: 底部
    func isScrolledToBottom() -> Bool {
        return contentOffset.y + bounds.size.height >= contentSize.height
    }
}

// MARK: - UICollectionViewDelegate, UICollectionViewDelegateFlowLayout

extension SIHeavyweightBaseListView: UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    public func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        if let viewModel = viewModel, hasNoMore && viewModel.dataArray.count > 0 {
            return SIHeavyweightListFooterView.size()
        }
        return .zero
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = dataSnapshot.itemIdentifiers[indexPath.row]
        if model.isEmptyData {
            return
        }
        let nowTime = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
        if model.cardLinkType == 2 && nowTime >= Double(model.cardLinkStartTimeStamp) && nowTime <= Double(model.cardLinkEndTimeStamp) {
            /// 规定时间范围内 按照link跳转
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue, subSkipType: model.subSkipType, pageName: "重磅")
        } else {
            let id = "\(model.releaseCalendarId)"
            let toolsVC = ActivitiesToolsVC.blockbusterDetailVC(id)
            QLink.link(toolsVC)
        }
    }

    public func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        oldOffsetY = contentOffset.y
    }

    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if needToHandleScrollViewDidScroll == false {
            return
        }
        scrollViewDidScrollToRequestData()
        baseDelegate?.showYearTime(self, showYearTime())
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
