//
//  LifeLibraryVC.swift
//  SISYPHE
//
//  Created by Link on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import Then
import UIKit
import URLNavigator

/// 文创馆首页
class LifeLibraryVC: SBaseViewController {
    static let segmentedHeight: CGFloat = 32
    private var canScroll: Bool = true {
        didSet {}
    }
    
    private let viewModel = LifeLibraryViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        // Do any additional setup after loading the view.
        setUpUI()
        bind()
        NotificationCenter.default.addObserver(self, selector: #selector(scrollViewCanScroll(_:)), name: NSNotification.Name("scrollViewCanScroll"), object: nil)
        
        /// 曝光埋点
        Tracker.track(event: QBuryPoint.CCStorePageView)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    private func setUpUI() {
        customTitle = "文创馆"
        view.backgroundColor = .white
        
        self.searchView.setCount(CartCountRefreshManager.instance.cartCountVariable.value)

        customNavBarView.addSubview(searchView)
        searchView.searchBgView.isHidden = true
        searchView.snp.makeConstraints { make in
            make.left.equalTo(self.customNavBarView.leftButton.snp.right).offset(12)
            make.right.equalTo(0)
            make.bottom.equalTo(-8)
        }
        customNavBarView.bringSubviewToFront(customNavBarView.titleLabel)
        
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.bottom.left.right.equalTo(0)
            make.top.equalTo(customNavBarView.snp.bottom)
        }
        
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.getAllData()
        }
        
