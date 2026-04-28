//
//  SIHighValueCollectiblesVC.swift
//  SISYPHE
//
//  Created by blank on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import class RxRelay.BehaviorRelay
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QiPhoneX
import enum SiSYPHEBase.SEmptyState
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SIHighValueCollectiblesVC: SBaseViewController {
    fileprivate static let newButtonHeight = ceil(36.sfit)
    static let screenContentViewHeight = SIHighValueCollectiblesVC.newButtonHeight
    
    private let viewModel = SIHighValueCollectiblesViewModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }
    
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        if !collectionView.isHidden {
            collectionView.hanldyStopVideo()
        }
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        Tracker.track(properties: ["EventType":"View", "Page":"聚合页高值珍藏"])
        if !collectionView.isHidden {
            collectionView.hanldyPlayVideo()
        }
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        view.backgroundColor = .white
        isHiddenCustomNavBarView = true
        collectionView.isHidden = true
        view.addSubview(screenContentView)
        view.addSubview(smallCollectionView)
        view.addSubview(collectionView)
        view.addSubview(skeletonView)
        
        screenContentView.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
            make.height.equalTo(SIHighValueCollectiblesVC.screenContentViewHeight)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(screenContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        smallCollectionView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(screenContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        skeletonView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        screenContentView.addSubview(newButton)
        screenContentView.addSubview(hotButton)
        screenContentView.addSubview(switchButton)
        
        newButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(SIHighValueCollectiblesVC.newButtonHeight)
            make.top.equalTo(0)
        }
        hotButton.snp.makeConstraints { make in
            make.left.equalTo(newButton.snp.right).offset(24.sfit)
            make.height.equalTo(36.sfit)
            make.top.equalTo(newButton)
        }
        switchButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalTo(newButton)
            make.width.equalTo(64.sfit)
            make.height.equalTo(24.sfit)
        }
        switchButton.setCornerRadius(24.sfit / 2)
        
        switchButton.selectItmeBlock = { [weak self] index in
            guard let self = self else { return }
            if index == 0 {
                // 小图显示
                self.collectionView.hanldyStopVideo()
                self.smallCollectionView.scorllToModel(self.collectionView.scrollModel, true)
            } else {
                // 大图显示
                self.collectionView.hanldyPlayVideo()
                self.smallCollectionView.setContentOffset(self.smallCollectionView.contentOffset, animated: false)
                self.collectionView.scorllToModel(self.smallCollectionView.scrollModel, true)
            }
            smallCollectionView.isHidden = index == 1
            collectionView.isHidden = index == 0
        }
        
        backToTopView.tapBlock = { [weak self] in
            guard let self = self else { return }
            if let firstModel = self.viewModel.dataArray.first {
                // 当前数据已经含有最近日期数据, 直接滚动
                let collectionView = self.collectionView.isHidden ? self.smallCollectionView : self.collectionView
                collectionView.scorllToModel(firstModel, true, true)
            }
        }
    }
    
    // MARK: - Bind
    
    private func bind() {
        collectionView.viewModel = viewModel
        smallCollectionView.viewModel = viewModel
        viewModel.skeletonViewSubject.subscribe(onNext: { [weak self] state in
            guard let self = self else { return }
            self.skeletonView.removeFromSuperview()
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        viewModel.toastStateObject.subscribe(onNext: { [weak self] string, state in
            guard let self = self else { return }
            self.view.si.makeToast(string, state, false)
        }).disposed(by: rx.disposeBag)
        
        self.view.si.addHud()
        viewModel.getData(true)
    }
    
    // MARK: - private Method
    
    /// 大卡片滚动处理tab标签
    /// - Parameters:
    ///   - isDirectionUp: 滚动方向
    ///   - offsetY: 滚动距离
    private func bigListScrollViewDidScroll(_ isDirectionUp: Bool) {
        // 是否正在动画
        if screenContentView.layer.animationKeys()?.count ?? 0 > 0 {
            return
        }
        view.layoutIfNeeded()
        if isDirectionUp {
            // 向上 显示
            if screenContentView.frame.origin.y == 0 {
                return
            }
        } else {
            // 向下 隐藏
            if screenContentView.frame.origin.y == -SIHighValueCollectiblesVC.screenContentViewHeight {
                return
            }
        }
        self.screenContentView.layer.removeAllAnimations()
        UIView.animate(withDuration: 0.1) {
            self.screenContentView.snp.updateConstraints { make in
                make.top.equalTo(isDirectionUp ? 0 : -SIHighValueCollectiblesVC.screenContentViewHeight)
            }
            self.view.layoutIfNeeded()
        }
    }
    
    /// 小卡片滚动处理tab标签
    /// - Parameters:
    ///   - isDirectionUp: 滚动方向
    ///   - offsetY: 滚动距离
    private func smallListScrollViewDidScroll(_ isDirectionUp: Bool, _ offsetY: CGFloat, _ contentOffsetY: CGFloat) {
        var y = offsetY
        if isDirectionUp {
            // 向上 显示
            if screenContentView.frame.origin.y == 0 {
                return
            }
            if smallCollectionView.isScrolledToBottom() && contentOffsetY > 0 {
                y = 0
            } else if contentOffsetY <= 0 || abs(offsetY) >= SIHighValueCollectiblesVC.screenContentViewHeight {
                y = SIHighValueCollectiblesVC.screenContentViewHeight
            }
            screenContentView.snp.updateConstraints { make in
                make.top.equalTo(-(SIHighValueCollectiblesVC.screenContentViewHeight - abs(y)))
            }
        } else {
            // 向下 隐藏
            if screenContentView.frame.origin.y == -SIHighValueCollectiblesVC.screenContentViewHeight {
                return
            }
            if contentOffsetY <= 0 {
                y = 0
            } else if smallCollectionView.isScrolledToBottom() || abs(offsetY) >= SIHighValueCollectiblesVC.screenContentViewHeight {
                y = SIHighValueCollectiblesVC.screenContentViewHeight
            }
            screenContentView.snp.updateConstraints { make in
                make.top.equalTo(-abs(y))
            }
        }
        view.layoutIfNeeded()
    }
    
    /// 更新Hot状态
    /// - Parameter isHot: 是否最热
    private func updateIsHotState(_ isHot: Bool) {
        newButton.isSelected = !isHot
        hotButton.isSelected = isHot
        self.viewModel.isHot = isHot
    }
    
    // MARK: - Action
    
    /// 最新
    @objc private func newAction() {
        if !viewModel.isHot {
            return
        }
        view.si.addHud()
        updateIsHotState(false)
        viewModel.getData(true)
    }
    
    /// 人气最热
    @objc private func hotAction() {
        if viewModel.isHot {
            return
        }
        view.si.addHud()
        updateIsHotState(true)
        viewModel.getData(true)
    }
    
    // MARK: - Lazy
    
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    private lazy var segmentedView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        return view
    }()
    
    /// 大卡片列表
    private lazy var collectionView: SIHighValueLargeListView = {
        let collectionView = SIHighValueLargeListView(pageFlowLayout: .zero)
        collectionView.baseDelegate = self
        return collectionView
    }()
    
    /// 小卡片瀑布流
    private lazy var smallCollectionView: SIHighValueSmallListView = {
        let collectionView = SIHighValueSmallListView(withLayout: .zero)
        collectionView.baseDelegate = self
        return collectionView
    }()
    
    /// 切换浏览方式按钮
    private lazy var switchButton: SISwitchBrowseButton = {
        let button = SISwitchBrowseButton(frame: .zero)
        return button
    }()
    
    private lazy var newButton: NoHighlightButton = {
        let button = NoHighlightButton(frame: .zero)
        button.setTitle("最新", for: .normal)
        button.setTitleColor(UIColor.color_text_icon_brand_primary, for: .selected)
        button.setTitleColor(UIColor.color_text_icon_black_3, for: .normal)
        button.titleLabel?.font = UIFont.font_label_02_400()
        button.addTarget(self, action: #selector(newAction), for: .touchUpInside)
        button.isSelected = true
        return button
    }()
    
    private lazy var hotButton: NoHighlightButton = {
        let button = NoHighlightButton(frame: .zero)
        button.setTitle("最热", for: .normal)
        button.setTitleColor(UIColor.color_text_icon_brand_primary, for: .selected)
        button.setTitleColor(UIColor.color_text_icon_black_3, for: .normal)
        button.titleLabel?.font = UIFont.font_label_02_400()
        button.addTarget(self, action: #selector(hotAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var screenContentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var backToTopView: SIBackToTopView = {
        let view = SIBackToTopView.addToSuperView(view)
        view.isHot = true
        return view
    }()
}

// MARK: - SIHeavyweightBaseListViewDelegate

extension SIHighValueCollectiblesVC: SIHighValueBaseListViewDelegate {
    
    func showBackToTopView(_ listView: SIHighValueCollectiblesBaseListView, _ isShow: Bool) {
        if listView.isHidden == false {
            if isShow {
                backToTopView.show()
            } else {
                backToTopView.dismiss()
            }
        }
    }
    
    func scrollViewDidScroll(_ listView: SIHighValueCollectiblesBaseListView, _ isDirectionUp: Bool, _ offset: CGFloat, _ contentOffsetY: CGFloat) {
        if listView == collectionView {
            bigListScrollViewDidScroll(isDirectionUp)
        } else {
            smallListScrollViewDidScroll(isDirectionUp, offset, contentOffsetY)
        }
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension SIHighValueCollectiblesVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
