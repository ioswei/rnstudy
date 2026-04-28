//
//  VSStoreVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification

import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit

class VSStoreVC: SBaseViewController {
    
    let vsmapViewModel = VirtualStoreMapViewModel()
    var isOpenLocate = false
    
    var toolBarStyle: StoreToolBarStyle = .conventional {
        didSet {
            updateStoreData()
        }
    }
    var stationType: StoreLogoType = .green
    let viewModel = QViewModel()
    var stationCode: String? {
        didSet {
            updateStoreData()
        }
    }
    /// 打开VC的时候是否滚动到活动Banner
    var scrollerToActivityBanner = false
    
    private var statusColor: UIColor = .white {
        didSet {
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
    private var selectIndex: Int = 0 {
        didSet {
            if self.toolBarStyle == .conventional {
                self.statusColor = self.selectIndex == 0 ? .white : .black
            } else {
                self.statusColor = .white
            }
            
            var childClass: UIViewController.Type
            switch self.selectIndex {
            case 0:
                switch self.toolBarStyle {
                case .conventional:
                    childClass = VSDetailVC.self
                case .travelCustom:
                    childClass = VSTravelCustomVC.self
                case .concept:
                    childClass = WinWillDetailVC.self
                case .store:
                    childClass = GoodsSpecialVC.self
                }
                if oldValue == 1 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_Bottom_1.rawValue
                    )
                }
            case 1:
                childClass = VirtualStoreAllGoodsListVC.self
                if oldValue == 0 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_Bottom_2.rawValue
                    )
                }
            case 2:
                childClass = VirtualStoreFullClassificationVC.self
                if oldValue == 0 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_Bottom_3.rawValue
                    )
                } else if oldValue == 1 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_Bottom_3.rawValue
                    )
                }
            default:
                childClass = self.toolBarStyle == .concept ?
                WinWillNewsListVC.self : VirtualStoreNewsListVC.self
                if oldValue == 0 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_Bottom_4.rawValue
                    )
                } else if oldValue == 1 {
                    Tracker.track(
                        event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_Bottom_4.rawValue
                    )
                }
            }
            print("\(childClass)")
        }
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        switch self.statusColor {
        case .white:
            return .lightContent
        default:
            return .default
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "店铺详情"
        self.viewLayout()
        self.bind()
        
    }
    
    func updateStoreData() {
        ShareData.instance.toolBarStyle = toolBarStyle
        ShareData.instance.stationCode = stationCode ?? ""
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        updateStoreData()
    }
    
    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            // 退出当前控制器调用
            ShareData.instance.stationCode = ""
            ShareData.instance.toolBarStyle = .conventional
        }
    }
    
    func bind() {
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.navBarView.setCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        if SiSYPHEAuth.isSignIn { // 用户必须已登录 且 打开了定位，才上报
            // 记录用户浏览镜像店最后一次记录
            self.vsmapViewModel.recordLastBrowseLogRelay.subscribe(onNext: { _ in
                // 发送通知
                QNotification.post(name: QNotificationKey.refreshRecentBrowseRecord.name, object: nil)
            }).disposed(by: self.rx.disposeBag)
            
            self.vsmapViewModel.recordLastBrowseLog(stationCode: self.stationCode ?? "")
        }
        
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.customNavBarView.isHidden = true
        self.view.addSubviews([self.navBarView])
        self.navBarView.setCount(CartCountRefreshManager.instance.cartCountVariable.value)
        self.navBarView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(QHeightStatus + StoreNavBarView.contentHeight)
        }
        if self.toolBarStyle == .conventional {
            let detailVC = VSDetailVC()
            detailVC.stationCode = self.stationCode
            detailVC.stationType = self.stationType
            detailVC.toolBarStyle = self.toolBarStyle
            detailVC.scrollerToActivityBanner = self.scrollerToActivityBanner
            self.addChild(detailVC)
            self.view.insertSubview(detailVC.view, belowSubview: self.navBarView)
            detailVC.view.snp.makeConstraints { maker in
                maker.leading.trailing.bottom.equalToSuperview()
                maker.top.equalTo(self.navBarView.snp.bottom)
            }
        } else if self.toolBarStyle == .travelCustom {
            let detailVC = VSTravelCustomVC()
            detailVC.stationCode = self.stationCode
            detailVC.stationType = self.stationType
            detailVC.toolBarStyle = self.toolBarStyle
            detailVC.scrollerToActivityBanner = self.scrollerToActivityBanner
            self.addChild(detailVC)
            self.view.insertSubview(detailVC.view, belowSubview: self.navBarView)
            detailVC.view.snp.makeConstraints { maker in
                maker.leading.trailing.bottom.equalToSuperview()
                maker.top.equalTo(self.navBarView.snp.bottom)
            }
        } else {
            let detailVC = WinWillDetailVC()
            detailVC.stationCode = self.stationCode ?? ""
            detailVC.toolBarStyle = self.toolBarStyle
            detailVC.scrollerToActivityBanner = self.scrollerToActivityBanner
            detailVC.translationAlpha.subscribe(onNext: { [weak self] alpha in
                guard let self = self else { return }
                if self.selectIndex != 0 {
                    return
                }
                self.navBarView.backgroundColor = UIColor(hex: 0x050B1B, transparency: alpha)
            }).disposed(by: self.rx.disposeBag)
            self.addChild(detailVC)
            self.view.insertSubview(detailVC.view, belowSubview: self.navBarView)
            detailVC.view.snp.makeConstraints { make in
                make.leading.top.trailing.bottom.equalToSuperview()
            }
        }
    }
    lazy var navBarView: StoreNavBarView = {
        let navBarView = StoreNavBarView()
        navBarView.toolBarStyle = self.toolBarStyle
        navBarView.backBlock = { [weak self] in
            self?.leftAction()
            //埋点
            if self?.selectIndex == 1 {
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_back.rawValue)
            }
            if self?.selectIndex == 3 {
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_back.rawValue)
            }
        }
        navBarView.stationType = self.stationType
        navBarView.isDetail = true
        navBarView.tipLabel.text = "搜索店内商品"
        navBarView.actionButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                var params = ["deviceId": UIDevice.vkKeychainIDFV()]
                if SiSYPHEAuth.isSignIn {
                    params.updateValue(
                        "\(UIDevice.vkKeychainIDFV() ?? "")+\(SiSYPHEAuth.userCode)", forKey: "deviceId")
                    let cartVC = CartVC()
                    self.navigationController?.pushViewController(cartVC, animated: true)
                } else {
                    QLink.linkLogin(from: self)
                }
                //埋点
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_cart.rawValue, properties: params as [String: Any])
                
                if self.selectIndex == 1 {
                    Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_cart.rawValue)
                }
                if self.selectIndex == 3 {
                    Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_cart.rawValue)
                }
            }).disposed(by: self.rx.disposeBag)
        navBarView.shadowButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                let searchVC = VirtualStoreSearchRootViewController()
                searchVC.stationCode = self.stationCode
                searchVC.dissBlock = { [weak self] in
                    let tempSelectIndex = self?.selectIndex ?? 0
                    self?.selectIndex = tempSelectIndex
                }
                let searchRootVC = searchVC.si.addNavigation()
                searchRootVC.modalPresentationStyle = .custom
                searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                searchRootVC.modalPresentationCapturesStatusBarAppearance = true
                self.present(searchRootVC, animated: true) {
                    searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                }
                
                //                // 跳转到店内找书---展示搜索界面
                //                FindBookViewController.gotoFindBookViewControllerWithSearchView(stationCode: self.stationCode ?? "")
                
                //埋点
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_Commodity_inquiry.rawValue)
                if self.selectIndex == 1 {
                    Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_search.rawValue)
                }
                if self.selectIndex == 3 {
                    Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_dynamics_search.rawValue)
                }
            }).disposed(by: self.rx.disposeBag)
        
        
        navBarView.shareButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                
                if let firstClass = self.children.first as? WinWillDetailVC {
                    firstClass.shareAction()
                }
                
                if let firstClass = self.children.first as? VSDetailVC {
                    firstClass.share()
                }
                
                if let firstClass = self.children.first as? VSTravelCustomVC {
                    firstClass.share()
                }
                
            }).disposed(by: self.rx.disposeBag)
        
        
        return navBarView
    }()
    
    
}
