//
//  SIWSStronglyGoodsInfoVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUrlRoutes
import SiSYPHEUIKit
import class SiSYPHEBase.SZHNavigationVC
import let SiSYPHEBase.QNotification

class SIWSStronglyGoodsInfoVC: SBaseViewController {
    
    var spuCode: String = ""
    
    var stationCode: String = ""
    
    /// 来源组件 埋点需要
    var sourceComponent: String = ""
    
    /// 来源页面 埋点需要
    var sourcePage: String = ""
    
    private let changeHeight: CGFloat = 100
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .color_background_gray_1
        view.register(cellWithClass: SIWSStronglyGoodsInfoCell.self)
        view.register(cellWithClass: SIWSStronglyGoodsInfoAICell.self)
        view.register(cellWithClass: SIWSStronglyGoodsInfoRecCell.self)
        view.register(cellWithClass: SIWSGoodsInfoActivityCell.self)
        view.register(cellWithClass: SIWSGoodsInfoCouponCell.self)
        view.register(cellWithClass: SIWSGoodsInfoDiscountsActionCell.self)
        view.register(cellWithClass: SIWSGoodsInfoIntroduceCell.self)
        view.register(cellWithClass: SIWSGoodsInfoDiscountsNoDataCell.self)
        view.register(cellWithClass: UITableViewCell.self)
        view.register(headerFooterViewClassWith: SIWSGoodsInfoDiscountsHeaderView.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    private lazy var navView: SINavigationBarView = {
        let navView = SINavigationBarView()
        navView.navBar.title = "商品详情"
        navView.backgroundColor = .clear
        navView.navBar.backgroundColor = .clear
        return navView
    }()
    
    private lazy var rightButton: SIBarButton = {
        let rightButton = SIBarButton(image: UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1))
        rightButton.isHidden = true
        return rightButton
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SIWSGoodsInfoSkeletonView = {
        let view = SIWSGoodsInfoSkeletonView()
        return view
    }()
    
    private let viewModel = SIWSGoodsInfoViewModel()
    
    /// 优惠券折叠显示数量
    private let discountsLimitCount = 3
    
    private var needRefresh: Bool = false

    private let aiTransitioningDelegate = SIWSAIBottomToTopTransitioningDelegate()

    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        viewLayout()
        bind()
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil,
                                  queue: OperationQueue.main) { [weak self] _ in
            guard let self = self else { return }
            if self.isVisible {
                self.refresh()
            } else {
                self.needRefresh = true
            }
        }
        
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name,
                                  object: nil,
                                  queue: OperationQueue.main) { [weak self] _ in
            self?.rightButton.udpateButtonImage(UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1))
            self?.viewModel.dataRelay.value?.conditionActivityList = []
            self?.viewModel.dataRelay.value?.couponActivityList = []
            self?.tableView.reloadData()
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if needRefresh {
            needRefresh = false
            self.refresh()
        }
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "逛店商品详情页",
                                   "SourceComponent": sourceComponent,
                                   "SourcePage": sourcePage,
                                   "stationCode": stationCode])
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.top.right.bottom.equalToSuperview()
        }
        
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
        }
        
        view.addSubview(navView)
        navView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(SINavigationBarView.height)
        }
        
        tableView.emptyTapBlock = { [weak self]  in
            guard let `self` = self else { return }
            self.view.si.addHud()
            self.viewModel.fetchData()
        }
        
        /// 收藏
        navView.navBar.addRightButton(barButton: rightButton) { [weak self]  in
            guard let `self` = self, let data = viewModel.dataRelay.value  else { return }
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店商品详情页",
                                       "Component": "逛店商品详情页—点击收藏"])
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: self)
                return
            }
            data.collected.toggle()
            updateCollect(collected: data.collected)
