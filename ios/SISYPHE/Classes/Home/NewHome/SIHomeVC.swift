//
//  SIHomeViewController.swift
//  SISYPHE
//
//  Created by blank on 2024/4/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Alamofire
import Kingfisher
import MJRefresh
import class RxSwift.DisposeBag
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import class SiSYPHEBase.BaseCell
import protocol SiSYPHEBase.BaseCellDelegate
import func SiSYPHEBase.feedBackAweak
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.SIRefreshHeader
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import Then
import UIKit

extension Notification.Name {
    static let SIHomeViewControllerDidAppear = Notification.Name("SIHomeViewControllerDidAppear")
}

class SIHomeVC: SBaseViewController {
    /// 底部回到顶部footer高度
    private let footerScrollHeight: CGFloat = 105.sfit
    private var isFeedBack = false
    /// 有S广告时 上方空栏
    private let tableViewHeight = 192.sfit
    /// 变色距离
    private var adImageHeight: CGFloat = SIHomeTopBannerCell.cellHeight + SIHomeKingKongCell.cellHeight()
    /// 搜索显示相关
    let searchViewModel = NewSearchViewModel.shareInteface
    /// 数据
    private let viewModel = SIHomeViewModel()

    let disposeBag = DisposeBag()
    /// 重磅模块cell
    var blockbusterCell: BlockbusterCell?
    /// 是否刷新重磅数据
    var isRefreshBlockbuster: Bool = false
    /// 是否自动滚动banner
    var topBannerAuto: Bool = true {
        didSet {
            if oldValue == topBannerAuto {
                return
            }
            setTopBannerAuto()
        }
    }

    /// 顶部banner cell
    var topBannerCell: SIHomeTopBannerCell?

    // MARK: - Lazy

