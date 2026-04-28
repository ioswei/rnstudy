//
//  SIChildrenVC.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import MJRefresh
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import SiSYPHEBase
import protocol SiSYPHEBase.BaseCellDelegate
import typealias RxSwift.RxTimeInterval
import class RxSwift.MainScheduler
import UIKit

class SIChildrenVC: SBaseViewController {

    /// 刷新偏移
    private var pullLoadingHeader: MJRefreshHeader?
    
    private let navScrolLimit: CGFloat = 40.sfit

    private var searchCell: SIChildrenTopCell?
    private var listCell: SIChildrenListCell?
    
    // 新的搜索vm
    private let searchViewModel = NewSearchViewModel()
    private let viewModel = SIChildrenViewModel()
    /// 顶部背景图片图片高度
    private let topBgImageHeight: CGFloat = 219.sfit
    /// 导航栏显示隐藏alpha - .white
    private var navScrolAlpha: Bool = true {
        didSet {
            if oldValue == navScrolAlpha {
                return
            }
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
    
    // - 列表
    private var currentIndex: Int = 0
    
    private var canScroll: Bool = true

    private var _currentController: SIChildListVC?
    var currentController: SIChildListVC? {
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
    
    override func viewDidLoad() {
        super.viewDidLoad()

        Tracker.track(properties: ["EventType": "View", "Page": "童书馆"])
        
        // Do any additional setup after loading the view.
        viewLayout()
        bind()
        /// KVO
        tableView.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(scrollViewCanScroll(_:)), name: NSNotification.Name("childrenScrollViewCanScroll"), object: nil)
    }
    
    private func viewLayout() {
        navCartButton.setCount(CartCountRefreshManager.instance.cartCountVariable.value)
        view.backgroundColor = .white
        view.addSubviews([bgImageView, tableView])
        
        bgImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(topBgImageHeight)
        }
        
        tableView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(horizontal: 0, vertical: 0))
        }
        