//            self.view.si.addHud()
            self.viewModel.collect(data.collected)
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        viewModel.spuCode = spuCode
        viewModel.stationCode = stationCode
        
        SIWindowShoppingManager.instance.collectRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self, let value = value, let data = self.viewModel.dataRelay.value  else { return }
            if data.spuCode == value.spuCode && self.stationCode == value.staionCode {
                data.collected = value.collect
                self.updateCollect(collected: value.collect)
            }
        }).disposed(by: rx.disposeBag)
        
        /// 数据加载成功
        viewModel.dataRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self else { return }
            self.rightButton.isHidden = false
            if let value = value {
                self.updateCollect(collected: value.collected)
//                let image = value.collected ? UIImage.kitIcon(.save_filled).si.imageWithTintColor(color: .color_background_brand_tertiary_6) : UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1)
//                self.rightButton.udpateButtonImage(image)
            }
            self.tableView.reloadData()
        }).disposed(by: rx.disposeBag)
        
        /// toast
        viewModel.toastStateObject.subscribe(onNext: { (string, state) in
            SIToast.makeToast(string, state, true, .window)
        }).disposed(by: rx.disposeBag)
        
        // hud
        viewModel.hudSubject.subscribe(onNext: { [weak self] _ in
            self?.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            if state != .success {
                if state == .netLost {
                    self.tableView.si.reloadData(.lost)
                } else  {
                    self.tableView.si.reloadData(.faild)
                }
            }
            self.skeletonView.isHidden = true
        }).disposed(by: rx.disposeBag)
        
        /// AI点赞
        viewModel.aiRecommendTextReviewSubject.subscribe(onNext: { [weak self] type in
            guard let `self` = self else { return }
            self.tableView.reloadSections([SIWSGoodsInfoType.ai.rawValue], with: .none)
        }).disposed(by: rx.disposeBag)
        
        refresh(false)
    }
    
    // MARK: - Method
    
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        viewModel.fetchData()
    }
    
    private func updateCollect(collected: Bool) {
        let image = collected ? UIImage.kitIcon(.save_filled).si.imageWithTintColor(color: .color_background_brand_tertiary_6) : UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1)
        self.rightButton.udpateButtonImage(image)
    }
    
    private func jumpToAI() {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—向小西问更多"])
        var station = Station()
        station.stationCode = stationCode
        station.showName = self.viewModel.dataRelay.value?.stationName ?? ""
        let vc = SIAIViewController(.STORE_VISIT_GOODSINFO,
                                    station,
                                    self.viewModel.dataRelay.value?.spuCode ?? "",
                                    "这本书更多的问题都可以问我")
        ChatViewModel.shared.isRefreshNeeded = true
        self.ws_AIPresent(self.aiTransitioningDelegate,
                          to: vc)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSStronglyGoodsInfoVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if viewModel.dataRelay.value == nil {
            return 0
        }
        return SIWSGoodsInfoType.allCases.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let data = viewModel.dataRelay.value else { return 0}
        let type = SIWSGoodsInfoType.init(rawValue: section)
        switch type {
        case .info:
            return 1
        case .ai:
            return (data.productIntro.productIntroType != .AI || data.productIntro.aiRecommendText.isEmpty ) ? 0 : 1
        case .introduce:
            return (data.productIntro.productIntroType != .NORMAL || data.productIntro.productIntroTitleArray.count == 0 ) ? 0 : 1
        case .discounts:
            if data.showStatus != nil {
                return 0
            }
            if viewModel.selectDiscountsType == .activity {
                if data.associatedRecommendList.count == 0 {
                    return max(data.conditionActivityList.count, 1)
                }
                if data.conditionActivityList.count > discountsLimitCount {
                    return viewModel.discountsIsOpen ? data.conditionActivityList.count + 1 : discountsLimitCount + 1
                } else {
                    return max(data.conditionActivityList.count, 1)
                }
            } else {
                if data.associatedRecommendList.count == 0 {
                    return max(data.couponActivityList.count, 1)
                }
                if data.couponActivityList.count > discountsLimitCount {
                    return viewModel.discountsIsOpen ? data.couponActivityList.count + 1 :  discountsLimitCount + 1
                } else {
                    return max(data.couponActivityList.count, 1)
                }
            }
        case .recommended:
            return data.associatedRecommendList.count > 0 ? 1 : 0
        case nil:
            return 0
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let data = viewModel.dataRelay.value else {
            let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self)
            return cell
        }
        let type = SIWSGoodsInfoType.init(rawValue: indexPath.section)
        switch type {
        case .info:
            let cell = tableView.dequeueReusableCell(withClass: SIWSStronglyGoodsInfoCell.self)
            cell.model = data
            cell.delegate = self
            return cell
        case .ai:
            let cell = tableView.dequeueReusableCell(withClass: SIWSStronglyGoodsInfoAICell.self)
            cell.model = data.productIntro
            cell.delegate = self
            return cell
        case .discounts:
            let showCount = viewModel.selectDiscountsType == .activity ? data.conditionActivityList.count : data.couponActivityList.count
            if showCount == 0 {
                //无数据
                let cell = tableView.dequeueReusableCell(withClass: SIWSGoodsInfoDiscountsNoDataCell.self)
                cell.model = viewModel.selectDiscountsType
                return cell
            } else if showCount > discountsLimitCount && data.associatedRecommendList.count > 0 {
                if (!viewModel.discountsIsOpen && indexPath.row == discountsLimitCount) || (viewModel.discountsIsOpen && indexPath.row == showCount) {
                    let cell = tableView.dequeueReusableCell(withClass: SIWSGoodsInfoDiscountsActionCell.self)
                    cell.isOpen = viewModel.discountsIsOpen
                    return cell
                }
            }
            if viewModel.selectDiscountsType == .activity {
                let cell = tableView.dequeueReusableCell(withClass: SIWSGoodsInfoActivityCell.self)
                cell.model = data.conditionActivityList[indexPath.row]
                cell.delegate = self
                if data.conditionActivityList.count >  discountsLimitCount && data.associatedRecommendList.count > 0 {
                    cell.isLast = false
                } else {
                    cell.isLast = indexPath.row == data.conditionActivityList.count - 1
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: SIWSGoodsInfoCouponCell.self)
                cell.model = data.couponActivityList[indexPath.row]
                cell.delegate = self
                if data.couponActivityList.count >  discountsLimitCount && data.associatedRecommendList.count > 0 {
                    cell.isLast = false
                } else {
                    cell.isLast = indexPath.row == data.couponActivityList.count - 1
                }
                return cell
            }
        case .recommended:
            let cell = tableView.dequeueReusableCell(withClass: SIWSStronglyGoodsInfoRecCell.self)
            cell.spuType = data.spuType
            cell.model = data.associatedRecommendList
            cell.delegate = self
            return cell
        case .introduce:
            let cell = tableView.dequeueReusableCell(withClass: SIWSGoodsInfoIntroduceCell.self)
            cell.model = data.productIntro
            cell.isOpen = viewModel.introduceIsOpen
            cell.delegate = self
            return cell
        case nil:
            let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self)
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if self.viewModel.dataRelay.value?.showStatus != nil {
            return nil
        }
        let type = SIWSGoodsInfoType.init(rawValue: section)
        if type == .discounts {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: SIWSGoodsInfoDiscountsHeaderView.self)
            header.selectDiscountsType = viewModel.selectDiscountsType
            header.delegate = self
            return header
        }
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if self.viewModel.dataRelay.value?.showStatus != nil {
            return CGFloat.leastNonzeroMagnitude
        }
        let type = SIWSGoodsInfoType.init(rawValue: section)
        if type == .discounts {
            return SIWSGoodsInfoDiscountsHeaderView.height()
        }
        return CGFloat.leastNonzeroMagnitude
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let type = SIWSGoodsInfoType.init(rawValue: indexPath.section)
        switch type {
        case .info:
            break
        case .ai:
            break
        case .discounts:
            guard let data = viewModel.dataRelay.value else { return }
            let showCount = viewModel.selectDiscountsType == .activity ? data.conditionActivityList.count : data.couponActivityList.count
            if showCount == 0 {
                //无数据
                return
            } else if showCount > discountsLimitCount && data.associatedRecommendList.count > 0 {
                if (!viewModel.discountsIsOpen && indexPath.row == discountsLimitCount) || (viewModel.discountsIsOpen && indexPath.row == showCount) {
                    viewModel.discountsIsOpen = !viewModel.discountsIsOpen
                    tableView.reloadData()
                    return
                }
            }
            if viewModel.selectDiscountsType == .activity {
                if data.conditionActivityList.count == 0 {
                    return
                }
                let sheetView = SIWSDiscountsSheetView()
                sheetView.activityType = .CONDITION
                sheetView.model = data.conditionActivityList[indexPath.row]
                sheetView.stationCode = stationCode
                sheetView.show(self.view)
            } else {
                if data.couponActivityList.count == 0 {
                    return
                }
                let sheetView = SIWSDiscountsSheetView()
                sheetView.activityType = .COUPON
                sheetView.stationCode = stationCode
                sheetView.model = data.couponActivityList[indexPath.row]
                sheetView.show(self.view)
            }
        case .recommended:
            break
        case nil:
            break
        case .introduce:
            break
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.contentOffset.y > changeHeight {
            navView.backgroundColor = .white
        } else {
            let alpha = scrollView.contentOffset.y / changeHeight
            navView.backgroundColor = .white.withAlphaComponent(alpha)
        }
    }
}

