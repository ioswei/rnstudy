//
//  MallVC.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.feedBackAweak
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import enum SiSYPHEBase.SEmptyState

import SiSYPHEUrlRoutes
import UIKit

// 整页面边间距
let MallEdgeSpacing = 10.0
// 整页标题面边间距
let MallTitleEdgeSpacing = 16.0
// 整页Section标题字体字号
let MallSectionTitleFont = UIFont.sBold(22)
// 整页Section标题高度
let MallSectionTitleHeight = 22.0
// 整页Section副标题字体字号
let MallSectionSubTitleFont = UIFont.xRegular(12.fit)
// 整页Section标题字体颜色
let MallSectionTitleColor = UIColor.black
// 整页右箭头
let MallArrowImage = UIImage(named: "mall_look_more_arrow")
// 活动楼层底部间距
let MallActivityFloorBottomSpace = 5.0
// 列表高度
let MallTableViewHeight = QHeightScreen - QHeightBottom - QHeightTabbar - NavBarHeight

class MallVC: SBaseViewController {
    /// 底部回到顶部footer高度 144 376
    let footerScrollHeight: CGFloat = (144 / 376) * QWidthScreen
    var isFeedBack = false

    // 新的搜索vm
    let newSearchViewModel = NewSearchViewModel()

    let viewModel = MallViewModel()

    /// 分类segement
    private var segementCell: MallClassificationSegementCell?

    /// 营销楼层定时器 Timer
    private var timer: DispatchSourceTimer?

    /// 主题色 吸顶和渐变层主题色
    private var themeColor: String = "#000000"

    /// 顶部文字图标样式：0黑色，1白色
    private var topWordIconStyle = 1

    /// 是否点击了商城楼层分类进行滚动状态
    private var mallClassificationScroll: Bool = false
    
    /// 是否需要强制刷新
    private var needRefresh: Bool = false

    override func viewDidLoad() {
        super.viewDidLoad()

        setUpUI()
        bind()
        QNotification.addObserver(self, selector: #selector(logoutRefresh), name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil)
        QNotification.addObserver(self, selector: #selector(logoutRefresh), name: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name, object: nil)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if SiSYPHEAuth.isSignIn {
            UnreadManager.instance.refreshSystemUnreadCount()
        } else {
            navView.setCount(0)
        }
        startLottieAnimation()

        if needRefresh {
            needRefresh = false
            self.refreshUserData()
        }
        
        Tracker.track(event: QBuryPoint.OnlineStorePageView, properties: nil)
    }

    private func setUpUI() {
        view.backgroundColor = .white
        isHiddenCustomNavBarView = true
        view.addSubview(gradedLayerView)
        gradedLayerView.snp.makeConstraints { make in
            make.top.left.right.equalTo(0)
            make.height.equalTo(MallGradedLayerView.height)
        }

        view.addSubview(navView)
        navView.snp.makeConstraints { make in
            make.top.left.right.equalTo(0)
            make.height.equalTo(MallNavBarView.height)
        }

        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.bottom.equalTo(-(QHeightBottom + QHeightTabbar))
            make.top.equalTo(navView.snp.bottom)
        }

        customTableView.si.addPullToRefresh(executeIncremental: 60 + QHeightStatus, type: .white) { [weak self] in
            self?.viewModel.loadAllData()
            self?.startLottieAnimation()
            self?.updateThemeCenterAvtor()
        }

        view.addSubview(segementView)
        segementView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(navView.snp.bottom)
        }
        segementView.selectedClassificationClosure = { [weak self] model in
            guard let self = self else { return }
            let array = self.viewModel.categoryFloorModelArray.filter { $0.type != .ADVERT }
            guard let index = array.firstIndex(of: model) else { return }
            if let segementCell = segementCell {
                segementCell.segementView.selectIndex(index: index)
            }
            guard let scrollIndex = self.viewModel.categoryFloorModelArray.firstIndex(of: model) else { return }
            self.mallClassificationScroll(scrollIndex: scrollIndex)
        }

        segementView.selectedOpenClosure = { [weak self] _ in
            guard let self = self else { return }
            if let cell = self.segementCell, cell.segementView.isOpen != segementView.isOpen {
                cell.segementView.isOpen = segementView.isOpen
                self.customTableView.reloadData()
            }
        }

        view.layoutSubviews()