    private lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault(true)
        tableView.separatorStyle = .none
        tableView.si.bottomView(bottom: QiPhoneX ? QHeightBottom - 15.sfit : 0)
        tableView.backgroundColor = .clear
        tableView.si.registerHeaderFooterClass(SIHomeBlockHeaderView.self)
        tableView.si.registerHeaderFooterClass(SIHomeHeaderView.self)
        tableView.si.registerHeaderFooterClass(SIHomeFooterView.self)
        tableView.si.registerCellClass(UITableViewCell.self)
        tableView.si.registerCellClass(SIHomeHeaderCell.self)
        tableView.si.registerCellClass(SIHomeBlockHeaderCell.self)
        tableView.si.registerCellClass(SIHomeTwoLinesOfBooksCell.self)
        tableView.si.addDelegate(self)
        tableView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_xs, left: 0, bottom: 0, right: 0)
    }

    /// 导航栏
    lazy var searchView = HomeSearchNavView().then { view in
        view.messageAction = { [weak self] in
            guard let self = self else { return }
            /// 消息
            if SiSYPHEAuth.isSignIn {
                routeToURL(SiSYPHEURLPathMap.routeMessageCenterVC.rawValue)
            } else {
                QLink.linkLogin(from: self)
            }
        }
        view.scannerAction = { [weak self] in
            guard let self = self else { return }
            /// 扫一扫
            self.showScanner()
            Tracker.track(event: QBuryPoint.MainPageSearchBoxScanButtonClick)
        }
        view.calendarAction = { [weak self] in
            guard let self = self else { return }
            /// 阅历
            routeToURL(URLPathMap.routeCherishCalendarVC)
        }

        view.searchAction = { [weak self] in
            guard let self = self else { return }
            /// 搜索
            self.showSearchRootVC()
            Tracker.track(event: QBuryPoint.MainPageSearchBoxClick, properties: nil)
        }
    }

    /// 骨架屏相关
    private let skeletonImage = UIImage(named: "home_skeletonImage")
    private lazy var skeletonImageView = UIImageView().then { imageView in
        imageView.image = skeletonImage
    }

    private lazy var skeletonView = UIView().then { view in
        view.backgroundColor = .white
        view.addSubview(skeletonImageView)
        let imageSize = skeletonImage?.size ?? CGSize.zero
        let skeletonHeight = QWidthScreen * (imageSize.height / imageSize.width)
        skeletonImageView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(QHeightStatus)
            make.height.equalTo(skeletonHeight)
        }
    }

    private lazy var footerToTopView = UIView().then { view in
        view.backgroundColor = .white
        let bgView = UIImageView(image: UIImage(named: "home_to_top"))
        view.addSubview(bgView)
        bgView.snp.makeConstraints { make in
            make.left.right.top.height.equalToSuperview()
        }
        let label = SILabel.siLabel(.font_label_02_400(), textColor: .color_text_icon_black_2, text: "继续上滑，回到顶部")
        view.addSubview(label)
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(59.sfit)
        }
    }

    // MARK: - 生命周期

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
        searchView.snp.updateConstraints { make in
            make.height.equalTo(HomeSearchNavView.height)
        }
        
        /// 未读消息数
        UnreadManager.instance.refreshSystemUnreadCount()
        /// 刷新重磅 在二级页面操作
        SIHomeLoadConfig.sharedInstance.blockbusterDataRefreshData()
        /// 刷新重磅 想要数量
        if ShareData.instance.homeActionModel.type != .none {
            let wantArray = ShareData.instance.homeActionModel.wantArray
            for wantModel in wantArray {
                if let model = viewModel.blockbusterList.first(where: {
                    $0.releaseCalendarId == Int(wantModel.busterID)
                }) {
                    model.wantedNum = wantModel.wantedNum
                    model.wanted = wantModel.wanted
                }
            }
            if wantArray.count > 0 {
                blockbusterCell?.collectionView.reloadData()
            }
            ShareData.instance.homeActionModel.type = .none
            ShareData.instance.homeActionModel.wantArray.removeAll()
        }
        /// 首页曝光埋点
        Tracker.track(event: QBuryPoint.MainPageView)
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        setNeedsStatusBarAppearanceUpdate()
        /// 获取是否灰色主题
        SIHomeLoadConfig.handlyThemeGray()

        NotificationCenter.default.post(.init(name: .SIHomeViewControllerDidAppear))
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        /// 隐藏灰色主题
        FullMaskView.shareInterface.isHidden = true
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
        flexBind()
        /// 一些其它配置
        SIHomeLoadConfig.sharedInstance.setupConfig()

        /// 下拉刷新
        tableView.si.addPullToRefresh(
            type: .green
        ) {
            self.homeRefresh()
        }

