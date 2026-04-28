//
//  QMineCollectionManagerVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import UIKit
import JXSegmentedView

class QMineCollectionManagerVC: SBaseViewController, JXSegmentedViewDelegate {
    
    /// 用户编码（用于查看他人个人主页）
    var userCode: String?
    
    var index = 0
    
    lazy var segmentedView = JXSegmentedView().then { (view) in
        view.backgroundColor = .white
        view.dataSource = self.titleDataSource
        view.delegate = self
        view.defaultSelectedIndex = self.index
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.indicatorWidth = JXSegmentedViewAutomaticDimension
        indicator.indicatorWidthIncrement = 0
        indicator.indicatorCornerRadius = 1
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.indicators = [indicator]
    }
    
    lazy var titleDataSource: JXSegmentedTitleDataSource = {
        let titleDataSource = JXSegmentedTitleDataSource()
        titleDataSource.titles = ["商品", "文化活动"]
        titleDataSource.isItemSpacingAverageEnabled = true
        titleDataSource.isTitleZoomEnabled = false
        titleDataSource.titleNormalColor = .x7A7A7A
        titleDataSource.titleSelectedColor = .black
        titleDataSource.titleSelectedFont = .xMedium(16)
        titleDataSource.titleNormalFont = .xRegular(16)
        return titleDataSource
    }()
    
    lazy var goodsVC = GoodsCollectionVC().then { (controller) in
        controller.userCode = self.userCode
    }
    
    lazy var activityVC = ActivityCollectionVC().then { (controller) in
        controller.userCode = self.userCode
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
       
        self.pageViewName = "收藏页"
        self.viewLayout()
    }
    
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        let listContainerView = JXSegmentedListContainerView(dataSource: self)
        self.view.addSubview(listContainerView)
        if let code = self.userCode, !code.isEmpty, code != SiSYPHEAuth.userModel?.userCode {
            self.customTitle = "TA的收藏"
            listContainerView.scrollView.isScrollEnabled = true
        } else {
            self.customTitle = "我的收藏"
            listContainerView.scrollView.isScrollEnabled = false
        }
        self.view.addSubview(self.segmentedView)
        self.segmentedView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
            maker.height.equalTo(46)
        }
        
        listContainerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom)
        }
        self.segmentedView.listContainer = listContainerView
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
    }
    
    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsCollectionEventName.clickCollectionBack.rawValue)
        }
    }
}

extension QMineCollectionManagerVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.titleDataSource.titles.count
    }
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        self.index = index
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return self.goodsVC
        } else {
            return self.activityVC
        }
    }
}
