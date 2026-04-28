//
//  SICartoonGoodsVC.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 动漫馆 - 首页

import MJRefresh
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SICartoonGoodsVC: SBaseViewController {
    /// 导航栏显示隐藏限制滚动距离
    private let navScrolLimit: CGFloat = 40.sfit
    /// 导航栏显示隐藏alpha - .white
    private var navScrolAlpha: Bool = true {
        didSet {
            if oldValue == navScrolAlpha {
                return
            }
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }

    /// 滚动到顶部限制距离
    private let scollTopLimit: CGFloat = QHeightScreen

    /// 顶部banner滚动停止的距离
    private let topBannerLimit: CGFloat = QSearchView.searchHeight + SICGEnumListCCell.cellSize().height + SpacingMacro.spacing_s * 2.0

    /// 导航栏
    lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "动漫馆"
        navBar.titleColor = .color_text_icon_white_1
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
            routeToURL(URLPathMap.routeStadiumSearchVC, ["searchString": searchString, "from": "动漫馆"], context: searchArray)
        }
    }

    /// 返回按钮
    lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))

    /// 购物车按钮
    lazy var navCartButton = SIBarButton(image: UIImage.kitIcon(.shopping_cart))

    /// 搜索按钮
    lazy var navSearchButton = SIBarButton(image: UIImage.kitIcon(.search)).then { button in
        button.alpha = 0
    }

    /// 刷新偏移
    private var pullLoadingHeader: MJRefreshHeader?

    /// 滚动到顶部
    lazy var scrollTopButton = NoHighlightButton().then { button in
        button.setImage(UIImage.kitIcon(.to_up), for: .normal)
        button.cornerRadius = 20.sfit
        button.si.boderColor(.color_line_gray_2, boderWidth: 1)
        button.backgroundColor = .color_background_white
    }

    /// 列表布局
    lazy var layout = UICollectionViewFlowLayout().then { layout in
        layout.sectionInset = UIEdgeInsets(top: QHeightStatus + SpacingMacro.spacing_xs, left: 0, bottom: QHeightBottom, right: 0)
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
    }

    /// 列表
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.backgroundColor = .clear
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: SICGSearchCCell.self)
        collectionView.register(cellWithClass: SICGEnumListCCell.self)
        collectionView.register(cellWithClass: SICGTopBannerCCell.self)
        collectionView.register(cellWithClass: SICGIPBannerCCell.self)
        collectionView.register(cellWithClass: SICartoonActivityBanerCell.self)
        collectionView.register(cellWithClass: SICartoonGoodsCell.self)
        collectionView.register(cellWithClass: SICartoonGoodsBannerCell.self)
        collectionView.register(cellWithClass: UICollectionViewCell.self)
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_xs, left: 0, bottom: QHeightBottom + 32.sfit, right: 0)
        collectionView.alwaysBounceVertical = true
        return collectionView
    }()

    // 背景底部颜色
    lazy var themeBackgoundView = UIView()
    lazy var gradientLayer = CAGradientLayer().then { layer in
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 297.sfit)
        layer.startPoint = CGPoint(x: 0.5, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 1)
    }

    private var searchCell: SICGSearchCCell?
    private let viewModel = SICartoonViewModel()

    /// 搜索
    private let searchViewModel = NewSearchViewModel()

    /// 骨架屏相关
    private let skeletonImage = UIImage(named: "cartoon_skeletonImage")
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
            make.left.right.equalTo(0)
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(skeletonHeight)
        }
    }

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
    var topBannerCell: SICGTopBannerCCell?

    // MARK: - init funcs

    override func viewDidLoad() {
        super.viewDidLoad()
        customNavBarView.leftButtonHidden = true
        customNavBarView.backgroundColor = .xWhite(0)
        view.backgroundColor = .adapterColor("#F5F5F5")

        /// 下拉刷新
        pullLoadingHeader = collectionView.si.addPullToRefresh(type: .white, handler: { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadAll()
        })
        /// 上拉加载
        collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchGoodsFeeds(false).subscribe(onNext: {
                _ in
            }).disposed(by: rx.disposeBag)
        }

        collectionView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadAll()
        }

        /// 创建搜索cell

        viewLayout()
        bind()
        /// KVO
        collectionView.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)

        /// 曝光埋点
        Tracker.track(event: QBuryPoint.ACGNStorePageView)
    }

    private func viewLayout() {
        /// 渐变背景
        view.addSubview(themeBackgoundView)
        view.sendSubviewToBack(themeBackgoundView)
        themeBackgoundView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        gradientLayer.frame = themeBackgoundView.bounds
        themeBackgoundView.layer.addSublayer(gradientLayer)

        gradientLayer.locations = [0, 0.35, 1]

        navCartButton.setCount(CartCountRefreshManager.instance.cartCountVariable.value)
        /// 导航
        view.bringSubviewToFront(customNavBarView)
        customNavBarView.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(44)
        }

        view.addSubviews([collectionView])
        view.insertSubview(collectionView, aboveSubview: themeBackgoundView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(horizontal: 0, vertical: 0))
        }

        /// 滚动顶部按钮
        view.addSubview(scrollTopButton)
        view.bringSubviewToFront(scrollTopButton)
        scrollTopButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
            make.right.equalToSuperview().inset(24.sfit)
            make.bottom.equalToSuperview().offset(50.sfit)
        }

        // 骨架图相关
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        pullLoadingHeader?.ignoredScrollViewContentInsetTop = -NavBarHeight
        
        view.emptyTapBlock = {[weak self]  in
            guard let `self` = self else { return }
            self.viewModel.loadAll()
        }
    }

    private func bind() {
        /// 滚动到顶部
        scrollTopButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.collectionView.setContentOffset(.zero, animated: true)
        }).disposed(by: self.rx.disposeBag)

        /// 购物车
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.navCartButton.setCount(count)
        }).disposed(by: rx.disposeBag)

        // 获取底纹词
        searchViewModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self, let searchCell = searchCell else { return }
            let searchView = searchCell.searchView
            UIView.performWithoutAnimation {
                let model = self.searchViewModel.shadingWordRelay.value
                if model.count > 0, ShareData.instance.isFirstCartoon {
                    var newModels = model
                    let shading = ShadingWordModel()
                    shading.shadingKey = "搜动漫"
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
        }).disposed(by: rx.disposeBag)
        searchViewModel.getShadingWord(searchShadingChannel: "6")

        /// 加载状态
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.si.closeLoading()
            case .endFooterRefresh:
                self.collectionView.si.closeLoading()
            case .noMoreData:
                self.collectionView.si.closeLoading(true, false)
            default:
                break
            }
            /// 判断是否显示上拉加载更多的footer，解决元素过少，footer固定显示到中间的问题
            if self.viewModel.dataModel.cardList.count < 4 {
                self.collectionView.mj_footer?.isHidden = !self.viewModel.hasNextPage.value
            }
        }).disposed(by: rx.disposeBag)

        /// 数据加载完成
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                let startColor = self.viewModel.dataModel.properties.topBackgroundColor
                self.gradientLayer.colors = [UIColor.adapterColor(startColor.isEmpty ? "#0B9DD8" : startColor).cgColor, UIColor.white.cgColor, UIColor.adapterColor("#F5F5F5").cgColor]
                self.collectionView.si.reloadData()
            case .toast:
                break
            case .lost:
                self.collectionView.si.reloadData(.lost)
            case .failed:
                self.collectionView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            self.collectionView.si.reloadData()
            if self.view.subviews.contains(self.skeletonView) {
                if state == .netLost {
                    self.setupNavThemeColor(.black)
                    self.view.si.reloadEmptyView(.lost)
                    self.view.emptyView.backgroundColor = .white
                } else if state == .fail {
                    self.setupNavThemeColor(.black)
                    self.view.si.reloadEmptyView(.faild)
                    self.view.emptyView.backgroundColor = .white
                } else {
                    self.setupNavThemeColor(.color_text_icon_white_1)
                    self.view.si.removeEmptyView()
                    self.skeletonView.removeFromSuperview()
                }
                self.view.bringSubviewToFront(self.customNavBarView)
            }
        }).disposed(by: rx.disposeBag)
        viewModel.loadAll()
    }

    // MARK: - funcs

    func setupNavThemeColor(_ color: UIColor) {
        /// 返回按钮
        leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: color))
        /// 购物车按钮
        navCartButton.udpateButtonImage(UIImage.kitIcon(.shopping_cart).si.imageWithTintColor(color: color))
        /// 搜索按钮
        navSearchButton.udpateButtonImage(UIImage.kitIcon(.search).si.imageWithTintColor(color: color))
        customNav.titleColor = color
    }

    // MARK: - Observe Value

    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        guard let change = change else { return }
        if change[NSKeyValueChangeKey.oldKey] as? CGPoint ?? .zero == change[NSKeyValueChangeKey.newKey] as? CGPoint ?? .zero {
            return
        }
        guard let currentScrollView = object as? UIScrollView else { return }
        let offsety = currentScrollView.contentOffset.y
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
        themeBackgoundView.y = topy
        /// 滚动到顶部按钮显示与隐藏
        if offsety > scollTopLimit && !scrollTopButton.isSelected {
            scrollTopButton.isSelected = true
            view.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.scrollTopButton.snp.updateConstraints { make in
                    make.bottom.equalToSuperview().offset(-56.sfit - QHeightBottom)
                }
                self.view.layoutIfNeeded()
            }
        } else if offsety <= scollTopLimit && scrollTopButton.isSelected {
            scrollTopButton.isSelected = false
            view.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.scrollTopButton.snp.updateConstraints { make in
                    make.bottom.equalToSuperview().offset(50.sfit)
                }
                self.view.layoutIfNeeded()
            }
        }
        /// 搜索的显示隐藏
        navSearchButton.alpha = alp
        if let searchCell = self.searchCell {
            searchCell.searchView.alpha = 1 - alp
        }

        /// 导航栏的颜色
        customNavBarView.backgroundColor = .xWhite(alp > 0.9 ? 0.9 : alp)
        if alp <= 0 {
            setupNavThemeColor(.color_text_icon_white_1)
        } else {
            let navColor = UIColor.interpolateColor(fromColor: .color_text_icon_white_1, toColor: .black, progress: alp)
            setupNavThemeColor(navColor)
        }

        /// 顶部banner滚动开关状态
        topBannerAuto = offsety < topBannerLimit
    }