extension SIWSStronglyGoodsInfoVC: SIWSStronglyGoodsInfoRecCelllDelegate {
    func didSelect(_ model: SIWSGoodsListModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—点击相关推荐"])
        let vc = SIWSStronglyGoodsInfoVC()
        vc.stationCode = stationCode
        vc.spuCode = model.spuCode
        QLink.link(vc)
    }
}

extension SIWSStronglyGoodsInfoVC: SIWSStronglyGoodsInfoCelllDelegate {
    
    /// 跳转到线上商城
    /// - Parameter model: 商品信息
    func goToOnlineMall(_ model: SIWSGoodsInfoModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—去线上商城查看商品"])
        routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue,
                   ["spuType": model.spuType,
                    "spuCode": model.spuCode])
        
    }
    
    /// 查看店内位置
    /// - Parameter model: 商品信息
    func viewInStoreLocation(_ model: SIWSGoodsInfoModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—查看位置"])
        let mapPositionDTOModel = MapPositionDTO()
        mapPositionDTOModel.stationCode = stationCode
        mapPositionDTOModel.spuCode = model.spuCode
        // 跳转到店内找书界面，并且展示书籍信息
        FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: mapPositionDTOModel,
                                                                      hideBookDetailBtn: true,
                                                                      online: false)
    }
    
    /// 跳转到榜单
    /// - Parameter model: 商品信息
    func goToRank(_ model: SIWSGoodsInfoModel) {
        if model.label.categoryCode == "BR" &&  model.label.rankType == .category {
            /// 文创，跳转文创榜单 文创畅销榜
            routeToURL(SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue, ["timeType": RankDetailTimeType.week.rawValue])
            return
        }
        switch model.label.rankType {
        case .subject:
            routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": model.label.categoryCode, "type": model.label.rankType.rawValue, "timeType": RankDetailTimeType.week])
        case .category,
                .year,
                .newBook:
            routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["fatherCode": model.label.categoryCode, "type": model.label.rankType.rawValue,  "timeType": RankDetailTimeType.week])
        case .nowRank,
                .weekRank:
            routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue, ["code": model.label.rankType.rawValue, "type": model.label.rankType.rawValue,  "timeType": RankDetailTimeType.week])
        case .none:
            return
        }
    }
}