        // 骨架图相关
        view.addSubview(mallSkeleton)
        let imageSize = mallSkeletonImage?.size ?? CGSize.zero
        let skeletonHeight = QWidthScreen * (imageSize.height / imageSize.width)
        mallSkeleton.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: skeletonHeight)

        customTableView.addSubview(footerToTopView)

        customTableView.rx.observe(CGSize.self, "contentSize").filter { $0 != nil }.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moveFooterScrollToTop()
        }).disposed(by: rx.disposeBag)
        
        customTableView.emptyTapBlock = { [weak self]  in
            guard let self = self else { return }
            self.viewModel.loadAllData()
        }
    }

    private func bind() {
        UnreadManager.instance.unreadCount.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.navView.setCount(count)
        }).disposed(by: rx.disposeBag)

        // 获取底纹词
        newSearchViewModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.reloadSeacrView()
        }).disposed(by: rx.disposeBag)
        newSearchViewModel.getShadingWord(searchShadingChannel: "1")

        // 广告
        viewModel.bannersRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.bannerView.dataArray = self.viewModel.bannersRelay.value
            if self.viewModel.bannersRelay.value.count > 0 {
                self.themeColor = self.viewModel.bannersRelay.value[0].colorImg
                self.topWordIconStyle = self.viewModel.bannersRelay.value[0].topWordIconStyle
                self.gradedLayerView.setGradientLayer(color: UIColor.adapterColor(self.themeColor))
                self.navView.backgroundColor = UIColor.adapterColor(self.themeColor)
                self.updateNavViewAndGradedLayerView()
            }
        }).disposed(by: rx.disposeBag)

        // 金刚区
        viewModel.diamondsRelay.skip(1).subscribe(onNext: { [weak self] _ in
            self?.customTableView.si.reloadData()
        }).disposed(by: rx.disposeBag)

        // 营销楼层
        viewModel.promotionFloorRelay.skip(1).subscribe(onNext: { [weak self] _ in
            self?.customTableView.si.reloadData()
            self?.resume()
        }).disposed(by: rx.disposeBag)

        // 新人用户
        viewModel.newUserRelay.skip(1).subscribe(onNext: { [weak self] _ in
            self?.customTableView.si.reloadData()
        }).disposed(by: rx.disposeBag)

        // 分类楼层
        viewModel.categoryFloorModelRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.segementView.dataArray = self.viewModel.categoryFloorModelArray
        }).disposed(by: rx.disposeBag)

        viewModel.categoryFloorReloadRelay.skip(1).subscribe(onNext: { [weak self] data in
            guard let self = self else { return }
            guard let cell = self.customTableView.cellForRow(at: IndexPath(row: data.0, section: MallSectionType.mallClassification.rawValue)) else { return }
            let floorModel = self.viewModel.categoryFloorModelArray[data.0]
            if floorModel.type == .STYLE_ONE {
                // 两级标题
                if let classCell = cell as? MallFloorClassificationOneCell {
                    if data.1 == .reloadAll {
                        classCell.dataModel = floorModel
                    }
                }
            } else if floorModel.type == .STYLE_TWO {
                if let classCell = cell as? MallFloorClassificationTwoCell {
                    if data.1 == .reloadAll {
                        classCell.dataModel = floorModel
                    } else if data.1 == .reloadTab {
                        classCell.reloadTabData(array: floorModel.showTabs)
                    } else if data.1 == .add {
                        classCell.addProductsReloadTabData()
                    }
                }
            } else if floorModel.type == .STYLE_THREE {
                if let classCell = cell as? MallFloorClassificationThreeCell {
                    if data.1 == .reloadAll {
                        classCell.dataModel = floorModel
                    }
                }
            } else if floorModel.type == .STYLE_FOUR {
                if let classCell = cell as? MallFloorClassificationFourCell {
                    if data.1 == .reloadAll {
                        classCell.dataModel = floorModel
                    }
                }
            }
        }).disposed(by: rx.disposeBag)

        // 更改主色
        bannerView.bannerCurrentColorBlock = { [weak self] thcolor in
            guard let `self` = self else { return }
            self.gradedLayerView.setGradientLayer(color: thcolor)
            self.navView.backgroundColor = thcolor
        }

        // 加载完成
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            var emptyState: SEmptyState = .empty
            switch action {
            case .failed:
                emptyState = .faild
            case .lost:
                emptyState = .lost
            default:
                break
            }
            DispatchQueue.main.async {
                self.customTableView.si.reloadData(emptyState)
                // 解决锚点不准确问题，手动先滚动
                self.customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallClassificationHeader.rawValue), at: .top, animated: false)
                self.customTableView.contentOffset = CGPointZero
                self.mallSkeleton.removeFromSuperview()
                self.customTableView.mj_header?.endRefreshing()
            }
        }).disposed(by: rx.disposeBag)

        viewModel.loadAllData()
    }

    // MARK: - Notice

    // 退出登陆成功通知
    @objc func logoutRefresh() {
        if self.isVisible {
            self.refreshUserData()
        } else {
            self.needRefresh = true
        }
       
    }

    private func refreshUserData() {
        // 主题找书动画-登陆成功替换中间头像
        updateThemeCenterAvtor()
        // 用户数据更改需要重新获取新人专区是否显示，调取金刚区接口
        viewModel.useDataChanges().subscribe(onNext: {
            _ in
        }).disposed(by: rx.disposeBag)
    }
    
    // MARK: - Action

    @objc func showSearchRootVC() {
        let searchVc = SearchRootVC()
        searchVc.shadingWord = viewModel.searchString
        searchVc.shadingWordArr = navView.searchView.dataArray
        searchVc.fromView = "商城页"
        let searchRootVC = searchVc.si.addNavigation()

        searchRootVC.modalPresentationStyle = .custom
        searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        searchRootVC.modalPresentationCapturesStatusBarAppearance = true
        present(searchRootVC, animated: true) {
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
    }

    // MARK: - Method

    func scrollViewRestoration(animated: Bool = true) {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .bottom, animated: animated)
    }

    // 移动底部回到首页位置 contentSize会根据数据内容变更
    func moveFooterScrollToTop() {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(0.25 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) { [weak self] () in
            guard let self = self else { return }
            let y = max(MallTableViewHeight, self.customTableView.contentSize.height)
            self.footerToTopView.frame = CGRect(x: 0, y: y, width: QWidthScreen, height: self.footerScrollHeight)
        }
    }

    /// 刷新更新导航栏顶部颜色值和渐变层颜色
    private func updateNavViewAndGradedLayerView() {
        let threshold = MallBannerHeaderView.frame.size.height - 4
        if customTableView.contentOffset.y > threshold {
            bannerView.bannerView.automaticSwitch = false
        } else {
            bannerView.bannerView.automaticSwitch = true
        }
        // 渐变层
        let offsetY = customTableView.contentOffset.y
        segementView.backgroundColor = .adapterColor(themeColor)
        navView.topWordIconStyle = topWordIconStyle
        var y = offsetY
        if y < 0 {
            y = 0
        }
        gradedLayerView.transform.ty = -y
        setNeedsStatusBarAppearanceUpdate()
    }

    // 刷新主题选书中间头像
    private func updateThemeCenterAvtor() {
        if let themeCell = customTableView.cellForRow(at: IndexPath(row: 0, section: MallSectionType.mallTheme.rawValue)) as? MallThemeCell {
            themeCell.updateCenterHeadImgView()
        }
    }

    // 开启动画
    private func startLottieAnimation() {
        // 启动 主题找书动画
        if let themeCell = customTableView.cellForRow(at: IndexPath(row: 0, section: MallSectionType.mallTheme.rawValue)) as? MallThemeCell {
            themeCell.centerView.play()
            themeCell.updateCenterHeadImgView()
        }
    }

    /// 广告
    /// - Parameters:
    ///   - linkType: 跳转类型
    ///   - name: 跳转页面名称
    ///   - skipValue: 跳转页面名称
    ///   - subSkipType: 跳转页面类型
    private func linkJump(linkType: QNewLinkType, name: String, skipValue: String, subSkipType: Int) {
        linkType.linkJump(name: name, skipValue: skipValue, subSkipType: subSkipType, pageName: "商城页")
    }

    /// 商品详情
    /// - Parameters:
    ///   - spuType: spuType
    ///   - spuCode: spuCode
    private func jumpGoodsVC(spuType: Int, spuCode: String) {
        let vcModel = GoodsLinkModel(spuType: spuType, spuCode: spuCode, sourcePage: "商城页")
        QLink.linkGoodsVC(from: vcModel)
    }

    /// 刷新搜索词条框
    private func reloadSeacrView() {
        UIView.performWithoutAnimation {
            let model = self.newSearchViewModel.shadingWordRelay.value
            if model.count > 0 && ShareData.instance.isFirstPayBook {
                var newModels = model
                let shading = ShadingWordModel()
                shading.shadingKey = "搜书名/搜作者/搜分类"
                newModels.insert(shading, at: 0)
                self.navView.searchView.dataArray = newModels
            } else {
                self.navView.searchView.dataArray = model
            }
            self.navView.searchView.marqueeView.reloadData()
            if model.count > 0 && ShareData.instance.isFirstPayBook {
                self.navView.searchView.deletedAction = { [weak self] in
                    guard let `self` = self else { return }
                    DispatchQueue.main.async {
                        self.navView.searchView.dataArray.removeFirst()
                        self.navView.searchView.marqueeView.reloadData()
                        if self.navView.searchView.dataArray.count > 0 {
                            self.navView.searchView.marqueeView.selectItem(at: 0, animated: false)
                        }
                    }
                }
                // 更正状态
                ShareData.instance.isFirstPayBook = false
            }
        }
    }

    /// 金刚区跳转
    /// - Parameter diamond: model
    private func diamondJump(_ diamond: MallDiamond) {
        guard let index = viewModel.configRelay.value.config.firstIndex(of: diamond) else { return }
        // 优惠区 热门区 分类区本地排序判断，后端不会处理……………………！！！！
        switch index {
        case 0:
            //            1、当首页没有营销活动楼层和新人专区楼层时，“优惠区”这个金刚区不显示
            //            2、当首页没有营销活动楼层时，优惠区锚点至新人专区
            //            3、当首页有营销活动楼层时，优惠区锚点营销活动楼层区
            if viewModel.configRelay.value.newUserData && viewModel.configRelay.value.marketingFloor {
                customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallMarketingFloor.rawValue), at: .top, animated: true)
                return
            }
            if viewModel.configRelay.value.newUserData && !viewModel.configRelay.value.marketingFloor {
                let rect = customTableView.rectForRow(at: IndexPath(row: 0, section: MallSectionType.mallNewPeople.rawValue))
                customTableView.setContentOffset(CGPoint(x: 0, y: min(customTableView.contentSize.height, rect.minY - 5)), animated: true)
                //                customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallNewPeople.rawValue), at: .top, animated: true)
                return
            }
            if !viewModel.configRelay.value.newUserData && viewModel.configRelay.value.marketingFloor {
                customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallMarketingFloor.rawValue), at: .top, animated: true)
                return
            }
            customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallBestsellerList.rawValue), at: .top, animated: true)
            return
        case 1:
            if viewModel.configRelay.value.newUserData || viewModel.configRelay.value.marketingFloor {
                customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallBestsellerList.rawValue), at: .top, animated: true)
                return
            }
            customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallClassificationHeader.rawValue), at: .top, animated: true)
            return
        case 2:
            if viewModel.configRelay.value.newUserData || viewModel.configRelay.value.marketingFloor {
                customTableView.safeScrollToRow(at: IndexPath(row: 0, section: MallSectionType.mallClassificationHeader.rawValue), at: .top, animated: true)
                return
            }
        default:
            break
        }
        if diamond.linkType == .CATEGORY {
            let category = Category.loadCategory(code: diamond.skipPageCode)
            if category.categoryName.isEmpty {
                category.categoryCode = diamond.skipPageCode
                category.categoryName = diamond.skipPageName
            }
            routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: category)
        } else {
            diamond.jumpType.linkJump(name: "", skipValue: "", subSkipType: 0, pageName: "商城页")
        }
    }

    /// 跳转到新人活动
    private func jumpNewUserActivity() {
        let toolsVC = ActivitiesToolsVC()
        toolsVC.pageType = .activity
        toolsVC.activityToolsId = QWebUrl.newUserActivity
        QLink.link(toolsVC)
    }

    /// 跳转楼层分类详情
    private func jumpFloorClassification(model: MallCategoryFloorModel) {
        let vc = MallCategroyListVC()
        vc.mallCateModel = (model, nil)
        QLink.link(vc)
    }

    /// 跳转到指定分类详情页面
    private func jumpClassificationSecondLevel(floorModel: MallCategoryFloorModel, model: CategoryFloorContentListModel) {
        let vc = MallCategroyListVC()
        vc.mallCateModel = (floorModel, model)
        QLink.link(vc)
    }

    /// 滚动到指定的分类
    private func mallClassificationScroll(scrollIndex: Int) {
        // 防止segementView更新布局延迟未完成
        view.layoutIfNeeded()
        mallClassificationScroll = true
        let rect = customTableView.rectForRow(at: IndexPath(row: scrollIndex, section: MallSectionType.mallClassification.rawValue))
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            self.customTableView.setValue(0.2, forKey: "contentOffsetAnimationDuration")
            self.customTableView.setContentOffset(CGPoint(x: 0, y: min(self.customTableView.contentSize.height, rect.minY - self.segementView.frame.size.height)), animated: true)
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                self.mallClassificationScroll = false
            }
        }
    }

    /// 活动楼层埋点上报
    private func sensorsAnalyticsTrackMallActivityFloor(foolrModel: MallActivityFloorModel, model: StyleListModel) {
        let index = foolrModel.styleList.firstIndex(of: model) ?? 0
        if foolrModel.floorTemplate == .ONE {
            Tracker.track(
                event: QBuryPoint.OnlineStorePageCampaignAreaFloorBannerCardClick,
                properties: [
                    "FloorName": foolrModel.templateOneStyleExt.floorTitle,
                    "Template": foolrModel.floorTemplate.rawValue,
                    "Style": "\(foolrModel.templateOneStyleExt.floorBackgroundStyle + 1)",
                    "JumpType": model.linkType.rawValue,
                    "JumpCode": model.skipValue,
                    "JumpName": model.skipName,
                    "DisplaySortNo": index + 1
                ]
            )
            return
        }
        var arr: [String: Any] = ["FloorName": foolrModel.templateOneStyleExt.floorTitle,
                                  "Template": foolrModel.floorTemplate.rawValue,
                                  "Style": "\(foolrModel.templateOneStyleExt.floorBackgroundStyle + 1)",
                                  "JumpType": model.linkType.rawValue,
                                  "DisplaySortNo": index + 1]
        arr["JumpCode"] = model.skipValue
        arr["JumpName"] = model.skipName
        Tracker.track(event: QBuryPoint.OnlineStorePageCampaignAreaFloorCardClick, properties: arr)
    }

    // MARK: - Timer

    /// 启用定时器
    private func resume() {
        stop()
        if viewModel.promotionFloorRelay.value.count == 0 {
            return
        }
        createTimer()
    }

    /// 停止定时器
    private func stop() {
        if timer != nil {
            timer?.cancel()
            timer = nil
        }
    }

    /// 创建定时器
    private func createTimer() {
        // 设置定时器
        timer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
        timer?.schedule(wallDeadline: .now(), repeating: DispatchTimeInterval.seconds(1))
        timer?.setEventHandler { [weak self] in
            guard let self = self else { return }
            self.calculateCurrentDate()
        }
        timer?.resume()
    }

    /// 定时器计时事件
    private func calculateCurrentDate() {
        if viewModel.promotionFloorRelay.value.count > 0 {
            var hasInvalid = false
            var indexs: [Int] = []
            for index in 0 ..< viewModel.promotionFloorRelay.value.count {
                let model = viewModel.promotionFloorRelay.value[index]
                model.phaseDifferenceTimeStamp = model.phaseDifferenceTimeStamp - 1
                if model.phaseDifferenceTimeStamp == 0 {
                    hasInvalid = true
                    indexs.append(index)
                }
                QNotification.post(name: QNotificationKey.MallHomePromotionFloorRefrsh.name, object: nil)
            }

            // 倒计时结束，活动已经失效，本地刷新
            if hasInvalid == true {
                if Thread.isMainThread {
                    customTableView.reloadData()
                } else {
                    DispatchQueue.main.async { [weak self] in
                        guard let self = self else { return }
                        self.customTableView.reloadData()
                    }
                }
            }
        }
    }

    // MARK: - deinit

    deinit {
        QNotification.removeObserver(self)
        stop()
    }

    // MARK: - StatusBarStyle