        self.tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.loadData()
        }
    }
    
    private func bind() {
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.searchView.setCount(count)
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.searchRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            //            self.searchView.dataArray = self.viewModel.searchRelay.value
            //            self.headerSearchView.dataArray = self.viewModel.searchRelay.value
            
            UIView.performWithoutAnimation {
                let model = self.viewModel.searchRelay.value
                if model.count > 0, ShareData.instance.isFirstLife {
                    var newModels = model
                    if model.first?.shadingKey != "搜文创好物" {
                        let shading = ShadingWordModel()
                        shading.shadingKey = "搜文创好物"
                        newModels.insert(shading, at: 0)
                    }
                    self.searchView.dataArray = newModels
                    self.headerSearchView.dataArray = newModels
                } else {
                    self.searchView.dataArray = model
                    self.headerSearchView.dataArray = model
                }
                self.searchView.marqueeView.reloadData()
                self.headerSearchView.marqueeView.reloadData()
                if model.count > 0, ShareData.instance.isFirstLife {
                    self.searchView.deletedAction = { [weak self] in
                        guard let `self` = self else { return }
                        DispatchQueue.main.async {
                            self.searchView.dataArray.removeFirst()
                            self.searchView.marqueeView.reloadData()
                            self.headerSearchView.dataArray.removeFirst()
                            self.headerSearchView.marqueeView.reloadData()
                            if self.searchView.dataArray.count > 0 {
                                self.searchView.marqueeView.selectItem(at: 0, animated: false)
                                self.headerSearchView.marqueeView.selectItem(at: 0, animated: false)
                            }
                        }
                    }
                    // 更正状态
                    ShareData.instance.isFirstLife = false
                }
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] loadAllError in
            guard let self = self else { return }
            let error = loadAllError as? Bool ?? true
            if error {
                self.tableView.si.reloadDataWithStyle(.faild)
            } else {
                self.tableView.si.reloadDataWithStyle()
            }
            self.tableView.mj_header?.endRefreshing()
            self.view.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.moreRecommendObject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.viewModel.moreRecommendRelay.value.count > 0 {
                let vc = LifeLibrarySubVC()
                let index = self.currentIndex > self.viewModel.moreRecommendRelay.value.count - 1 ? 0 : self.currentIndex
                vc.tabType = self.viewModel.moreRecommendRelay.value[index].tabType
                vc.tabValue = self.viewModel.moreRecommendRelay.value[index].tabValue
                self.currentController = vc
            } else {
                self.currentController = nil
            }
        }).disposed(by: rx.disposeBag)
        
        loadData()
    }
    
    private func loadData() {
        self.view.addHud()
        self.currentController = nil
        self.viewModel.getAllData()
        self.view.bringSubviewToFront(self.customNavBarView)
    }
    
    // MARK: - Notification
    
    /// 监听滚动变化通知
    /// - Parameter notifi: 通知
    @objc private func scrollViewCanScroll(_ notifi: Notification) {
        canScroll = true
    }
    
    // MARK: - Action
    
    /// 购物车
    @objc private func cartButtonClicked() {
        routeToURL(URLPathMap.routeOrderShoppingCart)
    }
    
    /// 搜索
    private func showSearchView() {
        Tracker.track(event: QBuryPoint.CCStorePageSearchBoxClick, properties: nil)
        let searchVc = ChildrenSearchRootVC()
        searchVc.searchSourceType = .life
        searchVc.shadingWord = self.viewModel.searchString
        searchVc.shadingWordArr = self.viewModel.searchRelay.value
        searchVc.fromView = "文创馆页"
        
        let searchRootVC = searchVc.si.addNavigation()
        searchRootVC.modalPresentationStyle = .custom
        searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        searchRootVC.modalPresentationCapturesStatusBarAppearance = true
        present(searchRootVC, animated: true) {
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
    }
    
    /// 广告
    /// - Parameters:
    ///   - linkType: 跳转类型
    ///   - name: 跳转页面名称
    ///   - skipValue: 跳转页面名称
    ///   - subSkipType: 跳转页面类型
    private func linkJump(linkType: QNewLinkType, name: String, skipValue: String, subSkipType: Int) {
        linkType.linkJump(name: name, skipValue: skipValue, subSkipType: subSkipType, pageName: "文创首页")
    }
    
    /// 商品详情
    /// - Parameters:
    ///   - spuType: spuType
    ///   - spuCode: spuCode
    private func jumpGoodsVC(spuType: Int, spuCode: String) {
        let vcModel = GoodsLinkModel(spuType: spuType, spuCode: spuCode, sourcePage: "文创")
        QLink.linkGoodsVC(from: vcModel)
    }
    
    /// 跳转到文创榜单
    /// - Parameters:
    private func jumpLifeLibraryRankVC() {
        routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue)
    }
    
    // MARK: - lazy
    
    private lazy var tableView = LifeLibraryTableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 20, right: 0)
        
        tableView.register(cellWithClass: LifeLibraryClassificationMainCell.self)
        tableView.register(cellWithClass: LifeLibraryAdverMainCell.self)
        tableView.register(cellWithClass: LifeLibraryMarketingCell.self)
        tableView.register(cellWithClass: LifeLibraryMarketingStandardCell.self)
        tableView.register(cellWithClass: LifeLibraryRecommendMainCell.self)
        tableView.register(cellWithClass: LifeLibrarySubTitleCell.self)
        tableView.register(cellWithClass: LifeLibrarySubContainerCell.self)
        
        tableView.tableHeaderView = self.headerSearchView
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
        tableView.backgroundColor = .white
        tableView.empty_verticalOffset = 0
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.si.addDelegate(self)
    }
    
    private var currentIndex: Int = 0
    
    private var _currentController: LifeLibrarySubVC?
    var currentController: LifeLibrarySubVC? {
        get {
            return _currentController
        }
        set {
            if newValue != _currentController {
                _currentController = newValue
                return
            }
        }
    }
    
    private lazy var searchView = QSearchView(frame: .zero).then { view in
        view.edges = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 22)
        view.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.viewModel.searchString = string
        }
        
        view.searchAction = { [weak self] in
            guard let `self` = self else { return }
            self.showSearchView()
        }
        
        view.cartAction = {
            routeToURL(URLPathMap.routeOrderShoppingCart)
        }
        
        view.scannerAction = {
            Tracker.track(event: QBuryPoint.CCStorePageSearchBoxScanButtonClick, properties: nil)
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        }
    }
    
    private var headerSearchViewHeight: CGFloat = QSearchView.searchHeight + 8 * 2
    private lazy var headerSearchView: QSearchView = {
        let view = QSearchView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: headerSearchViewHeight))
        view.edges = UIEdgeInsets(top: 8, left: 16, bottom: 8, right: 16)
        view.isShowCartButton = false
        view.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.viewModel.searchString = string
        }
        
        view.searchAction = { [weak self] in
            guard let `self` = self else { return }
            self.showSearchView()
        }
        
        view.scannerAction = {
            Tracker.track(event: QBuryPoint.CCStorePageSearchBoxScanButtonClick, properties: nil)
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        }
        return view
    }()
}