// MARK: - SIWSStronglyGoodsInfoAICellDelegate AI 解读

extension SIWSStronglyGoodsInfoVC: SIWSStronglyGoodsInfoAICellDelegate {
    
    /// AI
    func showAIView() {
        jumpToAI()
    }
    
    /// 点赞
    /// - Parameter like: 是否为点赞
    func like(_ type: SIWSGoodsInfoAIRecommendTextReviewType) {
        guard viewModel.dataRelay.value != nil else { return }
        view.si.addHud()
        viewModel.aiRecommendTextReview(type)
    }
}

// MARK: - SIWSGoodsInfoIntroduceCellDelegate 商品介绍

extension SIWSStronglyGoodsInfoVC: SIWSGoodsInfoIntroduceCellDelegate {
    
    /// 跳转到AI
    func goToAI() {
        self.jumpToAI()
    }
    
    /// 展开
    /// - Parameter open: 是否展开
    func open(_ open: Bool) {
        viewModel.introduceIsOpen = open
        tableView.reloadData()
    }
}

// MARK: - SIWSGoodsInfoDiscountsHeaderViewDelegate 优惠头部标签选择

extension SIWSStronglyGoodsInfoVC: SIWSGoodsInfoDiscountsHeaderViewDelegate {
    func selectedItem(_ type: SIWSStronglyGoodsInfoDiscountsType) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": type == .activity ? "逛店商品详情页—点击商品活动" : "逛店商品详情页—点击优惠券"])
        viewModel.selectDiscountsType = type
        tableView.reloadData()
        //                self?.tableView.reloadSections([SIWSGoodsInfoType.discounts.rawValue], animationStyle: .none)
    }
}


// MARK: - SIWSGoodsInfoActivityCellDelegate 活动

extension SIWSStronglyGoodsInfoVC: SIWSGoodsInfoActivityCellDelegate {
    /// 查看范围
    /// - Parameter model: 活动信息
    func viewRange(_ model: SIWSGoodsInfoDiscountsModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—点击商品活动（商品范围）"])
        let vc = SIWSCommodityRngeVC()
        vc.discountsModel = model
        vc.stationCode = stationCode
        QLink.link(vc)
    }
}

// MARK: - SIWSGoodsInfoCouponCellDelegate 优惠券

extension SIWSStronglyGoodsInfoVC: SIWSGoodsInfoCouponCellDelegate {
    /// 使用优惠券
    /// - Parameter model: 活动信息
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店商品详情页",
                                   "Component": "逛店商品详情页—点击优惠券（商品范围）"])
        let vc = SIWSCommodityRngeVC()
        vc.discountsModel = model
        vc.stationCode = stationCode
        QLink.link(vc)
    }
}