//
//    override var preferredStatusBarStyle: UIStatusBarStyle {
//        return topWordIconStyle == 0 ? .default : .lightContent
//    }

    // MARK: - Lazy

    /// 骨架屏相关
    private let mallSkeletonImage = UIImage(named: "mallSkeletonImage")
    lazy var mallSkeleton = UIImageView().then { imageView in
        imageView.image = mallSkeletonImage
    }

    // 渐变层
    private lazy var gradedLayerView: MallGradedLayerView = {
        let view = MallGradedLayerView()
        return view
    }()

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.contentInset = UIEdgeInsets.zero
        view.register(cellWithClass: MallDiamondsCell.self)
        view.register(cellWithClass: MallActivityFloorOneCell.self)
        view.register(cellWithClass: MallActivityFloorTwoCell.self)
        view.register(cellWithClass: MallActivityFloorThreeCell.self)
        view.register(cellWithClass: MallMarketingFloorCell.self)
        view.register(cellWithClass: MallNewPeopleCell.self)
        view.register(cellWithClass: MallBestsellerListCell.self)
        view.register(cellWithClass: MallEverybodyLookCell.self)
        view.register(cellWithClass: MallPlanCell.self)
        view.register(cellWithClass: MallClassificationHeaderCell.self)
        view.register(cellWithClass: MallClassificationSegementCell.self)
        view.register(cellWithClass: MallFloorClassificationTwoCell.self)
        view.register(cellWithClass: MallFloorClassificationOneCell.self)
        view.register(cellWithClass: MallFloorClassificationThreeCell.self)
        view.register(cellWithClass: MallFloorClassificationFourCell.self)
        view.register(cellWithClass: MallFloorClassificationBannerCell.self)
        view.register(cellWithClass: MallThemeCell.self)
        view.estimatedRowHeight = 0
        view.estimatedSectionHeaderHeight = 0
        view.estimatedSectionFooterHeight = 0
        view.rowHeight = UITableView.automaticDimension
        view.contentInsetAdjustmentBehavior = .never
        view.tableHeaderView = self.bannerView
        return view
    }()

    fileprivate lazy var bannerView: MallBannerHeaderView = {
        let view = MallBannerHeaderView(frame: MallBannerHeaderView.frame)
        view.bannerView.didSelect = { [weak self] params in
            if let index = params as? Int {
                guard let `self` = self else { return }
                let image = self.viewModel.bannersRelay.value[index]
                // GIO事件埋点 - 商城页焦点区点击
                let arr = ["JumpCode": image.skipValue,
                           "JumpName": image.skipName,
                           "JumpType": image.linkType.rawValue,
                           "DisplaySortNo": index + 1] as [String: Any]
                Tracker.track(event: QBuryPoint.OnlineStorePageBannerCardClick, properties: arr)
                image.linkType.linkJump(name: image.skipName, skipValue: image.skipValue, subSkipType: image.subSkipType, pageName: "商城页")
            }
        }
        view.bannerView.didScrollBlock = { [weak self] index in
            guard let self = self else { return }
            self.themeColor = self.viewModel.bannersRelay.value[index].colorImg
            self.topWordIconStyle = self.viewModel.bannersRelay.value[index].topWordIconStyle
            self.updateNavViewAndGradedLayerView()
        }
        return view
    }()

    private lazy var navView = MallNavBarView(frame: .zero).then { view in
        view.searchView.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.viewModel.searchString = string
        }

        view.searchView.searchAction = { [weak self] in
            guard let `self` = self else { return }
            Tracker.track(event: QBuryPoint.OnlineStorePageSearchBoxClick, properties: nil)
            self.showSearchRootVC()
        }

        view.messageAction = { [weak self] _ in
            guard let `self` = self else { return }
            /// 消息
            if SiSYPHEAuth.isSignIn {
                routeToURL(SiSYPHEURLPathMap.routeMessageCenterVC.rawValue)
            } else {
                QLink.linkLogin(from: self)
            }
        }

        view.searchView.scannerAction = {
            Tracker.track(event: QBuryPoint.OnlineStorePageSearchBoxScanButtonClick, properties: nil)
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        }
    }

    private lazy var segementView = MallClassificationSegementView(frame: .zero).then { view in
        view.isCeiling = true
        view.isHidden = true
        view.backgroundColor = .adapterColor(self.themeColor)
    }

    private lazy var footerToTopView = UIImageView().then { view in
        view.image = UIImage(named: "mall_footer_img")
        view.backgroundColor = .adapterColor("#FFFBEC")
    }
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension MallVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if viewModel.reloadAllSuccRelay.value {
            return MallSectionType.mallTheme.rawValue + 1
        } else {
            return 0
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let type = MallSectionType(rawValue: section) else { return 0 }
        switch type {
        case .mallActivityFloor:
            // 活动楼层
            return viewModel.activityFloorsRelay.value.count
        case .mallMarketingFloor:
            // 营销楼层
            return viewModel.configRelay.value.marketingFloor ? viewModel.promotionFloorRelay.value.count : 0
        case .mallClassification:
            // 分类运营楼层
            return viewModel.categoryFloorModelArray.count
        default:
            return 1
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let type = MallSectionType(rawValue: indexPath.section) else {
            let cell = tableView.dequeueReusableCell(withClass: MallDiamondsCell.self)
            return cell
        }
        switch type {
        case .mallDiamond: // 金刚区0
            let cell = tableView.dequeueReusableCell(withClass: MallDiamondsCell.self)
            cell.diamonds = viewModel.diamondsRelay.value
            cell.selectItmeBlock = { [weak self] diamond in
                guard let `self` = self else { return }
                self.diamondJump(diamond)
                let index = self.viewModel.diamondsRelay.value.firstIndex(of: diamond) ?? 0
                let arr = ["DisplaySortNo": index + 1,
                           "JumpCode": diamond.linkType.rawValue,
                           "JumpType": diamond.skipPageCode,
                           "JumpName": diamond.skipPageName]
                Tracker.track(event: QBuryPoint.OnlineStorePageShardAreaCardClick, properties: arr)
            }
            return cell
        case .mallActivityFloor: // 活动楼层1
            let floorModel = viewModel.activityFloorsRelay.value[indexPath.row]
            switch floorModel.floorTemplate {
            case .ONE:
                let cell = tableView.dequeueReusableCell(withClass: MallActivityFloorOneCell.self)
                cell.dataModel = floorModel
                cell.selectItmeBlock = { model in
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                    self.sensorsAnalyticsTrackMallActivityFloor(foolrModel: floorModel, model: model)
                }
                return cell
            case .TOW:
                let cell = tableView.dequeueReusableCell(withClass: MallActivityFloorTwoCell.self)
                cell.dataModel = floorModel
                cell.selectItmeBlock = { model in
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                    self.sensorsAnalyticsTrackMallActivityFloor(foolrModel: floorModel, model: model)
                }
                return cell
            case .THREE:
                let cell = tableView.dequeueReusableCell(withClass: MallActivityFloorThreeCell.self)
                cell.dataModel = floorModel
                cell.selectItmeBlock = { model in
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                    self.sensorsAnalyticsTrackMallActivityFloor(foolrModel: floorModel, model: model)
                }
                return cell
            }
        case .mallMarketingFloor: // 营销楼层2
            let cell = tableView.dequeueReusableCell(withClass: MallMarketingFloorCell.self)
            let floorModel = viewModel.promotionFloorRelay.value[indexPath.row]
            cell.dataModel = floorModel
            cell.selectedItemClosure = { [weak self] model in
                guard let `self` = self else { return }
                let index = floorModel.goodsInfoList.firstIndex(of: model) ?? 0
                Tracker.track(
                    event: QBuryPoint.OnlineStorePagePromoteAreaFloorGoodsCardClick,
                    properties: [
                        "FloorName": floorModel.floorTitle,
                        "GoodsSpuCode": model.spuCode,
                        "GoodsSpuName": model.appShowName,
                        "DisplaySortNo": index + 1
                    ]
                )
                self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
            }
            return cell
        case .mallNewPeople: // 新人专区3
            let cell = tableView.dequeueReusableCell(withClass: MallNewPeopleCell.self)
            cell.dataModel = viewModel.newUserRelay.value
            return cell
        case .mallBestsellerList: // 榜单4
            let cell = tableView.dequeueReusableCell(withClass: MallBestsellerListCell.self)
            cell.mallLists = viewModel.rankListRelay.value
            cell.selectedItemClosure = { [weak self] index in
                guard let `self` = self else { return }
                let model = self.viewModel.rankListRelay.value[index]
                Tracker.track(
                    event: QBuryPoint.OnlineStorePageRankAreaCardClick,
                    properties: [
                        "RankCode": model.rankCode,
                        "RankName": model.rankName,
                        "DisplaySortNo": index + 1
                    ]
                )
                if model.isBr == true { /// 文创，跳转文创榜单
                    routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue)
                } else {
                    switch model.rankType {
                    case .category:
                        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["fatherCode": model.rankCode, "type": model.rankType])
                    case .subject, .nowRank, .weekRank:
                        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": model.rankCode, "type": model.rankType])
                    default:
                        routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": "", "type": model.rankType])
                    }
                }
            }
            cell.clipsToBounds = false
            return cell
        case .mallEverybodyLook: // 大家都在看5
            let cell = tableView.dequeueReusableCell(withClass: MallEverybodyLookCell.self)
            cell.dataArray = viewModel.hotSearchRelay.value
            cell.selectedItemClosure = { model, title, index in
                Tracker.track(
                    event: QBuryPoint.OnlineStorePageHotSearchAreaCardClick,
                    properties: [
                        "CurrentTab": title,
                        "ButtonName": model.hotSearchWordsName,
                        "JumpType": model.linkType.rawValue,
                        "JumpCode": model.skipValue,
                        "JumpName": model.skipName,
                        "DisplaySortNo": index + 1
                    ]
                )
                model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
            }
            return cell
        case .mallPlan: // 热门策划6
            let cell = tableView.dequeueReusableCell(withClass: MallPlanCell.self)
            cell.modelArray = viewModel.hotPlanRelay.value
            cell.selectedItemClosure = { model in
                let index = self.viewModel.hotPlanRelay.value.firstIndex(of: model) ?? 0
                Tracker.track(
                    event: QBuryPoint.OnlineStorePagePlanningAreaCardClick,
                    properties: [
                        "JumpType": model.linkType.rawValue,
                        "JumpCode": model.skipValue,
                        "JumpName": model.skipName,
                        "DisplaySortNo": index + 1
                    ]
                )
                model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
            }
            return cell
        case .mallClassificationHeader: // 分类运营楼层头部7
            let cell = tableView.dequeueReusableCell(withClass: MallClassificationHeaderCell.self)
            cell.titleLabel.isHidden = viewModel.categoryFloorModelArray.count == 0 ? true : false
            return cell
        case .mallClassificationSegement: // 分类运营楼层Segement8
            var cell = tableView.dequeueReusableCell(withClass: MallClassificationSegementCell.self)
            if let segementCell = segementCell {
                cell = segementCell
            } else {
                segementCell = cell
            }
            cell.segementView.dataArray = viewModel.categoryFloorModelArray
            cell.segementView.isOpen = segementView.isOpen
            cell.selectedOpenClosure = { [weak self] isOpen in
                guard let self = self else { return }
                self.segementView.isOpen = isOpen
                self.customTableView.reloadData()
            }
            cell.segementView.selectedClassificationClosure = { [weak self] model in
                guard let self = self else { return }
                let array = self.viewModel.categoryFloorModelArray.filter { $0.type != .ADVERT }
                guard let index = array.firstIndex(of: model) else { return }
                self.segementView.selectIndex(index: index)
                guard let scrollIndex = self.viewModel.categoryFloorModelArray.firstIndex(of: model) else { return }
                self.mallClassificationScroll(scrollIndex: scrollIndex)
            }
            return cell
        case .mallClassification:
            let floorModel = viewModel.categoryFloorModelArray[indexPath.row]
            switch floorModel.type {
            case .STYLE_ONE:
                // 两级标题 书本
                let cell = tableView.dequeueReusableCell(withClass: MallFloorClassificationOneCell.self)
                cell.dataModel = floorModel
                /// 跳转楼层详情页
                cell.jumpMoreClosure = { [weak self] in
                    guard let self = self else { return }
                    self.jumpFloorClassification(model: floorModel)
                }
                cell.categoryListView.selectClassClosure = { [weak self] floorModel, model in
                    guard let self = self else { return }
                    /// 跳转分类详情页
                    self.jumpClassificationSecondLevel(floorModel: floorModel, model: model)
                }
                cell.categoryListView.selectAdverClosure = { model in
                    // 广告
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                }
                cell.categoryListView.selectGoodsClosure = { [weak self] model, index in
                    guard let self = self else { return }
                    Tracker.track(
                        event: QBuryPoint.OnlineStorePageCategoryAreaFloorGoodsCardClick,
                        properties: [
                            "FloorName": floorModel.categoryFloorStyleConfig.name,
                            "Style": "\(floorModel.type.typeValue)",
                            "JumpType": "APP_INNER_GOOD_DETAIL",
                            "JumpCode": model.spuCode,
                            "JumpName": model.spuName,
                            "DisplaySortNo": index + 1
                        ]
                    )
                    self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
                }
                return cell
            case .STYLE_FOUR:
                // 文创
                let cell = tableView.dequeueReusableCell(withClass: MallFloorClassificationFourCell.self)
                cell.dataModel = floorModel
                /// 跳转楼层详情页
                cell.jumpMoreClosure = { [weak self] in
                    guard let self = self else { return }
                    self.jumpFloorClassification(model: floorModel)
                }
                cell.categoryListView.selectClassClosure = { [weak self] floorModel, model in
                    guard let self = self else { return }
                    /// 跳转分类详情页
                    self.jumpClassificationSecondLevel(floorModel: floorModel, model: model)
                }
                cell.categoryListView.selectAdverClosure = { model in
                    // 广告
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                }
                cell.categoryListView.selectGoodsClosure = { [weak self] model, index in
                    guard let self = self else { return }
                    Tracker.track(
                        event: QBuryPoint.OnlineStorePageCategoryAreaFloorGoodsCardClick,
                        properties: [
                            "FloorName": floorModel.categoryFloorStyleConfig.name,
                            "Style": "\(floorModel.type.typeValue)",
                            "JumpType": "APP_INNER_GOOD_DETAIL",
                            "JumpCode": model.spuCode,
                            "JumpName": model.spuName,
                            "DisplaySortNo": index + 1
                        ]
                    )
                    self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
                }
                return cell
            case .STYLE_TWO:
                // 两级标题
                let cell = tableView.dequeueReusableCell(withClass: MallFloorClassificationTwoCell.self)
                cell.dataModel = floorModel
                /// 跳转楼层详情页
                cell.jumpMoreClosure = { [weak self] in
                    guard let self = self else { return }
                    if floorModel.hasNextPage && floorModel.selectTab != .ALL {
                        // 加载下一页数据
                        self.viewModel.queryCategoryFloorTabList(floorModel: floorModel)
                    } else {
                        // 没有下一页数据跳转到列表页面
                        self.jumpFloorClassification(model: floorModel)
                    }
                }
                /// 重置加载数据
                cell.resetDataClosure = { [weak self] model in
                    guard let self = self else { return }
                    if model.selectTab == .ALL {
                        self.viewModel.queryCategoryFloorAllList(floorModel: model)
                    } else {
                        self.viewModel.queryCategoryFloorTabList(floorModel: model)
                    }
                }
                ///  baner1 banner2点击
                cell.bannerClosure = { bannerModel, _ in
                    bannerModel.linkType.linkJump(name: bannerModel.skipName, skipValue: bannerModel.skipValue, subSkipType: bannerModel.subSkipType, pageName: "商城页")
                }

                cell.categoryListView.selectClassClosure = { floorModel, model in
                    /// 跳转分类详情页
                    self.jumpClassificationSecondLevel(floorModel: floorModel, model: model)
                }
                cell.categoryListView.selectAdverClosure = { model in
                    // 广告
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                }
                cell.categoryListView.selectGoodsClosure = { [weak self] model, index in
                    guard let self = self else { return }
                    Tracker.track(
                        event: QBuryPoint.OnlineStorePageCategoryAreaFloorGoodsCardClick,
                        properties: [
                            "FloorName": floorModel.categoryFloorStyleConfig.name,
                            "Style": "\(floorModel.type.typeValue)",
                            "JumpType": "APP_INNER_GOOD_DETAIL",
                            "JumpCode": model.spuCode,
                            "JumpName": model.spuName,
                            "DisplaySortNo": index + 1
                        ]
                    )
                    self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
                }
                return cell
            case .STYLE_THREE:
                let cell = tableView.dequeueReusableCell(withClass: MallFloorClassificationThreeCell.self)
                cell.dataModel = floorModel
                /// 跳转楼层详情页
                cell.jumpMoreClosure = { [weak self] in
                    guard let self = self else { return }
                    self.jumpFloorClassification(model: floorModel)
                }
                cell.listView.selectClassClosure = { [weak self] floorModel, model in
                    guard let self = self else { return }
                    /// 跳转分类详情页
                    self.jumpClassificationSecondLevel(floorModel: floorModel, model: model)
                }
                cell.listView.selectAdverClosure = { model in
                    // 广告
                    model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "商城页")
                }
                cell.listView.selectGoodsClosure = { [weak self] model, index in
                    guard let self = self else { return }
                    Tracker.track(
                        event: QBuryPoint.OnlineStorePageCategoryAreaFloorGoodsCardClick,
                        properties: [
                            "FloorName": floorModel.categoryFloorStyleConfig.name,
                            "Style": "\(floorModel.type.typeValue)",
                            "JumpType": "APP_INNER_GOOD_DETAIL",
                            "JumpCode": model.spuCode,
                            "JumpName": model.spuName,
                            "DisplaySortNo": index + 1
                        ]
                    )
                    self.jumpGoodsVC(spuType: model.spuType, spuCode: model.spuCode)
                }
                return cell
            case .ADVERT:
                // 广告
                let cell = tableView.dequeueReusableCell(withClass: MallFloorClassificationBannerCell.self)
                cell.dataArray = floorModel.categoryFloorAdvertList
                cell.bannerView.didSelect = { index in
                    guard let index = index as? Int else { return }
                    Tracker.track(
                        event: QBuryPoint.OnlineStorePageAdsAreaCardClick,
                        properties: [
                            "JumpName": floorModel.categoryFloorAdvertList[index].skipName,
                            "Style": "\(floorModel.type.typeValue + 1)",
                            "JumpType": floorModel.categoryFloorAdvertList[index].linkType.rawValue,
                            "JumpCode": floorModel.categoryFloorAdvertList[index].skipValue,
                            "DisplaySortNo": index + 1
                        ]
                    )
                    let adverModel = floorModel.categoryFloorAdvertList[index]
                    adverModel.linkType.linkJump(name: adverModel.skipName, skipValue: adverModel.skipValue, subSkipType: adverModel.subSkipType, pageName: "商城页")
                }
                return cell
            }
        case .mallTheme: // 主题找书10
            let cell = tableView.dequeueReusableCell(withClass: MallThemeCell.self)
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let type = MallSectionType(rawValue: indexPath.section) else {
            return CGFloat.leastNonzeroMagnitude
        }
        switch type {
        case .mallDiamond: // 金刚区0
            return viewModel.diamondsHeight
        case .mallActivityFloor: // 活动楼层1
            return viewModel.activityFloorsRelay.value[indexPath.row].height
        case .mallMarketingFloor: // 营销楼层2
            return viewModel.promotionFloorRelay.value[indexPath.row].height
        case .mallNewPeople: // 新人专区3
            return viewModel.configRelay.value.newUserData ? MallNewPeopleCell.height : CGFloat.leastNonzeroMagnitude
        case .mallBestsellerList: // 榜单4
            return viewModel.rankListRelay.value.count == 0 ? CGFloat.leastNonzeroMagnitude : viewModel.rankListHeight
        case .mallEverybodyLook: // 大家都在看5
            return viewModel.hotSearchRelay.value.count > 0 ? viewModel.hotSearchHeight : CGFloat.leastNonzeroMagnitude
        case .mallPlan: // 热门策划6
            return viewModel.hotPlanRelay.value.count == 0 ? CGFloat.leastNonzeroMagnitude : viewModel.hotPlantHeight
        case .mallClassificationHeader: // 分类运营楼层头部7
            return viewModel.categoryFloorModelArray.count == 0 ? CGFloat.leastNonzeroMagnitude : viewModel.categoryFloorHeaderHeight
        case .mallClassificationSegement: // 分类运营楼层Segement8
            if segementView.isOpen {
                return viewModel.categoryFloorSegementOpenHeight
            } else {
                return viewModel.categoryFloorSegementFoldHeight
            }
        case .mallClassification:
            return viewModel.categoryFloorModelArray[indexPath.row].height
        case .mallTheme: // 主题找书10
            return viewModel.themesHeight
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        let type = MallSectionType(rawValue: indexPath.section)
        if type == .mallClassification {
            let floorModel = viewModel.categoryFloorModelArray[indexPath.row]
            if floorModel.type != .ADVERT {
                if !floorModel.hasQuery {
                    viewModel.queryCategoryFloorList(floorModel: floorModel)
                }
            }
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let type = MallSectionType(rawValue: indexPath.section)
        switch type {
        case .mallTheme:
            // 主题找书
            Tracker.track(event: QBuryPoint.OnlineStorePageFindByThemeAreaClick, properties: nil)
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeBookSearchAnim.rawValue)
        case .mallMarketingFloor:
            // 营销楼层
            let model = viewModel.promotionFloorRelay.value[indexPath.row]
            Tracker.track(event: QBuryPoint.OnlineStorePagePromoteAreaFloorAllButtonClick, properties: ["FloorName": model.floorTitle])
            linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
        case .mallBestsellerList:
            // 榜单
            Tracker.track(event: QBuryPoint.OnlineStorePageRankAreaAllButtonClick, properties: nil)
            routeToURL(URLPathMap.routeSiSYPHEList)
        case .mallNewPeople:
            // 新人专区
            Tracker.track(event: QBuryPoint.OnlineStorePageNewUserExclusiveAreaClick, properties: nil)
            jumpNewUserActivity()
        case .mallClassification:
            // 分类
            let model = viewModel.categoryFloorModelArray[indexPath.row]
            if model.type != .ADVERT {
                jumpFloorClassification(model: model)
            }
        default:
            break
        }
    }
}