//        /// 上拉加载
//        tableView.si.addInfiniteScrolling { [weak self] in
//            guard let self = self else { return }
//            self.viewModel.fetchArticleList(refresh: false, pageSize: 10).subscribe(onNext: {
//                _ in
//            }).disposed(by: rx.disposeBag)
//        }

        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.homeRefresh()
        }
        tableView.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)
    }

    /// 刷新数据
    public func homeRefresh() {
        SIHomeLoadConfig.sharedInstance.updateConfig()
        viewModel.loadAllData()
    }

    // MARK: - ViewLayout

    private func viewLayout() {
        view.backgroundColor = .white
        isHiddenCustomNavBarView = true

        searchView.backgroundColor = .x046626.withAlphaComponent(0)

        view.addSubview(searchView)
        searchView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(HomeSearchNavView.height)
        }

        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(self.searchView.snp.bottom)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-(QHeightBottom + QHeightTabbar))
        }

        // 骨架图相关
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }

        tableView.addSubview(footerToTopView)

        tableView.rx.observe(CGSize.self, "contentSize").filter({ $0 != nil }).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moveFooterScrollToTop()
        }).disposed(by: rx.disposeBag)
    }

    // MARK: - Bind

    private func bind() {
        viewModel.sectionArrayRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            for type in SIHomeRowType.allCases {
                self.tableView.register(type.cellClass, forCellReuseIdentifier: "\(type.rawValue)")
            }
            /// 要刷新重磅数据
            self.isRefreshBlockbuster = true
            self.tableView.si.reloadData()
        }).disposed(by: disposeBag)

        ///  书本集合
        viewModel.reloadRowRelay.skip(1).subscribe(onNext: { [weak self] indexPath, array, isReset in
            guard let `self` = self, let indexPath = indexPath,
                  let cell = self.tableView.cellForRow(at: indexPath)
            else { return }
            if let cell = cell as? SIHomeBooksSingleCell {
                cell.reloadData(array, isReset)
            } else if let cell = cell as? SIHomeBooksCell {
                cell.reloadData(array, isReset)
            } else if let cell = cell as? SIHomeBestsellingCell {
                cell.reload(array)
            }
        }).disposed(by: disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        /// 数据加载完成
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                ShareData.instance.homeLoadAnimation = true
                self.tableView.si.reloadData()
            case .toast:
                break
            case .lost:
                ShareData.instance.homeLoadAnimation = true
                self.tableView.si.reloadData(.lost)
            case .failed:
                ShareData.instance.homeLoadAnimation = true
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] respCode in
            guard let `self` = self else { return }
            if respCode == .success {
                self.tableView.si.reloadData()
            } else if respCode == .netLost {
                self.tableView.si.reloadData(.lost)
            } else {
                self.tableView.si.reloadData(.faild)
            }
            self.skeletonView.removeFromSuperview()
        }).disposed(by: disposeBag)

        //        viewModel.loadAllData()
        // 网络状态实时监听 - 还需要判断是否安装第一次
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable, self.viewModel.sectionArrayRelay.value.count == 0 {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    self.viewModel.loadAllData()
                    self.searchView.fetchCalendarRedPoint()
                }
            } else {
                DispatchQueue.main.async {
                    self.tableView.si.reloadData(.lost)
                    self.skeletonView.removeFromSuperview()
                }
            }
        }).disposed(by: rx.disposeBag)

        viewModel.loadAllData()
        searchView.fetchCalendarRedPoint()
    }

    /// 一些灵活数据 底纹词 红点等
    private func flexBind() {
        // 获取底纹词
        searchViewModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            UIView.performWithoutAnimation {
                let model = self.searchViewModel.shadingWordRelay.value
                if model.count > 0, ShareData.instance.isFirstFocus {
                    var newModels = model
                    let shading = ShadingWordModel()
                    shading.shadingKey = "搜书名/搜作者/搜分类"
                    newModels.insert(shading, at: 0)
                    self.searchView.dataArr = newModels
                } else {
                    self.searchView.dataArr = model
                }
                self.searchView.searchView.marqueeView.reloadData()
                if model.count > 0, ShareData.instance.isFirstFocus {
                    self.searchView.searchView.deletedAction = { [weak self] in
                        guard let `self` = self else { return }
                        DispatchQueue.main.async {
                            self.searchView.searchView.dataArray.removeFirst()
                            self.searchView.searchView.marqueeView.reloadData()
                            if self.searchView.searchView.dataArray.count > 0 {
                                self.searchView.searchView.marqueeView.selectItem(at: 0, animated: false)
                            }
                        }
                    }
                    // 更正状态
                    ShareData.instance.isFirstFocus = false
                }
            }
        }).disposed(by: rx.disposeBag)

        // 未读消息
        UnreadManager.instance.unreadCount.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.searchView.setCount(count)
        }).disposed(by: rx.disposeBag)

        /// 获取底纹词
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
            self.searchViewModel.getShadingWord(searchShadingChannel: "2")
        }

        /// 获取缓存
        viewModel.fetchSectionArrayCache()
    }

    // MARK: - 打开扫一扫

    func showScanner() {
        routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
    }

    // MARK: - 跳转搜索

    func showSearchRootVC() {
        let searchVc = SearchRootVC()
        searchVc.shadingWord = searchView.clickText
        searchVc.shadingWordArr = searchView.dataArr
        searchVc.fromView = "首页"

        let searchRootVC = searchVc.si.addNavigation()

        searchRootVC.modalPresentationStyle = .custom
        searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        searchRootVC.modalPresentationCapturesStatusBarAppearance = true
        present(searchRootVC, animated: true) {
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
    }

    // 移动底部回到首页位置 contentSize会根据数据内容变更
    private func moveFooterScrollToTop() {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(0.25 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) { [weak self] () in
            guard let self = self else { return }
            let y = max(QHeightScreen - QHeightBottom - QHeightTabbar - NavBarHeight, self.tableView.contentSize.height)
            self.footerToTopView.frame = CGRect(x: 0, y: y, width: QWidthScreen, height: self.footerScrollHeight)
        }
    }

    // MARK: - Observe Value

    override func observeValue(
        forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?,
        context: UnsafeMutableRawPointer?
    ) {
        guard let change = change else { return }
        if change[NSKeyValueChangeKey.oldKey] as? CGPoint ?? .zero == change[NSKeyValueChangeKey.newKey]
            as? CGPoint ?? .zero
        {
            return
        }
        guard let currentScrollView = object as? UIScrollView else { return }
        let offsety = currentScrollView.contentOffset.y

        /// 滚动渐变
        var alp = offsety / adImageHeight
        if alp > 1 {
            alp = 1
        }
        var topy = -offsety
        if topy > 0 {
            topy = 0
        }
        /// 顶部banner滚动开关状态
        topBannerAuto = offsety < SpacingMacro.spacing_xs
    }

    // MARK: - UIStatusBarStyle

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .darkContent
    }

    // MARK: - banner

    /// 设置顶班banner的滚动状态
    func setTopBannerAuto() {
        if let cell = topBannerCell {
            /// banner显示开启滚动
            cell.bannerView.automaticSwitch = topBannerAuto
        }
    }

    override func didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning()
        KingfisherManager.shared.cache.clearMemoryCache()
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIHomeVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.sectionArrayRelay.value.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        switch transformModel.cardID {
        case .blockbuster:
            if let blockbusterCell = blockbusterCell {
                if isRefreshBlockbuster {
                    isRefreshBlockbuster = false
                    blockbusterCell.baseModel = transformModel.info
                }
                /// 埋点
                blockbusterCell.fetchBuryPoint()
                return blockbusterCell
            }
        default:
            break
        }

        guard
            let cell = tableView.dequeueReusableCell(
                withIdentifier: "\(transformModel.cardID.rawValue)") as? SIHomeBaseCell
        else {
            fatalError()
        }
        switch transformModel.cardID {
        /// 重磅发售
        case .blockbuster:
            blockbusterCell = cell as? BlockbusterCell
        case .blockHeader:
            /// 如果是gif需要每次赋值
            let cell = cell as! SIHomeBlockHeaderCell
            cell.created()
        case .banner:
            /// 顶部banner
            topBannerCell = cell as? SIHomeTopBannerCell
        default:
            break
        }
        cell.baseModel = transformModel.info
        cell.baseDelegate = self
        cell.indexPath = indexPath
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sectionModel = viewModel.sectionArrayRelay.value[indexPath.row]
        guard let info = sectionModel.info else { return }
        if sectionModel.cardID == .sapceBanner {
            guard let bannerModel = info as? SIHomeBannerModel, let info = bannerModel.bannerList.first
            else { return }
            if let cardType = bannerModel.cardType {
                var typeString = ""
                switch cardType {
                case .EXQUISITE_BANNER:
                    typeString = QBuryPoint.MainPageSelectAreaAdCardClick
                case .HIGH_POPULARITY_BANNER:
                    typeString = QBuryPoint.MainPagePopularAreaAdCardClick
                case .EXCLUSIVE_BANNER:
                    typeString = QBuryPoint.MainPageExclusiveAreaAdCardClick
                case .SOON_UP_BANNER:
                    typeString = QBuryPoint.MainPageComingSoonAreaAdCardClick
                case .SELL_WELL_RECOMMEND_BANNER:
                    typeString = QBuryPoint.MainPageRecommendAreaAdCardClick
                default:
                    break
                }
                Tracker.track(event: typeString, properties: [
                    "JumpType": info.linkType.rawValue,
                    "JumpCode": info.skipValue,
                    "JumpName": info.skipName,
                ])
            }
            info.linkType.linkJump(
                name: info.skipName, skipValue: info.skipValue, subSkipType: info.subSkipType,
                pageName: "首页")
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        if let info = transformModel.info {
            if info.isEffective {
                return transformModel.cardID.cellHeight
            }
        }
        return CGFloat.leastNonzeroMagnitude
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }
}

