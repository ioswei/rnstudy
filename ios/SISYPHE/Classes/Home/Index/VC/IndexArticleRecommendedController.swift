//
//  IndexArticleRecommendedController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QiPhone
import let SiSYPHEBase.QHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import RxSwift
import JXSegmentedView
import SnapKit
import UIKit
import SiSYPHEBase

class IndexArticleRecommendedController: FocusBaseVC {
    private var headerHeight: CGFloat = QHeightScreen-QHeightBottom-QHeightStatus-FocusHeaderSearchView.height-316-QHeightTabbar - IndexKingKongAreaCell.itemVariableHeight
    private var bottomMaskViewOffset: CGFloat = 295.fit-48.0+IndexKingKongAreaCell.smallitemHeight
    var indexCalendarModel: FocusConfigCalendarModel = FocusConfigCalendarModel()
    /// banner 是否开始滚动
    var isBannerScroll: Bool = false
    /// 定位成功是否调用接口
    var isRefreshLocationLoadData: Bool = true
    lazy var scrollSubjectIndex = PublishSubject<Int>()
    lazy var dailyBookView = MallTodayRecommendView()
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault(true)
        //        tableView.isSkeletonable = true
        tableView.separatorStyle = .none
        tableView.si.bottomView(bottom: QiPhoneX ? QHeightBottom - 15.fit : 0)
        tableView.accessibilityValue = kFocusContentListValue
        tableView.backgroundColor = .clear
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom+QHeightTabbar+12, right: 0)
        let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0.01))
        tableView.tableHeaderView = view
        
        let backgoundView = UIView()
        backgoundView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        backgoundView.addSubview(bottomMaskView)
        backgoundView.addSubview(bottomMaskFollowingView)
        tableView.backgroundView = backgoundView
    }
    
    lazy var noMoreDataView = IndexNoMoredataFooterView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 60)
        view.backgroundColor = .clear
        view.isHidden = true
    }
    
    lazy var bottomMaskView = UIView().then { view in
        view.frame = CGRect(x: 0, y: QHeightScreen-self.bottomMaskViewOffset, width: QWidthScreen, height: self.bottomMaskViewOffset)
        view.alpha = 1
        let bglayer = CAGradientLayer()
        bglayer.colors = [UIColor(red: 0.85, green: 0.85, blue: 0.85, alpha: 0.00).cgColor,
                          UIColor(red: 0.97, green: 0.97, blue: 0.97, alpha: 1.00).cgColor]
        bglayer.locations = [0, 1]
        bglayer.frame = view.bounds
        view.layer.addSublayer(bglayer)
        bglayer.startPoint = CGPoint(x: 0.50, y: 0.19)
        bglayer.endPoint = CGPoint(x: 0.50, y: 0.59)
    }
    
    lazy var bottomMaskFollowingView = UIView().then { view in
        view.frame = CGRect.init(x: 0, y: bottomMaskView.frame.origin.y+bottomMaskView.frame.size.height,
                                 width: QWidthScreen, height: QHeightScreen)
        view.backgroundColor = UIColor(red: 0.97, green: 0.97, blue: 0.97, alpha: 1.00)
        view.alpha = 1
    }
    
    // MARK: - system
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        setNeedsStatusBarAppearanceUpdate()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "聚焦首页"
        isHiddenCustomNavBarView = true
        viewLayout()
        bind()
        currentNetReachability()
        viewModel.readFocusCache()
        
        DispatchQueue.global().asyncAfter(deadline: .now() + 0.5){
            //聚焦首页 GIO埋点
            // 1.16.3注释，暂时不删Growing.track("FocusPage_View")
        }
        ///阅读月活动状态通知
        QNotification.addObserver(self,selector: #selector(userChooseStoreRefresh),
                                  name: QNotificationKey.ReadMonthActiveStauteNotification.name, object: nil)
        
        QNotification.addObserver(
            forName: QNotificationKey.productPreSaleDetailRefresh.name,
            object: nil, queue: OperationQueue.main
        ) { [weak self] _ in
            self?.refreshData()
        }
    }
    
    // MARK: 刷新
    
    func homeRefresh() {
        TimeUnit.sharedInstance.resetServerTime()
        refreshData()
    }
    
    func refreshData() {
        viewModel.loadIndexSelectionData { [weak self] in
            self?.tableView.si.reloadDataWithStyle()
        }
    }
    
    func viewLayout() {
        view.backgroundColor = .clear
        view.addSubview(tableView)
        tableView.snp.makeConstraints { maker in
            maker.top.equalTo(FocusHeaderSearchView.height)
            maker.left.right.bottom.equalToSuperview().priority(.high)
        }
       ///423活动判断 更改高度
        let headerViewFrame = CGRect.init(x: 0, y:  0, width: QWidthScreen, height: (ReadMonthViewModel.instance.readMonthInfo.value.firstOperation != nil && ReadMonthViewModel.instance.readMonthInfo.value.indexOperationOpen == "1") ? headerHeight - 62.fit - 4 : headerHeight )
        let headerView = UIView.init(frame: headerViewFrame)
        headerView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            let currentModel = FocusViewModel.shared.focusConfigModelVariable.value
            if currentModel.showDate.isEmpty { return }
            
            let childVC = CherishDrawTopicPreviewVC().si.addNavigation()
            childVC.modalPresentationStyle = .custom
            childVC.transitioningDelegate = SearchTransitionAnimator.instance
            childVC.modalPresentationCapturesStatusBarAppearance = true
            self?.present(childVC, animated: true) {
                childVC.transitioningDelegate = SearchTransitionAnimator.instance
            }
        }).disposed(by: self.rx.disposeBag)
        tableView.tableHeaderView = headerView
        tableView.tableFooterView = noMoreDataView
        tableView.si.addDelegate(self)
        tableViewRegisterCell()
        tableView.showSkeleton(
            usingColor: UIColor(hex: 0xF2F2F2)!,
            transition: .none
        )
        tableView.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        guard let currentScrollView = object as? UIScrollView else { return }
        let blurViewAlpha = min(1, currentScrollView.contentOffset.y / (133.0-48.0+IndexKingKongAreaCell.smallitemHeight))
        QNotification.post(name: QNotificationKey.focusScrollViewOffset.name, object: blurViewAlpha)
        let offsetY = currentScrollView.contentOffset.y
        if offsetY <= 0 {
            self.bottomMaskView.y = QHeightScreen-self.bottomMaskViewOffset
        } else {
            self.bottomMaskView.y = max(QHeightScreen-self.bottomMaskViewOffset-offsetY, -self.bottomMaskViewOffset)
        }
        self.bottomMaskFollowingView.y = self.bottomMaskView.frame.origin.y+self.bottomMaskView.frame.size.height
        