extension LifeLibraryVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.sectionModel.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.sectionModel[section].items.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        switch viewModel.sectionModel[indexPath.section].model {
        case .classification:
            let cell = tableView.dequeueReusableCell(withClass: LifeLibraryClassificationMainCell.self)
            cell.array = self.viewModel.classificationListRelay.value
            cell.selectItmeBlock = { [weak self] model in
                guard let self = self else { return }
                self.linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
            }
            return cell
        case .adver:
            let cell = tableView.dequeueReusableCell(withClass: LifeLibraryAdverMainCell.self)
            cell.bannerAModel = self.viewModel.bannerListARelay.value
            cell.bannerBModel = self.viewModel.bannerListBRelay.value
            cell.rankImageModel = self.viewModel.culturalCreativeRankImageRelay.value
            cell.rankGoodsModel = self.viewModel.culturalRrankGoodsRelay.value
            cell.adverModel = self.viewModel.adverRelay.value
            cell.selectBanerItmeBlock = { [weak self] model in
                guard let self = self else { return }
                self.linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
            }
            cell.selectGoodsBlock = { [weak self] model in
                guard let self = self else { return }
                // 商品详情
                self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
            }
            cell.rankBlock = { [weak self] in
                guard let self = self else { return }
                // 榜单
                self.jumpLifeLibraryRankVC()
            }
            return cell
        case .floor:
            let model = self.viewModel.sectionModel[indexPath.section].items[indexPath.row] as? LifeLibraryFloorModel ?? LifeLibraryFloorModel()
            if model.floorType == .STANDARD {
                let cell = tableView.dequeueReusableCell(withClass: LifeLibraryMarketingStandardCell.self)
                cell.data = model
                cell.selectGoodsItmeBlock = { [weak self] model in
                    guard let self = self else { return }
                    // 商品组详情
                    self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: LifeLibraryMarketingCell.self)
                cell.data = model
                cell.selectGoodsItmeBlock = { [weak self] model in
                    guard let self = self else { return }
                    self.linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
                }
                return cell
            }
        case .recommend:
            let cell = tableView.dequeueReusableCell(withClass: LifeLibraryRecommendMainCell.self)
            cell.cardHeight = self.viewModel.recommendMaxHeightRelay.value
            cell.data = self.viewModel.recommendRelay.value
            cell.selectItmeBlock = { [weak self] model in
                guard let self = self else { return }
                self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
            }
            return cell
        case .moreRecommendTitle:
            let cell = tableView.dequeueReusableCell(withClass: LifeLibrarySubTitleCell.self)
            cell.titleTop = self.viewModel.rcommendTitleTopRelay.value
            return cell
        case .moreRecommend:
            let cell = tableView.dequeueReusableCell(withClass: LifeLibrarySubContainerCell.self)
            cell.mianScrollCanScrollBlock = { [weak self] canScroll in
                guard let self = self else { return }
                self.canScroll = self.canScroll == false ? canScroll : self.canScroll
            }
            cell.currentControllerBlock = { [weak self] currentController in
                self?.currentController = currentController
            }
            cell.currentIndexBlock = { [weak self] currentIndex in
                self?.currentIndex = currentIndex
            }
            cell.showData(data: self.viewModel.moreRecommendRelay.value, currentController: self.currentController, currentIndex: self.currentIndex)
            return cell
        }
    }
    
    //    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
    //        switch viewModel.sectionModel[section].model {
    //        case .seacrch:
    //            return 0
    //        case .classification:
    //            return 0
    //        case .adver:
    //            return 0
    //        case .floor:
    //            return 0
    //        case .recommend: // 重点推荐
    //            return 0
    //        case .moreRecommendTitle:
    //            return 0
    //        case .moreRecommend:
    //            return 0
    //        }
    //    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch viewModel.sectionModel[indexPath.section].model {
        case .classification: break
        case .adver: break
        case .floor:
            let model = self.viewModel.floorListRelay.value[indexPath.row]
            self.linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
        case .recommend: // 重点推荐
            routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumImportant.rawValue)
        case .moreRecommendTitle: break
        case .moreRecommend: break
        }
    }
}

// MARK: - UIScrollViewDelegate

extension LifeLibraryVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.searchView.searchBgView.isHidden = scrollView.contentOffset.y >= self.headerSearchViewHeight ? false : true
        self.customNavBarView.titleLabel.isHidden = scrollView.contentOffset.y >= self.headerSearchViewHeight ? true : false
        guard let currentController = currentController else { return }
        if scrollView == self.tableView {
            let topOffset = self.floatViewY()
            if canScroll == false || topOffset == 0 {
                // canScroll为false时，固定contentOffset，使其不滚动。
                if canScroll == false {
                    scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                }
                
            } else if scrollView.contentOffset.y >= topOffset {
                scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                //                if !(currentController.collectionView.contentSize.height <= QHeightScreen - NavBarHeight - LifeLibraryVC.segmentedHeight) {
                canScroll = false
                // 滑动到列表顶部，通知嵌套collectionView改变canScroll的状态
                currentController.collectionCanScroll = true
                //                }
            }
        }
    }
    
    /// 浮动视图y坐标
    private func floatViewY() -> CGFloat {
        var section: Int?
        for (index, model) in self.viewModel.sectionModel.enumerated() {
            if model.model == .moreRecommend {
                section = index
            }
        }
        if let section = section, let cell = self.tableView.cellForRow(at: IndexPath(row: 0, section: section)) {
            return cell.y
        }
        return 0
    }
}

extension LifeLibraryVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}
