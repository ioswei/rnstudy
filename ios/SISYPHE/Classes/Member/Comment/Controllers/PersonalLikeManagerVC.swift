//
//  PersonalLikeManagerVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import JXSegmentedView
import UIKit

class PersonalLikeManagerVC: SBaseViewController {
    lazy var segmentedView = JXSegmentedView().then { view in
        view.backgroundColor = .white
        view.dataSource = self.dataSource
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
        view.listContainer = self.listContainerView
    }
    
    lazy var dataSource: JXSegmentedTitleDataSource = {
        let dataSource = JXSegmentedTitleDataSource()
        dataSource.titles = ["动态","文章" ,"评论"]
        dataSource.isItemSpacingAverageEnabled = true
        dataSource.isTitleZoomEnabled = false
        dataSource.titleNormalColor = .x7A7A7A
        dataSource.titleSelectedColor = .x046626
        dataSource.titleSelectedFont = .xMedium(12)
        dataSource.titleNormalFont = .xRegular(12)
        return dataSource
    }()
    
    lazy var listContainerView = JXSegmentedListContainerView(dataSource: self).then { view in
        view.backgroundColor = .white
    }
    
    lazy var articleVC = PersonalLikeArticleVC().then { controller in
        controller.userCode = self.userCode
    }
    
    lazy var commentVC = PersonalLikeCommentVC().then { controller in
        controller.userCode = self.userCode
    }
    
    lazy var dynamicVC = PersonalLikeDynamicVC().then { controller in
        controller.userCode = self.userCode
    }
    
    var index = 0
    
    var userCode: String?
    
    /// 是否为我的点赞样式
    var twoStyle = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "点赞我的文章页"
        view.backgroundColor = .white
        isHiddenCustomNavBarView = true
        if twoStyle {
            let indicator = JXSegmentedIndicatorBackgroundView()
            indicator.indicatorHeight = 22
            indicator.indicatorWidthIncrement = 32
            indicator.indicatorColor = .adapterColor("#ECF4F0")
            segmentedView.indicators = [indicator]
        } else {
            dataSource.titleSelectedColor = .black
            dataSource.titleSelectedFont = .xMedium(16)
            dataSource.titleNormalFont = .xRegular(16)
        }
        
        viewLayout()
    }
    
    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterLikesListBack.rawValue)
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    func viewLayout() {
        if let code = userCode, code != (SiSYPHEAuth.userModel?.userCode ?? "") {
            customTitle = "TA的点赞"
            listContainerView.scrollView.isScrollEnabled = true
        } else {
            customTitle = twoStyle ? "":"我的点赞"
            listContainerView.scrollView.isScrollEnabled = false
        }
        isHiddenCustomNavBarView = customTitle?.isEmpty ?? true
        view.addSubview(segmentedView)
        segmentedView.snp.makeConstraints { maker in
            maker.top.equalTo(twoStyle ? 12 : NavBarHeight)
            if twoStyle {
                maker.left.equalToSuperview()
                maker.height.equalTo(22)
                maker.width.equalTo(200)
            } else {
                maker.height.equalTo(46)
                maker.leading.trailing.equalToSuperview()
            }
        }
        
        view.addSubview(listContainerView)
        listContainerView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom).offset(4)
        }
    }
    
    /// 刷新样式
    func reloadData() {
        customTitle = ""
        segmentedView.snp.updateConstraints { maker in
            maker.top.equalTo(0)
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(46)
        }
    }
    
}

extension PersonalLikeManagerVC: JXSegmentedListContainerViewDataSource, JXSegmentedViewDelegate {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return 3
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView,
                           initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return dynamicVC
        } else if index == 1 {
            return articleVC
        } else {
            return commentVC
        }
    }
    
}


// MARK: - JXSegmentedListContainerViewListDelegate
extension PersonalLikeManagerVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
