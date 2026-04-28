//
//  MyOrderOnlineVC.swift
//  SISYPHE
//
//  Created by blank on 2023/5/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

class MyOrderOnlineVC: SBaseViewController {

    var isFirstRequest = true

    /// 线上订单选择index
    var index: Int = 0
    
    // MARK: - Life cycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }
    

    // MARK: - viewLayout
    func viewLayout() {

        self.view.backgroundColor = .xFAFAFA
        
        self.view.addSubview(self.topView)
        self.view.addSubview(self.listContainerView)

        self.topView.listContainer = self.listContainerView
        self.topView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(kSegmentedHeight)
        }
                
        self.listContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.topView.snp.bottom)
        }
        
        self.view.layoutIfNeeded()
        if self.index != 0 {
            self.topView.selectItemAt(index: self.index)
        }
    }

    // MARK: - lazy properties
        
    lazy var topView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .clear
        view.backgroundColor = .xFAFAFA
        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false

        return view
    }()
    
    fileprivate lazy var listContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        view.scrollView.isScrollEnabled = false
        return view
    }()
    
    fileprivate lazy var topTitles: OrderSegmentedDataSource = {  //顶部标题栏数据源
        let title = OrderSegmentedDataSource()
        title.titles = [
            R.string.localizable.orderTitleAll(), R.string.localizable.orderTitleUnpay(), R.string.localizable.orderTitleUnSend(),
            R.string.localizable.orderTitleUnRecive(),
        ]
        //模拟数据
        //        title.titles = [R.string.localizable.orderTitleAll()]
        title.isItemSpacingAverageEnabled = true
        title.isTitleZoomEnabled = false
        title.titleNormalColor = UIColor.adapterColor("#7A7A7A")
        title.titleSelectedColor = UIColor.adapterColor("#046626")
        title.titleNormalFont = .xRegular(12)
        title.titleSelectedFont = .xRegular(12)
        title.itemWidth = (QWidthScreen - kSegmentedMargin*2 - 18*3)/4
        title.itemSpacing = 18

        return title
    }()
    
}

extension MyOrderOnlineVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        let viewController = listContainerView.validListDict[index]
        if let viewController = viewController as? MyOrderListVC {
            viewController.refresh()
        }
    }
}

extension MyOrderOnlineVC: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.topTitles.titles.count

    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
    -> JXSegmentedListContainerViewListDelegate
    {
        if NetwrokMonitor.shared.status.value == .reachable {
            self.orderEventAnalytics(index: index)
        }

        let detailVC = MyOrderListVC()
        if index == 4 {
            detailVC.type = .replace
        } else {
            detailVC.type = QOrderState(rawValue: index - 1)!
        }
        //模拟数据
        //        detailVC.type = .unrecive
        if isFirstRequest && index == 0 {
            isFirstRequest = false
            detailVC.refresh()
        }

        return detailVC
    }

    func orderEventAnalytics(index: Int) {
        var clickParams = ["statusName": "全部"]
        switch index {
            case 0:
                clickParams = ["statusName": "全部"]
            case 1:
                clickParams = ["statusName": "待付款"]
            case 2:
                clickParams = ["statusName": "待发货"]
            case 3:
                clickParams = ["statusName": "待收货"]
            case 4:
                clickParams = ["statusName": "退款/售后"]
            default:
                break
        }
        Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatus.rawValue, properties: clickParams)
    }
}

extension MyOrderOnlineVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}
