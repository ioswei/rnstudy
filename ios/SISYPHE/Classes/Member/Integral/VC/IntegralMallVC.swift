//
//  IntegralMallVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import Then

import SnapKit
import SwifterSwift
import RxCocoa

import SiSYPHEUIKit
import SiSYPHEUrlRoutes

class IntegralMallVC: SBaseViewController {
    private var isContainsBanner: Bool = false {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    // ----- 积分兑换 ------
    lazy var transparentMaskView: UIView = { // 透明蒙层view
        let view = UIView()
        view.backgroundColor = .clear
        view.isUserInteractionEnabled = true
        return view
    }()
    // 排序按钮
    lazy var sortBtn = UIButton()
    // 排序按钮右边箭头图标
    var sortIcon = UIImageView()
    // 排序弹出框
    lazy var popView = IntegralExchangePopView()
    // 排序类型
    private var popViewSortType = IntegralExchangeSortType.defaultSort
    // 积分商品排序
    private var orderBy = "INTEGRAL_BACKEND_CONFIG"
    /// 状态栏
    private var navScrolAlpha: Bool = false {
        didSet{
            if oldValue == navScrolAlpha {
                return
            }
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
    
    // ----- 积分兑换 ------
    
    lazy var collectionView: UICollectionView = {
        let layout = WaterfallMutiSectionFlowLayout()
        layout.delegate = self
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.showsVerticalScrollIndicator = true
        collectionView.backgroundColor = .xF5F5F5
        collectionView.alwaysBounceVertical = true
        collectionView.contentInset = UIEdgeInsets(
            top: 0, left: 0, bottom: QiPhoneX ? 34 : 12, right: 0
        )
        collectionView.register(cellWithClass: IntegralMallHeaderCell.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
            withClass: IntegralMallSectionTitleView.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
            withClass: IntegralMallEmptyView.self)
        collectionView.register(cellWithClass: IntegralMallBannerCell.self)
        collectionView.register(cellWithClass: IntegralMallGoodsCell.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
            withClass: UICollectionReusableView.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionFooter,
            withClass: UICollectionReusableView.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isSkeletonable = true
        return collectionView
    }()
    
    let viewModel = IntegralMallViewModel()
    let integralActivityViewModel = IntegralActivityViewModel()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return navScrolAlpha ? .default : .lightContent
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        let alpha = offsetY / NavBarHeight
        if offsetY > 0 {
            self.customNavBarView.backgroundColor = UIColor.white.withAlphaComponent(alpha <= 0 ? 0 : alpha)
            self.customNavBarView.tintColor = UIColor.black.withAlphaComponent(alpha <= 0 ? 0 : alpha)
            navScrolAlpha = alpha >= 0.5
        } else {
            self.customNavBarView.backgroundColor = UIColor.clear
            self.customNavBarView.tintColor = .white
            navScrolAlpha = false
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        self.pageViewName = "积分商城"
        self.customTitle = "我的积分"
        self.customRightTitle = "规则说明"
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.tintColor = .white
        self.view.insertSubview(self.collectionView, belowSubview: self.customNavBarView)
        self.collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.bind()
        
        self.transparentMaskView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(handleTap)))
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.viewModel.fetchIntegralStatistics()
        ///刷新兑换袋数量
        SICEViewModel.share.fetchScreditsExchangeAllCount()
    }
    
    @objc func handleTap(sender: UITapGestureRecognizer) {
        if sortBtn.isSelected == true {
            sortBtn.isSelected = !sortBtn.isSelected
        }
        sortIcon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
        popView.removeFromSuperview()
        transparentMaskView.removeFromSuperview()
    }
    
    func bind() {
        self.collectionView.si.addPullToRefresh { [weak self] in
            self?.viewModel.fetchIntegralStatistics()
            self?.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self?.orderBy ?? "")
            self?.integralActivityViewModel.queryPublishedIntegralActivityList()
        }
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.fetchIntegralGoodsList(orderBy: self?.orderBy ?? "")
        }
        self.viewModel.statisticsRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.collectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        self.integralActivityViewModel.integralActivityListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isContainsBanner = self.integralActivityViewModel.integralActivityListRelay.value.count > 0
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.collectionView.hideSkeleton()
            UIView.performWithoutAnimation {
                self?.collectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
                self.collectionView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.collectionView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            self?.collectionView.hideSkeleton()
            UIView.performWithoutAnimation {
                self?.collectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        self.collectionView.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
        self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
        self.viewModel.fetchGoodsCategoryList { [weak self] in
            guard let self = self else { return }
            self.collectionView.reloadData()
        }
        self.integralActivityViewModel.queryPublishedIntegralActivityList()
    }
    override func leftAction() {
        super.leftAction()
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_back.rawValue)
    }
    override func rightAction() {
        let webVC = QWebVC()
        webVC.naviTitle = "积分规则说明"
        webVC.urlString = QWebUrl.integralRule
        self.navigationController?.pushViewController(webVC, animated: true)
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_rules.rawValue)
    }
}