//        if currentScrollView.contentOffset.y > QHeightScreen * 1.5 { //开始动画
//
//            if ShareData.instance.indexTopMark == false {
//                ShareData.instance.indexTopMark = true
//                QNotification.post(name: QNotificationKey.FocusIsTopDisNotification.name, object: true)
//            }
//
//        } else {
//            if ShareData.instance.indexTopMark == true {
//                ShareData.instance.indexTopMark = false
//                QNotification.post(name: QNotificationKey.FocusIsTopDisNotification.name, object: true)
//            }
//
//        }
        
    }
    
    func bind() {
        homeRefresh()
        //更新阅历评论数
        self.scrollSubjectIndex.subscribe(onNext: { [weak self](index) in
            if index == 0 {
                self?.updateCommentTotalCount()
            }
        }).disposed(by: self.rx.disposeBag)
        
        // 逛店入口
        viewModel.nearStationRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        // 阅历推荐书
        FocusViewModel.shared.focusConfigCalendarModelVariable.asDriver().skip(1).drive(onNext: { [weak self] calendarModel in
            guard let self = self else { return }
            self.indexCalendarModel = calendarModel
            let visibleCells = self.tableView.visibleCells
            for cell in visibleCells where object_getClass(cell.self) == IndexCardCalendarCell.self {
                if let indexCardCalendarCell = cell as?  IndexCardCalendarCell {
                    indexCardCalendarCell.model = calendarModel
                }
            }
        }).disposed(by: rx.disposeBag)
        
        // 阅历评论
        self.viewModel.indexCardCommentCountPublishSubject.subscribe(onNext: { [weak self] (element) in
            if let indexCalendarModel = self?.indexCalendarModel, indexCalendarModel.commentCount != element {
                indexCalendarModel.commentCount = element
                FocusViewModel.shared.focusConfigCalendarModelVariable.accept(indexCalendarModel)
            }
        }).disposed(by: rx.disposeBag)
        // ESRefreshAnimator
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchArticleList(refresh: false, pageSize: 10) {
                self.tableView.si.reloadDataWithStyle()
            }
        }
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.homeRefresh()
            self.isRefreshLocationLoadData = true
            /// 重新获取定位位置
            LocationManager.instance.start()
        }
        
        LocationManager.instance.status.subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .notDetermined:
                break
            case .unauthorized: // 用户取消授权
                break
            case .failed: // 用户有授权,但定位失败
                break
            case .located: // 定位成功
                if self.isRefreshLocationLoadData {
                    self.isRefreshLocationLoadData = false
                    self.viewModel.fetchNearDistanceStation()
                }
                break
            default:
                break
            }
            
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] status in
                guard let self = self else { return }
                self.tableView.si.reloadDataWithStyle()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) {
                    switch status {
                    case .endHeaderRefresh:
                        self.tableView.hideSkeleton()
                        self.tableView.si.closeLoading(false, false)
                        self.noMoreDataView.isHidden = true
                    case .endFooterRefresh:
                        self.tableView.hideSkeleton()
                        self.tableView.si.closeLoading()
                    case .noMoreData:
                        self.tableView.si.closeLoading(true, false)
                        self.noMoreDataView.isHidden = false
                    default:
                        break
                    }
                }
            }).disposed(by: rx.disposeBag)
        
        QNotification.addObserver(self,
                                  selector: #selector(userChooseStoreRefresh),
                                  name: QNotificationKey.userChooseStore.name, object: nil)
    }
    
    func updateCommentTotalCount() {
        let refId = FocusViewModel.shared.focusConfigCalendarModelVariable.value.refId
        if  refId.isEmpty == false {
            self.viewModel.getCommentTotalCount(refId: refId, refType: String(CommentRefType.calendar.rawValue))
        }
    }
    
    @objc func userChooseStoreRefresh() {
        tableView.si.reloadDataWithStyle()
        tableView.tableHeaderView?.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: headerHeight-58.fit)
    }
    
    func scrollViewRestoration(animated: Bool = true) {
        tableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .bottom, animated: animated)
    }
    
    // MARK: - Properties
    let viewModel = NewIndexViewModel()
    let articleViewModel = ArticleViewModel()
    var hasDataCache = false /// 是否有首页的数据缓存
    
    deinit {
        QNotification.removeObserver(self)
        self.tableView.removeObserver(self, forKeyPath: "contentOffset")
    }
}

extension IndexArticleRecommendedController {
    
    func currentNetReachability() {
        NetwrokMonitor.shared.status.skip(1).bind { [weak self] status in
            guard let self = self else { return }
            self.hasDataCache = self.indexCalendarModel.ask?.count ?? 0 > 0
            
            if !self.hasDataCache {
                self.homeRefresh()
            }
            
            if status == .reachable &&
                ArticleFullCategoryViewModel.instance.categoryList.value.count <= 0 &&
                !self.hasDataCache {
                // 拉取文章分类
                ArticleFullCategoryViewModel.instance.fetchArticleCategory()
            }
        }.disposed(by: rx.disposeBag)
    }
}

extension IndexArticleRecommendedController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
