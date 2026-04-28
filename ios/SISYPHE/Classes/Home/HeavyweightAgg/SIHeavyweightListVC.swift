//
//  SIHeavyweightListVC.swift
//  SISYPHE
//
//  Created by blank on 2024/5/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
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

class SIHeavyweightListVC: SBaseViewController {
    fileprivate static let segmentedViewHeight = ceil(50.sfit)
    fileprivate static let newButtonHeight = ceil(36.sfit)
    static let screenContentViewHeight = SIHeavyweightListVC.segmentedViewHeight + SIHeavyweightListVC.newButtonHeight
    
    private let viewModel = SIHeavyweightListViewModel()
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
        view.addSubview(yearView)
        view.addSubview(skeletonView)
        
        screenContentView.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
            make.height.equalTo(SIHeavyweightListVC.screenContentViewHeight)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(screenContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        smallCollectionView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(screenContentView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        yearView.snp.makeConstraints { make in
            make.top.equalTo(screenContentView.snp.bottom).offset(32.sfit)
            make.right.equalTo(16.sfit)
            make.height.equalTo(32.sfit)
        }
        
        skeletonView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        screenContentView.addSubview(segmentedView)
        screenContentView.addSubview(newButton)
        screenContentView.addSubview(hotButton)
        screenContentView.addSubview(calendarButton)
        screenContentView.addSubview(switchButton)
        
        segmentedView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(SIHeavyweightListVC.segmentedViewHeight)
        }
        newButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(SIHeavyweightListVC.newButtonHeight)
            make.top.equalTo(segmentedView.snp.bottom)
        }
        hotButton.snp.makeConstraints { make in
            make.left.equalTo(newButton.snp.right).offset(24.sfit)
            make.height.equalTo(36.sfit)
            make.top.equalTo(newButton)
        }
        calendarButton.snp.makeConstraints { make in
            make.right.equalTo(switchButton.snp.left).offset(-8.sfit)
            make.centerY.equalTo(newButton)
        }
        switchButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalTo(newButton)
            make.height.equalTo(calendarButton.snp.height)
            make.width.equalTo(64.sfit)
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
            if self.viewModel.isHot {
                if let firstModel = self.viewModel.dataArray.first {
                    // 当前数据已经含有最近日期数据, 直接滚动
                    let collectionView = self.collectionView.isHidden ? self.smallCollectionView : self.collectionView
                    collectionView.scorllToModel(firstModel, true, true)
                }
            } else {
                if let model = self.viewModel.dataArray.filter({ $0 == self.viewModel.recentModel }).first {
                    // 当前数据已经含有最近日期数据, 直接滚动
                    let collectionView = self.collectionView.isHidden ? self.smallCollectionView : self.collectionView
                    collectionView.scorllToModel(model, true, true)
                } else {
                    self.view.si.addHud()
                    self.viewModel.getData(.reset)
                }
            }
        }
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.view.si.addHud()
            self.viewModel.getTabData()
        }
    }
    
    // MARK: - Bind
    
    private func bind() {
        collectionView.viewModel = viewModel
        smallCollectionView.viewModel = viewModel
        viewModel.skeletonViewSubject.subscribe(onNext: { [weak self] state in
            guard let self = self else { return }
            self.skeletonView.removeFromSuperview()
        }).disposed(by: rx.disposeBag)
        
        viewModel.categoryLabelListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.viewModel.categoryLabelListRelay.value.count > 0 {
                self.view.si.removeEmptyView()
                var array: [String] = []
                for index in 0 ..< self.viewModel.categoryLabelListRelay.value.count {
                    array.append(self.viewModel.categoryLabelListRelay.value[index].categoryName)
                }
                self.topTitles.titles = array
                self.segmentedView.reloadData()
            } else {
                self.view.emptyView.backgroundColor = self.view.backgroundColor
                self.view.si.reloadEmptyView(.empty)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.categoryLabelListErrorSubject.subscribe(onNext: { [weak self] state in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.view.si.dismissHud()
                self.view.emptyView.backgroundColor = self.view.backgroundColor
                switch state {
                case .failed:
                    self.view.si.reloadEmptyView(.faild)
                case .lost:
                    self.view.si.reloadEmptyView(.lost)
                default:
                    break
                }
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.listSubject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.calendarButton.isHidden = self.viewModel.dataArray.count == 0
                self.view.si.dismissHud()
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
            self.collectionView.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        DispatchQueue.main.async {
            self.view.si.addHud()
        }
        viewModel.getTabData()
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
            if screenContentView.frame.origin.y == -SIHeavyweightListVC.screenContentViewHeight {
                return
            }
        }
        self.screenContentView.layer.removeAllAnimations()
        UIView.animate(withDuration: 0.1) {
            self.screenContentView.snp.updateConstraints { make in
                make.top.equalTo(isDirectionUp ? 0 : -SIHeavyweightListVC.screenContentViewHeight)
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
            } else if contentOffsetY <= 0 || abs(offsetY) >= SIHeavyweightListVC.screenContentViewHeight {
                y = SIHeavyweightListVC.screenContentViewHeight
            }
            screenContentView.snp.updateConstraints { make in
                make.top.equalTo(-(SIHeavyweightListVC.screenContentViewHeight - abs(y)))
            }
        } else {
            // 向下 隐藏
            if screenContentView.frame.origin.y == -SIHeavyweightListVC.screenContentViewHeight {
                return
            }
            if contentOffsetY <= 0 {
                y = 0
            } else if smallCollectionView.isScrolledToBottom() || abs(offsetY) >= SIHeavyweightListVC.screenContentViewHeight {
                y = SIHeavyweightListVC.screenContentViewHeight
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
        self.collectionView.isHot = isHot
        self.smallCollectionView.isHot = isHot
        backToTopView.isHot = isHot
    }
    
    /// 更新年份显示
    /// - Parameter model: 需要显示的数据
    private func updateYearView(_ model: SIHeavyweightAggModel?) {
        self.yearView.layer.removeAllAnimations()
        if segmentedView.selectedIndex != 0 {
            self.yearView.alpha = 0.0
            return
        }
        func isDateInCurrentYear(_ date: Date) -> Bool {
            let nowTime = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
            let nowDate = Date(timeIntervalSince1970: TimeInterval(nowTime / 1000))
            let currentYear = Calendar.current.component(.year, from: nowDate)
            let dateYear = Calendar.current.component(.year, from: date)
            return dateYear == currentYear
        }
        if let model = model {
            if isDateInCurrentYear(model.releaseShowDate) {
                UIView.animate(withDuration: 0.2) {
                    self.yearView.alpha = 0
                } completion: { _ in
                }
            } else {
                self.yearLabel.text = "\(model.releaseYear)年"
                UIView.animate(withDuration: 0.2) {
                    self.yearView.alpha = 1
                } completion: { _ in
                }
            }
        } else {
            UIView.animate(withDuration: 0.2) {
                self.yearView.alpha = 0
            } completion: { _ in
            }
        }
    }
    
    // MARK: - Action
    
    /// 最新
    @objc private func newAction() {
        if !viewModel.isHot {
            return
        }
        view.si.addHud()
        updateIsHotState(false)
        viewModel.beginDate = ""
        viewModel.getData(.reset)
    }
    
    /// 人气最热
    @objc private func hotAction() {
        if viewModel.isHot {
            return
        }
        view.si.addHud()
        updateIsHotState(true)
        viewModel.beginDate = ""
        viewModel.getData(.reset)
    }
    
    /// 日历选择
    @objc private func calendarAction() {
        var model: SIHeavyweightAggModel!
        if !collectionView.isHidden, let scrollModel = collectionView.scrollModel {
            model = scrollModel
        } else if !smallCollectionView.isHidden, let scrollModel = smallCollectionView.scrollModel {
            model = scrollModel
        }
        var params: [String: Any] = [:]
        if let categoryCode = viewModel.categoryCode {
            params["id"] = categoryCode
        }
        routeToURL(URLPathMap.routeHeavyWeightAggCalendarAlert, params, context: (self, model.releaseDate))
    }
    
    // MARK: - Lazy
    
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    fileprivate lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = SISegmentTool.generateSegmentDataSource(type: .textBlock, titleArray: [])
        return title
    }()
    
    private lazy var segmentedView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()
    
    /// 大卡片列表
    private lazy var collectionView: SIHeavyweightLargeListView = {
        let collectionView = SIHeavyweightLargeListView(pageFlowLayout: .zero)
        collectionView.baseDelegate = self
        return collectionView
    }()
    
    /// 小卡片瀑布流
    private lazy var smallCollectionView: SIHeavyweightSmallListView = {
        let collectionView = SIHeavyweightSmallListView(withLayout: .zero)
        collectionView.baseDelegate = self
        return collectionView
    }()
    
    /// 日历按钮
    private lazy var calendarButton: SIButton = {
        let button = SIButton(type: .outline, size: .S)
        button.append("日历视图", UIColor.color_text_icon_black_3, .normal)
        button.addTarget(self, action: #selector(calendarAction), for: .touchUpInside)
        button.layer.borderWidth = 1
        button.layer.borderColor = UIColor.color_line_gray_2.cgColor
        button.cornerRadius = 24.sfit / 2
        return button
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
    
    private lazy var backToTopView: SIBackToTopView = {
        let view = SIBackToTopView.addToSuperView(view)
        view.isHot = false
        return view
    }()
    
    private lazy var screenContentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    /// 年份View
    private lazy var yearView: UIView = {
        let view = UIView()
        view.addSubview(yearLabel)
        yearLabel.snp.makeConstraints { make in
            make.left.equalTo(16.sfit)
            make.right.equalTo(-28.sfit)
            make.centerY.equalToSuperview()
        }
        view.alpha = 0
        view.si.addBackgoundColor(bgColor: .white.withAlphaComponent(0.95), cornerRadius: 32.sfit / 2, shadowColor: UIColor(red: 0, green: 0, blue: 0, alpha: 0.1), shadowOffset: CGSize(width: 2, height: 2))
        view.clipsToBounds = true
        return view
    }()
    
    /// 年份
    private lazy var yearLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_02_500(), textColor: .black, text: "2024年")
        label.textAlignment = .center
        return label
    }()
}

// MARK: - SIHeavyweightBaseListViewDelegate

extension SIHeavyweightListVC: SIHeavyweightBaseListViewDelegate {
    func showYearTime(_ listView: SIHeavyweightBaseListView, _ model: SIHeavyweightAggModel?) {
        if listView.isHidden == false {
            updateYearView(model)
        } 
    }
    
    func showBackToTopView(_ listView: SIHeavyweightBaseListView, _ isShow: Bool) {
        if listView.isHidden == false {
            if isShow {
                backToTopView.show()
            } else {
                backToTopView.dismiss()
            }
        }
    }
    
    func scrollViewDidScroll(_ listView: SIHeavyweightBaseListView, _ isDirectionUp: Bool, _ offset: CGFloat, _ contentOffsetY: CGFloat) {
        if listView == collectionView {
            bigListScrollViewDidScroll(isDirectionUp)
        } else {
            smallListScrollViewDidScroll(isDirectionUp, offset, contentOffsetY)
        }
    }
    
    func updateItemWanted(_ listView: SIHeavyweightBaseListView, itemModel: SIHeavyweightAggModel) {
        if listView == collectionView {
            smallCollectionView.updateWanted(itemModel)
        } else {
            collectionView.updateWanted(itemModel)
        }
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension SIHeavyweightListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

// MARK: - JXSegmentedViewDelegate

extension SIHeavyweightListVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, canClickItemAt index: Int) -> Bool {
        if index == segmentedView.selectedIndex {
            return false
        }
        return true
    }
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        view.si.addHud()
        viewModel.categoryCode = viewModel.categoryLabelListRelay.value[index].categoryId
        viewModel.beginDate = ""
        //        updateIsHotState(false)
        viewModel.getData(.reset)
    }
}

// MARK: - SIHWCalendarAlertDelegate 日历选择

extension SIHeavyweightListVC: SIHWCalendarAlertDelegate {
    func calendarAlertSelected(_ model: SIHWCalendarListItemModel) {
        DebugLogTool.sprint("选择的重磅:\(model.releaseCalendarId)")
        if !smallCollectionView.isHidden {
            // 小图浏览停止滚动
            smallCollectionView.setContentOffset(self.smallCollectionView.contentOffset, animated: false)
        }
        // 日历选择之后需要更新hot状态为false
        if viewModel.isHot {
            view.si.addHud()
            updateIsHotState(false)
            viewModel.beginDate = model.releaseDate
            viewModel.getData(.reset)
        } else {
            if let model = viewModel.dataArray.filter({ $0.releaseCalendarId == model.releaseCalendarId }).first {
                // 当前数据已经含有选中日期, 直接滚动
                let collectionView = collectionView.isHidden ? smallCollectionView : collectionView
                collectionView.scorllToModel(model, true, true)
            } else {
                view.si.addHud()
                viewModel.beginDate = model.releaseDate
                viewModel.getData(.reset)
            }
        }
    }
}