extension IntegralMallVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if self.isContainsBanner {
            return 4
        }
        return 3
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if self.isContainsBanner {
            switch section {
            case 0,
                1:
                return 1
            case 2:
                return self.viewModel.goodsList.count
            default:
                return 0
            }
        } else {
            switch section {
            case 0:
                return 1
            case 1:
                return self.viewModel.goodsList.count
            default:
                return 0
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if self.isContainsBanner {
            switch indexPath.section {
            case 0:
                let cell = collectionView.dequeueReusableCell(withClass: IntegralMallHeaderCell.self, for: indexPath)
                cell.integralDetailClosure = { [weak self] in
                    let detailVC = IntegralDetailVC()
                    self?.navigationController?.pushViewController(detailVC, completion: nil)
                }
                cell.changeRecordClosure = {
                    routeToURL(SiSYPHEURLPathMap.routeIntegralRecordConversion.rawValue)
                }
                cell.config(self.viewModel.statisticsRelay.value)
                return cell
            case 1:
                let cell = collectionView.dequeueReusableCell(withClass: IntegralMallBannerCell.self, for: indexPath)
                cell.banners = self.integralActivityViewModel.integralActivityListRelay.value
                return cell
            default:
                let cell = collectionView.dequeueReusableCell(withClass: IntegralMallGoodsCell.self, for: indexPath)
                cell.config(self.viewModel.goodsList[indexPath.item])
                return cell
            }
        } else {
            switch indexPath.section {
            case 0:
                let cell = collectionView.dequeueReusableCell(withClass: IntegralMallHeaderCell.self, for: indexPath)
                cell.integralDetailClosure = { [weak self] in
                    let detailVC = IntegralDetailVC()
                    self?.navigationController?.pushViewController(detailVC, completion: nil)
                }
                cell.changeRecordClosure = {
                    routeToURL(SiSYPHEURLPathMap.routeIntegralRecordConversion.rawValue)
                }
                cell.config(self.viewModel.statisticsRelay.value)
                return cell
            default:
                let cell = collectionView.dequeueReusableCell(withClass: IntegralMallGoodsCell.self, for: indexPath)
                cell.config(self.viewModel.goodsList[indexPath.item])
                return cell
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if self.isContainsBanner {
            switch indexPath.section {
            case 0:
                return IntegralMallHeaderCell.size
            case 1:
                return IntegralMallBannerCell.size
            default:
                if self.viewModel.goodsList.isEmpty {
                    return IntegralMallGoodsCell.size
                }
                let model = self.viewModel.goodsList[indexPath.item]
                return IntegralMallGoodsCell.cellSize(model)
            }
        } else {
            switch indexPath.section {
            case 0:
                return IntegralMallHeaderCell.size
            default:
                if self.viewModel.goodsList.isEmpty {
                    return IntegralMallGoodsCell.size
                }
                let model = self.viewModel.goodsList[indexPath.item]
                return IntegralMallGoodsCell.cellSize(model)
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if self.isContainsBanner {
            if kind == UICollectionView.elementKindSectionHeader && indexPath.section == 1 {
                let sectionTitleView = collectionView.dequeueReusableSupplementaryView(
                    ofKind: kind, withClass: IntegralMallSectionTitleView.self, for: indexPath)
                sectionTitleView.titleLabel.text = "积分抽奖"
                sectionTitleView.isBanner = true
                sectionTitleView.bottomView.isHidden = true
                sectionTitleView.segmentedView.isHidden = true
                return sectionTitleView
            } else if kind == UICollectionView.elementKindSectionHeader && indexPath.section == 2 {
                let sectionTitleView = collectionView.dequeueReusableSupplementaryView(
                    ofKind: kind, withClass: IntegralMallSectionTitleView.self, for: indexPath)
                sectionTitleView.titleLabel.text = "积分兑换"
                sectionTitleView.bottomView.isHidden = false
                sectionTitleView.segmentedView.isHidden = false
                sectionTitleView.selectCategoryId = self.viewModel.selectCategoryId
                sectionTitleView.categorys = self.viewModel.goodsCategoryList
                sectionTitleView.isBanner = false
                if popViewSortType == .defaultSort {
                    sectionTitleView.sortLabel.text = "默认排序"
                } else if popViewSortType == .asc {
                    sectionTitleView.sortLabel.text = "所需积分从低到高"
                } else if popViewSortType == .desc {
                    sectionTitleView.sortLabel.text = "所需积分从高到低"
                }
                self.sortIcon = sectionTitleView.icon
                sectionTitleView.selButton(isSelected: self.viewModel.hasRepertory)
                sectionTitleView.hasRepertoryBlock = { [weak self] (isSelected) in
                    guard let self = self else { return }
                    self.viewModel.hasRepertory = isSelected
                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                }
                sectionTitleView.selectCategoryIdBlock = { [weak self] (categoryId) in
                    guard let self = self else { return }
                    self.viewModel.selectCategoryId = categoryId
                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                }
                sectionTitleView.sortBlock = { [weak self] (btn) in
                    guard let self = self else { return }
                    
                    if let btn = btn as? UIButton {
                        self.sortBtn = btn
                        if btn.isSelected {
                            // 计算当前控件在整个屏幕的位置
                            let rect1 = sectionTitleView.sortBtn.convert(sectionTitleView.sortBtn.frame, from: sectionTitleView)
                            let rect2 = sectionTitleView.sortBtn.convert(rect1, to: UIWindow.key)
                            self.sortIcon.image = SIKitIcon(.up).si.imageWithTintColor(color: .color_text_icon_black_5)
                            self.popView.frame = CGRect.init(x: rect2.minX, y: rect2.maxY + 124.sfit, width: 144.sfit, height: 128.sfit)
                            self.transparentMaskView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
                            self.view.addSubview(self.transparentMaskView)
                            self.view.addSubview(self.popView)
                            
                            switch self.popViewSortType {
                            case .defaultSort:
                                self.popView.configData(type: .defaultSort)
                            case .asc:
                                self.popView.configData(type: .asc)
                            case .desc:
                                self.popView.configData(type: .desc)
                            }
                            
                            self.popView.sortTypeBlock = { [weak self] (sortType) in
                                guard let self = self else { return }
                                btn.isSelected = !btn.isSelected
                                switch sortType as? IntegralExchangeSortType {
                                case .defaultSort:
                                    self.popViewSortType = .defaultSort
                                    sectionTitleView.sortLabel.text = "默认排序"
                                    self.orderBy = "INTEGRAL_BACKEND_CONFIG"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                case .asc:
                                    self.popViewSortType = .asc
                                    sectionTitleView.sortLabel.text = "所需积分从低到高"
                                    self.orderBy = "INTEGRAL_NUM_ASC"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                case .desc:
                                    self.popViewSortType = .desc
                                    sectionTitleView.sortLabel.text = "所需积分从高到低"
                                    self.orderBy = "INTEGRAL_NUM_DESC"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                default:
                                    break
                                }
                                self.sortIcon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
                                self.popView.removeFromSuperview()
                                self.transparentMaskView.removeFromSuperview()
                            }
                        } else {
                            self.sortIcon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
                            self.popView.removeFromSuperview()
                            self.transparentMaskView.removeFromSuperview()
                        }
                    }
                }
                return sectionTitleView
            } else if kind == UICollectionView.elementKindSectionHeader && indexPath.section == 3 {
                if self.viewModel.goodsList.isEmpty {
                    let emptyView = collectionView.dequeueReusableSupplementaryView(
                        ofKind: kind, withClass: IntegralMallEmptyView.self, for: indexPath)
                    if NetwrokMonitor.shared.status.value == .notReachable {
                        emptyView.refreshClosure = { [weak self] in
                            self?.collectionView.showSkeleton(usingColor: .adapterColor("#F2F2F2"), transition: .none)
                            self?.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self?.orderBy ?? "")
                            self?.integralActivityViewModel.queryPublishedIntegralActivityList()
                        }
                        emptyView.imageView.image = R.image.no_network()
                        emptyView.refreshButton.isHidden = false
                        emptyView.descriptionLabel.isHidden = true
                    } else {
                        emptyView.refreshClosure = nil
                        emptyView.imageView.image = R.image.no_integral()
                        emptyView.refreshButton.isHidden = true
                        emptyView.descriptionLabel.isHidden = false
                    }
                    return emptyView
                } else {
                    return collectionView.dequeueReusableSupplementaryView(
                        ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
                }
            } else {
                return collectionView.dequeueReusableSupplementaryView(
                    ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
            }
        } else {
            if kind == UICollectionView.elementKindSectionHeader && indexPath.section == 1 {
                let sectionTitleView = collectionView.dequeueReusableSupplementaryView(
                    ofKind: kind, withClass: IntegralMallSectionTitleView.self, for: indexPath)
                sectionTitleView.titleLabel.text = "积分兑换"
                sectionTitleView.bottomView.isHidden = false
                sectionTitleView.segmentedView.isHidden = false
                sectionTitleView.selectCategoryId = self.viewModel.selectCategoryId
                sectionTitleView.categorys = self.viewModel.goodsCategoryList
                if popViewSortType == .defaultSort {
                    sectionTitleView.sortLabel.text = "默认排序"
                } else if popViewSortType == .asc {
                    sectionTitleView.sortLabel.text = "所需积分从低到高"
                } else if popViewSortType == .desc {
                    sectionTitleView.sortLabel.text = "所需积分从高到低"
                }
                sectionTitleView.selButton(isSelected: self.viewModel.hasRepertory)
                sectionTitleView.hasRepertoryBlock = { [weak self] (isSelected) in
                    guard let self = self else { return }
                    self.viewModel.hasRepertory = isSelected
                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                }
                self.sortIcon = sectionTitleView.icon
                sectionTitleView.selectCategoryIdBlock = { [weak self] (categoryId) in
                    guard let self = self else { return }
                    self.viewModel.selectCategoryId = categoryId
                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                }
                sectionTitleView.sortBlock = { [weak self] (btn) in
                    guard let self = self else { return }
                    
                    if let btn = btn as? UIButton {
                        self.sortBtn = btn
                        if btn.isSelected {
                            // 计算当前控件在整个屏幕的位置
                            let rect1 = sectionTitleView.sortBtn.convert(sectionTitleView.sortBtn.frame, from: sectionTitleView)
                            let rect2 = sectionTitleView.sortBtn.convert(rect1, to: UIWindow.key)
                            self.sortIcon.image = SIKitIcon(.up).si.imageWithTintColor(color: .color_text_icon_black_5)
                            let x = rect2.minX - 72.sfit + 45.sfit
                            let y = rect2.minY + 64.sfit + 10.sfit
                            self.popView.frame = CGRect.init(x: x, y: y, width: 144.sfit, height: 128.sfit)
                            self.transparentMaskView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
                            self.view.addSubview(self.transparentMaskView)
                            self.view.addSubview(self.popView)
                            
                            switch self.popViewSortType {
                            case .defaultSort:
                                self.popView.configData(type: .defaultSort)
                            case .asc:
                                self.popView.configData(type: .asc)
                            case .desc:
                                self.popView.configData(type: .desc)
                            }
                            
                            self.popView.sortTypeBlock = { [weak self] (sortType) in
                                guard let self = self else { return }
                                btn.isSelected = !btn.isSelected
                                switch sortType as? IntegralExchangeSortType {
                                case .defaultSort:
                                    self.popViewSortType = .defaultSort
                                    sectionTitleView.sortLabel.text = "默认排序"
                                    self.orderBy = "INTEGRAL_BACKEND_CONFIG"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                case .asc:
                                    self.popViewSortType = .asc
                                    sectionTitleView.sortLabel.text = "所需积分从低到高"
                                    self.orderBy = "INTEGRAL_NUM_ASC"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                case .desc:
                                    self.popViewSortType = .desc
                                    sectionTitleView.sortLabel.text = "所需积分从高到低"
                                    self.orderBy = "INTEGRAL_NUM_DESC"
                                    self.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self.orderBy)
                                default:
                                    break
                                }
                                self.sortIcon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
                                self.popView.removeFromSuperview()
                                self.transparentMaskView.removeFromSuperview()
                            }
                        } else {
                            self.sortIcon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
                            self.popView.removeFromSuperview()
                            self.transparentMaskView.removeFromSuperview()
                        }
                    }
                }
                return sectionTitleView
            } else if kind == UICollectionView.elementKindSectionHeader && indexPath.section == 2 {
                if self.viewModel.goodsList.isEmpty {
                    let emptyView = collectionView.dequeueReusableSupplementaryView(
                        ofKind: kind, withClass: IntegralMallEmptyView.self, for: indexPath)
                    if NetwrokMonitor.shared.status.value == .notReachable {
                        emptyView.refreshClosure = { [weak self] in
                            self?.collectionView.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
                            self?.viewModel.fetchIntegralGoodsList(refresh: true, orderBy: self?.orderBy ?? "")
                            self?.integralActivityViewModel.queryPublishedIntegralActivityList()
                        }
                        emptyView.imageView.image = R.image.no_network()
                        emptyView.refreshButton.isHidden = false
                        emptyView.descriptionLabel.isHidden = true
                    } else {
                        emptyView.refreshClosure = nil
                        emptyView.imageView.image = R.image.no_integral()
                        emptyView.refreshButton.isHidden = true
                        emptyView.descriptionLabel.isHidden = false
                    }
                    return emptyView
                } else {
                    return collectionView.dequeueReusableSupplementaryView(
                        ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
                }
            } else {
                return collectionView.dequeueReusableSupplementaryView(
                    ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if self.isContainsBanner {
            if indexPath.section == 2 {
                let detailVC = IntegralGoodsDetailVC()
                let goodsModel = self.viewModel.goodsList[indexPath.item]
                detailVC.goodsModel = goodsModel
                self.navigationController?.pushViewController(detailVC, animated: true)
                
                let params = ["index": "\(indexPath.item)", "spuCode": goodsModel.productCode]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_card.rawValue, properties: params)
            }
        } else {
            if indexPath.section == 1 {
                let detailVC = IntegralGoodsDetailVC()
                let goodsModel = self.viewModel.goodsList[indexPath.item]
                detailVC.goodsModel = goodsModel
                self.navigationController?.pushViewController(detailVC, animated: true)
                
                let params = ["index": "\(indexPath.item)", "spuCode": goodsModel.productCode]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_card.rawValue, properties: params)
            }
        }
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }
    
    func exposureEvent() {
        for cell in self.collectionView.visibleCells.filter({$0.isKind(of: IntegralMallGoodsCell.self)}) {
            if  let indexPath = self.collectionView.indexPath(for: cell) {
                let goodsModel = self.viewModel.goodsList[indexPath.item]
                let params = ["index": "\(indexPath.item)", "spuCode": goodsModel.productCode]
                Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_mall_explod_card.rawValue, properties: params)
            }
        }
    }
}

extension IntegralMallVC: WaterfallMutiSectionDelegate {
    
    func columnNumber(collectionView collection: UICollectionView,
                      layout: WaterfallMutiSectionFlowLayout,
                      section: Int) -> Int {
        if self.isContainsBanner {
            if section == 0 || section == 1 {
                return 1
            } else {
                return 2
            }
        }
        return section == 0 ? 1 : 2
    }
    
    func insetForSection(collectionView collection: UICollectionView,
                         layout: WaterfallMutiSectionFlowLayout,
                         section: Int) -> UIEdgeInsets {
        if self.isContainsBanner {
            if section == 0 || section == 1 {
                return .zero
            } else {
                return UIEdgeInsets(top: 0, left: 12.sfit, bottom: 0, right: 12.sfit)
            }
        }
        return section == 0 ? .zero : UIEdgeInsets(top: 0, left: 12.sfit, bottom: 0, right: 12.sfit)
    }
    
    func referenceSizeForHeader(collectionView collection: UICollectionView,
                                layout: WaterfallMutiSectionFlowLayout,
                                section: Int) -> CGSize {
        if self.isContainsBanner {
            if section == 0 {
                return .zero
            } else if section == 1 {
                return IntegralMallSectionTitleView.sizeOne
            } else if section == 2 {
                return IntegralMallSectionTitleView.sizeTwo
            } else {
                if self.viewModel.goodsList.isEmpty && !collection.sk.isSkeletonActive {
                    return IntegralMallEmptyView.size
                }
                return .zero
            }
        } else {
            if section == 0 {
                return .zero
            } else if section == 1 {
                return IntegralMallSectionTitleView.sizeTwo
            } else {
                if self.viewModel.goodsList.isEmpty && !collection.sk.isSkeletonActive {
                    return IntegralMallEmptyView.size
                }
                return .zero
            }
        }
    }
    
    func referenceSizeForFooter(collectionView collection: UICollectionView,
                                layout: WaterfallMutiSectionFlowLayout,
                                section: Int) -> CGSize {
        return .zero
    }
    
    func lineSpacing(collectionView collection: UICollectionView,
                     layout: WaterfallMutiSectionFlowLayout,
                     section: Int) -> CGFloat {
        if self.isContainsBanner {
            if section == 0 || section == 1 {
                return 0
            } else {
                return 8.sfit
            }
        }
        return section == 0 ? 0 : 8.sfit
    }
    
    func interitemSpacing(collectionView collection: UICollectionView,
                          layout: WaterfallMutiSectionFlowLayout,
                          section: Int) -> CGFloat {
        if self.isContainsBanner {
            if section == 0 || section == 1 {
                return 0
            } else {
                return 8.sfit
            }
        }
        return section == 0 ? 0 : 8.sfit
    }
    
    func heightForRowAtIndexPath(collectionView collection: UICollectionView,
                                 layout: WaterfallMutiSectionFlowLayout,
                                 indexPath: IndexPath,
                                 itemWidth: CGFloat) -> CGFloat {
        if self.isContainsBanner {
            if indexPath.section == 0 {
                return IntegralMallHeaderCell.size.height
            } else if indexPath.section == 1 {
                return IntegralMallBannerCell.size.height
            } else {
                if self.viewModel.goodsList.isEmpty {
                    return IntegralMallGoodsCell.size.height
                }
                let model = self.viewModel.goodsList[indexPath.item]
                return IntegralMallGoodsCell.cellSize(model).height
            }
        } else {
            if indexPath.section == 0 {
                return IntegralMallHeaderCell.size.height
            } else {
                if self.viewModel.goodsList.isEmpty {
                    return IntegralMallGoodsCell.size.height
                }
                let model = self.viewModel.goodsList[indexPath.item]
                return IntegralMallGoodsCell.cellSize(model).height
            }
        }
    }
}

extension IntegralMallVC: SkeletonCollectionViewDataSource {
    
    func collectionSkeletonView(_ skeletonView: UICollectionView,
                                cellIdentifierForItemAt indexPath: IndexPath) -> ReusableCellIdentifier {
        if self.isContainsBanner {
            if indexPath.section == 0 {
                return String(describing: IntegralMallHeaderCell.self)
            } else if indexPath.section == 1 {
                return String(describing: IntegralMallBannerCell.self)
            } else {
                return String(describing: IntegralMallGoodsCell.self)
            }
        } else {
            if indexPath.section == 0 {
                return String(describing: IntegralMallHeaderCell.self)
            } else {
                return String(describing: IntegralMallGoodsCell.self)
            }
        }
    }
    
    func collectionSkeletonView(_ skeletonView: UICollectionView,
                                supplementaryViewIdentifierOfKind: String,
                                at indexPath: IndexPath) -> ReusableCellIdentifier? {
        if supplementaryViewIdentifierOfKind == UICollectionView.elementKindSectionHeader &&
            (indexPath.section == 1 || indexPath.section == 2) {
            return String(describing: IntegralMallSectionTitleView.self)
        }
        return nil
    }
    
    func numSections(in collectionSkeletonView: UICollectionView) -> Int {
        if self.isContainsBanner {
            return 4
        }
        return 3
    }
    
    func collectionSkeletonView(_ skeletonView: UICollectionView,
                                numberOfItemsInSection section: Int) -> Int {
        if self.isContainsBanner {
            if section == 0 || section == 1  {
                return 1
            } else {
                return 6
            }
        } else {
            if section == 0 {
                return 1
            } else {
                return 6
            }
        }
    }
}