//    // MARK: - UIStatusBarStyle
//
//    override var preferredStatusBarStyle: UIStatusBarStyle {
//        return !navScrolAlpha ? .default : .lightContent
//    }

    // MARK: - banner

    /// 设置顶班banner的滚动状态
    func setTopBannerAuto() {
        if let cell = topBannerCell {
            /// banner显示开启滚动
            cell.bannerView.automaticSwitch = topBannerAuto
        }
    }

    // MARK: - deinit

    deinit {
        collectionView.removeObserver(self, forKeyPath: "contentOffset")
    }
}

// MARK: - <UICollectionViewDelegateFlowLayout, UICollectionViewDataSource>

extension SICartoonGoodsVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return viewModel.dataModel.cardList.count + 2
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        } else if section == viewModel.dataModel.cardList.count + 1 {
            return viewModel.feedsList.count
        }
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: SICGSearchCCell.self, for: indexPath)
            searchCell = cell
            return cell
        } else if indexPath.section == viewModel.dataModel.cardList.count + 1 {
            let model = viewModel.feedsList[indexPath.row]
            if model.type == .banner {
                let cell = collectionView.dequeueReusableCell(withClass: SICartoonGoodsBannerCell.self, for: indexPath)
                cell.model = model.adv
                return cell
            } else {
                let cell = collectionView.dequeueReusableCell(withClass: SICartoonGoodsCell.self, for: indexPath)
                cell.model = model.productInfo
                return cell
            }
        }
        let sectionModel = viewModel.dataModel.cardList[indexPath.section - 1]
        if let cardID = sectionModel.cardID {
            let cell = collectionView.dequeueReusableCell(withClass: cardID.cellClass, for: indexPath)
            cell.model = sectionModel.info
            cell.delegate = self
            if cardID == .banner {
                /// 顶部banner
                topBannerCell = cell as? SICGTopBannerCCell
            }
            return cell
        }
        let cell = collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if section == 0 {
            return UIEdgeInsets(top: QHeightNavigation + QHeightStatus, left: 0, bottom: 0, right: 0)
        } else if section == viewModel.dataModel.cardList.count + 1 {
            if viewModel.ipCount <= 4 {
                return UIEdgeInsets(top: SpacingMacro.spacing_xl, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s)

            } else {
                return UIEdgeInsets(top: SpacingMacro.spacing_s, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s)
            }
        }
        let sectionModel = viewModel.dataModel.cardList[section - 1]
        let isEffective = sectionModel.info?.isEffective ?? false
        return isEffective ? UIEdgeInsets(top: SpacingMacro.spacing_s, left: 0, bottom: 0, right: 0) : .zero
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            return SICGSearchCCell.cellSize()
        } else if indexPath.section == viewModel.dataModel.cardList.count + 1 {
            let model = viewModel.feedsList[indexPath.row]
            if model.type == .banner {
                return SICartoonGoodsBannerCell.cellSize()
            } else {
                return SICartoonGoodsCell.cellSize()
            }
        }
        let sectionModel = viewModel.dataModel.cardList[indexPath.section - 1]
        if let cardID = sectionModel.cardID {
            let isEffective = sectionModel.info?.isEffective ?? false
            if cardID == .ip {
                if viewModel.ipCount > 4 {
                    return SICGIPBannerCCell.cellHighSize()
                } else {
                    return SICGIPBannerCCell.cellSize()
                }
            }
            return isEffective ? cardID.cellSize : .zero
        }
        return .zero
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        if section == viewModel.dataModel.cardList.count + 1 {
            return SpacingMacro.spacing_xs
        }
        return CGFloat.leastNonzeroMagnitude
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        if section == viewModel.dataModel.cardList.count + 1 {
            return SpacingMacro.spacing_xs
        }
        return CGFloat.leastNonzeroMagnitude
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == viewModel.dataModel.cardList.count + 1 {
            let model = viewModel.feedsList[indexPath.row]
            if model.type == .banner {
                model.adv.linkType.linkJump(name: model.adv.skipName, skipValue: model.adv.skipValue, subSkipType: model.adv.subSkipType, pageName: "动漫")
            } else {
                let keyItem = model.productInfo
                let goodModel = GoodsLinkModel()
                goodModel.spuCode = keyItem.spuCode
                goodModel.spuType = keyItem.contentType
                QLink.linkGoodsVC(from: goodModel)
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView, willDisplay cell: UICollectionViewCell, forItemAt indexPath: IndexPath) {
        if cell is SICGTopBannerCCell {
            /// 顶部banner
            (cell as? SICGTopBannerCCell)?.bannerView.automaticSwitch = true
        }
    }

    func collectionView(_ collectionView: UICollectionView, didEndDisplaying cell: UICollectionViewCell, forItemAt indexPath: IndexPath) {
        if cell is SICGTopBannerCCell {
            /// 顶部banner
            (cell as? SICGTopBannerCCell)?.bannerView.automaticSwitch = false
        }
    }
}

extension SICartoonGoodsVC: BaseCellDelegate {
    func action(model: Any?) {
        if let model = model as? SICartoonAdvModel {
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "动漫馆")
        }
    }
}