// MARK: - UIScrollViewDelegate

extension MallVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        updateNavViewAndGradedLayerView()
        let offsetY = scrollView.contentOffset.y

        // 最大滚动区域
        let maxPanY = max(scrollView.contentSize.height, QHeightScreen - QHeightBottom - QHeightTabbar - MallNavBarView.height) - scrollView.height + footerScrollHeight
        if offsetY > maxPanY {
            scrollView.contentOffset = CGPoint(x: 0, y: maxPanY)
        }

        if !isFeedBack {
            if abs(offsetY - maxPanY) < 0.5 {
                isFeedBack = true
                feedBackAweak()
            }
        }

        if footerToTopView.y < scrollView.contentSize.height {
            footerToTopView.y = max(MallTableViewHeight, scrollView.contentSize.height)
        }

        let array = viewModel.categoryFloorModelArray.filter { $0.type != .ADVERT }
        /// segementView选中处理
        func segementViewSelect() {
            if mallClassificationScroll == true {
                return
            }
            guard let segementCell = segementCell else { return }
            if segementView.isHidden == true {
                segementCell.segementView.selectIndex(index: 0)
                segementView.selectIndex(index: 0)
                return
            }
            // 遍历显示的cell，获取到当前显示的cell是哪一个，选中segementView
            let visibleCells = customTableView.visibleCells
            for item in visibleCells {
                func selectIndex(cell: UITableViewCell, dataModel: MallCategoryFloorModel) {
                    let point = CGPoint(x: cell.frame.origin.x, y: cell.frame.origin.y)
                    let minY = NavBarHeight + segementView.height
                    let maxY = minY + 100
                    let cellY = customTableView.convert(point, to: view).y
                    if (minY < cellY) && (cellY < maxY) {
                        if let index = array.firstIndex(of: dataModel) {
                            segementCell.segementView.selectIndex(index: index)
                            segementView.selectIndex(index: index)
                        }
                    }
                }
                if let cell = item as? MallFloorClassificationOneCell {
                    selectIndex(cell: cell, dataModel: cell.dataModel)
                } else if let cell = item as? MallFloorClassificationTwoCell {
                    selectIndex(cell: cell, dataModel: cell.dataModel)
                } else if let cell = item as? MallFloorClassificationThreeCell {
                    selectIndex(cell: cell, dataModel: cell.dataModel)
                } else if let cell = item as? MallFloorClassificationFourCell {
                    selectIndex(cell: cell, dataModel: cell.dataModel)
                }
            }
        }

        // segement吸顶
        if viewModel.categoryFloorModelArray.count > 0 {
            let rect = customTableView.rectForRow(at: IndexPath(row: 0, section: MallSectionType.mallClassificationSegement.rawValue))
            if customTableView.contentOffset.y > rect.minY - 1 {
                // 显示
                if array.count > 0 {
                    segementView.isHidden = false
                } else {
                    segementView.isHidden = true
                }
            } else {
                // 消失
                segementView.isHidden = true
            }
            segementViewSelect()
        } else {
            segementView.isHidden = true
        }
    }

    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        let maxPanY = max(scrollView.contentSize.height, QHeightScreen - QHeightBottom - QHeightTabbar - MallNavBarView.height) - scrollView.height + footerScrollHeight
        isFeedBack = false
        if abs(scrollView.contentOffset.y - maxPanY) < 1 {
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(0.02 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) { [weak self] () in
                guard let self = self else { return }
                self.mallClassificationScroll = true
                self.customTableView.setValue(0.2, forKey: "contentOffsetAnimationDuration")
                self.scrollViewRestoration(animated: true)
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                    self.mallClassificationScroll = false
                }
            }
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        bannerView.bannerView.automaticSwitch = false
    }

    func scrollViewWillEndDragging(
        _ scrollView: UIScrollView, withVelocity velocity: CGPoint,
        targetContentOffset: UnsafeMutablePointer<CGPoint>
    ) {
        let threshold = MallBannerHeaderView.frame.size.height - 4
        if targetContentOffset.pointee.y < threshold {
            bannerView.bannerView.automaticSwitch = true
        }
    }
}