// MARK: - BaseCellDelegate

extension SIHomeVC: BaseCellDelegate {
    private func nextArticleList(_ categoryId: String, _ categoryPath: String) {
        routeToURL(SiSYPHEURLPathMap.routeReadBookSelectionList.rawValue, ["categoryId": categoryId, "categoryPath": categoryPath])
    }
}

extension SIHomeVC: SIHomeTopBannerCellDelegate {
    func themeColorDidChange(_ color: UIColor) {}
}

extension SIHomeVC: SIHomeBestsellingCellDelegate {
    func cell(
        _ cell: SIHomeBestsellingCell, resetWith model: SIHomeRecommendModel, categoryCode: String
    ) {
        guard let indexPath = cell.indexPath else {
            return
        }
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        viewModel.fetchNextPageBooks(
            true, sectionModel: transformModel, categoryCode: categoryCode, indexPath: indexPath)
    }
}

extension SIHomeVC: SIHomeHeaderCellDelegate {
    func cell(_ cell: SIHomeHeaderCell, moreWith model: SIHomeHeaderModel) {
        guard let indexPath = cell.indexPath else {
            return
        }
        let sectionModel = viewModel.sectionArrayRelay.value[indexPath.row]
        guard let info = sectionModel.info else { return }
        if sectionModel.cardID == .blockHeader {
            routeToURL(URLPathMap.routeHeavyweightAggVC)
            return
        }
        if sectionModel.cardID == .header {
            // 头部
            guard let headerModel = info as? SIHomeHeaderModel, let cardType = headerModel.cardType else {
                return
            }
            if cardType.isSellWell {
                // 畅销点击更多
                Tracker.track(event: QBuryPoint.MainPageRecommandAreaMoreButtonClick)
                routeToURL(URLPathMap.routeSiSYPHEList)
            } else if cardType.isExquisite || cardType.isSoonUp || cardType.isExclusive || cardType.isHightPopularity {
                // 即将上架 精选新书点击更多
                let type =
                    cardType.isExquisite
                        ? QBuryPoint.MainPageSelectAreaMoreButtonClick
                        : QBuryPoint.MainPageComingSoonAreaMoreButtonClick
                Tracker.track(event: type, properties: nil)
                if let value = sectionModel.info, let cardType = value.cardType {
                    routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["cardType": cardType])
                }
            }
        }
    }
}