        // 骨架图相关
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        /// 导航
        view.bringSubviewToFront(customNavBarView)
        customNavBarView.backgroundColor = .clear
        customNavBarView.addSubview(customNav)
        customNavBarView.leftButtonHidden = true
        customNav.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(44)
        }
        
        /// 滚动顶部按钮
        view.addSubview(scrollTopButton)
        view.bringSubviewToFront(scrollTopButton)
        scrollTopButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
            make.right.equalToSuperview().inset(24.sfit)
            make.bottom.equalToSuperview().offset(50.sfit)
        }
        
        tableView.emptyTapBlock = { [weak self] in
            self?.refreshData()
        }
        
        updatePullLoadingHeader()

        /// 滚动到顶部
        scrollTopButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.canScroll = true
            self.currentController?.collectionCanScroll = false
            self.currentController?.collectionView.setContentOffset(.zero, animated: true)
            self.tableView.setContentOffset(CGPoint.zero, animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    private func bind() {
        /// 购物车
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.navCartButton.setCount(count)
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(resp):
                if let resp = resp as? SIChildrenModel {
                    self.bgImageView.si.loadImagePath(path: resp.topConfig?.imgUrl, type: .ad_2_1)
                    if let color = resp.topConfig?.fontColorRaw {
                        self.setupNavThemeColor(.adapterColor(color))
                    }
                    self.updatePullLoadingHeader(resp.topConfig?.fontColor == 1  ? .white : .green)
                    if resp.childV2CategoryList.count > 0 {
                        let vc = SIChildListVC()
                        let index = self.currentIndex > resp.childV2CategoryList.count - 1 ? 0 : self.currentIndex
                        vc.itemModel = self.viewModel.homeData.childV2CategoryList[index]
                        self.currentController = vc
                    } else {
                        self.currentController = nil
                    }
                    self.tableView.si.reloadData(.empty)
                }
            case .failed:
                self.tableView.si.reloadData(.faild)
            case .lost:
                self.tableView.si.reloadData(.lost)
            default:
                break
            }
            self.skeletonView.removeFromSuperview()
            self.tableView.si.closeLoading()
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        viewModel.toastStateObject.subscribe(onNext: { [weak self] string, state in
            guard let self = self else { return }
            self.view.si.makeToast(string, state, false)
        }).disposed(by: rx.disposeBag)
        
        refreshData()
                
        // 获取底纹词
        searchViewModel.shadingWordRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.searchCell != nil {
                reloadSearch()
            } else {
                self.tableView.reloadData {
                    reloadSearch()
                }
            }            
            func reloadSearch() {
                guard let searchCell = self.searchCell else { return }
                let searchView = searchCell.searchView
                UIView.performWithoutAnimation {
                    let model = self.searchViewModel.shadingWordRelay.value
                    if model.count > 0, ShareData.instance.isFirstCartoon {
                        var newModels = model
                        let shading = ShadingWordModel()
                        shading.shadingKey = "搜少儿图书"
                        newModels.insert(shading, at: 0)
                        searchView.dataArray = newModels
                    } else {
                        searchView.dataArray = model
                    }
                    searchView.marqueeView.reloadData()
                    if model.count > 0, ShareData.instance.isFirstCartoon {
                        searchView.deletedAction = {
                            DispatchQueue.main.async {
                                searchView.dataArray.removeFirst()
                                searchView.marqueeView.reloadData()
                                if searchView.dataArray.count > 0 {
                                    searchView.marqueeView.selectItem(at: 0, animated: false)
                                }
                            }
                        }
                        // 更正状态
                        ShareData.instance.isFirstCartoon = false
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        searchViewModel.getShadingWord(searchShadingChannel: "3")
    }
    
    // MARK: - Observe Value

    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        guard let change = change else { return }
        if change[NSKeyValueChangeKey.oldKey] as? CGPoint ?? .zero == change[NSKeyValueChangeKey.newKey] as? CGPoint ?? .zero {
            return
        }
        guard let currentScrollView = object as? UIScrollView else { return }
        let offsety = currentScrollView.contentOffset.y
        
        if offsety >= 0 {
            bgImageView.snp.remakeConstraints { make in
                make.top.equalTo(-offsety)
                make.left.right.equalToSuperview()
                make.height.equalTo(topBgImageHeight)
            }
        } else {
            bgImageView.snp.remakeConstraints { make in
                make.left.right.top.equalToSuperview()
                make.height.equalTo(topBgImageHeight - offsety)
            }
        }
        view.layoutIfNeeded()
        
        /// 滚动渐变
        var alp = offsety / navScrolLimit
        if alp > 1 {
            alp = 1
        }
        navScrolAlpha = alp < 0.5

        var topy = -offsety
        if topy > 0 {
            topy = 0
        }
        
        /// 搜索的显示隐藏
        navSearchButton.alpha = alp
        
        if let searchCell = self.searchCell {
            searchCell.searchView.alpha = 1 - alp
        }
        
        /// 导航栏的颜色
        customNavBarView.backgroundColor = .xWhite(alp > 1 ? 1 : alp)
        if alp <= 0 {
            if let color = viewModel.homeData.topConfig?.fontColorRaw {
                setupNavThemeColor(.adapterColor(color))
            }
        } else {
            if let color = viewModel.homeData.topConfig?.fontColorRaw {
                let navColor = UIColor.interpolateColor(fromColor: .adapterColor(color), toColor: .color_text_icon_black_1, progress: alp)
                setupNavThemeColor(navColor)
            }
        }
    
        guard let topOffset = self.floatViewY() else { return }

        /// 滚动到顶部按钮显示与隐藏
        if offsety >= topOffset - 1 && !scrollTopButton.isSelected {
            scrollTopButton.isSelected = true
            view.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.scrollTopButton.snp.updateConstraints { make in
                    make.bottom.equalToSuperview().offset(-56.sfit - QHeightBottom)
                }
                self.view.layoutIfNeeded()
            }
        } else if offsety < topOffset - 1 && scrollTopButton.isSelected {
            scrollTopButton.isSelected = false
            view.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.scrollTopButton.snp.updateConstraints { make in
                    make.bottom.equalToSuperview().offset(50.sfit)
                }
                self.view.layoutIfNeeded()
            }
        }
        
        guard let currentController = currentController else { return }
        listCell?.segmentedView.backgroundColor =  offsety >= topOffset - 1 ? .white : .color_background_gray_2

        if canScroll == false || topOffset == 0 {
            // canScroll为false时，固定contentOffset，使其不滚动。
            if canScroll == false {
                tableView.contentOffset = CGPoint(x: 0, y: topOffset)
            }
        } else if tableView.contentOffset.y >= topOffset {
            tableView.contentOffset = CGPoint(x: 0, y: topOffset)
            canScroll = false
            // 滑动到列表顶部，通知嵌套collectionView改变canScroll的状态
            currentController.collectionCanScroll = true
        }
    }
    
    // MARK: - funcs

    private func refreshData(_  showLoading: Bool = true) {
        if showLoading {
            self.view.si.addHud()
        }
        viewModel.getHomeData()
    }
    
    private func setupNavThemeColor(_ color: UIColor) {
        /// 返回按钮
        leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: color))
        /// 购物车按钮
        navCartButton.udpateButtonImage(UIImage.kitIcon(.shopping_cart).si.imageWithTintColor(color: color))
        /// 搜索按钮
        navSearchButton.udpateButtonImage(UIImage.kitIcon(.search).si.imageWithTintColor(color: color))
        customNav.titleColor = color
    }
    
    /// 浮动视图y坐标
    private func floatViewY() -> CGFloat? {
        if let cell = self.tableView.cellForRow(at: IndexPath(row: 0, section: 3)) {
            return cell.y - NavBarHeight + SIChildrenListCell.topHeight
        }
        return nil
    }
    
    /// 刷新头部刷新控件
    /// - Parameter type: 刷新控件颜色类型
    private func updatePullLoadingHeader(_ type: QLoadingType = .green) {
        if let header = tableView.mj_header {
            header.removeFromSuperview()
            UIView.animate(withDuration: 0.2) {
                self.tableView.contentInset = .zero
            }
        }
        pullLoadingHeader = tableView.si.addPullToRefresh(type: type, handler: {[weak self] in
            self?.refreshData(false)
        })
        pullLoadingHeader?.ignoredScrollViewContentInsetTop = -NavBarHeight
    }
    
    // MARK: - Notification
    
    /// 监听滚动变化通知
    /// - Parameter notifi: 通知
    @objc private func scrollViewCanScroll(_ notifi: Notification) {
        canScroll = true
    }

    // MARK: - Lazy

    private lazy var bgImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.contentMode = .scaleAspectFill
        imageView.layer.masksToBounds = true
        return imageView
    }()
    
    private lazy var tableView: SIChildrenTableView = {
        let tableView = SIChildrenTableView(frame: .zero, style: .plain)
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.register(cellWithClass:  SIChildrenTopCell.self)
        tableView.register(cellWithClass:  SIChildrenBannerCell.self)
        tableView.register(cellWithClass:  SIChildrenPorcelainCell.self)
        tableView.register(cellWithClass:  SIChildrenListCell.self)
        return tableView
     }()
    
    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "童书馆"
        navBar.titleColor = .color_text_icon_black_1
        navBar.backgroundColor = .clear
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
        navBar.addRightButton(barButton: navCartButton) { [weak self] in
            guard let `self` = self else { return }
            /// 跳转购物车
            routeToURL(URLPathMap.routeOrderShoppingCart)
        }
        navBar.addRightButton(barButton: navSearchButton) { [weak self] in
            guard let `self` = self else { return }
            /// 跳转搜索
            let searchString = self.searchCell?.searchString ?? ""
            let searchArray = self.searchCell?.searchView.dataArray ?? [ShadingWordModel]()
            routeToURL(SiSYPHEURLPathMap.routeSearchChildren.rawValue, ["searchShading": searchString, "sourceFrom": "童书馆", "sourceFromRouter": ""], context: searchArray)
            Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_搜索框"])
        }
    }

    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))

    /// 购物车按钮
    private lazy var navCartButton = SIBarButton(image: UIImage.kitIcon(.shopping_cart))

    /// 搜索按钮
    private lazy var navSearchButton = SIBarButton(image: UIImage.kitIcon(.search)).then { button in
        button.alpha = 0
    }

    /// 滚动到顶部
    private lazy var scrollTopButton = NoHighlightButton().then { button in
        button.setImage(UIImage.kitIcon(.to_up), for: .normal)
        button.cornerRadius = 20.sfit
        button.si.boderColor(.color_line_gray_2, boderWidth: 1)
        button.backgroundColor = .color_background_white
    }
    
    /// 骨架屏相关
    private let skeletonImage = UIImage(named: "children_skeleton")
    private lazy var skeletonImageView = UIImageView().then { imageView in
        imageView.image = skeletonImage
        imageView.backgroundColor = .white
    }
    
    /// 骨架屏相关
    private lazy var skeletonView = UIView().then { view in
        view.backgroundColor = .white
        view.addSubview(skeletonImageView)
        let imageSize = skeletonImage?.size ?? CGSize.zero
        let skeletonHeight = QWidthScreen * (imageSize.height / imageSize.width)
        skeletonImageView.snp.makeConstraints { make in
            make.left.right.top.equalTo(0)
            make.height.equalTo(skeletonHeight)
        }
    }
    
    // MARK: - deinit

    deinit {
        tableView.removeObserver(self, forKeyPath: "contentOffset")
    }
    
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIChildrenVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 4
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        } else if section == 1 {
            return viewModel.homeData.bannerList.count == 0 ? 0 : 1
        } else if section == 2 {
            return viewModel.homeData.styleConfigs.count == 0 ? 0 : 1
        } else {
            return viewModel.homeData.childV2CategoryList.count == 0 ? 0 : 1
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: SIChildrenTopCell.self)
            searchCell = cell
            cell.model = viewModel.homeData.topConfig
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: SIChildrenBannerCell.self)
            cell.model = viewModel.homeData.bannerList
            cell.bgColor = viewModel.homeData.topConfig?.backgroundColor ?? ""
            cell.delegate = self
            return cell
        } else if indexPath.section == 2 {
            let cell = tableView.dequeueReusableCell(withClass: SIChildrenPorcelainCell.self)
            cell.model = viewModel.homeData.styleConfigs
            cell.bgColor = viewModel.homeData.topConfig?.backgroundColor ?? ""
            cell.delegate = self
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: SIChildrenListCell.self)
            listCell = cell
            cell.bgColor = viewModel.homeData.topConfig?.backgroundColor ?? ""
            cell.mianScrollCanScrollBlock = { [weak self] canScroll in
                guard let self = self else { return }
                self.canScroll = self.canScroll == false ? canScroll : self.canScroll
            }
            cell.currentControllerBlock = { [weak self] currentController in
                self?.currentController = currentController
            }
            cell.currentIndexBlock = { [weak self] currentIndex in
                guard let self = self else { return }
                self.currentIndex = currentIndex
            }
            cell.didClickSelectedBlock = { [weak self] in
                guard let self = self, let y = self.floatViewY() else { return }
                if tableView.contentOffset.y != self.floatViewY() {
                    self.tableView.setContentOffset(CGPoint(x: 0, y: y), animated: true)
                }
            }
            cell.showData(data: self.viewModel.homeData.childV2CategoryList, currentController: self.currentController, currentIndex: self.currentIndex)
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return topBgImageHeight
        } else if indexPath.section == 1 {
            return SIChildrenBannerCell.getHeight()
        } else if indexPath.section == 2 {
            return SIChildrenPorcelainCell.getHeight()
        } else {
            return QHeightScreen - NavBarHeight + SIChildrenListCell.topHeight
        }
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        let cell = tableView.cellForRow(at: indexPath)
        if let cell = cell as? SIChildrenBannerCell {
            cell.bannerView.automaticSwitch = true
        }
    }
    
    func tableView(_ tableView: UITableView, didDeselectRowAt indexPath: IndexPath) {
        let cell = tableView.cellForRow(at: indexPath)
        if let cell = cell as? SIChildrenBannerCell {
            cell.bannerView.automaticSwitch = false
        }
    }
}

extension SIChildrenVC: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let model = model as? SICartoonAdvModel {
            let sourceComponent = ((cell as? SIChildrenPorcelainCell) != nil) ? "童书馆_瓷片区" : "童书馆_顶部广告"
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "童书馆", sourceComponent: sourceComponent)
        }
    }
}

