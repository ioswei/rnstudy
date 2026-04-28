//
//  QOrderListVC.swift
//
//
//  Created by 西西弗文化传播有限公司 on 2019/11/19.
//  我的订单页面父页面

import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import JXSegmentedView
import UIKit
import SiSYPHEUrlRoutes

let kSegmentedViewHeight:CGFloat = 50

/// 我的订单 选择类型
enum MyOrderManagerType {
    /// 线下
    case offline
    /// 线上
    case online
}

class MyOrderManagerVC: SBaseViewController {
    
    private var _type: MyOrderManagerType?
    
    var type: MyOrderManagerType {
        get {
            if (_type == nil) {
            }
            return _type ?? .online
        }
        set {
            if newValue != _type {
                self.rootTypeSegmentedView.selectItemAt(index: newValue == .offline ? 1 : 0)
            }
            _type = newValue
        }
    }
   
    /// 线上订单选择index
    var index: Int = 0
    
    // MARK: - Life cycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
       
        self.pageViewName = "我的订单页"
        self.viewLayout()
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)

    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManagerBack.rawValue)
        }
    }

    deinit {
        QNotification.removeObserver(self)
    }
    
    // MARK: - Nac Action

    override func rightAction() {
        self.menuView.show()
    }

    override func centreAction() {
        Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageSearch.rawValue)

        let searchVC = MyOrderSearchVC()
        searchVC.type =  self.type
        self.addChild(searchVC)
        self.view.addSubview(searchVC.view)
        searchVC.view.alpha = 0
        UIView.animate(withDuration: 0.2) {
            searchVC.view.alpha = 1
        } completion: { (_) in

        }
    }

    // MARK: - viewLayout
    func viewLayout() {

        self.customRightIcon = R.image.icon_nav_more()?.si.imageWithTintColor(color: .black)
        self.customNavBarView.barCentreStyle = .search

        self.view.backgroundColor = .xFAFAFA
        
        self.view.addSubview(self.rootTypeSegmentedView)
        self.view.addSubview(self.rootListContainerView)

        self.rootTypeSegmentedView.listContainer = self.rootListContainerView
        self.rootTypeSegmentedView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(kSegmentedHeight)
        }
                
        self.rootListContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
        }
    }

    // MARK: - lazy properties
    
    fileprivate lazy var menuView: FWMenuView = setupPopMenuView()
    
    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .x048726
//        indicator.indicatorWidth = 65
        view.backgroundColor = .white
        view.indicators = [indicator]
        view.dataSource = self.rootTopTitles
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()
    
    fileprivate lazy var rootListContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        return view
    }()

    fileprivate lazy var rootTopTitles: JXSegmentedTitleDataSource = {  //顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.titles = ["线上订单", "线下订单"]
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xMedium(14)
        title.titleNormalFont = .xRegular(14)
        title.itemWidth = (QWidthScreen - kSegmentedMargin * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()

    /// 线上订单
    fileprivate lazy var orderOnlineVC = MyOrderOnlineVC().then { controller in
        controller.index = self.index
    }
    
    /// 线下订单
    fileprivate lazy var orderOfflineVC = MyOrderOfflineVC().then { controller in
    }

    // MARK: - PopMenuView

    func setupPopMenuView() -> FWMenuView {
        let vProperty = FWMenuViewProperty()
        vProperty.popupCustomAlignment = .topRight
        vProperty.popupAnimationType = .scale
        vProperty.maskViewColor = UIColor(white: 0, alpha: 0.4)
        vProperty.touchWildToHide = "1"
        vProperty.popupViewEdgeInsets = UIEdgeInsets(
            top: QHeightStatus + QHeightNavigation - 10, left: 0, bottom: 0, right: 8)
        vProperty.topBottomMargin = 0
        vProperty.animationDuration = 0.3
        vProperty.popupArrowStyle = .triangle
        vProperty.popupArrowVertexScaleX = 105 / 115.0
        vProperty.popupArrowSize = CGSize(width: 16, height: 6)
        vProperty.backgroundColor = UIColor.white
        vProperty.splitColor = UIColor.white
        vProperty.separatorColor = UIColor.clear
        vProperty.titleTextAttributes = [
            NSAttributedString.Key.foregroundColor: UIColor.adapterColor("#666666"),
            NSAttributedString.Key.backgroundColor: UIColor.clear,
            NSAttributedString.Key.font: UIFont.xRegular(14),
        ]
        vProperty.textAlignment = .left
        vProperty.letfRigthMargin = 14
        vProperty.commponentMargin = 4
        //        vProperty.separatorInset = UIEdgeInsets(top: 0, left: 4, bottom: 0, right: 4)

        vProperty.popupViewSize = CGSize(width: 115, height: 44.0)
        vProperty.popupViewItemHeight = 44.0

        let itemImages = [R.image.ic_order_afterSale()!]
        let menuView = FWMenuView.menu(
            itemTitles: ["退换/售后"], itemImageNames: itemImages,
            itemBlock: { (_, index, _) in
                if index == 0 {  //售后
                    routeToURL(SiSYPHEURLPathMap.routeAfterSaleOrderList.rawValue)
                }
            }, property: vProperty)

        return menuView
    }

}

extension MyOrderManagerVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
    }
}

extension MyOrderManagerVC: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
    -> JXSegmentedListContainerViewListDelegate
    {
        if index == 0 {
            return self.orderOnlineVC
        } else {
            return self.orderOfflineVC
        }
        
    }

}