extension SIHomeVC: SIHomeBooksSingleCellDelegate {
    func cell(_ cell: SIHomeBooksSingleCell, reloadMoreWith model: SIHomeSpecialShortModel) {
        guard let indexPath = cell.indexPath else {
            return
        }
        if !model.hasNextPage {
            return
        }
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        viewModel.fetchNextPageBooks(
            sectionModel: transformModel, categoryCode: nil, indexPath: indexPath)
    }
}

extension SIHomeVC: SIHomeBookCellDelegate {
    func cell(_ cell: SIHomeBooksCell, reloadMoreWith model: SIHomeCategoryModel) {
        guard let indexPath = cell.indexPath else {
            return
        }
        if !model.hasNextPage {
            return
        }
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        viewModel.fetchNextPageBooks(
            sectionModel: transformModel, categoryCode: nil, indexPath: indexPath)
    }

    func cell(_ cell: SIHomeBooksCell, resetWith model: SIHomeCategoryModel, categoryCode: String) {
        guard let indexPath = cell.indexPath else {
            return
        }
        let transformModel = viewModel.sectionArrayRelay.value[indexPath.row]
        viewModel.fetchNextPageBooks(
            true, sectionModel: transformModel, categoryCode: categoryCode, indexPath: indexPath)
    }

    func cell(_ cell: SIHomeBooksCell, categoryMoreWith model: SIHomeCategoryModel) {
        guard let cardType = model.cardType else { return }
        routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["cardType": cardType])
    }
}

// MARK: - UIScrollViewDelegate

extension SIHomeVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y

        // 最大滚动区域
        let maxPanY = max(scrollView.contentSize.height, QHeightScreen - QHeightBottom - QHeightTabbar - NavBarHeight) - scrollView.height + footerScrollHeight
        if offsetY > maxPanY {
            scrollView.contentOffset = CGPoint(x: 0, y: maxPanY)
        }

        if !isFeedBack {
            if abs(offsetY - maxPanY) < 0.5 {
                isFeedBack = true
                feedBackAweak()
            }
        }
    }

    // MARK: - 滚动回顶部

    /// - Parameter animated: 是否需要动画
    public func scrollViewRestoration(animated: Bool = true) {
        resizeBuryPoint()
        tableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .bottom, animated: animated)
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        resizeBuryPoint()
    }

    /// 重置 金刚区 重磅头部瓦片曝光
    func resizeBuryPoint() {
        if let cell = tableView.dequeueReusableCell(
            withIdentifier: "\(SIHomeRowType.kingkong.rawValue)"), cell is SIHomeKingKongCell
        {
            (cell as! SIHomeKingKongCell).isBuryPoint = true
        }
        if let cell = tableView.dequeueReusableCell(
            withIdentifier: "\(SIHomeRowType.banner.rawValue)"), cell is SIHomeBlockHeaderCell
        {
            (cell as! SIHomeBlockHeaderCell).isBuryPoint = true
        }
        if let cell = tableView.dequeueReusableCell(
            withIdentifier: "\(SIHomeRowType.blockbuster.rawValue)"), cell is BlockbusterCell
        {
            (cell as! BlockbusterCell).isBuryPoint = true
        }
    }

    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        let maxPanY = max(scrollView.contentSize.height, QHeightScreen - QHeightBottom - QHeightTabbar - NavBarHeight) - scrollView.height + footerScrollHeight
        isFeedBack = false
        if abs(scrollView.contentOffset.y - maxPanY) < 1 {
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(0.02 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) { [weak self] () in
                guard let self = self else { return }
                self.scrollViewRestoration(animated: true)
            }
        }
        if decelerate {
            return
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            if scrollView.isDragging || scrollView.isDecelerating {
                return
            }
            self.showFindSimilarBooksGuideIfNeeded()
        }
    }

    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            if scrollView.isDragging || scrollView.isDecelerating {
                return
            }
            self.showFindSimilarBooksGuideIfNeeded()
        }
    }

    func showFindSimilarBooksGuideIfNeeded() {
        /// 找到SIHomeBooksSingleCell和SIHomeBooksCell
        if let cell = findTargetCell() as? SIHomeBooksCell {
            cell.showFindSimilarBooksGuideIfNeeded()
        } else if let cell = findTargetCell() as? SIHomeBooksSingleCell {
            cell.showFindSimilarBooksGuideIfNeeded()
        }
    }

    func findTargetCell<T: UITableViewCell>() -> T? {
        let visibleCells = tableView.visibleCells
        var targetCell: T?
        var minDistance: CGFloat = .greatestFiniteMagnitude
        for cell in visibleCells {
            if let cell = cell as? T {
                let cellCenter = tableView.convert(cell.frame.center, to: view)
                let distance = abs(cellCenter.y - UIScreen.main.bounds.size.height * 0.5)
                if distance < minDistance {
                    minDistance = distance
                    targetCell = cell
                }
            }
        }
        return targetCell
    }
}
